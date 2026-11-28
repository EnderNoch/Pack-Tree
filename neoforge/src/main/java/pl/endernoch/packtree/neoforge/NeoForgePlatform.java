package pl.endernoch.packtree.neoforge;

import java.nio.file.Path;
import net.neoforged.fml.loading.FMLPaths;
import pl.endernoch.packtree.platform.PackTreePlatform;

public final class NeoForgePlatform implements PackTreePlatform {
	@Override
	public Path configDir() {
		return FMLPaths.CONFIGDIR.get();
	}
}
