package pl.kiosel.villages.addons.firststeps;

import java.util.List;
import org.bukkit.Material;
import pl.kiosel.rosacore.gui.Gui;
import pl.kiosel.villages.AdvancedVillages;
import pl.kiosel.villages.config.gui.GUIS;
import pl.kiosel.villages.config.gui.GuiItemConfig;
import pl.kiosel.villages.config.gui.GuiMenuConfig;
import pl.kiosel.villages.gui.Item;

public class PluginSettingsGUI extends Gui {

	public PluginSettingsGUI(AdvancedVillages plugin) {
		GuiMenuConfig menu = plugin.getGuiSettings().menu(GUIS.PLUGIN_SETTINGS);

		setRows(menu.getRows());
		setTitle(menu.getTitle());

		setDefaultItem(Item.blank(Item.Blank.BLACK));
		playSoundOnClick(true);

		GuiItemConfig simple = plugin.getGuiSettings().item(GUIS.PLUGIN_SETTINGS, "main-settings.simple", 12, Material.EMERALD,
				"&eSimple, essentials", List.of("&7Click set essentials settings."));

		GuiItemConfig all = plugin.getGuiSettings().item(GUIS.PLUGIN_SETTINGS, "main-settings.all", 14, Material.BOOK,
				"&6All configs settings", List.of("&7Click to see all configs.", "&7You can change here every settings"));

		setButton(simple.getSlot(), simple.createItem(),
				event -> event.getManager().openGUI(event.getPlayer(), new TutorialGUI(plugin, false)));

		setButton(all.getSlot(), all.createItem(),
				event -> plugin.openConfigEditor(event.getPlayer()));

		setButton(menu.getBackSlot(), Item.blank(Item.Blank.BACK), event -> close());
	}
}