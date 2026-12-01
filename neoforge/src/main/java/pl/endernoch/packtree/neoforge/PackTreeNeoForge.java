package pl.endernoch.packtree.neoforge;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import pl.endernoch.packtree.SettingsScreen;

/** The mixins do all the work; this only adds the settings button in the mod list. */
@Mod(value = "pack_tree", dist = Dist.CLIENT)
public final class PackTreeNeoForge {
	public PackTreeNeoForge(ModContainer container) {
		container.registerExtensionPoint(IConfigScreenFactory.class, (IConfigScreenFactory) (mod, parent) -> new SettingsScreen(parent));
	}
}
