package pl.endernoch.packtree.mixin;

import java.util.List;
import java.util.stream.Stream;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.packs.PackSelectionModel;
import net.minecraft.client.gui.screens.packs.PackSelectionScreen;
import net.minecraft.client.gui.screens.packs.TransferableSelectionList;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.endernoch.packtree.GroupNameScreen;
import pl.endernoch.packtree.IconButton;
import pl.endernoch.packtree.PackTreeIcons;
import pl.endernoch.packtree.PackGrouping;
import pl.endernoch.packtree.PackTreeConfig;
import pl.endernoch.packtree.PackTreeList;
import pl.endernoch.packtree.PackTreeScreen;

@Mixin(PackSelectionScreen.class)
public abstract class PackSelectionScreenMixin extends Screen implements PackTreeScreen {
	@Shadow
	private @Nullable TransferableSelectionList availablePackList;

	@Shadow
	private @Nullable TransferableSelectionList selectedPackList;

	@Shadow
	private @Nullable EditBox search;

	@Unique
	private boolean packtree$editing;

	@Unique
	private @Nullable IconButton packtree$newGroup;

	@Unique
	private @Nullable IconButton packtree$expandAll;

	@Unique
	private @Nullable IconButton packtree$collapseAll;

	@Unique
	private @Nullable IconButton packtree$confirm;

	@Unique
	private @Nullable IconButton packtree$cancel;

	@Unique
	private int packtree$shownCount = -1;

	private PackSelectionScreenMixin(Component title) {
		super(title);
	}

	// Tell each list whether the search box has text, so folders with matching packs are open while searching.
	@Inject(method = "filterEntries", at = @At("HEAD"))
	private void packtree$markSearch(
		String value,
		Stream<PackSelectionModel.Entry> oldEntries,
		@Nullable TransferableSelectionList listToUpdate,
		PackSelectionModel.@Nullable EntryBase transferredEntry,
		CallbackInfo ci
	) {
		if (listToUpdate instanceof PackTreeList tree) {
			tree.packtree$setSearching(!value.isBlank());
		}
	}

	// Buttons right of the search box. Normally: New group, Open all folders, Close all folders.
	// After New group: Create group (active once two or more packs are ticked) and Cancel.
	@Inject(method = "init", at = @At("TAIL"))
	private void packtree$addToolbar(CallbackInfo ci) {
		this.packtree$editing = false;
		this.packtree$newGroup = this.addRenderableWidget(new IconButton(PackTreeIcons.Icon.NEW_GROUP,
			Component.translatable("pack-tree.new_group"), button -> this.packtree$setEditing(true)));
		this.packtree$expandAll = this.addRenderableWidget(new IconButton(PackTreeIcons.Icon.EXPAND_ALL,
			Component.translatable("pack-tree.expand_all"), button -> this.packtree$expandAll(true)));
		this.packtree$collapseAll = this.addRenderableWidget(new IconButton(PackTreeIcons.Icon.COLLAPSE_ALL,
			Component.translatable("pack-tree.collapse_all"), button -> this.packtree$expandAll(false)));
		this.packtree$confirm = this.addRenderableWidget(new IconButton(PackTreeIcons.Icon.CONFIRM,
			Component.translatable("pack-tree.confirm"), button -> this.packtree$group()));
		this.packtree$cancel = this.addRenderableWidget(new IconButton(PackTreeIcons.Icon.CANCEL,
			Component.translatable("pack-tree.cancel"), button -> this.packtree$setEditing(false)));
		this.packtree$shownCount = -1;
		this.packtree$placeToolbar();
		this.packtree$updateToolbar();
	}

	@Inject(method = "repositionElements", at = @At("TAIL"))
	private void packtree$reposition(CallbackInfo ci) {
		this.packtree$placeToolbar();
	}

	@Unique
	private void packtree$placeToolbar() {
		if (this.packtree$newGroup == null || this.search == null) {
			return;
		}
		int step = IconButton.SIZE + 2;
		int total = 3 * step - 2;
		int x = this.search.getRight() + 3;
		if (x + total > this.width - 2) {
			x = Math.max(2, this.search.getX() - 3 - total);
		}
		// Centred on the search box, which is 15 pixels high.
		int y = this.search.getY() + (this.search.getHeight() - IconButton.SIZE) / 2;
		this.packtree$newGroup.setPosition(x, y);
		this.packtree$expandAll.setPosition(x + step, y);
		this.packtree$collapseAll.setPosition(x + 2 * step, y);
		this.packtree$confirm.setPosition(x, y);
		this.packtree$cancel.setPosition(x + step, y);
	}

