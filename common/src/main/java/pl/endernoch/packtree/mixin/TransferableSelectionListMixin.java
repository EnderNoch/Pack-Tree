package pl.endernoch.packtree.mixin;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.screens.packs.PackSelectionModel;
import net.minecraft.client.gui.screens.packs.PackSelectionScreen;
import net.minecraft.client.gui.screens.packs.TransferableSelectionList;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.endernoch.packtree.ChildPackEntry;
import pl.endernoch.packtree.FolderEntry;
import pl.endernoch.packtree.PackGrouping;
import pl.endernoch.packtree.PackTreeConfig;
import pl.endernoch.packtree.PackTreeList;
import pl.endernoch.packtree.PackTreeScreen;

// Nothing here is required (see pack-tree.mixins.json): if a Minecraft update moves this code, the screen
// simply goes back to the plain vanilla list instead of crashing the game.
@Mixin(TransferableSelectionList.class)
public abstract class TransferableSelectionListMixin extends ObjectSelectionList<TransferableSelectionList.Entry> implements PackTreeList {
	@Shadow
	@Final
	private Component title;

	@Shadow
	@Final
	private PackSelectionScreen screen;

	@Unique
	private List<PackSelectionModel.Entry> packtree$entries = List.of();

	@Unique
	private boolean packtree$searching;

	/** Whether the last rebuild made at least one group row. */
	@Unique
	private boolean packtree$hasGroups;

	/**
	 * Rows from the last rebuild, by pack. Opening or closing a group reuses them instead of making new ones, so
	 * nothing in a row is laid out again (LibJF, used by Respackopts, animates a new row's text width).
	 */
	@Unique
	private Map<PackSelectionModel.Entry, ChildPackEntry> packtree$childRows = new IdentityHashMap<>();

	@Unique
	private Map<PackSelectionModel.Entry, ChildPackEntry> packtree$oldChild = Map.of();

	@Unique
	private boolean packtree$focusDone;

	/** True while a block of packs is moved step by step (see packtree$moveBlock). */
	@Unique
	private boolean packtree$movingBlock;

	/** Folders closed by hand during the current search; forgotten when the search box is emptied. */
	@Unique
	private Set<String> packtree$closedWhileSearching = new HashSet<>();

	/** Packs picked with Shift+click for a new folder. */
	@Unique
	private Set<String> packtree$marked = new LinkedHashSet<>();

	private TransferableSelectionListMixin(Minecraft minecraft, int width, int height, int y, int itemHeight) {
		super(minecraft, width, height, y, itemHeight);
	}

	// Same rows as vanilla's updateList, in the same order, with folder rows added in between.
	// The packs themselves, and the order the game loads them in, are left alone.
	@Inject(method = "updateList", at = @At("HEAD"), cancellable = true)
	private void packtree$updateList(
		Stream<PackSelectionModel.Entry> entries,
		PackSelectionModel.@Nullable EntryBase transferredEntry,
		CallbackInfo ci
	) {
		this.packtree$entries = entries.toList();
		if (!this.packtree$movingBlock && !this.packtree$searching && this.screen instanceof PackTreeScreen tree
			&& tree.packtree$isSelectedList(this)) {
			PackTreeConfig.adoptNewVersions(this.packtree$entries.stream().map(PackSelectionModel.Entry::getId).toList());
			this.packtree$joinSplitGroups();
		}
		this.packtree$rebuild(transferredEntry, null);
		ci.cancel();
	}

	/**
	 * A group whose packs do not stand together (e.g. after a pack was updated, added or turned on in between) is
	 * shown in pieces, and the pieces share one open/closed state, so opening one opens the others. Pull every such
	 * group back into one block, at the place of its first pack, outer groups first. Packs fixed in place are never
	 * passed, so a group on both sides of one can stay split.
	 */
	@Unique
	private void packtree$joinSplitGroups() {
		this.packtree$movingBlock = true;
		try {
			for (int round = 0; round < 32; round++) {
				String split = this.packtree$firstSplitGroup();
				if (split == null) {
					return;
				}
				int before = this.packtree$entries.size();
				if (!this.packtree$gatherWhere(pack -> PackGrouping.groupsOf(pack).stream().anyMatch(split::equalsIgnoreCase))
					|| this.packtree$entries.size() != before) {
					return;
				}
			}
		} finally {
			this.packtree$movingBlock = false;
		}
	}

