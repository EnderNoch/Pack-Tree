package pl.endernoch.packtree;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.packs.PackSelectionModel;
import net.minecraft.client.gui.screens.packs.TransferableSelectionList;

/** A normal vanilla pack row, moved right inside an open folder, with a tree line on the left. */
public class ChildPackEntry extends TransferableSelectionList.PackEntry {
	/** Kept for the old one-level name; each level moves a row this far right. */
	public static final int INDENT = TreeLines.INDENT;
	/**
	 * While ticking packs, a click toggles the checkbox only left of this many pixels from the row's right edge:
	 * mods such as Respackopts put their own buttons (through LibJF) at the right end of the row.
	 */
	public static final int RIGHT_BUTTONS_ROOM = 40;
	private final int depth;
	private final boolean[] continues;
	private final boolean last;

	public ChildPackEntry(TransferableSelectionList list, Minecraft minecraft, PackSelectionModel.Entry pack, int depth,
			boolean[] continues, boolean last) {
		list.super(minecraft, list, pack);
		this.depth = depth;
		this.continues = continues.clone();
		this.last = last;
	}

	/** Whether this row can be reused for a row at the same place in the tree. */
	public boolean sameShape(int depth, boolean[] continues, boolean last) {
		return this.depth == depth && this.last == last && java.util.Arrays.equals(this.continues, continues);
	}

	public int indent() {
		return this.depth * TreeLines.INDENT;
	}

	@Override
	public int getX() {
		return super.getX() + this.indent();
	}

	@Override
	public int getWidth() {
		return super.getWidth() - this.indent();
	}

	@Override
	public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float a) {
		TreeLines.draw(graphics, super.getX(), this.getY(), this.getHeight(), this.depth, this.continues, this.last, this.getX());
		super.extractContent(graphics, mouseX, mouseY, hovered, a);
	}
}