	@Unique
	private void packtree$setEditing(boolean editing) {
		this.packtree$editing = editing;
		for (TransferableSelectionList list : new TransferableSelectionList[] {this.selectedPackList, this.availablePackList}) {
			if (list instanceof PackTreeList tree) {
				tree.packtree$clearMarks();
			}
		}
		this.packtree$shownCount = -1;
		this.packtree$refreshLists();
	}

	@Unique
	private void packtree$expandAll(boolean open) {
		for (TransferableSelectionList list : new TransferableSelectionList[] {this.selectedPackList, this.availablePackList}) {
			if (list instanceof PackTreeList tree) {
				tree.packtree$setAllExpanded(open);
			}
		}
	}

	@Unique
	private @Nullable PackTreeList packtree$pickedList() {
		for (TransferableSelectionList list : new TransferableSelectionList[] {this.selectedPackList, this.availablePackList}) {
			if (list instanceof PackTreeList tree && !tree.packtree$markedEntries().isEmpty()) {
				return tree;
			}
		}
		return null;
	}

	@Unique
	private void packtree$updateToolbar() {
		if (this.packtree$newGroup == null) {
			return;
		}
		boolean editing = this.packtree$editing;
		this.packtree$newGroup.visible = !editing;
		this.packtree$expandAll.visible = !editing;
		this.packtree$collapseAll.visible = !editing;
		this.packtree$confirm.visible = editing;
		this.packtree$cancel.visible = editing;

		PackTreeList list = this.packtree$pickedList();
		int count = list == null ? 0 : list.packtree$markedEntries().size();
		if (count == this.packtree$shownCount) {
			return;
		}
		this.packtree$shownCount = count;
		this.packtree$confirm.active = count >= 2;
		this.packtree$confirm.setText(count >= 2
			? Component.translatable("pack-tree.confirm.count", count)
			: Component.translatable("pack-tree.confirm"));
	}

	@Unique
	private void packtree$group() {
		PackTreeList list = this.packtree$pickedList();
		if (list == null) {
			return;
		}
		List<PackSelectionModel.Entry> picked = list.packtree$markedEntries();
		if (picked.size() < 2) {
			return;
		}
		List<String> ids = picked.stream().map(PackSelectionModel.Entry::getId).toList();
		String suggested = PackGrouping.autoName(picked);
		this.packtree$editing = false;
		this.minecraft.gui.setScreen(new GroupNameScreen(this, suggested, name -> {
			PackTreeConfig.addGroup(name, ids);
			// Show the new folder open, so it is clear where the packs went.
			PackTreeConfig.setExpanded(list.packtree$folderKey(name), true);
		}));
	}

	// Esc while ticking packs only cancels the new group; the screen stays open.
	@Override
	public boolean keyPressed(KeyEvent event) {
		if (this.packtree$editing && event.isEscape()) {
			this.packtree$setEditing(false);
			return true;
		}
		return super.keyPressed(event);
	}

	@Override
	public boolean packtree$isEditing() {
		return this.packtree$editing;
	}

	@Override
	public void packtree$marked(PackTreeList list) {
		for (TransferableSelectionList other : new TransferableSelectionList[] {this.selectedPackList, this.availablePackList}) {
			if (other instanceof PackTreeList tree && tree != list) {
				tree.packtree$clearMarks();
			}
		}
		this.packtree$updateToolbar();
	}

	@Override
	public void packtree$refreshLists() {
		for (TransferableSelectionList list : new TransferableSelectionList[] {this.selectedPackList, this.availablePackList}) {
			if (list instanceof PackTreeList tree) {
				tree.packtree$rebuildNow();
			}
		}
		this.packtree$updateToolbar();
	}

	// Packs moving between lists also change what is ticked; keep the buttons in step.
	@Inject(method = "tick", at = @At("TAIL"))
	private void packtree$tick(CallbackInfo ci) {
		this.packtree$updateToolbar();
	}
}
