package pl.endernoch.packtree;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.packs.PackSelectionModel;
import net.minecraft.client.gui.screens.packs.TransferableSelectionList;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/** The group row: arrow, the first pack's icon, the group name and how many packs are inside (all levels). */
public class FolderEntry extends TransferableSelectionList.Entry {
	public static final int HEIGHT = 24;
	/** Where the vertical tree line runs, measured from the row's left edge; the open arrow is centred on it. */
	public static final int TREE_LINE_OFFSET = 6;
	private static final int ICON = 16;
	private static final int GRAY = 0xFF808080;
	private static final int REMOVE_WIDTH = 14;
	private static final int STACK_STEP = 10;
	private static final int RENAME_WIDTH = 18;
	private static final int MOVE_WIDTH = 13;
	/** The game's feather item stands for renaming. */
	private static final Identifier RENAME_ICON = Identifier.withDefaultNamespace("textures/item/feather.png");
	/** The feather is drawn about this many GUI pixels big (whole screen pixels per texel), near the size of the ×. */
	private static final int RENAME_SIZE = 9;
	/** The bundle item (the Edit Groups icon) marks the number of groups inside. */
	private static final Identifier SUBGROUP_ICON = Identifier.withDefaultNamespace("textures/item/bundle.png");
	private static final int SUBGROUP_ICON_AREA = 12;
	/** Same size as the feather, so the bundle reads clearly next to the number. */
	private static final int SUBGROUP_ICON_SIZE = 9;

	private final TransferableSelectionList list;
	private final String key;
	private final String name;
	private final List<PackSelectionModel.Entry> packs;
	private final boolean open;
	private final boolean fromRule;
	private final boolean editing;
	private final int depth;
	private final boolean[] continues;
	private final boolean last;
	/** Groups directly inside this one. */
	private final int subgroups;
	/** Packs directly in this group (not in groups inside it). */
	private final int directPacks;

	public FolderEntry(
		TransferableSelectionList list, String key, String name, List<PackSelectionModel.Entry> packs,
		boolean open, boolean fromRule, boolean editing, int depth, boolean[] continues, boolean last, int subgroups, int directPacks
	) {
		list.super();
		this.list = list;
		this.key = key;
		this.name = name;
		this.packs = packs;
		this.open = open;
		this.fromRule = fromRule;
		this.editing = editing;
		this.depth = depth;
		this.continues = continues.clone();
		this.last = last;
		this.subgroups = subgroups;
		this.directPacks = directPacks;
	}

	/** Left edge of this group's own content: groups inside groups move right one level each. */
	private int left() {
		return this.getX() + this.depth * TreeLines.INDENT;
	}

	private int iconX() {
		return this.left() + 16;
	}

	private int iconY() {
		return this.getY() + this.getHeight() / 2 - ICON / 2 + 1;
	}

	/** While making a group, the folder's icon holds a checkbox that ticks all of its packs. */
	private boolean overCheckbox(double mouseX, double mouseY) {
		return this.editing && mouseX >= this.iconX() - 2 && mouseX < this.iconX() + ICON + 2
			&& mouseY >= this.getY() && mouseY < this.getY() + this.getHeight();
	}

	private PackTreeIcons.CheckState checkState() {
		PackTreeList tree = (PackTreeList) this.list;
		long marked = this.packs.stream().filter(pack -> tree.packtree$isMarked(pack.getId())).count();
		if (marked == 0) {
			return PackTreeIcons.CheckState.EMPTY;
		}
		return marked == this.packs.size() ? PackTreeIcons.CheckState.CHECKED : PackTreeIcons.CheckState.PARTIAL;
	}

	/** The × at the right end of a hovered group row while editing (after New Group): clicking it removes the group. */
	private boolean overRemove(double mouseX, double mouseY) {
		int right = this.getX() + this.getWidth();
		return this.editing && this.fromRule && mouseX >= right - REMOVE_WIDTH && mouseX < right
			&& mouseY >= this.getY() && mouseY < this.getY() + this.getHeight();
	}

