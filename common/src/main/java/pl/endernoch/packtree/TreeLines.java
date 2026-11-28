package pl.endernoch.packtree;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/** The lines on the left of nested rows, like a file tree: one column per level, 10 pixels apart. */
public final class TreeLines {
	public static final int INDENT = 10;
	/** Where a level's vertical line runs, from the left edge of that level; a group's open arrow is centred on it. */
	public static final int OFFSET = 6;
	private static final int COLOR = 0xFF606060;

	private TreeLines() {
	}

	/**
	 * Draws the lines for a row at {@code depth} (1 or more). {@code continues[l]} says whether level l has more rows
	 * below this one; the row's own level gets a corner (last row) or a T, joined to {@code toX}.
	 */
	public static void draw(GuiGraphicsExtractor graphics, int rowX, int top, int height, int depth, boolean[] continues,
			boolean last, int toX) {
		int bottom = top + height;
		int middle = top + height / 2;
		for (int level = 0; level < depth - 1; level++) {
			if (continues[level]) {
				int x = rowX + level * INDENT + OFFSET;
				graphics.fill(x, top, x + 1, bottom, COLOR);
			}
		}
		int x = rowX + (depth - 1) * INDENT + OFFSET;
		graphics.fill(x, top, x + 1, last ? middle + 1 : bottom, COLOR);
		graphics.fill(x + 1, middle, toX, middle + 1, COLOR);
	}
}
