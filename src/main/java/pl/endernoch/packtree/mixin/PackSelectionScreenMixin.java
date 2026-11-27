package pl.endernoch.packtree.mixin;

import java.util.stream.Stream;
import net.minecraft.client.gui.screens.packs.PackSelectionModel;
import net.minecraft.client.gui.screens.packs.PackSelectionScreen;
import net.minecraft.client.gui.screens.packs.TransferableSelectionList;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.endernoch.packtree.PackTreeList;

@Mixin(PackSelectionScreen.class)
public class PackSelectionScreenMixin {
	// Tell each list whether the search box has text, so folders with matching packs are open while searching.
	@Inject(method = "filterEntries", at = @At("HEAD"))
	private void packtree$markSearch(
		String value,
		Stream<PackSelectionModel.Entry> oldEntries,
		@Nullable TransferableSelectionList listToUpdate,
		PackSelectionModel.@Nullable EntryBase transferredEntry,
		CallbackInfo ci
	) {
		if (listToUpdate instanceof PackTreeList tree) {
			tree.packtree$setSearching(!value.isBlank());
		}
	}
}
