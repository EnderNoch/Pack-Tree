package pl.endernoch.packtree;

import java.util.function.Consumer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.layouts.SpacerElement;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/** Asks for the new folder's name; Done (or Enter) makes the folder, Cancel (or Esc) goes back without it. */
public class GroupNameScreen extends Screen {
	private static final Component LABEL = Component.translatable("pack-tree.name.label");

	private final Screen parent;
	private final String initialName;
	private final Consumer<String> onDone;
	private final Runnable onClosed;
	private LinearLayout layout = LinearLayout.vertical().spacing(5);
	private EditBox nameEdit;
	private Button doneButton;

	public GroupNameScreen(Screen parent, Component title, String initialName, Consumer<String> onDone, Runnable onClosed) {
		super(title);
		this.parent = parent;
		this.initialName = initialName;
		this.onDone = onDone;
		this.onClosed = onClosed;
	}

	@Override
	protected void init() {
		this.layout = LinearLayout.vertical().spacing(5);
		this.layout.addChild(new StringWidget(LABEL, this.font));
		String name = this.nameEdit == null ? this.initialName : this.nameEdit.getValue();
		this.nameEdit = this.layout.addChild(new EditBox(this.font, 200, 20, LABEL));
		this.nameEdit.setMaxLength(64);
		this.nameEdit.setValue(name);
		this.layout.addChild(new SpacerElement(200, 4));
		LinearLayout buttons = LinearLayout.horizontal().spacing(4);
		this.doneButton = buttons.addChild(Button.builder(CommonComponents.GUI_DONE, button -> this.finish()).width(98).build());
		buttons.addChild(Button.builder(CommonComponents.GUI_CANCEL, button -> this.onClose()).width(98).build());
		this.layout.addChild(buttons);
		this.nameEdit.setResponder(value -> this.doneButton.active = !value.isBlank());
		this.doneButton.active = !name.isBlank();
		this.layout.visitWidgets(this::addRenderableWidget);
		this.repositionElements();
	}

	@Override
	protected void setInitialFocus() {
		this.setInitialFocus(this.nameEdit);
	}

	@Override
	protected void repositionElements() {
		this.layout.arrangeElements();
		FrameLayout.centerInRectangle(this.layout, this.getRectangle());
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (event.isConfirmation() && this.doneButton.active) {
			this.finish();
			return true;
		}
		return super.keyPressed(event);
	}

	private void finish() {
		String name = this.nameEdit.getValue().strip();
		if (!name.isEmpty()) {
			this.onDone.accept(name);
		}
		this.onClose();
	}

	@Override
	public void onClose() {
		this.onClosed.run();
		this.minecraft.gui.setScreen(this.parent);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
		super.extractRenderState(graphics, mouseX, mouseY, a);
		graphics.centeredText(this.font, this.title, this.width / 2, 15, -1);
	}
}
