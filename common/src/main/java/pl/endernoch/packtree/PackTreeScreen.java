package pl.endernoch.packtree;

/** Added to the vanilla pack screen by PackSelectionScreenMixin. */
public interface PackTreeScreen {
	/** True after New group was pressed: packs show checkboxes until the group is confirmed or cancelled. */
	boolean packtree$isEditing();

	/**
	 * Whether this list shows checkboxes: only the Selected list does. Groups only make sense for packs that are
	 * turned on, where their order matters; the Available list has no order to keep.
	 */
	boolean packtree$isEditing(PackTreeList list);

	/** Whether this is the Selected (turned-on packs) list, the only one with groups. */
	boolean packtree$isSelectedList(PackTreeList list);

	/** Packs were ticked in this list: only one list at a time can have ticked packs. */
	void packtree$marked(PackTreeList list);

	/** Opens the name screen to rename a group; edit mode stays on afterwards. */
	void packtree$rename(String folderName);

	/** Rebuilds both lists' rows from their current packs. */
	void packtree$refreshLists();
}