	/** Left of the ×, the book and quill: clicking it renames the group. Same conditions as the ×. */
	private boolean overRename(double mouseX, double mouseY) {
		int right = this.getX() + this.getWidth() - REMOVE_WIDTH;
		return this.editing && this.fromRule && mouseX >= right - RENAME_WIDTH && mouseX < right
			&& mouseY >= this.getY() && mouseY < this.getY() + this.getHeight();
	}

	/**
	 * While editing, left of the feather: the up and down arrows that move the whole group (top half up, bottom half
	 * down). They are not on the group's icon any more: a click there meant to open the group used to move it.
	 * Returns 1 for up, -1 for down, 0 when not over them.
	 */
	private int overMove(double mouseX, double mouseY) {
		int right = this.getX() + this.getWidth() - REMOVE_WIDTH - RENAME_WIDTH;
		boolean shown = this.editing || PackTreeConfig.settings().moveOutsideEditing;
		if (!shown || !this.fromRule || mouseX < right - MOVE_WIDTH || mouseX >= right
			|| mouseY < this.getY() || mouseY >= this.getY() + this.getHeight()) {
			return 0;
		}
		return mouseY < this.getY() + this.getHeight() / 2 ? 1 : -1;
	}

	private static final Identifier MOVE_UP = Identifier.withDefaultNamespace("server_list/move_up");
	private static final Identifier MOVE_UP_HIGHLIGHTED = Identifier.withDefaultNamespace("server_list/move_up_highlighted");
	private static final Identifier MOVE_DOWN = Identifier.withDefaultNamespace("server_list/move_down");
	private static final Identifier MOVE_DOWN_HIGHLIGHTED = Identifier.withDefaultNamespace("server_list/move_down_highlighted");

	private static String iconStyle() {
		return PackTreeConfig.settings().iconStyle;
	}

	private int stackCount() {
		int max = Math.max(2, Math.min(5, PackTreeConfig.settings().stackIcons));
		return "stack".equals(iconStyle()) ? Math.min(max, this.packs.size()) : 1;
	}

	/** Width of the group icon: the front icon plus one step for each stacked icon behind it. */
	private int stackWidth() {
		return ICON + (this.stackCount() - 1) * STACK_STEP;
	}

	public String key() {
		return this.key;
	}

