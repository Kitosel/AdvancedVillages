package pl.kiosel.villages.gui.outpost;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import pl.kiosel.villages.AdvancedVillages;
import pl.kiosel.villages.config.gui.GUIS;
import pl.kiosel.villages.config.gui.GuiItemConfig;
import pl.kiosel.villages.data.outpost.Outpost;
import pl.kiosel.villages.gui.OutpostMenu;
import pl.kiosel.villages.gui.VillageGUIManager;

import java.util.List;

public class OutpostGUI extends OutpostMenu {

	public OutpostGUI(AdvancedVillages plugin, VillageGUIManager menus, Outpost outpost, Player viewer) {
		super(plugin, menus, outpost, viewer, GUIS.OUTPOST, null);

		GuiItemConfig main = item(GUIS.OUTPOST, "main", 0, Material.LODESTONE, "Main", List.of("Main"));
		GuiItemConfig upgrade = item(GUIS.OUTPOST, "upgrade", 0, Material.DIAMOND, "Upgrade", List.of("Upgrade"));
		GuiItemConfig settings = item(GUIS.OUTPOST, "settings", 0, Material.NOTE_BLOCK, "Settings", List.of("Settings"));

		setMenuItem(main, GUIS.OUTPOST);
		setMenuItem(upgrade, GUIS.OUTPOST_UPGRADE);
		setMenuItem(settings, GUIS.OUTPOST_UPGRADE);
	}

	private void setMenuItem(GuiItemConfig item, GUIS type) {
		if (item == null) return;
		if (!item.isEnabled()) return;
		setButton(item.getSlot(), item.createItem(), event -> openFromMain(type));
	}
}
