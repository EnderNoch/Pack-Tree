package pl.endernoch.packtree;

import com.mojang.serialization.Codec;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/**
 * Settings in the look of the game's own options screens: how a group row shows its icons and what its counter
 * counts. Opened from Mod Menu on Fabric and Quilt, and from the mod list on NeoForge and Forge.
 */
public class SettingsScreen extends OptionsSubScreen {
	private OptionInstance<Integer> stackIconsOption;
	private OptionInstance<Boolean> countDepthOption;

	public SettingsScreen(Screen parent) {
		super(parent, Minecraft.getInstance().options, Component.literal("Pack Tree"));
	}

	@Override
	protected void addOptions() {
		PackTreeConfig.Settings settings = PackTreeConfig.settings();
		OptionInstance<String> icons = new OptionInstance<>(
			"pack-tree.options.icons",
			OptionInstance.noTooltip(),
			// Cycle buttons put "Caption: " in front themselves, so only the value is returned here.
			(caption, value) -> Component.translatable("pack-tree.options.icons." + value),
			new OptionInstance.Enum<>(List.of("stack", "grid", "single"), Codec.STRING),
			valid(settings.iconStyle, List.of("stack", "grid", "single"), "stack"),
			value -> {
				settings.iconStyle = value;
				this.updateActive();
			}
		);
		OptionInstance<Integer> stackIcons = new OptionInstance<>(
			"pack-tree.options.stack_icons",
			OptionInstance.noTooltip(),
			Options::genericValueLabel,
			new OptionInstance.IntRange(2, 5),
			Math.max(2, Math.min(5, settings.stackIcons)),
			value -> settings.stackIcons = value
		);
		OptionInstance<String> counter = new OptionInstance<>(
			"pack-tree.options.counter",
			OptionInstance.noTooltip(),
			(caption, value) -> "off".equals(value)
				? CommonComponents.OPTION_OFF
				: Component.translatable("pack-tree.options.counter." + value),
			new OptionInstance.Enum<>(List.of("both", "packs", "off"), Codec.STRING),
			valid(settings.counter, List.of("both", "packs", "off"), "both"),
			value -> {
				settings.counter = value;
				this.updateActive();
			}
		);
		OptionInstance<Boolean> countAll = OptionInstance.createBoolean(
			"pack-tree.options.count_depth",
			OptionInstance.noTooltip(),
			(caption, all) -> Component.translatable(
				all ? "pack-tree.options.count_depth.all" : "pack-tree.options.count_depth.direct"),
			settings.countAllLevels,
			value -> settings.countAllLevels = value
		);
		OptionInstance<Boolean> moveOutside = OptionInstance.createBoolean(
			"pack-tree.options.move_outside_editing",
			OptionInstance.cachedConstantTooltip(Component.translatable("pack-tree.options.move_outside_editing.tooltip")),
			settings.moveOutsideEditing,
			value -> settings.moveOutsideEditing = value
		);
		this.list.addSmall(icons, stackIcons);
		this.list.addSmall(counter, countAll);
		this.list.addBig(moveOutside);
		this.stackIconsOption = stackIcons;
		this.countDepthOption = countAll;
		this.updateActive();
	}

	/** Options that do nothing with the current choices are greyed out, like vanilla does. */
	private void updateActive() {
		PackTreeConfig.Settings settings = PackTreeConfig.settings();
		setActive(this.stackIconsOption, "stack".equals(settings.iconStyle));
		setActive(this.countDepthOption, !"off".equals(settings.counter));
	}

	private void setActive(OptionInstance<?> option, boolean active) {
		if (option == null || this.list == null) {
			return;
		}
		AbstractWidget widget = this.list.findOption(option);
		if (widget != null) {
			widget.active = active;
		}
	}

	private static String valid(String value, List<String> allowed, String fallback) {
		return allowed.contains(value) ? value : fallback;
	}

	@Override
	public void removed() {
		PackTreeConfig.saveSettings();
	}
}
