package pl.endernoch.packtree.mixin;

import net.minecraft.client.gui.screens.packs.PackSelectionModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.endernoch.packtree.PackTreeConfig;

@Mixin(PackSelectionModel.EntryBase.class)
public abstract class PackSelectionModelEntryMixin {
	// A pack that is turned off leaves its group, so turning it on again puts it back on its own at the top
	// instead of sometimes joining the group again and sometimes not (depending on where it lands).
	@Inject(method = "toggleSelection", at = @At("HEAD"))
	private void packtree$leaveGroupWhenTurnedOff(CallbackInfo ci) {
		PackSelectionModel.EntryBase self = (PackSelectionModel.EntryBase) (Object) this;
		if (self.isSelected()) {
			PackTreeConfig.removePackEverywhere(self.getId());
		}
	}
}
