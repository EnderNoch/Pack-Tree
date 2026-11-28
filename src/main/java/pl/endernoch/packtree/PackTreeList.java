package pl.endernoch.packtree;

import java.util.List;
import net.minecraft.client.gui.screens.packs.PackSelectionModel;

/** Added to the vanilla pack list by TransferableSelectionListMixin. */
public interface PackTreeList {
	/** True while the search box on the pack screen has text: folders then open by themselves. */
	void packtree$setSearching(boolean searching);

	/** Opens or closes a folder and rebuilds the rows; the pack order itself is not touched. */
	void packtree$toggle(String folderKey);

	/** Builds the rows again from the last pack list, e.g. after a folder was made or removed. */
	void packtree$rebuildNow();

	/** True while the pack screen shows checkboxes for making a new group. */
	boolean packtree$isEditing();

	/** While making a new group: ticks the pack's checkbox, or unticks it. */
	void packtree$toggleMark(String packId);

	/** Ticks or unticks all these packs at once (the checkbox on a folder row). */
	void packtree$setMarks(List<String> packIds, boolean marked);

	/** Opens or closes every folder in this list. */
	void packtree$setAllExpanded(boolean open);

	boolean packtree$isMarked(String packId);

	void packtree$clearMarks();

	/** The ticked packs, in their real order in this list. */
	List<PackSelectionModel.Entry> packtree$markedEntries();

	/** The key a folder with this name has in this list, for remembering whether it is open. */
	String packtree$folderKey(String folderName);

	/** Removes the folder rule with this name and rebuilds both lists. */
	void packtree$ungroup(String folderName);
}
