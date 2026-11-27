package pl.endernoch.packtree;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Settings in config/pack-tree.json (read again whenever the file changes) and the open/closed state of
 * folders in config/pack-tree-expanded.json (written by the mod, so the settings file is never rewritten).
 */
public final class PackTreeConfig {
	private static final Logger LOGGER = LoggerFactory.getLogger("Pack Tree");
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
	private static final Path SETTINGS = FabricLoader.getInstance().getConfigDir().resolve("pack-tree.json");
	private static final Path EXPANDED = FabricLoader.getInstance().getConfigDir().resolve("pack-tree-expanded.json");

	private static Settings settings;
	private static FileTime settingsTime;
	private static List<CompiledGroup> compiledGroups = List.of();
	private static Set<String> expanded;

	private PackTreeConfig() {
	}

	/** The JSON shape of config/pack-tree.json. */
	public static final class Settings {
		/** Group packs whose names start with the same word, even without a rule below. */
		public boolean autoGroup = true;
		/** A folder is only made for at least this many packs in a row. */
		public int minGroupSize = 2;
		/** Named folders; a pack goes into the first rule with a matching pattern. */
		public List<GroupRule> groups = new ArrayList<>(List.of(
			new GroupRule("Fresh Animations", List.of("FreshAnimations*", "Fresh Animations*", "FA+*"))
		));
	}

	public static final class GroupRule {
		public String name;
		/** Matched against the pack's name and its file name; * is any text, ? one character, case ignored. */
		public List<String> packs;

		public GroupRule(String name, List<String> packs) {
			this.name = name;
			this.packs = packs;
		}
	}

	public record CompiledGroup(String name, List<Pattern> patterns) {
		public boolean matches(String text) {
			for (Pattern pattern : this.patterns) {
				if (pattern.matcher(text).matches()) {
					return true;
				}
			}
			return false;
		}
	}

	public static synchronized Settings settings() {
		FileTime time = null;
		try {
			if (Files.exists(SETTINGS)) {
				time = Files.getLastModifiedTime(SETTINGS);
			}
		} catch (IOException ignored) {
		}

		if (settings != null && java.util.Objects.equals(time, settingsTime)) {
			return settings;
		}

		Settings loaded = null;
		if (time == null) {
			loaded = new Settings();
			try {
				Files.createDirectories(SETTINGS.getParent());
				Files.writeString(SETTINGS, GSON.toJson(loaded));
				time = Files.getLastModifiedTime(SETTINGS);
			} catch (IOException e) {
				LOGGER.warn("Could not write {}", SETTINGS, e);
			}
		} else {
			try {
				loaded = GSON.fromJson(Files.readString(SETTINGS), Settings.class);
			} catch (IOException | JsonParseException e) {
				LOGGER.warn("Could not read {}, using the defaults", SETTINGS, e);
			}
			if (loaded == null) {
				loaded = new Settings();
			}
		}

		if (loaded.groups == null) {
			loaded.groups = new ArrayList<>();
		}
		List<CompiledGroup> compiled = new ArrayList<>();
		for (GroupRule rule : loaded.groups) {
			if (rule == null || rule.name == null || rule.name.isBlank() || rule.packs == null) {
				continue;
			}
			List<Pattern> patterns = new ArrayList<>();
			for (String glob : rule.packs) {
				if (glob != null && !glob.isBlank()) {
					patterns.add(globToPattern(glob.trim()));
				}
			}
			if (!patterns.isEmpty()) {
				compiled.add(new CompiledGroup(rule.name.trim(), List.copyOf(patterns)));
			}
		}

		settings = loaded;
		settingsTime = time;
		compiledGroups = List.copyOf(compiled);
		return settings;
	}

	public static synchronized List<CompiledGroup> groups() {
		settings();
		return compiledGroups;
	}

	public static synchronized boolean isExpanded(String key) {
		return expanded().contains(key);
	}

	public static synchronized void setExpanded(String key, boolean open) {
		boolean changed = open ? expanded().add(key) : expanded().remove(key);
		if (!changed) {
			return;
		}
		try {
			Files.createDirectories(EXPANDED.getParent());
			Files.writeString(EXPANDED, GSON.toJson(new ArrayList<>(expanded)));
		} catch (IOException e) {
			LOGGER.warn("Could not write {}", EXPANDED, e);
		}
	}

	private static Set<String> expanded() {
		if (expanded == null) {
			expanded = new LinkedHashSet<>();
			if (Files.exists(EXPANDED)) {
				try {
					String[] keys = GSON.fromJson(Files.readString(EXPANDED), String[].class);
					if (keys != null) {
						for (String key : keys) {
							if (key != null) {
								expanded.add(key);
							}
						}
					}
				} catch (IOException | JsonParseException e) {
					LOGGER.warn("Could not read {}", EXPANDED, e);
				}
			}
		}
		return expanded;
	}

	private static Pattern globToPattern(String glob) {
		StringBuilder regex = new StringBuilder();
		StringBuilder literal = new StringBuilder();
		for (char c : glob.toCharArray()) {
			if (c == '*' || c == '?') {
				if (!literal.isEmpty()) {
					regex.append(Pattern.quote(literal.toString()));
					literal.setLength(0);
				}
				regex.append(c == '*' ? ".*" : ".");
			} else {
				literal.append(c);
			}
		}
		if (!literal.isEmpty()) {
			regex.append(Pattern.quote(literal.toString()));
		}
		return Pattern.compile(regex.toString(), Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE | Pattern.DOTALL);
	}

	static String lower(String text) {
		return text.toLowerCase(Locale.ROOT);
	}
}