	/** The outermost group whose packs are not one block in this list, or null. */
	@Unique
	private @Nullable String packtree$firstSplitGroup() {
		java.util.Map<String, int[]> spans = new java.util.LinkedHashMap<>();
		List<PackSelectionModel.Entry> entries = this.packtree$entries;
		for (int depth = 0; depth < 16; depth++) {
			spans.clear();
			boolean any = false;
			for (int i = 0; i < entries.size(); i++) {
				List<String> groups = PackGrouping.groupsOf(entries.get(i));
				if (groups.size() > depth) {
					any = true;
					String key = groups.get(depth).toLowerCase(java.util.Locale.ROOT);
					int[] span = spans.computeIfAbsent(key, k -> new int[] {Integer.MAX_VALUE, -1, 0});
					span[0] = Math.min(span[0], i);
					span[1] = Math.max(span[1], i);
					span[2]++;
				}
			}
			for (java.util.Map.Entry<String, int[]> group : spans.entrySet()) {
				int[] span = group.getValue();
				if (span[1] - span[0] + 1 != span[2]) {
					return group.getKey();
				}
			}
			if (!any) {
				return null;
			}
		}
		return null;
	}

	@Override
	public void packtree$setSearching(boolean searching) {
		this.packtree$searching = searching;
	}

	@Override
	public void packtree$toggle(String folderKey) {
		if (this.packtree$searching) {
			if (!this.packtree$closedWhileSearching.remove(folderKey)) {
				this.packtree$closedWhileSearching.add(folderKey);
			}
		} else {
			PackTreeConfig.setExpanded(folderKey, !PackTreeConfig.isExpanded(folderKey));
		}
		this.packtree$rebuild(null, folderKey);
	}

	@Override
	public void packtree$rebuildNow() {
		this.packtree$rebuild(null, null);
	}

	@Override
	public void packtree$toggleMark(String packId) {
		if (!this.packtree$marked.remove(packId)) {
			this.packtree$marked.add(packId);
		}
		((PackTreeScreen) this.screen).packtree$marked(this);
	}

