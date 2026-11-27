package pl.endernoch.packtree.mixin;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.screens.packs.PackSelectionModel;
import net.minecraft.client.gui.screens.packs.PackSelectionScreen;
import net.minecraft.client.gui.screens.packs.TransferableSelectionList;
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

		String listName = this.title.getString();
		boolean focusDone = false;
		for (PackGrouping.Node node : PackGrouping.group(this.packtree$entries)) {
			if (node.folder() == null) {
				this.packtree$addPack(self.new PackEntry(this.minecraft, self, node.packs().get(0)), transferred);
				continue;
			}

			String key = listName + " / " + node.folder();
			boolean holdsTransferred = transferred != null
				&& node.packs().stream().anyMatch(pack -> pack.getId().equals(transferred.getId()));
			boolean open;
			if (this.packtree$searching) {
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

			FolderEntry folder = new FolderEntry(self, key, node.folder(), node.packs(), open);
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
