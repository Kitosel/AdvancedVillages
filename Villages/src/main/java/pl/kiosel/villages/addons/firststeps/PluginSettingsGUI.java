package pl.kiosel.villages.addons.firststeps;

import org.bukkit.Material;
import pl.kiosel.rosacore.gui.Gui;
import pl.kiosel.villages.AdvancedVillages;
import pl.kiosel.villages.gui.Item;

public class PluginSettingsGUI extends Gui {

	public PluginSettingsGUI(AdvancedVillages plugin) {
		setTitle("Settings");
		setRows(3);

		setButton(12, Item.create(Material.EMERALD, "Simplified"),
				event -> event.getManager().openGUI(event.getPlayer(), new TutorialGUI(plugin, false)));

		setButton(14, Item.create(Material.BOOK, "All settings"),
				event -> plugin.openConfigEditor(event.getPlayer()));
	}
}