	// While ticking packs, a click on a pack row ticks it, with any mouse button: the game may see a trackpad click
	// as button 1 (checked in the log on 2026-11-28), and vanilla selects the row on any button too. This is caught here, on the list, before the
	// click reaches the row, so neither vanilla nor other mods' row handlers can turn it into a selection.
	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (this.packtree$isEditing() && this.isMouseOver(event.x(), event.y())) {
			TransferableSelectionList.Entry entry = this.getEntryAtPosition(event.x(), event.y());
			if (entry instanceof TransferableSelectionList.PackEntry pack
				&& event.x() < pack.getContentRight() - ChildPackEntry.RIGHT_BUTTONS_ROOM) {
				// The right half of the icon holds the move arrows (top: up, bottom: down), like vanilla's.
				double relX = event.x() - pack.getContentX();
				double relY = event.y() - pack.getContentY();
				if (relX >= 16 && relX < 32 && relY >= 0 && relY < 32) {
					PackSelectionModel.Entry model = this.packtree$entryOf(pack.getPackId());
					boolean up = relY < 16;
					if (model != null && this.packtree$canMove(model, up)) {
						this.packtree$move(model, up);
					}
					return true;
				}
				// No vanilla selection here: its frame looks the same as a ticked pack's and would confuse.
				this.packtree$toggleMark(pack.getPackId());
				return true;
			}
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Unique
	private PackSelectionModel.@Nullable Entry packtree$entryOf(String id) {
		for (PackSelectionModel.Entry entry : this.packtree$entries) {
			if (entry.getId().equals(id)) {
				return entry;
			}
		}
		return null;
	}

	@Override
	public boolean packtree$isEditing() {
		return this.screen instanceof PackTreeScreen tree && tree.packtree$isEditing(this);
	}

	@Override
	public void packtree$setMarks(List<String> packIds, boolean marked) {
		if (marked) {
			this.packtree$marked.addAll(packIds);
		} else {
			packIds.forEach(this.packtree$marked::remove);
		}
		((PackTreeScreen) this.screen).packtree$marked(this);
	}

	@Override
	public boolean packtree$hasGroups() {
		return this.packtree$hasGroups;
	}

	@Override
	public void packtree$setAllExpanded(boolean open) {
		if (!this.packtree$hasGroups) {
			return;
		}
		List<String> folders = new ArrayList<>();
		packtree$collectFolders(this.packtree$tree(), folders);
		for (String folder : folders) {
			PackTreeConfig.setExpanded(this.packtree$folderKey(folder), open);
		}
		this.packtree$closedWhileSearching.clear();
		this.packtree$rebuild(null, null);
	}

	@Override
	public boolean packtree$isMarked(String packId) {
		return this.packtree$marked.contains(packId);
	}

	@Override
	public void packtree$clearMarks() {
		this.packtree$marked.clear();
	}

	@Override
	public void packtree$gatherMarked() {
		this.packtree$movingBlock = true;
		try {
			this.packtree$gatherSteps();
		} finally {
			this.packtree$movingBlock = false;
		}
	}

	@Unique
	private void packtree$gatherSteps() {
		this.packtree$gatherWhere(pack -> this.packtree$marked.contains(pack.getId()));
	}

	/**
	 * Moves the packs matching {@code member} together, to where the first of them is, keeping their order. Returns
	 * false when a pack fixed in place stopped it.
	 */
	@Unique
	private boolean packtree$gatherWhere(java.util.function.Predicate<PackSelectionModel.Entry> member) {
		List<PackSelectionModel.Entry> order = new ArrayList<>(this.packtree$entries);
		int gap = 0;
		boolean started = false;
		for (PackSelectionModel.Entry pack : order) {
			boolean ticked = member.test(pack);
			if (!started) {
				started = ticked;
				continue;
			}
			if (ticked) {
				for (int step = 0; step < gap && pack.canMoveUp(); step++) {
					pack.moveUp();
				}
			} else if (pack.isFixedPosition()) {
				// Nothing passes a pack that is fixed in place: the rest stays where it is.
				return false;
			} else {
				gap++;
			}
		}
		return true;
	}

	@Override
	public List<PackSelectionModel.Entry> packtree$markedEntries() {
		return this.packtree$entries.stream().filter(pack -> this.packtree$marked.contains(pack.getId())).toList();
	}

	@Override
	public String packtree$folderKey(String folderName) {
		return this.title.getString() + " / " + folderName;
	}

	@Unique
	private static PackGrouping.@Nullable Spot packtree$find(List<PackGrouping.Node> nodes, List<PackGrouping.Node> ancestors,
			java.util.function.Predicate<PackGrouping.Node> match) {
		for (int i = 0; i < nodes.size(); i++) {
			PackGrouping.Node node = nodes.get(i);
			if (match.test(node)) {
				return new PackGrouping.Spot(nodes, i, ancestors.isEmpty() ? null : ancestors.get(ancestors.size() - 1), ancestors);
			}
			if (node.folder() != null) {
				List<PackGrouping.Node> inner = new ArrayList<>(ancestors);
				inner.add(node);
				PackGrouping.Spot found = packtree$find(node.children(), inner, match);
				if (found != null) {
					return found;
				}
			}
		}
		return null;
	}

	/**
	 * The rows of this list. Only the Selected list has groups: in the Available list the packs are not loaded, so
	 * their order means nothing and they are listed as in vanilla.
	 */
	@Unique
	private List<PackGrouping.Node> packtree$tree() {
		if (this.screen instanceof PackTreeScreen tree && !tree.packtree$isSelectedList(this)) {
			List<PackGrouping.Node> plain = new ArrayList<>();
			for (PackSelectionModel.Entry pack : this.packtree$entries) {
				plain.add(new PackGrouping.Node(null, false, List.of(pack), List.of()));
			}
			return plain;
		}
		return PackGrouping.group(this.packtree$entries);
	}

	@Unique
	private static boolean packtree$isRuleGroup(PackGrouping.Node node) {
		return node.folder() != null && node.fromRule();
	}

	/** Whether a group row is open right now (the same rule the rows are built with). */
	@Unique
	private boolean packtree$isOpen(String group) {
		String key = this.packtree$folderKey(group);
		return this.packtree$searching ? !this.packtree$closedWhileSearching.contains(key) : PackTreeConfig.isExpanded(key);
	}

	@Unique
	private static final int MOVE_NONE = 0;
	@Unique
	private static final int MOVE_EXIT = 1;
	@Unique
	private static final int MOVE_ENTER = 2;
	@Unique
	private static final int MOVE_PASS = 3;

	/**
	 * What an up / down arrow does: pass the pack or closed group next to it (the only move that changes the real
	 * order), go into the open group next to it, or, from the first (up) or last (down) row of a group, leave all
	 * groups for the top level, passing the rest of the outermost group so no group is split.
	 */
	@Unique
	private int packtree$moveKind(PackGrouping.@Nullable Spot spot, boolean up) {
		if (spot == null) {
			return MOVE_NONE;
		}
		PackGrouping.Node moving = spot.node();
		int next = spot.index() + (up ? -1 : 1);
		if (next < 0 || next >= spot.siblings().size()) {
			if (spot.parent() == null || !packtree$isRuleGroup(spot.parent())) {
				return MOVE_NONE;
			}
			return packtree$canPass(moving.packs(), packtree$passedOnExit(spot, up)) ? MOVE_EXIT : MOVE_NONE;
		}
		PackGrouping.Node neighbour = spot.siblings().get(next);
		if (packtree$isRuleGroup(neighbour) && this.packtree$isOpen(neighbour.folder())) {
			return MOVE_ENTER;
		}
		return packtree$canPass(moving.packs(), neighbour.packs()) ? MOVE_PASS : MOVE_NONE;
	}

	/** Packs of the outermost group that lie between the row and the group's edge in the moving direction. */
	@Unique
	private static List<PackSelectionModel.Entry> packtree$passedOnExit(PackGrouping.Spot spot, boolean up) {
		List<PackSelectionModel.Entry> all = spot.ancestors().get(0).packs();
		List<PackSelectionModel.Entry> moving = spot.node().packs();
		int start = 0;
		while (start < all.size() && all.get(start) != moving.get(0)) {
			start++;
		}
		return up ? all.subList(0, start) : all.subList(Math.min(all.size(), start + moving.size()), all.size());
	}

	@Unique
	private static boolean packtree$canPass(List<PackSelectionModel.Entry> moving, List<PackSelectionModel.Entry> passed) {
		return moving.stream().noneMatch(PackSelectionModel.Entry::isFixedPosition)
			&& passed.stream().noneMatch(PackSelectionModel.Entry::isFixedPosition);
	}

	/** Moves a block of packs past {@code count} packs, one step at a time, keeping the block's own order. */
	@Unique
	private void packtree$moveBlock(List<PackSelectionModel.Entry> block, boolean up, int count) {
		// Each step makes the game rebuild the list with the moved pack as the "transferred" one, which normally
		// opens its group; while a whole block moves, groups keep their open/closed state.
		this.packtree$movingBlock = true;
		try {
			this.packtree$moveBlockSteps(block, up, count);
		} finally {
			this.packtree$movingBlock = false;
		}
	}

	@Unique
	private void packtree$moveBlockSteps(List<PackSelectionModel.Entry> block, boolean up, int count) {
		List<PackSelectionModel.Entry> order = new ArrayList<>(block);
		if (!up) {
			java.util.Collections.reverse(order);
		}
		for (PackSelectionModel.Entry pack : order) {
			for (int step = 0; step < count; step++) {
				if (up) {
					pack.moveUp();
				} else {
					pack.moveDown();
				}
			}
		}
	}

	@Unique
	private PackGrouping.@Nullable Spot packtree$spotOfPack(PackSelectionModel.Entry pack) {
		return packtree$find(this.packtree$tree(), List.of(),
			node -> node.folder() == null && node.packs().get(0).getId().equals(pack.getId()));
	}

	@Unique
	private PackGrouping.@Nullable Spot packtree$spotOfGroup(String group) {
		return packtree$find(this.packtree$tree(), List.of(),
			node -> packtree$isRuleGroup(node) && node.folder().equalsIgnoreCase(group));
	}

	/** Moving is done in edit mode; outside it only when the experimental setting allows it. */
	@Unique
	private boolean packtree$movingAllowed() {
		return this.packtree$isEditing() || PackTreeConfig.settings().moveOutsideEditing;
	}

	@Override
	public boolean packtree$canMove(PackSelectionModel.Entry pack, boolean up) {
		if (!this.packtree$movingAllowed()) {
			return false;
		}
		if (!this.packtree$hasGroups) {
			return up ? pack.canMoveUp() : pack.canMoveDown();
		}
		return this.packtree$moveKind(this.packtree$spotOfPack(pack), up) != MOVE_NONE;
	}

	@Override
	public void packtree$move(PackSelectionModel.Entry pack, boolean up) {
		if (!this.packtree$movingAllowed()) {
			return;
		}
		if (!this.packtree$hasGroups) {
			if (up) {
				pack.moveUp();
			} else {
				pack.moveDown();
			}
			return;
		}
		PackSelectionModel.@Nullable EntryBase focus = pack instanceof PackSelectionModel.EntryBase base ? base : null;
		this.packtree$doMove(this.packtree$spotOfPack(pack), up, group -> PackTreeConfig.setPackGroup(pack.getId(), group),
			focus, null);
	}

	@Override
	public boolean packtree$canMoveGroup(String group, boolean up) {
		return this.packtree$movingAllowed() && this.packtree$moveKind(this.packtree$spotOfGroup(group), up) != MOVE_NONE;
	}

	@Override
	public void packtree$moveGroup(String group, boolean up) {
		if (!this.packtree$movingAllowed()) {
			return;
		}
		this.packtree$doMove(this.packtree$spotOfGroup(group), up, parent -> PackTreeConfig.setGroupParent(group, parent),
			null, this.packtree$folderKey(group));
	}

	/** Carries out a move; {@code setGroup} puts the moving row in a group (null: top level). */
	@Unique
	private void packtree$doMove(PackGrouping.@Nullable Spot spot, boolean up, java.util.function.Consumer<String> setGroup,
			PackSelectionModel.@Nullable EntryBase focusPack, @Nullable String focusFolder) {
		int kind = this.packtree$moveKind(spot, up);
		if (kind == MOVE_NONE) {
			return;
		}
		List<PackSelectionModel.Entry> moving = spot.node().packs();
		if (kind == MOVE_EXIT) {
			packtree$moveBlock(moving, up, packtree$passedOnExit(spot, up).size());
			setGroup.accept(null);
			this.packtree$afterTreeChange(focusPack, focusFolder);
		} else if (kind == MOVE_ENTER) {
			String target = spot.siblings().get(spot.index() + (up ? -1 : 1)).folder();
			setGroup.accept(target);
			PackTreeConfig.setExpanded(this.packtree$folderKey(target), true);
			this.packtree$afterTreeChange(focusPack, focusFolder);
		} else {
			int count = spot.siblings().get(spot.index() + (up ? -1 : 1)).packs().size();
			packtree$moveBlock(moving, up, count);
			this.packtree$rebuild(focusPack, focusFolder);
		}
	}

	/** After a group change: both lists show the new tree, with the moved row in focus. */
	@Unique
	private void packtree$afterTreeChange(PackSelectionModel.@Nullable EntryBase pack, @Nullable String folderKey) {
		((PackTreeScreen) this.screen).packtree$refreshLists();
		this.packtree$rebuild(pack, folderKey);
	}

	@Override
	public void packtree$rename(String folderName) {
		((PackTreeScreen) this.screen).packtree$rename(folderName);
	}

	@Override
	public void packtree$ungroup(String folderName) {
		PackTreeConfig.removeGroup(folderName);
		((PackTreeScreen) this.screen).packtree$refreshLists();
	}

	@Unique
	private void packtree$rebuild(PackSelectionModel.@Nullable EntryBase transferred, @Nullable String focusFolder) {
		TransferableSelectionList self = (TransferableSelectionList) (Object) this;
		this.clearEntries();
		Component header = Component.empty().append(this.title).withStyle(ChatFormatting.UNDERLINE, ChatFormatting.BOLD);
		this.addEntry(self.new HeaderEntry(this.minecraft.font, header), (int) (9.0F * 1.5F));
		this.setSelected(null);
		if (!this.packtree$searching) {
			this.packtree$closedWhileSearching.clear();
		}

		// Picked packs that have left this list (turned on or off) are no longer picked.
		Set<String> present = new HashSet<>();
		for (PackSelectionModel.Entry pack : this.packtree$entries) {
			present.add(pack.getId());
		}
		this.packtree$marked.retainAll(present);

		this.packtree$oldChild = this.packtree$childRows;
		this.packtree$childRows = new IdentityHashMap<>();
		this.packtree$hasGroups = false;
		this.packtree$focusDone = false;
		this.packtree$addNodes(this.packtree$tree(), 0, new boolean[0], transferred, focusFolder);
		this.packtree$oldChild = Map.of();
		this.refreshScrollAmount();
	}

	/**
	 * Adds the rows of one level of the tree. {@code continues[l]} tells whether the tree line of level l goes on
	 * below these rows (an outer group has more rows after this one).
	 */
	@Unique
	private void packtree$addNodes(List<PackGrouping.Node> nodes, int depth, boolean[] continues,
			PackSelectionModel.@Nullable EntryBase transferred, @Nullable String focusFolder) {
		TransferableSelectionList self = (TransferableSelectionList) (Object) this;
		for (int index = 0; index < nodes.size(); index++) {
			PackGrouping.Node node = nodes.get(index);
			boolean last = index == nodes.size() - 1;
			// The tree lines of this row: the levels above it as handed down, and its own level continuing below
			// only when more rows follow it in the same group.
			boolean[] row = java.util.Arrays.copyOf(continues, depth);
			if (depth > 0) {
				row[depth - 1] = !last;
			}

			if (node.folder() == null) {
				PackSelectionModel.Entry pack = node.packs().get(0);
				// The same row as before wherever the pack now is in the tree, so moving it does not make a new row.
				ChildPackEntry childRow = this.packtree$oldChild.get(pack);
				if (childRow == null) {
					childRow = new ChildPackEntry(self, this.minecraft, pack, depth, row, last);
				} else {
					childRow.setShape(depth, row, last);
				}
				this.packtree$childRows.put(pack, childRow);
				this.packtree$addPack(childRow, transferred);
				continue;
			}

			this.packtree$hasGroups = true;
			String key = this.packtree$folderKey(node.folder());
			boolean holdsTransferred = transferred != null
				&& node.packs().stream().anyMatch(pack -> pack.getId().equals(transferred.getId()));
			boolean open;
			if (this.packtree$searching) {
				if (holdsTransferred) {
					this.packtree$closedWhileSearching.remove(key);
				}
				open = !this.packtree$closedWhileSearching.contains(key);
			} else {
				// A pack that was just added, removed or moved stays in sight: open its group (not while a whole
				// group or block is being moved, which must keep a closed group closed).
				if (holdsTransferred && !this.packtree$movingBlock) {
					PackTreeConfig.setExpanded(key, true);
				}
				open = PackTreeConfig.isExpanded(key);
			}

			int subgroups = (int) node.children().stream().filter(child -> child.folder() != null).count();
			int directPacks = (int) node.children().stream().filter(child -> child.folder() == null).count();
			FolderEntry folder = new FolderEntry(self, key, node.folder(), node.packs(), open, node.fromRule(),
				this.packtree$isEditing(), depth, row, last, subgroups, directPacks);
			this.addEntry(folder, FolderEntry.HEIGHT);
			if (!this.packtree$focusDone && key.equals(focusFolder)) {
				this.screen.setFocused(self);
				this.setFocused(folder);
				this.packtree$focusDone = true;
			}

			if (open) {
				this.packtree$addNodes(node.children(), depth + 1, row, transferred, focusFolder);
			}
		}
	}

	@Unique
	private static void packtree$collectFolders(List<PackGrouping.Node> nodes, List<String> into) {
		for (PackGrouping.Node node : nodes) {
			if (node.folder() != null) {
				into.add(node.folder());
				packtree$collectFolders(node.children(), into);
			}
		}
	}

	/** Whole groups (all their packs ticked, outermost only) and the ticked packs outside them. */
	@Unique
	private void packtree$collectPicked(List<PackGrouping.Node> nodes, List<String> groups, List<String> packs) {
		for (PackGrouping.Node node : nodes) {
			if (node.folder() != null && node.fromRule()
				&& node.packs().stream().allMatch(pack -> this.packtree$marked.contains(pack.getId()))) {
				groups.add(node.folder());
			} else if (node.folder() != null) {
				this.packtree$collectPicked(node.children(), groups, packs);
			} else if (this.packtree$marked.contains(node.packs().get(0).getId())) {
				packs.add(node.packs().get(0).getId());
			}
		}
	}

	@Override
	public List<String> packtree$pickedGroups() {
		List<String> groups = new ArrayList<>();
		this.packtree$collectPicked(this.packtree$tree(), groups, new ArrayList<>());
		return groups;
	}

	@Override
	public List<String> packtree$pickedLoosePacks() {
		List<String> packs = new ArrayList<>();
		this.packtree$collectPicked(this.packtree$tree(), new ArrayList<>(), packs);
		return packs;
	}

	@Unique
	private void packtree$addPack(TransferableSelectionList.PackEntry entry, PackSelectionModel.@Nullable EntryBase transferred) {
		this.addEntry(entry);
		if (transferred != null && transferred.getId().equals(entry.getPackId())) {
			this.screen.setFocused((TransferableSelectionList) (Object) this);
			this.setFocused(entry);
		}
	}
}