	@Override
	public void extractContent(GuiGraphicsExtractor graphics, boolean hovered) {
		int mouseX = graphics.mouseX();
		int mouseY = graphics.mouseY();
		Font font = Minecraft.getInstance().font;
		int left = this.left();
		int right = this.getX() + this.getWidth();
		int middle = this.getY() + this.getHeight() / 2;
		boolean active = hovered || this.isFocused() && this.list.isFocused();

		if (hovered) {
			graphics.fill(left, this.getY(), right, this.getY() + this.getHeight(), 0x20FFFFFF);
		}
		if (this.depth > 0) {
			TreeLines.draw(graphics, this.getX(), this.getY(), this.getHeight(), this.depth, this.continues, this.last, left + 1);
		}

		int arrowColor = active ? 0xFFFFFFFF : 0xFFA0A0A0;
		int lineX = left + TREE_LINE_OFFSET;
		if (this.open) {
			// Pointing down, 9 wide and 5 tall, centred on the tree line below it.
			for (int row = 0; row < 5; row++) {
				graphics.fill(lineX - 4 + row, middle - 2 + row, lineX + 5 - row, middle - 1 + row, arrowColor);
			}
		} else {
			// Pointing right, 5 wide and 9 tall.
			for (int col = 0; col < 5; col++) {
				graphics.fill(lineX - 2 + col, middle - 4 + col, lineX - 1 + col, middle + 5 - col, arrowColor);
			}
		}

		// The group's icon, as chosen in the settings: a stack of its first packs (all levels, in order, the first in
		// front, each one behind sticking out STACK_STEP pixels), a 2 x 2 grid, or the first pack only.
		int iconX = this.iconX();
		int iconY = this.iconY();
		if ("grid".equals(iconStyle()) && this.packs.size() > 1) {
			int shownIcons = Math.min(4, this.packs.size());
			int half = ICON / 2;
			for (int i = 0; i < shownIcons; i++) {
				int x = iconX + (i % 2) * half;
				int y = shownIcons == 2 ? iconY + half / 2 : iconY + (i / 2) * half;
				graphics.blit(GuiPipeline.TEXTURED, this.packs.get(i).getIconTexture(), x, y, 0.0F, 0.0F, half, half, 32, 32, 32, 32);
			}
		} else {
			int iconCount = this.stackCount();
			for (int i = iconCount - 1; i >= 0; i--) {
				int x = iconX + i * STACK_STEP;
				if (iconCount > 1) {
					graphics.fill(x - 1, iconY - 1, x + ICON + 1, iconY + ICON + 1, 0xFF1A1A1A);
				}
				graphics.blit(GuiPipeline.TEXTURED, this.packs.get(i).getIconTexture(), x, iconY, 0.0F, 0.0F, ICON, ICON, 32, 32, 32, 32);
			}
		}
		if (this.editing) {
			// Darken the whole stack, like a pack's icon while ticking, not only the front icon.
			graphics.fill(iconX - 1, iconY - 1, iconX + this.stackWidth() + 1, iconY + ICON + 1, 0x90000000);
			PackTreeIcons.checkbox(graphics, iconX, iconY, ICON, PackTreeIcons.CHECKBOX / 2,
				this.checkState(), this.overCheckbox(mouseX, mouseY));
		}

		PackTreeConfig.Settings settings = PackTreeConfig.settings();
		String counter = settings.counter;
		String count = "off".equals(counter) ? "" : String.valueOf(settings.countAllLevels ? this.packs.size() : this.directPacks);
		int countX = right - 4 - font.width(count);
		if (hovered && this.editing && this.fromRule) {
			// While editing, a hovered group made by a rule shows × to remove it and the feather to rename it,
			// in place of the pack count.
			boolean overX = this.overRemove(mouseX, mouseY);
			// A 5 x 5 pixel cross drawn here instead of the font's ×: fonts (e.g. Monocraft) place that glyph
			// off-centre, this one sits exactly in the middle of the row.
			int removeX = right - REMOVE_WIDTH / 2 - 2;
			int crossColor = overX ? 0xFFFF6060 : 0xFFC0C0C0;
			for (int i = 0; i < 5; i++) {
				graphics.fill(removeX + i, middle - 2 + i, removeX + i + 1, middle - 1 + i, crossColor);
				graphics.fill(removeX + 4 - i, middle - 2 + i, removeX + 5 - i, middle - 1 + i, crossColor);
			}
			if (overX) {
				graphics.setTooltipForNextFrame(Component.translatable("pack-tree.ungroup"), mouseX, mouseY);
			}
			boolean overRename = this.overRename(mouseX, mouseY);
			int renameX = right - REMOVE_WIDTH - RENAME_WIDTH;
			if (overRename) {
				// A square behind the feather, centred on it.
				graphics.fill(renameX + 2, middle - 7, renameX + 16, middle + 7, 0x40FFFFFF);
				graphics.setTooltipForNextFrame(Component.translatable("pack-tree.rename"), mouseX, mouseY);
			}
			PackTreeIcons.texture(graphics, RENAME_ICON, 16, renameX, middle - RENAME_WIDTH / 2, RENAME_WIDTH, RENAME_SIZE);
			countX = renameX;
			// The vanilla move arrows (server list sprites, at their own size), stacked, for the whole group.
			PackTreeList tree = (PackTreeList) this.list;
			int moveX = renameX - MOVE_WIDTH + 1;
			int over = this.overMove(mouseX, mouseY);
			if (tree.packtree$canMoveGroup(this.name, true)) {
				graphics.blitSprite(GuiPipeline.TEXTURED, over == 1 ? MOVE_UP_HIGHLIGHTED : MOVE_UP, 32, 32, 3, 5,
					moveX, middle - 8, 11, 7);
			}
			if (tree.packtree$canMoveGroup(this.name, false)) {
				graphics.blitSprite(GuiPipeline.TEXTURED, over == -1 ? MOVE_DOWN_HIGHLIGHTED : MOVE_DOWN, 32, 32, 3, 20,
					moveX, middle + 1, 11, 7);
			}
			countX = moveX - 1;
		} else if (hovered && this.fromRule && settings.moveOutsideEditing) {
			// Experimental: the group's move arrows outside edit mode, at the same place as while editing.
			PackTreeList tree = (PackTreeList) this.list;
			int moveX = right - REMOVE_WIDTH - RENAME_WIDTH - MOVE_WIDTH + 1;
			int over = this.overMove(mouseX, mouseY);
			if (tree.packtree$canMoveGroup(this.name, true)) {
				graphics.blitSprite(GuiPipeline.TEXTURED, over == 1 ? MOVE_UP_HIGHLIGHTED : MOVE_UP, 32, 32, 3, 5,
					moveX, middle - 8, 11, 7);
			}
			if (tree.packtree$canMoveGroup(this.name, false)) {
				graphics.blitSprite(GuiPipeline.TEXTURED, over == -1 ? MOVE_DOWN_HIGHLIGHTED : MOVE_DOWN, 32, 32, 3, 20,
					moveX, middle + 1, 11, 7);
			}
			countX = moveX - 1;
		} else {
			graphics.text(font, count, countX, middle - 4, GRAY, true);
			if ("both".equals(counter) && this.subgroups > 0) {
				// Groups inside: a small bundle (the Edit Groups icon) and their number, left of the pack count.
				String groups = String.valueOf(this.subgroups);
				int groupsX = countX - 8 - font.width(groups);
				graphics.text(font, groups, groupsX, middle - 4, GRAY, true);
				int bundleX = groupsX - 1 - SUBGROUP_ICON_AREA;
				PackTreeIcons.texture(graphics, SUBGROUP_ICON, 16, bundleX, middle - SUBGROUP_ICON_AREA / 2,
					SUBGROUP_ICON_AREA, SUBGROUP_ICON_SIZE);
				countX = bundleX;
			}
		}

		int textX = iconX + this.stackWidth() + 6;
		String shown = this.name;
		int maxWidth = countX - 6 - textX;
		if (font.width(shown) > maxWidth) {
			shown = font.plainSubstrByWidth(shown, maxWidth - font.width("...")) + "...";
		}
		graphics.text(font, shown, textX, middle - 4, 0xFFFFFFFF, true);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (this.overCheckbox(event.x(), event.y())) {
			boolean tick = this.checkState() != PackTreeIcons.CheckState.CHECKED;
			((PackTreeList) this.list).packtree$setMarks(this.packs.stream().map(PackSelectionModel.Entry::getId).toList(), tick);
			return true;
		}
		if (this.overRemove(event.x(), event.y())) {
			((PackTreeList) this.list).packtree$ungroup(this.name);
			return true;
		}
		int move = this.overMove(event.x(), event.y());
		if (move != 0) {
			PackTreeList tree = (PackTreeList) this.list;
			if (tree.packtree$canMoveGroup(this.name, move == 1)) {
				tree.packtree$moveGroup(this.name, move == 1);
			}
			return true;
		}
		if (this.overRename(event.x(), event.y())) {
			((PackTreeList) this.list).packtree$rename(this.name);
			return true;
		}
		((PackTreeList) this.list).packtree$toggle(this.key);
		return true;
	}

	@Override
	public boolean shouldTakeFocusAfterInteraction() {
		// The click rebuilds the rows; the list focuses the new folder row itself.
		return false;
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (event.isConfirmation() || event.isSelection()
			|| event.isRight() && !this.open
			|| event.isLeft() && this.open) {
			((PackTreeList) this.list).packtree$toggle(this.key);
			return true;
		}
		return super.keyPressed(event);
	}

	@Override
	public Component getNarration() {
		return Component.translatable(this.open ? "pack-tree.narration.open" : "pack-tree.narration.closed", this.name, this.packs.size());
	}

	@Override
	public String getPackId() {
		return "";
	}
}
