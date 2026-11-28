package pl.endernoch.packtree.forge;

import java.nio.file.Path;
import net.minecraftforge.fml.loading.FMLPaths;
import pl.endernoch.packtree.platform.PackTreePlatform;

public final class ForgePlatform implements PackTreePlatform {
	@Override
	public Path configDir() {
		return FMLPaths.CONFIGDIR.get();
	}
}
