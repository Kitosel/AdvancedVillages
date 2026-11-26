package pl.kiosel.villages.data.village.turets.worldedit;

import org.bukkit.Location;
import pl.kiosel.villages.AdvancedVillages;

import java.io.File;
import java.io.IOException;

public class WorldEditTurret {

	private final AdvancedVillages plugin;

	public WorldEditTurret(AdvancedVillages plugin) {
		this.plugin = plugin;
	}

	public void pasteVillage(Location loc, int level) {
		File file = new File(plugin.getDataFolder(), "schematics/Turret" + level + ".schem");
		plugin.getRosaScheduler().runGlobal(() -> {
			try {
				plugin.getHookManager().getWorldEdit().pasteSchematic(file, loc);
			} catch (IOException exception) {
				plugin.getRosaLogger().warning("Could not paste village schematic: " + exception.getMessage());
			}
		});
	}

	public void pasteOutpost(Location loc, int level) {
		File file = plugin.getOutpostLevelManager().getSchematicFile(level);
		plugin.getRosaScheduler().runGlobal(() -> {
			try {
				plugin.getHookManager().getWorldEdit().pasteSchematic(file, loc);
			} catch (IOException exception) {
				plugin.getRosaLogger().warning("Could not paste outpost schematic: " + exception.getMessage());
			}
		});
	}
}
