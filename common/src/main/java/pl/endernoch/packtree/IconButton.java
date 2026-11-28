package pl.endernoch.packtree;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;

/** A square vanilla button with one of the PackTreeIcons on it; the text is used for the tooltip and narration. */
public class IconButton extends Button {
	/** As big as Mod Menu's settings button (the one Respackopts shows on pack rows). */
	public static final int SIZE = 20;
	private final PackTreeIcons.Icon icon;

	public IconButton(PackTreeIcons.Icon icon, Component text, OnPress onPress) {
		super(0, 0, SIZE, SIZE, text, onPress, DEFAULT_NARRATION);
		this.icon = icon;
		this.setTooltip(Tooltip.create(text));
	}

	public void setText(Component text) {
		this.setMessage(text);
		this.setTooltip(Tooltip.create(text));
	}

	@Override
	protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
		this.extractDefaultSprite(graphics);
		// Placed like the icon on Mod Menu's settings button: centred in the button's light part (its lower 3 rows
		// are the shadow), a 13 pixel tall icon from row 3 like that one.
		int x = this.getX() + (this.getWidth() - this.icon.width() + 1) / 2;
		int y = this.getY() + 2 + (14 - this.icon.height() + 1) / 2;
		PackTreeIcons.icon(graphics, this.icon, x, y, this.active, this.isHoveredOrFocused());
	}
}
