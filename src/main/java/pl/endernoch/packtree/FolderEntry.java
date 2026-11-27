package pl.endernoch.packtree;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.packs.PackSelectionModel;
import net.minecraft.client.gui.screens.packs.TransferableSelectionList;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;

/** The folder row: arrow, the first pack's icon, the folder name and how many packs are inside. */
public class FolderEntry extends TransferableSelectionList.Entry {
	public static final int HEIGHT = 24;
	/** Where the vertical tree line runs, measured from the row's left edge; the open arrow is centred on it. */
	public static final int TREE_LINE_OFFSET = 6;
	private static final int ICON = 16;
	private static final int GRAY = 0xFF808080;

	private final TransferableSelectionList list;
	private final String key;
	private final String name;
	private final List<PackSelectionModel.Entry> packs;
	private final boolean open;

	public FolderEntry(TransferableSelectionList list, String key, String name, List<PackSelectionModel.Entry> packs, boolean open) {
		list.super();
		this.list = list;
		this.key = key;
		this.name = name;
		this.packs = packs;
		this.open = open;
	}

	public String key() {
		return this.key;
	}

	@Override
	public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float a) {
		Font font = Minecraft.getInstance().font;
		int left = this.getX();
		int right = this.getX() + this.getWidth();
		int middle = this.getY() + this.getHeight() / 2;
		boolean active = hovered || this.isFocused() && this.list.isFocused();

		if (hovered) {
			graphics.fill(left, this.getY(), right, this.getY() + this.getHeight(), 0x20FFFFFF);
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

		// The first pack's icon on a darker square behind it, so it reads as a stack of packs.
		int iconX = left + 16;
		int iconY = middle - ICON / 2 + 1;
		graphics.fill(iconX + 2, iconY - 2, iconX + ICON + 2, iconY + ICON - 2, 0xFF2A2A2A);
		graphics.fill(iconX + 2, iconY - 2, iconX + ICON + 2, iconY - 1, 0xFF505050);
		graphics.fill(iconX + ICON + 1, iconY - 2, iconX + ICON + 2, iconY + ICON - 2, 0xFF505050);
		graphics.blit(RenderPipelines.GUI_TEXTURED, this.packs.get(0).getIconTexture(), iconX, iconY, 0.0F, 0.0F, ICON, ICON, 32, 32, 32, 32);

		String count = String.valueOf(this.packs.size());
		int countX = right - 4 - font.width(count);
		graphics.text(font, count, countX, middle - 4, GRAY, true);

		int textX = iconX + ICON + 6;
		String shown = this.name;
		int maxWidth = countX - 6 - textX;
		if (font.width(shown) > maxWidth) {
			shown = font.plainSubstrByWidth(shown, maxWidth - font.width("...")) + "...";
		}
		graphics.text(font, shown, textX, middle - 4, 0xFFFFFFFF, true);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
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
