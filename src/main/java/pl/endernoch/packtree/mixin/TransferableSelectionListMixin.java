package pl.endernoch.packtree.mixin;

import java.util.HashSet;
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
		this.packtree$rebuild(transferredEntry, null);
		ci.cancel();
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
				// No vanilla selection here: its frame looks the same as a ticked pack's and would confuse.
				this.packtree$toggleMark(pack.getPackId());
				return true;
			}
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean packtree$isEditing() {
		return this.screen instanceof PackTreeScreen tree && tree.packtree$isEditing();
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
	public void packtree$setAllExpanded(boolean open) {
		for (PackGrouping.Node node : PackGrouping.group(this.packtree$entries)) {
			if (node.folder() != null) {
				PackTreeConfig.setExpanded(this.packtree$folderKey(node.folder()), open);
			}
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
	public List<PackSelectionModel.Entry> packtree$markedEntries() {
		return this.packtree$entries.stream().filter(pack -> this.packtree$marked.contains(pack.getId())).toList();
	}

	@Override
	public String packtree$folderKey(String folderName) {
		return this.title.getString() + " / " + folderName;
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

		boolean focusDone = false;
		for (PackGrouping.Node node : PackGrouping.group(this.packtree$entries)) {
			if (node.folder() == null) {
				this.packtree$addPack(self.new PackEntry(this.minecraft, self, node.packs().get(0)), transferred);
				continue;
			}

			String key = this.packtree$folderKey(node.folder());
			boolean holdsTransferred = transferred != null
				&& node.packs().stream().anyMatch(pack -> pack.getId().equals(transferred.getId()));
			boolean editing = this.packtree$isEditing();
			boolean open;
			if (editing) {
				// While ticking packs for a new group every folder is open, so every pack can be ticked.
				open = true;
			} else if (this.packtree$searching) {
				if (holdsTransferred) {
					this.packtree$closedWhileSearching.remove(key);
				}
				open = !this.packtree$closedWhileSearching.contains(key);
			} else {
				// A pack that was just added, removed or moved stays in sight: open its folder.
				if (holdsTransferred) {
					PackTreeConfig.setExpanded(key, true);
				}
				open = PackTreeConfig.isExpanded(key);
			}

			FolderEntry folder = new FolderEntry(self, key, node.folder(), node.packs(), open, node.fromRule(), editing);
			this.addEntry(folder, FolderEntry.HEIGHT);
			if (!focusDone && key.equals(focusFolder)) {
				this.screen.setFocused(self);
				this.setFocused(folder);
				focusDone = true;
			}

			if (open) {
				List<PackSelectionModel.Entry> packs = node.packs();
				for (int i = 0; i < packs.size(); i++) {
					this.packtree$addPack(new ChildPackEntry(self, this.minecraft, packs.get(i), i == packs.size() - 1), transferred);
				}
			}
		}
		this.refreshScrollAmount();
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
