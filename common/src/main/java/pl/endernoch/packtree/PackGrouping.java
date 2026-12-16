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

	/**
	 * One row of the tree: a single pack ({@code folder == null}) or a group of packs in their real order, with the
	 * rows inside it ({@code children}: smaller groups and loose packs).
	 */
	public record Node(String folder, boolean fromRule, List<PackSelectionModel.Entry> packs, List<Node> children) {
	}

	/**
	 * Where a row sits in the tree: its siblings, its place among them, the group around it (null at the top) and
	 * all the groups around it, outermost first.
	 */
	public record Spot(List<Node> siblings, int index, Node parent, List<Node> ancestors) {
		public Node node() {
			return this.siblings.get(this.index);
		}
	}

	/** Where a pack sits: the chain of groups from the outermost one in, or an automatic group. */
	private record Placement(List<String> chain, String autoKey) {
	}

	public static List<Node> group(List<PackSelectionModel.Entry> entries) {
		PackTreeConfig.Settings settings = PackTreeConfig.settings();
		List<PackTreeConfig.CompiledGroup> rules = PackTreeConfig.groups();
		int minSize = Math.max(2, settings.minGroupSize);
		List<Placement> placements = new ArrayList<>();
		for (PackSelectionModel.Entry entry : entries) {
			placements.add(placementOf(entry, rules, settings.autoGroup));
		}
		return level(entries, placements, 0, minSize);
	}

	/** Groups one level of the tree: packs next to each other with the same group at this depth form a row. */
	private static List<Node> level(List<PackSelectionModel.Entry> entries, List<Placement> placements, int depth, int minSize) {
		List<Node> nodes = new ArrayList<>();
		int i = 0;
		while (i < entries.size()) {
			String key = keyAt(placements.get(i), depth);
			int end = i + 1;
			if (key != null) {
				while (end < entries.size() && key.equalsIgnoreCase(String.valueOf(keyAt(placements.get(end), depth)))) {
					end++;
				}
			}

			List<PackSelectionModel.Entry> run = entries.subList(i, end);
			List<Placement> runPlacements = placements.subList(i, end);
			boolean fromRule = key != null && placements.get(i).autoKey() == null;
			// A named group shows even when only part of it stands here, as long as it holds 2 packs or more.
			if (key != null && run.size() >= minSize) {
				String name = fromRule ? key : autoName(run);
				List<Node> children = fromRule ? level(run, runPlacements, depth + 1, minSize) : leaves(run);
				nodes.add(new Node(name, fromRule, List.copyOf(run), children));
			} else if (key != null && fromRule && hasDeeper(runPlacements, depth)) {
				// One pack left of a group whose inner group still has room: keep going down.
				nodes.addAll(level(run, runPlacements, depth + 1, minSize));
			} else {
				nodes.addAll(leaves(run));
			}
			i = end;
		}
		return nodes;
	}

	private static boolean hasDeeper(List<Placement> placements, int depth) {
		return placements.stream().anyMatch(p -> p.chain() != null && p.chain().size() > depth + 1);
	}

	private static List<Node> leaves(List<PackSelectionModel.Entry> run) {
		List<Node> nodes = new ArrayList<>();
		for (PackSelectionModel.Entry entry : run) {
			nodes.add(new Node(null, false, List.of(entry), List.of()));
		}
		return nodes;
	}

	private static String keyAt(Placement placement, int depth) {
		if (placement.autoKey() != null) {
			return depth == 0 ? placement.autoKey() : null;
		}
		List<String> chain = placement.chain();
		return chain != null && chain.size() > depth ? chain.get(depth) : null;
	}

	public static String title(PackSelectionModel.Entry entry) {
		String title = ChatFormatting.stripFormatting(entry.getTitle().getString());
		return title == null ? "" : title.strip();
	}

	/** The groups a pack is in, outermost first (empty when it is in none, automatic groups not counted). */
	public static List<String> groupsOf(PackSelectionModel.Entry entry) {
		Placement placement = placementOf(entry, PackTreeConfig.groups(), false);
		return placement.chain() == null ? List.of() : placement.chain();
	}

	private static Placement placementOf(PackSelectionModel.Entry entry, List<PackTreeConfig.CompiledGroup> rules, boolean autoGroup) {
		String title = title(entry);
		String id = entry.getId();
		String fileName = id.substring(id.lastIndexOf('/') + 1);
		for (PackTreeConfig.CompiledGroup rule : rules) {
			if (rule.matches(id) || rule.matches(title) || rule.matches(fileName)) {
				return new Placement(PackTreeConfig.chain(rule.name()), null);
			}
		}

		if (autoGroup) {
			String word = firstWord(title);
			if (word.length() >= 2) {
				return new Placement(null, "auto:" + PackTreeConfig.lower(word));
			}
		}
		return new Placement(null, null);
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
