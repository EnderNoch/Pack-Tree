package pl.endernoch.packtree;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

/**
 * The checkbox and the toolbar icons, all taken from the game's own textures and drawn at their own size (one texture
 * pixel per GUI pixel), so they look like the rest of Minecraft's GUI and follow resource packs that restyle it.
 */
public final class PackTreeIcons {
	/** Size of the checkbox in GUI pixels (about; the drawn size is rounded to whole screen pixels per texel). */
	public static final int CHECKBOX = 10;
	private static final int CHECKBOX_TEXTURE = 20;
	private static final Identifier CHECKBOX_EMPTY = Identifier.withDefaultNamespace("widget/checkbox");
	private static final Identifier CHECKBOX_HIGHLIGHTED = Identifier.withDefaultNamespace("widget/checkbox_highlighted");
	private static final Identifier CHECKBOX_SELECTED = Identifier.withDefaultNamespace("widget/checkbox_selected");
	private static final Identifier CHECKBOX_SELECTED_HIGHLIGHTED = Identifier.withDefaultNamespace("widget/checkbox_selected_highlighted");

	/**
	 * Each icon: the texture, its hovered version (or the same one), the texture's size and the box its visible
	 * pixels fill (x, y, width, height), used to centre it in the button.
	 */
	public enum Icon {
		// The game has no folder icon; the bundle item (a bag that groups items) stands for a new group.
		NEW_GROUP(false, "textures/item/bundle.png", "textures/item/bundle.png", 16, 2, 1, 12, 14),
		// Open all / close all: the server list's arrows, with their hover versions.
		EXPAND_ALL(true, "server_list/move_down", "server_list/move_down_highlighted", 32, 3, 20, 11, 7),
		COLLAPSE_ALL(true, "server_list/move_up", "server_list/move_up_highlighted", 32, 3, 5, 11, 7),
		// The beacon screen's green tick and red cross.
		CONFIRM(true, "container/beacon/confirm", "container/beacon/confirm", 18, 1, 4, 14, 12),
		CANCEL(true, "container/beacon/cancel", "container/beacon/cancel", 18, 2, 3, 13, 13);

		private final boolean guiSprite;
		private final Identifier normal;
		private final Identifier hovered;
		private final int size;
		private final int left;
		private final int top;
		private final int width;
		private final int height;

		Icon(boolean guiSprite, String normal, String hovered, int size, int left, int top, int width, int height) {
			this.guiSprite = guiSprite;
			this.normal = Identifier.withDefaultNamespace(normal);
			this.hovered = Identifier.withDefaultNamespace(hovered);
			this.size = size;
			this.left = left;
			this.top = top;
			this.width = width;
			this.height = height;
		}

		/** Width of the visible pixels. */
		public int width() {
			return this.width;
		}

		/** Height of the visible pixels. */
		public int height() {
			return this.height;
		}
	}

	public enum CheckState {
		EMPTY, PARTIAL, CHECKED
	}

	private PackTreeIcons() {
	}

	/**
	 * The vanilla checkbox (its own 20 x 20 texture) drawn about 10 x 10 GUI pixels big, centred in the square area
	 * at x, y with the given side. Each texture pixel covers the same whole number of screen pixels, as if drawn at a
	 * smaller GUI scale: at GUI scale 2 a texture pixel is 1 screen pixel (10 GUI pixels), at GUI scale 3 it is 2
	 * (13.3 GUI pixels, since 1.5 would make the pixels uneven). The centring is done in screen pixels, so it is exact.
	 * A folder with only some packs ticked shows an empty box with a bar.
	 */
	public static void checkbox(GuiGraphicsExtractor graphics, int x, int y, int area, CheckState state, boolean hovered) {
		checkbox(graphics, x, y, area, CHECKBOX, state, hovered);
	}

	/** As above, aiming at {@code size} GUI pixels instead of CHECKBOX (group rows have a 16 pixel icon, half a pack's). */
	public static void checkbox(GuiGraphicsExtractor graphics, int x, int y, int area, int size, CheckState state, boolean hovered) {
		boolean selected = state == CheckState.CHECKED;
		Identifier sprite = selected
			? (hovered ? CHECKBOX_SELECTED_HIGHLIGHTED : CHECKBOX_SELECTED)
			: (hovered ? CHECKBOX_HIGHLIGHTED : CHECKBOX_EMPTY);
		int guiScale = Math.max(1, Minecraft.getInstance().getWindow().getGuiScale());
		int texel = Math.max(1, Math.round(size * guiScale / (float) CHECKBOX_TEXTURE));
		int offset = (area * guiScale - CHECKBOX_TEXTURE * texel) / 2;
		graphics.pose().pushMatrix();
		graphics.pose().translate(x + offset / (float) guiScale, y + offset / (float) guiScale);
		graphics.pose().scale(texel / (float) guiScale, texel / (float) guiScale);
		graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, 0, 0, CHECKBOX_TEXTURE, CHECKBOX_TEXTURE);
		if (state == CheckState.PARTIAL) {
			graphics.fill(5, 9, CHECKBOX_TEXTURE - 5, 11, 0xFFFFFFFF);
		}
		graphics.pose().popMatrix();
	}

	/**
	 * Draws a square texture (e.g. an item, {@code textureSize} pixels) about {@code size} GUI pixels big, centred in
	 * the square area at x, y, with each texture pixel covering the same whole number of screen pixels.
	 */
	public static void texture(GuiGraphicsExtractor graphics, Identifier texture, int textureSize, int x, int y, int area, int size) {
		int guiScale = Math.max(1, Minecraft.getInstance().getWindow().getGuiScale());
		int texel = Math.max(1, Math.round(size * guiScale / (float) textureSize));
		int offset = (area * guiScale - textureSize * texel) / 2;
		graphics.pose().pushMatrix();
		graphics.pose().translate(x + offset / (float) guiScale, y + offset / (float) guiScale);
		graphics.pose().scale(texel / (float) guiScale, texel / (float) guiScale);
		graphics.blit(RenderPipelines.GUI_TEXTURED, texture, 0, 0, 0.0F, 0.0F, textureSize, textureSize, textureSize, textureSize);
		graphics.pose().popMatrix();
	}

	/** Draws the icon so its visible pixels start at x, y; inactive icons are drawn dimmer. */
	public static void icon(GuiGraphicsExtractor graphics, Icon icon, int x, int y, boolean active, boolean hovered) {
		Identifier texture = hovered && active ? icon.hovered : icon.normal;
		int color = active ? 0xFFFFFFFF : 0x80FFFFFF;
		int drawX = x - icon.left;
		int drawY = y - icon.top;
		if (icon.guiSprite) {
			graphics.blitSprite(RenderPipelines.GUI_TEXTURED, texture, drawX, drawY, icon.size, icon.size, color);
		} else {
			graphics.blit(RenderPipelines.GUI_TEXTURED, texture, drawX, drawY, 0.0F, 0.0F, icon.size, icon.size, icon.size, icon.size, color);
		}
	}
}
