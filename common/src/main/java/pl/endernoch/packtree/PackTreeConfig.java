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
import org.slf4j.Logger;
import pl.endernoch.packtree.platform.PackTreePlatform;
import org.slf4j.LoggerFactory;

/**
 * Settings in config/pack-tree.json (read again whenever the file changes) and the open/closed state of
 * folders in config/pack-tree-expanded.json (written by the mod, so the settings file is never rewritten).
 */
public final class PackTreeConfig {
	private static final Logger LOGGER = LoggerFactory.getLogger("Pack Tree");
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
	private static final Path SETTINGS = PackTreePlatform.INSTANCE.configDir().resolve("pack-tree.json");
	private static final Path EXPANDED = PackTreePlatform.INSTANCE.configDir().resolve("pack-tree-expanded.json");

	private static Settings settings;
	private static FileTime settingsTime;
	private static List<CompiledGroup> compiledGroups = List.of();
	/** Group name (lower case) to the name of the group it sits in. */
	private static java.util.Map<String, String> parents = java.util.Map.of();
	private static Set<String> expanded;

	private PackTreeConfig() {
	}

	/** The JSON shape of config/pack-tree.json. */
	public static final class Settings {
		/** Also group packs whose names start with the same word, without a rule below. Off by default. */
		public boolean autoGroup = false;
		/** Group row icon: "stack" (icons fanned out), "grid" (2 x 2) or "single" (the first pack only). */
		public String iconStyle = "stack";
		/** How many icons the stack shows, 2-5. */
		public int stackIcons = 3;
		/** Counter on a group row: "both" (packs and groups inside), "packs" or "off". */
		public String counter = "both";
		/** Count the packs on every level inside (true) or only those directly in the group (false). */
		public boolean countAllLevels = true;
		/** Experimental: the up / down arrows also work outside edit mode (normally moving is done in edit mode). */
		public boolean moveOutsideEditing = false;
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
		/** The group this one sits in, or none for a group at the top. */
		public String parent;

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

		java.util.Map<String, String> parentMap = new java.util.HashMap<>();
		for (GroupRule rule : loaded.groups) {
			if (rule != null && rule.name != null && rule.parent != null && !rule.parent.isBlank()) {
				parentMap.put(lower(rule.name.trim()), rule.parent.trim());
			}
		}

		settings = loaded;
		settingsTime = time;
		compiledGroups = List.copyOf(compiled);
		parents = parentMap;
		return settings;
	}

	public static synchronized List<CompiledGroup> groups() {
		settings();
		return compiledGroups;
	}

	/**
	 * Makes a group with this name from loose packs and whole groups: the packs are taken out of any other group,
	 * the groups move inside the new one (keeping their own packs). Nothing about the pack order changes.
	 */
	public static synchronized void addGroup(String name, List<String> packIds, List<String> childGroups) {
		Settings current = settings();
		for (GroupRule rule : current.groups) {
			if (rule != null && rule.packs != null) {
				rule.packs = new ArrayList<>(rule.packs);
				rule.packs.removeIf(pattern -> packIds.stream().anyMatch(id -> id.equalsIgnoreCase(pattern)));
			}
		}

		GroupRule target = find(current, name);
		if (target == null) {
			target = new GroupRule(name, new ArrayList<>());
			current.groups.add(target);
		}
		target.packs = new ArrayList<>(target.packs == null ? List.of() : target.packs);
		target.packs.addAll(packIds);
		for (String child : childGroups) {
			GroupRule rule = find(current, child);
			if (rule != null && rule != target) {
				// The new group takes the place its first child had.
				if (target.parent == null) {
					target.parent = rule.parent;
				}
				rule.parent = name;
			}
		}
		if (target.parent != null && target.parent.equalsIgnoreCase(name)) {
			target.parent = null;
		}
		dropEmpty(current);
		save(current);
	}

	private static GroupRule find(Settings current, String name) {
		for (GroupRule rule : current.groups) {
			if (rule != null && rule.name != null && rule.name.trim().equalsIgnoreCase(name)) {
				return rule;
			}
		}
		return null;
	}

	/** Removes groups with no packs and no groups inside them. */
	private static void dropEmpty(Settings current) {
		boolean changed = true;
		while (changed) {
			changed = current.groups.removeIf(rule -> rule == null || rule.name == null
				|| (rule.packs == null || rule.packs.isEmpty())
				&& current.groups.stream().noneMatch(other -> other != null && rule.name.trim().equalsIgnoreCase(other.parent)));
		}
	}

	/**
	 * A pack updated to a new version (e.g. by the Modrinth App) has a new file name, so it would fall out of its
	 * group. For every pack in {@code present} that no group lists, find a group entry for the same pack without its
	 * version number whose file is not in {@code present} any more, and swap it for the new file name.
	 * Returns true when something changed.
	 */
	public static synchronized boolean adoptNewVersions(List<String> present) {
		Settings current = settings();
		java.util.Set<String> presentLower = new java.util.HashSet<>();
		for (String id : present) {
			presentLower.add(lower(id));
		}
		boolean changed = false;
		for (String id : present) {
			boolean listed = current.groups.stream().anyMatch(rule -> rule != null && rule.packs != null
				&& rule.packs.stream().anyMatch(pattern -> pattern.equalsIgnoreCase(id)));
			if (listed) {
				continue;
			}
			String base = withoutVersion(id);
			if (base.isEmpty()) {
				continue;
			}
			outer:
			for (GroupRule rule : current.groups) {
				if (rule == null || rule.packs == null) {
					continue;
				}
				for (int i = 0; i < rule.packs.size(); i++) {
					String old = rule.packs.get(i);
					if (!presentLower.contains(lower(old)) && !old.contains("*") && withoutVersion(old).equals(base)) {
						rule.packs = new ArrayList<>(rule.packs);
						rule.packs.set(i, id);
						changed = true;
						break outer;
					}
				}
			}
		}
		if (changed) {
			save(current);
		}
		return changed;
	}

