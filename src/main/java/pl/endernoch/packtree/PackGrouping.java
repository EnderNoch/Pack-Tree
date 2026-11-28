package pl.endernoch.packtree;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.packs.PackSelectionModel;

/**
 * Splits a pack list into folders. Only packs that already stand next to each other end up in one folder,
 * so reading the tree from top to bottom gives exactly the real pack order.
 */
public final class PackGrouping {
	private PackGrouping() {
	}

	/** One row of the tree: a single pack ({@code folder == null}) or a folder of packs in their real order. */
	public record Node(String folder, boolean fromRule, List<PackSelectionModel.Entry> packs) {
	}

	private record Key(String id, String ruleName) {
	}

	public static List<Node> group(List<PackSelectionModel.Entry> entries) {
		PackTreeConfig.Settings settings = PackTreeConfig.settings();
		List<PackTreeConfig.CompiledGroup> rules = PackTreeConfig.groups();
		int minSize = Math.max(2, settings.minGroupSize);

		List<Node> nodes = new ArrayList<>();
		int i = 0;
		while (i < entries.size()) {
			Key key = keyOf(entries.get(i), rules, settings.autoGroup);
			int end = i + 1;
			if (key != null) {
				while (end < entries.size() && key.equals(keyOf(entries.get(end), rules, settings.autoGroup))) {
					end++;
				}
			}

			List<PackSelectionModel.Entry> run = entries.subList(i, end);
			if (key != null && run.size() >= minSize) {
				String name = key.ruleName() != null ? key.ruleName() : autoName(run);
				nodes.add(new Node(name, key.ruleName() != null, List.copyOf(run)));
			} else {
				for (PackSelectionModel.Entry entry : run) {
					nodes.add(new Node(null, false, List.of(entry)));
				}
			}
			i = end;
		}
		return nodes;
	}

	public static String title(PackSelectionModel.Entry entry) {
		String title = ChatFormatting.stripFormatting(entry.getTitle().getString());
		return title == null ? "" : title.strip();
	}

	private static Key keyOf(PackSelectionModel.Entry entry, List<PackTreeConfig.CompiledGroup> rules, boolean autoGroup) {
		String title = title(entry);
		String id = entry.getId();
		String fileName = id.substring(id.lastIndexOf('/') + 1);
		for (PackTreeConfig.CompiledGroup rule : rules) {
			if (rule.matches(id) || rule.matches(title) || rule.matches(fileName)) {
				return new Key("rule:" + PackTreeConfig.lower(rule.name()), rule.name());
			}
		}

		if (autoGroup) {
			String word = firstWord(title);
			if (word.length() >= 2) {
				return new Key("auto:" + PackTreeConfig.lower(word), null);
			}
		}
		return null;
	}

	private static String firstWord(String text) {
		int end = 0;
		while (end < text.length() && Character.isLetterOrDigit(text.charAt(end))) {
			end++;
		}
		return text.substring(0, end);
	}

	/** The longest beginning all names share, without separators left hanging at its end. */
	public static String autoName(List<PackSelectionModel.Entry> run) {
		String first = title(run.get(0));
		int length = first.length();
		for (int i = 1; i < run.size(); i++) {
			String other = title(run.get(i));
			int same = 0;
			while (same < length && same < other.length()
				&& Character.toLowerCase(first.charAt(same)) == Character.toLowerCase(other.charAt(same))) {
				same++;
			}
			length = same;
		}

		String name = first.substring(0, length);
		int end = name.length();
		while (end > 0 && " +-_.,([{&".indexOf(name.charAt(end - 1)) >= 0) {
			end--;
		}
		name = name.substring(0, end);
		return name.isEmpty() ? firstWord(first) : name;
	}
}
