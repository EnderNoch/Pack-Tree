package pl.endernoch.packtree.platform;

import java.nio.file.Path;
import java.util.ServiceLoader;

/**
 * The one thing the shared code needs from the mod loader. Each loader's jar names its implementation
 * in META-INF/services/pl.endernoch.packtree.platform.PackTreePlatform.
 */
public interface PackTreePlatform {
	PackTreePlatform INSTANCE = ServiceLoader.load(PackTreePlatform.class, PackTreePlatform.class.getClassLoader())
		.findFirst()
		.orElseThrow(() -> new IllegalStateException("Pack Tree: no PackTreePlatform for this mod loader"));

	/** The game's config folder, where pack-tree.json lives. */
	Path configDir();
}
