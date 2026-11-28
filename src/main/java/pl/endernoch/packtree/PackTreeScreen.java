package pl.endernoch.packtree;

/** Added to the vanilla pack screen by PackSelectionScreenMixin. */
public interface PackTreeScreen {
	/** True after New group was pressed: packs show checkboxes until the group is confirmed or cancelled. */
	boolean packtree$isEditing();

	/** Packs were ticked in this list: only one list at a time can have ticked packs. */
	void packtree$marked(PackTreeList list);

	/** Rebuilds both lists' rows from their current packs. */
	void packtree$refreshLists();
}
