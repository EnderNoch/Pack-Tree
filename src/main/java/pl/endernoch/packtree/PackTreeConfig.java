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
		/** Also group packs whose names start with the same word, without a rule below. Off by default. */
		public boolean autoGroup = false;
		/** A folder is only made for at least this many packs in a row. */
		public int minGroupSize = 2;
		/**
		 * Named folders; a pack goes into the first rule with a matching pattern. The Group button on the pack
		 * screen adds rules here with the packs' exact ids.
		 */
		public List<GroupRule> groups = new ArrayList<>();
	}

	public static final class GroupRule {
		public String name;
		/** Matched against the pack's id, name and file name; * is any text, ? one character, case ignored. */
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

	/** Puts the packs into a folder with this name, taking them out of any other folder made by rules. */
	public static synchronized void addGroup(String name, List<String> packIds) {
		Settings current = settings();
		for (GroupRule rule : current.groups) {
			if (rule != null && rule.packs != null) {
				rule.packs = new ArrayList<>(rule.packs);
				rule.packs.removeIf(pattern -> packIds.stream().anyMatch(id -> id.equalsIgnoreCase(pattern)));
			}
		}
		current.groups.removeIf(rule -> rule == null || rule.packs == null || rule.packs.isEmpty());

		GroupRule target = null;
		for (GroupRule rule : current.groups) {
			if (rule.name != null && rule.name.trim().equalsIgnoreCase(name)) {
				target = rule;
				break;
			}
		}
		if (target == null) {
			current.groups.add(new GroupRule(name, new ArrayList<>(packIds)));
		} else {
			target.packs.addAll(packIds);
		}
		save(current);
	}

	/** Removes the folder rule with this name; its packs go back to standing on their own. */
	public static synchronized void removeGroup(String name) {
		Settings current = settings();
		if (current.groups.removeIf(rule -> rule != null && rule.name != null && rule.name.trim().equalsIgnoreCase(name))) {
			save(current);
		}
	}

	private static void save(Settings current) {
		try {
			Files.createDirectories(SETTINGS.getParent());
			Files.writeString(SETTINGS, GSON.toJson(current));
		} catch (IOException e) {
			LOGGER.warn("Could not write {}", SETTINGS, e);
		}
		// Read it back so the compiled patterns and the file time match what was just written.
		settings = null;
		settings();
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
