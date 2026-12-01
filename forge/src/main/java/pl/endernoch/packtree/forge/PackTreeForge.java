package pl.endernoch.packtree.forge;

import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import pl.endernoch.packtree.SettingsScreen;

/** The mixins do all the work; this only adds the settings button in the mod list. */
@Mod("pack_tree")
public final class PackTreeForge {
	public PackTreeForge(FMLJavaModLoadingContext context) {
		context.registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
			() -> new ConfigScreenHandler.ConfigScreenFactory(SettingsScreen::new));
	}
}