	/** A pack id without its folder prefix, extension and version numbers, e.g. "enchantment glows". */
	static String withoutVersion(String id) {
		String name = lower(id.substring(id.lastIndexOf('/') + 1));
		if (name.endsWith(".zip")) {
			name = name.substring(0, name.length() - 4);
		}
		// Version numbers like v1.12.2, 1.10.1, mc1.20.2-26.3 or _26.1+, with what separates them.
		name = name.replaceAll("(?i)[\\s_+\\-]*(mc|v)?\\d+(\\.\\d+)+\\+?", "");
		name = name.replaceAll("[\\s_\\-]+$", "");
		return name.strip();
	}

	/** Writes the current settings (the options screen changes them in place). */
	public static synchronized void saveSettings() {
		save(settings());
	}

	/** Takes the pack (by its exact id) out of every group; does nothing when no group lists it. */
	public static synchronized void removePackEverywhere(String packId) {
		Settings current = settings();
		boolean changed = false;
		for (GroupRule rule : current.groups) {
			if (rule != null && rule.packs != null && rule.packs.stream().anyMatch(pattern -> pattern.equalsIgnoreCase(packId))) {
				rule.packs = new ArrayList<>(rule.packs);
				rule.packs.removeIf(pattern -> pattern.equalsIgnoreCase(packId));
				changed = true;
			}
		}
		if (changed) {
			dropEmpty(current);
			save(current);
		}
	}

	/** Puts one pack in this group (or in none, for null), taking it out of the group it was in. */
	public static synchronized void setPackGroup(String packId, String group) {
		Settings current = settings();
		for (GroupRule rule : current.groups) {
			if (rule != null && rule.packs != null) {
				rule.packs = new ArrayList<>(rule.packs);
				rule.packs.removeIf(pattern -> pattern.equalsIgnoreCase(packId));
			}
		}
		if (group != null) {
			GroupRule target = find(current, group);
			if (target == null) {
				target = new GroupRule(group, new ArrayList<>());
				current.groups.add(target);
			}
			target.packs = new ArrayList<>(target.packs == null ? List.of() : target.packs);
			target.packs.add(packId);
		}
		dropEmpty(current);
		save(current);
	}

	/** Moves a group inside another group (or to the top level, for null). */
	public static synchronized void setGroupParent(String group, String parent) {
		Settings current = settings();
		GroupRule rule = find(current, group);
		if (rule == null || parent != null && parent.equalsIgnoreCase(group)) {
			return;
		}
		rule.parent = parent;
		dropEmpty(current);
		save(current);
	}

	/** Gives the group rule a new name; if a group with that name exists, the two become one. */
	public static synchronized void renameGroup(String oldName, String newName) {
		Settings current = settings();
		GroupRule renamed = null;
		GroupRule existing = null;
		for (GroupRule rule : current.groups) {
			if (rule == null || rule.name == null) {
				continue;
			}
			if (renamed == null && rule.name.trim().equalsIgnoreCase(oldName)) {
				renamed = rule;
			} else if (existing == null && rule.name.trim().equalsIgnoreCase(newName)) {
				existing = rule;
			}
		}
		if (renamed == null) {
			return;
		}
		if (existing != null) {
			existing.packs = new ArrayList<>(existing.packs);
			existing.packs.addAll(renamed.packs);
			current.groups.remove(renamed);
		} else {
			renamed.name = newName;
		}
		for (GroupRule rule : current.groups) {
			if (rule != null && rule.parent != null && rule.parent.trim().equalsIgnoreCase(oldName)) {
				rule.parent = newName;
			}
		}
		save(current);

		// Open/closed state is kept per list as "<list> / <group>"; carry it over to the new name.
		List<String> moved = new ArrayList<>();
		for (String key : expanded()) {
			if (key.endsWith(" / " + oldName)) {
				moved.add(key);
			}
		}
		for (String key : moved) {
			setExpanded(key, false);
			setExpanded(key.substring(0, key.length() - oldName.length()) + newName, true);
		}
	}

	/** Removes the folder rule with this name; its packs go back to standing on their own. */
	public static synchronized void removeGroup(String name) {
		Settings current = settings();
		GroupRule removed = find(current, name);
		if (removed == null) {
			return;
		}
		// Groups inside it move up to where it was.
		for (GroupRule rule : current.groups) {
			if (rule != null && rule.parent != null && rule.parent.trim().equalsIgnoreCase(name)) {
				rule.parent = removed.parent;
			}
		}
		current.groups.remove(removed);
		dropEmpty(current);
		save(current);
	}

	private static void save(Settings current) {
		try {
			Files.createDirectories(SETTINGS.getParent());
			// Keep the previous file as pack-tree.json.bak, so a change made by mistake can be undone by hand.
			if (Files.exists(SETTINGS)) {
				Files.copy(SETTINGS, SETTINGS.resolveSibling("pack-tree.json.bak"), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
			}
			Files.writeString(SETTINGS, GSON.toJson(current));
		} catch (IOException e) {
			LOGGER.warn("Could not write {}", SETTINGS, e);
		}
		// Read it back so the compiled patterns and the file time match what was just written.
		settings = null;
		settings();
	}

	/** The groups this group sits in, outermost first, ending with the group itself. */
	public static synchronized List<String> chain(String group) {
		settings();
		List<String> chain = new ArrayList<>();
		String current = group;
		while (current != null && chain.size() < 16 && chain.stream().noneMatch(current::equalsIgnoreCase)) {
			chain.add(0, current);
			current = parents.get(lower(current));
		}
		return chain;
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
