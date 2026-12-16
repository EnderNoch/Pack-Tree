package pl.endernoch.packtree.mixin;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.packs.PackSelectionModel;
import net.minecraft.client.gui.screens.packs.TransferableSelectionList;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.endernoch.packtree.ChildPackEntry;
import pl.endernoch.packtree.PackTreeIcons;
import pl.endernoch.packtree.PackTreeList;

@Mixin(TransferableSelectionList.PackEntry.class)
public class PackEntryMixin {
	@Unique
	private static final Identifier MOVE_UP = Identifier.withDefaultNamespace("transferable_list/move_up");
	@Unique
	private static final Identifier MOVE_UP_HIGHLIGHTED = Identifier.withDefaultNamespace("transferable_list/move_up_highlighted");
	@Unique
	private static final Identifier MOVE_DOWN = Identifier.withDefaultNamespace("transferable_list/move_down");
	@Unique
	private static final Identifier MOVE_DOWN_HIGHLIGHTED = Identifier.withDefaultNamespace("transferable_list/move_down_highlighted");


	@Shadow
	@Final
	private TransferableSelectionList parent;

	@Shadow
	@Final
	private PackSelectionModel.Entry pack;

	@Unique
	private boolean packtree$editing() {
		return this.parent instanceof PackTreeList list && list.packtree$isEditing();
	}

	// Vanilla gives the pack name and description 157 pixels. A row inside a folder starts further right,
	// so take the indent off that width; otherwise the text would run past the list's edge.
	@ModifyConstant(method = "extractContent", constant = @Constant(intValue = 157))
	private int packtree$narrowerText(int width) {
		return (Object) this instanceof ChildPackEntry child ? width - child.indent() : width;
	}

	// While ticking packs for a new group, the vanilla select / move arrows on the icon are hidden.
	@Inject(method = "showHoverOverlay", at = @At("HEAD"), cancellable = true)
	private void packtree$noArrowsWhileEditing(CallbackInfoReturnable<Boolean> cir) {
		if (this.packtree$editing()) {
			cir.setReturnValue(false);
		}
	}

	// A ticked pack is framed the way vanilla frames the selected row: white outline, black inside.
	@Inject(method = "extractContent", at = @At("HEAD"))
	private void packtree$drawTicked(GuiGraphicsExtractor graphics, boolean hovered, CallbackInfo ci) {
		int mouseX = graphics.mouseX();
		int mouseY = graphics.mouseY();
		if (!this.packtree$editing() || !((PackTreeList) this.parent).packtree$isMarked(this.pack.getId())) {
			return;
		}
		TransferableSelectionList.PackEntry self = (TransferableSelectionList.PackEntry) (Object) this;
		int x0 = self.getX();
		int y0 = self.getY();
		int x1 = x0 + self.getWidth();
		int y1 = y0 + self.getHeight();
		graphics.fill(x0, y0, x1, y1, 0xFFFFFFFF);
		graphics.fill(x0 + 1, y0 + 1, x1 - 1, y1 - 1, 0xFF000000);
	}

	// The checkbox sits on the pack's icon, on the left, away from other mods' buttons on the right.
	@Inject(method = "extractContent", at = @At("TAIL"))
	private void packtree$drawCheckbox(GuiGraphicsExtractor graphics, boolean hovered, CallbackInfo ci) {
		int mouseX = graphics.mouseX();
		int mouseY = graphics.mouseY();
		if (!this.packtree$editing()) {
			return;
		}
		TransferableSelectionList.PackEntry self = (TransferableSelectionList.PackEntry) (Object) this;
		int x = self.getContentX();
		int y = self.getContentY();
		PackTreeList list = (PackTreeList) this.parent;
		boolean ticked = list.packtree$isMarked(this.pack.getId());
		int relX = mouseX - x;
		int relY = mouseY - y;
		boolean overArrows = hovered && relX >= 16 && relX < 32 && relY >= 0 && relY < 32;
		boolean overRow = hovered && !overArrows && mouseX < self.getContentRight() - ChildPackEntry.RIGHT_BUTTONS_ROOM;
		graphics.fill(x, y, x + 32, y + 32, 0x90000000);
		// Checkbox in the middle of the icon's left half, the vanilla move arrows on its right half.
		PackTreeIcons.checkbox(graphics, x, y + 8, 16,
			ticked ? PackTreeIcons.CheckState.CHECKED : PackTreeIcons.CheckState.EMPTY, overRow);
		if (list.packtree$canMove(this.pack, true)) {
			graphics.blitSprite(GuiPipeline.TEXTURED, overArrows && relY < 16 ? MOVE_UP_HIGHLIGHTED : MOVE_UP, x, y, 32, 32);
		}
		if (list.packtree$canMove(this.pack, false)) {
			graphics.blitSprite(GuiPipeline.TEXTURED, overArrows && relY >= 16 ? MOVE_DOWN_HIGHLIGHTED : MOVE_DOWN, x, y, 32, 32);
		}
	}

	// The up / down arrows (and Shift+arrow keys) follow the tree when there are groups: a pack passes the pack
	// next to it, goes into the group next to it, or leaves its group from its first or last row.
	@Redirect(method = {"extractContent", "mouseClicked", "keyboardMoveUp"},
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/packs/PackSelectionModel$Entry;canMoveUp()Z"))
	private boolean packtree$canMoveUp(PackSelectionModel.Entry pack) {
		return this.parent instanceof PackTreeList list ? list.packtree$canMove(pack, true) : pack.canMoveUp();
	}

	@Redirect(method = {"extractContent", "mouseClicked", "keyboardMoveDown"},
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/packs/PackSelectionModel$Entry;canMoveDown()Z"))
	private boolean packtree$canMoveDown(PackSelectionModel.Entry pack) {
		return this.parent instanceof PackTreeList list ? list.packtree$canMove(pack, false) : pack.canMoveDown();
	}

	@Redirect(method = {"mouseClicked", "keyboardMoveUp"},
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/packs/PackSelectionModel$Entry;moveUp()V"))
	private void packtree$moveUp(PackSelectionModel.Entry pack) {
		if (this.parent instanceof PackTreeList list) {
			list.packtree$move(pack, true);
		} else {
			pack.moveUp();
		}
	}

	@Redirect(method = {"mouseClicked", "keyboardMoveDown"},
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/packs/PackSelectionModel$Entry;moveDown()V"))
	private void packtree$moveDown(PackSelectionModel.Entry pack) {
		if (this.parent instanceof PackTreeList list) {
			list.packtree$move(pack, false);
		} else {
			pack.moveDown();
		}
	}

	// Enter or Space on a focused pack ticks it instead of turning it on or off.
	@Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
	private void packtree$tickWithKeys(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
		if (this.packtree$editing() && (event.isConfirmation() || event.isSelection())) {
			((PackTreeList) this.parent).packtree$toggleMark(this.pack.getId());
			cir.setReturnValue(true);
		}
	}
}
