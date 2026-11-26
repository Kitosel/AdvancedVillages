package pl.kiosel.villages.manager;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import pl.kiosel.rosacore.compatibility.ZMaterial;
import pl.kiosel.rosacore.utils.PlayerUtils;
import pl.kiosel.villages.AdvancedVillages;
import pl.kiosel.villages.config.Lang;
import pl.kiosel.villages.config.VillageMessages;
import pl.kiosel.villages.config.VillageSettings;
import pl.kiosel.villages.data.outpost.Outpost;
import pl.kiosel.villages.data.outpost.OutpostUpgrade;
import pl.kiosel.villages.data.outpost.turets.*;
import pl.kiosel.villages.data.village.Upgrade;
import pl.kiosel.villages.data.village.Village;
import pl.kiosel.villages.data.village.level.Level;
import pl.kiosel.villages.data.village.turets.Turret;
import pl.kiosel.villages.data.village.turets.internal.*;
import pl.kiosel.villages.data.village.turets.worldedit.TurretSetWE;
import pl.kiosel.villages.data.village.turets.worldedit.WorldEditTurret;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class UpgradeManager {

    private final AdvancedVillages plugin;
	private final Map<Upgrade, Turret> villageTurrets = new HashMap<>();
	private final Map<OutpostUpgrade, Turret> outpostTurrets = new HashMap<>();
	private WorldEditTurret worldEditTurret;

    public UpgradeManager(AdvancedVillages plugin) {
        this.plugin = plugin;
		this.setTurret();
		this.refreshWorldEditIntegration();
    }

	public void refreshWorldEditIntegration() {
		this.worldEditTurret = this.plugin.isWorldedit()
				? new WorldEditTurret(this.plugin)
				: null;
	}

    private void setTurret() {
        villageTurrets.put(Upgrade.IRON, new TurretSetOak());
        villageTurrets.put(Upgrade.GOLD, new TurretSetBrick());
        villageTurrets.put(Upgrade.EMERALD, new TurretSetNether());
        villageTurrets.put(Upgrade.DIAMOND, new TurretSetPrismarine());
        villageTurrets.put(Upgrade.NETHERITE, new TurretSetEnd());
		villageTurrets.put(Upgrade.RESET, new TurretReset());
		villageTurrets.put(Upgrade.WORLDEDIT, new TurretSetWE());

		outpostTurrets.put(OutpostUpgrade.IRON, new TurretSetWhite());
		outpostTurrets.put(OutpostUpgrade.GOLD, new TurretSetRed());
		outpostTurrets.put(OutpostUpgrade.EMERALD, new TurretSetGreen());
		outpostTurrets.put(OutpostUpgrade.RESET, new TurretResetOutpost());
		outpostTurrets.put(OutpostUpgrade.WORLDEDIT, new TurretSetWEOutpost());
    }

	public boolean canUpgrade(Player player, Level level) {
		int costEco = level.getCostEconomy();
		int costXp = level.getCostExperience();
		List<ItemStack> costMaterial = level.getItemMaterials();
		VillageMessages messages = plugin.getVillageMessages();

		boolean ecoEnabled = VillageSettings.VILLAGE_UPGRADE_ECO.getBoolean();
		boolean xpEnabled = VillageSettings.VILLAGE_UPGRADE_XP.getBoolean();
		boolean itemsEnabled = VillageSettings.VILLAGE_UPGRADE_ITEMS.getBoolean();

		boolean hasMoney = !ecoEnabled || plugin.getEconomy().hasBalance(player, costEco);
		boolean hasXp = !xpEnabled || PlayerUtils.getTotalExperience(player) >= costXp;
		boolean hasItems = !itemsEnabled || PlayerUtils.hasEnoughItems(player, costMaterial);

		if (!hasMoney || !hasXp || !hasItems) {
			messages.sendPrefixed(player, Lang.VILLAGE_NO_REQ_UPGRADE);

			if (!hasMoney && plugin.getEconomy() != null) {
				double more_money = costEco - plugin.getEconomy().getBalance(player);
				messages.sendPrefixed(player, Lang.NO_MONEY, "money", more_money);
			}

			if (!hasXp)
				messages.sendPrefixed(player, Lang.NO_XP, "xp", costXp);

			if (!hasItems) {
				messages.sendPrefixed(player, Lang.NO_ITEMS);
				Map<ZMaterial, Integer> missing = PlayerUtils.getMissingItems(player, costMaterial);
				for (Map.Entry<ZMaterial, Integer> entry : missing.entrySet()) {
					messages.send(player, Lang.MISSING_ITEM,
							"item", entry.getKey().name(),
							"amount", entry.getValue());
				}
			}

			player.closeInventory();
			return false;
		}

		if (ecoEnabled && plugin.getEconomy() != null) {
			if (!plugin.getEconomy().withdrawBalance(player, costEco)) {
				messages.sendPrefixed(player, Lang.NO_MONEY, "money", costEco);
				return false;
			}
			messages.sendPrefixed(player, Lang.MONEY_REMOVE, "money", costEco);
		}

		if (xpEnabled) {
			PlayerUtils.removeExperience(player, costXp);
			messages.sendPrefixed(player, Lang.TAKE_XP, "xp", costXp);
		}

		if (itemsEnabled) {
			PlayerUtils.removeItem(player, costMaterial);
			for (ItemStack stack : costMaterial) {
				messages.sendPrefixed(player, Lang.TAKE_ITEMS,
						"item", stack.getType().name(),
						"amount", stack.getAmount());
			}
		}
		return true;
	}

	public void createTurret(Village village) {
		upgrade(village, Upgrade.getByLevel(1));
	}

	public void createOutpost(Outpost outpost) {
		//upgrade(village, Upgrade.getByLevel(1));
	}

	public void upgrade(Village village, Upgrade upgrade) {
		Location location = village.getLocation().orElseThrow();
		if (!canPasteLevel(upgrade.getLevel())) {
			plugin.getRosaLogger().warning("Cannot paste village level " + upgrade.getLevel() + ": compatible turret build is missing.");
			return;
		}
		reset(village);

		if (this.canUseWorldEdit()) {
			worldEditTurret.pasteVillage(location, upgrade.getLevel());
			plugin.getRosaScheduler().runGlobalLater(() ->
							villageTurrets.get(Upgrade.WORLDEDIT).setTurret(location.getWorld(),
									location.getBlockX(), location.getBlockY(), location.getBlockZ()),
					1);
		} else {
			villageTurrets.get(Upgrade.WORLDEDIT).setTurret(location.getWorld(), location.getBlockX(), location.getBlockY(), location.getBlockZ());
			villageTurrets.get(upgrade).setTurret(location.getWorld(), location.getBlockX(), location.getBlockY(), location.getBlockZ());
		}
	}

	public void upgrade(Outpost outpost, OutpostUpgrade upgrade) {
		Location location = outpost.getLocation().orElseThrow();
		if (!canPasteLevel(upgrade.getLevel())) {
			plugin.getRosaLogger().warning("Cannot paste outpost level " + upgrade.getLevel() + ": compatible turret build is missing.");
			return;
		}
		reset(outpost);

		if (this.canUseWorldEdit()) {
			worldEditTurret.pasteVillage(location, upgrade.getLevel());
			plugin.getRosaScheduler().runGlobalLater(() ->
							outpostTurrets.get(OutpostUpgrade.WORLDEDIT).setTurret(location.getWorld(),
									location.getBlockX(), location.getBlockY(), location.getBlockZ()),
					1);
		} else {
			outpostTurrets.get(OutpostUpgrade.WORLDEDIT).setTurret(location.getWorld(), location.getBlockX(), location.getBlockY(), location.getBlockZ());
			outpostTurrets.get(upgrade).setTurret(location.getWorld(), location.getBlockX(), location.getBlockY(), location.getBlockZ());
		}
	}

	public void reset(Outpost outpost) {
		((TurretResetOutpost) outpostTurrets.get(OutpostUpgrade.RESET)).setAir(outpost.getLocation().orElseThrow());
	}

	public void reset(Village village) {
		((TurretReset) villageTurrets.get(Upgrade.RESET)).setAir(village.getLocation().orElseThrow());
	}

	public void remove(Village village) {
		((TurretReset) villageTurrets.get(Upgrade.RESET)).removeVillage(village.getLocation().orElseThrow());
	}

	public boolean upgradeVillage(Village village) {
		Level nextLevel = plugin.getLevelManager().getLevel(village.getLevel().getLevel() + 1);
		if (nextLevel == null || !canPasteLevel(nextLevel.getLevel())) {
			return false;
		}
		village.setLevel(nextLevel);
		village.getRegion().orElseThrow().setSize(nextLevel.getSize());

		plugin.getVillageAnimationManager().playLevelUpgrade(village);
		plugin.getRosaScheduler().runAtLater(village.getLocation().orElseThrow(), () -> upgrade(village, village.getLevel().getLevel()), 4L);
		return true;
	}

	public boolean canPasteLevel(int level) {
		if (this.canUseWorldEdit()) {
			return new File(plugin.getDataFolder(), "schematics/Turret" + level + ".schem").isFile();
		}
		Upgrade upgrade = Upgrade.getByLevel(level);
		return upgrade.getLevel() == level && villageTurrets.containsKey(upgrade);
	}

	public void upgrade(Village village, int level) {
		upgrade(village, Upgrade.getByLevel(level));
	}

	public static int getCostForLevel(int level) {
		Level configured = AdvancedVillages.getInstance().getLevelManager().getLevel(level);
		return configured == null ? 0 : configured.getCostEconomy();
	}

	public static int getSizeForLevel(int level) {
		Level configured = AdvancedVillages.getInstance().getLevelManager().getLevel(level);
		return configured == null ? 0 : configured.getSize();
	}

	private boolean canUseWorldEdit() {
		return this.plugin.isWorldedit() && this.worldEditTurret != null;
	}
}
