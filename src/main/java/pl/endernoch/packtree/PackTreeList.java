package pl.endernoch.packtree;

/** Added to the vanilla pack list by TransferableSelectionListMixin. */
public interface PackTreeList {
	/** True while the search box on the pack screen has text: folders then open by themselves. */
	void packtree$setSearching(boolean searching);

	/** Opens or closes a folder and rebuilds the rows; the pack order itself is not touched. */
	void packtree$toggle(String folderKey);
}
