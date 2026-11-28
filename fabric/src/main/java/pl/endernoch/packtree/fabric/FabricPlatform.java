package pl.endernoch.packtree.fabric;

import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;
import pl.endernoch.packtree.platform.PackTreePlatform;

/** Fabric Loader (and Quilt Loader, which runs Fabric mods). */
public final class FabricPlatform implements PackTreePlatform {
	@Override
	public Path configDir() {
		return FabricLoader.getInstance().getConfigDir();
	}
}
