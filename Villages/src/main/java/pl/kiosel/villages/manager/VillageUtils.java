package pl.kiosel.villages.manager;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import pl.kiosel.rosacore.compatibility.ZSound;
import pl.kiosel.rosacore.dependencies.adventure.adventure.title.Title;
import pl.kiosel.rosacore.message.MessagePlaceholders;
import pl.kiosel.rosacore.utils.TimeUtils;
import pl.kiosel.villages.AdvancedVillages;
import pl.kiosel.villages.config.Lang;
import pl.kiosel.villages.config.Settings;
import pl.kiosel.villages.config.VillageMessage;
import pl.kiosel.villages.data.user.User;
import pl.kiosel.villages.data.village.Village;
import pl.kiosel.villages.data.village.VillageManager;
import pl.kiosel.villages.data.village.features.logs.VillageLogType;
import pl.kiosel.villages.storage.DatabaseUserSerializer;
import pl.kiosel.villages.storage.DatabaseVillageSerializer;

import javax.annotation.Nullable;
import java.sql.SQLException;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class VillageUtils {

	private static final String[] VILLAGE_PLACEHOLDERS = {
			"village_level", "village_next_level",
			"village_cost", "village_teleport",
			"village_name", "village_owner",
			"village_bank", "village_life",
			"village_lives", "village_life_as_symbol",
			"village_size", "village_tag",
			"village_pvp", "village_tnt",
			"village_animations", "village_allies",
			"village_wars", "istagset"
	};

	private final AdvancedVillages plugin;
	private final VillageManager manager;
	private static final AdvancedVillages instance = AdvancedVillages.getInstance();
	public final int maxX, maxY, maxZ, minX, minY, minZ;

	public static final int BUILD_RADIUS = 2;
	public static final int BUILD_MIN_Y = -3;
	public static final int BUILD_MAX_Y = 6;

	private static final String liveSymbol = "❤";
	private static final String full = "&c"+liveSymbol;
	private static final String empty = "&8"+liveSymbol;

	public VillageUtils(AdvancedVillages plugin) {
		this.plugin = plugin;
		this.manager = plugin.getVillageManager();
		maxX = 2;
		maxY = 6;
		maxZ = 2;
		minX = -2;
		minY = -3;
		minZ = -2;
	}

	public Location getTurretMax(Location location) {
		return location.clone().add(maxX, maxY, maxZ);
	}

	public Location getTurretMin(Location location) {
		return location.clone().add(minX, minY, minZ);
	}

	public void createVillage(Village village) throws SQLException {
		this.plugin.getVillageManager().addVillage(village);
		for (User user : village.getMembers()) {
			DatabaseUserSerializer.serialize(user);
		}
		DatabaseVillageSerializer.serialize(village);
		plugin.getDebug().debug("Created village: " + village.getName());
	}

	public void attackOnVillage(Village village, int hearth, Player attacker) {
		Objects.requireNonNull(village);
		plugin.getLogManager().record(village, VillageLogType.VILLAGE_ATTACK, attacker, "lives", Math.max(0, village.getLives() - hearth));
		Title.Times times = Title.Times.times(Duration.ofMillis(20), Duration.ofSeconds(4), Duration.ofMillis(20));

		VillageMessage title;
		VillageMessage subtitle;
		VillageMessage message;

		ZSound.ENTITY_ENDER_DRAGON_HURT.play(attacker, 1f, 1f);

		if (village.getLives() > 1) {
			Duration duration = TimeUtils.duration(Settings.VILLAGE_DESTROY_PROTECTION.getString(), Duration.ofHours(12), true);

			duration = plugin.getDevelopmentManager().applyAttackProtection(village, duration);
			if (duration == null) {
				duration = Duration.ofHours(12);
				plugin.getRosaLogger().severe("Duration of village protect is wrong in config.yml using default 12 hours");
			}
			village.updateLives(lives -> lives - hearth);
			village.setProtection(Instant.now().plus(duration));

			String formattedDuration = plugin.getVillageMessages().formatDuration(duration);
			for (User user : village.getOnlineMembers()) {
				message = replaceWithM(village, plugin.getVillageMessages().text(Lang.VILLAGE_ATTACKED_MESSAGE))
						.with("attacker", attacker.getName())
						.with("time", formattedDuration);
				title = replaceWithM(village, plugin.getVillageMessages().text(Lang.VILLAGE_ATTACKED_TITLE))
						.with("attacker", attacker.getName())
						.with("time", formattedDuration);
				subtitle = replaceWithM(village, plugin.getVillageMessages().text(Lang.VILLAGE_ATTACKED_SUBTITLE))
						.with("attacker", attacker.getName())
						.with("time", formattedDuration);

				user.sendMessage(message.toText());

				Player player = Bukkit.getPlayer(user.getUUID());
				if (player == null) return;
				plugin.getVillageMessages().sendTitle(player, title.toText(), subtitle.toText(), times);

				ZSound.ENTITY_WITHER_DEATH.play(player, 1f, 2f);
			}
			plugin.getVillageRemoveManager().destroyVillage(village, true);
		} else {
			for (User user : village.getOnlineMembers()) {
				message = replaceWithM(village, plugin.getVillageMessages().text(Lang.VILLAGE_DESTROYED_MESSAGE))
						.with("attacker", attacker.getName());
				title = replaceWithM(village, plugin.getVillageMessages().text(Lang.VILLAGE_DESTROYED_TITLE))
						.with("attacker", attacker.getName());
				subtitle = replaceWithM(village, plugin.getVillageMessages().text(Lang.VILLAGE_DESTROYED_SUBTITLE))
						.with("attacker", attacker.getName());

				user.sendMessage(message.toText());

				Player player = Bukkit.getPlayer(user.getUUID());
				if (player == null) return;
				plugin.getVillageMessages().sendTitle(player, title.toText(), subtitle.toText(), times);

				ZSound.ENTITY_WITHER_DEATH.play(player, 1f, 1f);
			}
			plugin.getVillageRemoveManager().removeVillage(village, true);
		}
	}

	public boolean isBlacklisted(World world) {
		if (world == null) return true;
		List<String> worlds = Settings.VILLAGE_BLACKLISTED_WORLDS.getStringList();
		String worldName = world.getName();

		boolean isListed = worlds.stream()
				.anyMatch(name -> name.equalsIgnoreCase(worldName));

		return Settings.VILLAGE_BLACKLIST_AS_WHITELIST.getBoolean() != isListed;
	}

	@Nullable
	public Village getVillageAt(Location loc) {
		if (loc == null || loc.getWorld() == null) return null;
		for (Village village : manager.getVillagesView()) {
			if (village.getVillageAt(loc) != null) return village;
		}
		return null;
	}

	public boolean isVillageNearby(Location location, int radius) {
		double radiusSquared = (double) radius * radius;
		for (Village village : manager.getVillagesView()) {
			Location vLoc = village.getLocation().orElse(null);
			if (vLoc == null || vLoc.getWorld() == null) continue;
			if (!vLoc.getWorld().equals(location.getWorld())) continue;

			if (vLoc.distanceSquared(location) <= radiusSquared) {
				return true;
			}
		}
		return false;
	}

	public boolean isSpawnNearby(Location location, int radius) {
		Location vLoc = plugin.getTeleportManager().getSpawn().orElse(new Location(Bukkit.getWorlds().get(0), 0, 0, 0));
		if (vLoc.getWorld() == null) return false;
		if (!vLoc.getWorld().equals(location.getWorld())) return false;

		return vLoc.distanceSquared(location) + 40 <= (double) radius * radius;
	}

	public static String getLivesSymbol(int lives, boolean limited) {
		int maxLives = Settings.VILLAGE_MAX_LIVES.getInt();
		int shown = limited ? Math.min(lives, maxLives) : lives;

		String result = full.repeat(Math.max(0, shown));
		if (!limited) {
			return result;
		}
		result += empty.repeat(Math.max(0, maxLives - lives));
		return lives > maxLives ? result + "&a+" : result;
	}

	public static List<String> replaceWithList(Village village, List<String> strings) {
		List<String> list = new ArrayList<>(strings.size());
		for (String s : strings) {
			list.add(replaceWith(village, s));
		}
		return list;
	}

	public static VillageMessage replaceWithM(Village village, String string) {
		return replaceWithM(village, string, "");
	}

	public static VillageMessage replaceWithM(Village village, String string, String noVillage) {
		VillageMessage message = instance.getVillageMessages().raw(string);
		applyGeneralPlaceholders(message);
		applyVillagePlaceholders(message, village, noVillage);
		return message;
	}

	public static String replaceWith(Village village, String string) {
		return replaceWithM(village, string).toText();
	}

	public static VillageMessage replacePlayer(Player player, String message) {
		return applyPlayerPlaceholders(instance.getVillageMessages().raw(message), player);
	}

	private static void applyGeneralPlaceholders(VillageMessage message) {
		MessagePlaceholders placeholders = MessagePlaceholders.pairs(
				"max_lives", Settings.VILLAGE_MAX_LIVES.getInt(),
				"default_lives", Settings.VILLAGE_DEFAULT_LIVES.getInt(),
				"separator", instance.getVillageMessages().get(Lang.SEPARATOR).toText()
		);
		message.with(placeholders);
	}

	private static void applyVillagePlaceholders(VillageMessage message, @Nullable Village village, String noVillage) {
		if (village == null) {
			for (String placeholder : VILLAGE_PLACEHOLDERS) {
				message.with(placeholder, noVillage);
			}
			return;
		}
		message.with(instance.getVillageMessages().villagePlaceholders(village));
	}

	private static VillageMessage applyPlayerPlaceholders(VillageMessage message, Player player) {
		return message.with(instance.getVillageMessages().playerPlaceholders(player));
	}

	public static VillageMessage replaceWith(Player player, Village village, Lang lang) {
		return replaceWith(player, village, instance.getVillageMessages().get(lang).toText());
	}

	public static VillageMessage replaceWith(Player player, Village village, String message) {
		String noVillage = replacePlayer(player, instance.getScoreboardHandler().scoreboardNoVillage()).toText();
		return applyPlayerPlaceholders(replaceWithM(village, message, noVillage), player);
	}

	public static ValidTag validate(String tag, int maxLength) {
		if (tag == null || tag.isEmpty())
			return ValidTag.EMPTY;

		if (tag.contains(" "))
			return ValidTag.HAS_SPACES;

		if (maxLength > 0 && tag.length() > maxLength)
			return ValidTag.TOO_LONG;

		if (!tag.matches("^[a-zA-Z0-9_]+$"))
			return ValidTag.INVALID_CHARACTERS;

		boolean occupied = AdvancedVillages.getInstance().getVillageManager().tagExists(tag);
		if (occupied)
			return ValidTag.OCCUPIED;
		return ValidTag.VALID;
	}

	public enum ValidTag {
		VALID, EMPTY, HAS_SPACES, TOO_LONG, INVALID_CHARACTERS, OCCUPIED
	}
}