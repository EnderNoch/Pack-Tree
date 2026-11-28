package pl.endernoch.packtree;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.packs.PackSelectionModel;
import net.minecraft.client.gui.screens.packs.TransferableSelectionList;

/** A normal vanilla pack row, moved right inside an open folder, with a tree line on the left. */
public class ChildPackEntry extends TransferableSelectionList.PackEntry {
	public static final int INDENT = 10;
	/**
	 * While ticking packs, a click toggles the checkbox only left of this many pixels from the row's right edge:
	 * mods such as Respackopts put their own buttons (through LibJF) at the right end of the row.
	 */
	public static final int RIGHT_BUTTONS_ROOM = 40;
	private static final int LINE_COLOR = 0xFF606060;
	private final boolean last;

	public ChildPackEntry(TransferableSelectionList list, Minecraft minecraft, PackSelectionModel.Entry pack, boolean last) {
		list.super(minecraft, list, pack);
		this.last = last;
	}

	@Override
	public int getX() {
		return super.getX() + INDENT;
	}

	@Override
	public int getWidth() {
		return super.getWidth() - INDENT;
	}

	@Override
	public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float a) {
		int lineX = super.getX() + FolderEntry.TREE_LINE_OFFSET;
		int top = this.getY();
		int middle = this.getY() + this.getHeight() / 2;
		int bottom = this.last ? middle + 1 : this.getY() + this.getHeight();
		graphics.fill(lineX, top, lineX + 1, bottom, LINE_COLOR);
		graphics.fill(lineX + 1, middle, this.getX(), middle + 1, LINE_COLOR);
		super.extractContent(graphics, mouseX, mouseY, hovered, a);
	}
}
