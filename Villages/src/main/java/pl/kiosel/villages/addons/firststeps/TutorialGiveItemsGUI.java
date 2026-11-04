package pl.kiosel.villages.addons.firststeps;

import org.bukkit.inventory.ItemStack;
import pl.kiosel.rosacore.compatibility.RosaSound;
import pl.kiosel.rosacore.compatibility.ZSound;
import pl.kiosel.rosacore.gui.Gui;
import pl.kiosel.rosacore.utils.PlayerUtils;
import pl.kiosel.villages.AdvancedVillages;
import pl.kiosel.villages.config.gui.GUIS;
import pl.kiosel.villages.config.gui.GuiMenuConfig;
import pl.kiosel.villages.gui.Item;

import java.util.List;

final class TutorialGiveItemsGUI extends Gui {

	TutorialGiveItemsGUI(AdvancedVillages plugin, TutorialGUI parent) {
		super(parent);

		GuiMenuConfig menu = plugin.getGuiSettings().menu(GUIS.TUTORIAL);
		setRows(menu.getRows());
		setTitle(plugin.getGuiSettings().text(GUIS.TUTORIAL,"titles.item", "&cGive items"));

		setDefaultItem(Item.blank(Item.Blank.WHITE));
		playSoundOnClick(true);

		addItems(10, plugin.getApi().createVillageBlock());
		addItems(12, plugin.getApi().createOutpostBlock());
		addItems(14, plugin.getApi().createDestroyer());
		addItems(16, plugin.getApi().createHearth());

		setButton(menu.getBackSlot(), Item.blank(Item.Blank.BACK),
				event -> event.getManager().openGUI(event.getPlayer(), parent));
	}

	private void addItems(int slot, ItemStack item) {
		setButton(slot, Item.addLoreToItemStack(item, List.of("&7&lClick to give item")), new RosaSound.SoundHolder(ZSound.BLOCK_NOTE_BLOCK_BIT, 1.0F, 2.0F),
				event -> PlayerUtils.addItems(event.getPlayer(), item));
	}
}
