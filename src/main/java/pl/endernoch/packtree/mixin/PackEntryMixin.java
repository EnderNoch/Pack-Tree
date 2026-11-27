package pl.endernoch.packtree.mixin;

import net.minecraft.client.gui.screens.packs.TransferableSelectionList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import pl.endernoch.packtree.ChildPackEntry;

@Mixin(TransferableSelectionList.PackEntry.class)
public class PackEntryMixin {
	// Vanilla gives the pack name and description 157 pixels. A row inside a folder starts further right,
	// so take the indent off that width; otherwise the text would run past the list's edge.
	@ModifyConstant(method = "extractContent", constant = @Constant(intValue = 157))
	private int packtree$narrowerText(int width) {
		return (Object) this instanceof ChildPackEntry ? width - ChildPackEntry.INDENT : width;
	}
}
