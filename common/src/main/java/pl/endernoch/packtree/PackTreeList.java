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

	/** Whether this list shows at least one group. */
	boolean packtree$hasGroups();

	/** Opens or closes every folder in this list. */
	void packtree$setAllExpanded(boolean open);

	boolean packtree$isMarked(String packId);

	void packtree$clearMarks();

	/** Groups whose packs are all ticked (outermost only): a new group made now takes them in whole. */
	List<String> packtree$pickedGroups();

	/** Ticked packs that are not inside one of {@link #packtree$pickedGroups()}. */
	List<String> packtree$pickedLoosePacks();

	/**
	 * Moves the ticked packs together, to where the first of them is, keeping their own order, so the new group is
	 * one block instead of several pieces. Packs that are fixed in place are never passed.
	 */
	void packtree$gatherMarked();

	/** The ticked packs, in their real order in this list. */
	List<PackSelectionModel.Entry> packtree$markedEntries();

	/** The key a folder with this name has in this list, for remembering whether it is open. */
	String packtree$folderKey(String folderName);

	/** Whether the up / down arrow of this pack does something, by the tree rules of {@link #packtree$move}. */
	boolean packtree$canMove(PackSelectionModel.Entry pack, boolean up);

	/**
	 * Moves a pack one step in the tree: past a pack next to it, into a group next to it, or out of its group when
	 * it is the first (up) or last (down) row there. Only passing a pack changes the real order.
	 */
	void packtree$move(PackSelectionModel.Entry pack, boolean up);

	boolean packtree$canMoveGroup(String group, boolean up);

	/** The same moves for a whole group. */
	void packtree$moveGroup(String group, boolean up);

	/** Asks for a new name for this group. */
	void packtree$rename(String folderName);

	/** Removes the folder rule with this name and rebuilds both lists. */
	void packtree$ungroup(String folderName);
}
