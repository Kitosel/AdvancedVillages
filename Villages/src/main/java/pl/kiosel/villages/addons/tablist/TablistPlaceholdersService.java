package pl.kiosel.villages.addons.tablist;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import pl.kiosel.rosacore.utils.NumberRange;
import pl.kiosel.rosacore.utils.NumberUtils;
import pl.kiosel.rosacore.utils.TimeUtils;
import pl.kiosel.rosacore.utils.format.Formater;
import pl.kiosel.rosacore.utils.format.RangeFormatting;
import pl.kiosel.villages.AdvancedVillages;
import pl.kiosel.villages.config.Lang;
import pl.kiosel.villages.config.Settings;
import pl.kiosel.villages.data.rank.DefaultTops;
import pl.kiosel.villages.data.rank.RankPlaceholdersService;
import pl.kiosel.villages.data.user.User;
import pl.kiosel.villages.data.user.UserRank;
import pl.kiosel.villages.data.village.Village;
import pl.kiosel.villages.data.village.VillageRank;
import pl.kiosel.villages.data.village.VillageRegion;
import pl.kiosel.villages.manager.VillageUtils;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public final class TablistPlaceholdersService {

	private static final Pattern PLACEHOLDER = Pattern.compile("%([A-Za-z][A-Za-z0-9_-]*)%");
	private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");

	private final AdvancedVillages plugin;
	private final RankPlaceholdersService rankPlaceholders;

	public TablistPlaceholdersService(AdvancedVillages plugin, RankPlaceholdersService rankPlaceholders) {
		this.plugin = plugin;
		this.rankPlaceholders = rankPlaceholders;
	}

	public String format(String text, User user, Player player) {
		if (text == null || text.isEmpty()) {
			return "";
		}

		String rankedText = this.rankPlaceholders.format(text, user);
		Matcher matcher = PLACEHOLDER.matcher(rankedText);
		StringBuilder result = new StringBuilder(rankedText.length());
		Map<String, String> cache = new HashMap<>();
		ZonedDateTime now = ZonedDateTime.now(configuredZoneId());
		Village village = user.getVillage().orElse(null);

		while (matcher.find()) {
			String key = matcher.group(1).toLowerCase(Locale.ROOT);
			String replacement = cache.computeIfAbsent(key, ignored -> this.resolve(key, user, player, village, now));
			matcher.appendReplacement(result, Matcher.quoteReplacement(replacement == null ? matcher.group() : replacement));
		}
		matcher.appendTail(result);
		return result.toString();
	}

	private String resolve(String key, User user, Player player, Village village, ZonedDateTime now) {
		if (key.startsWith("server_")) {
			return resolveServer(key.substring("server_".length()), player);
		}
		if (key.startsWith("player_")) {
			return resolvePlayer(key.substring("player_".length()), user, player);
		}
		if (key.startsWith("village_")) {
			return resolveVillage(key.substring("village_".length()), village);
		}
		if (key.startsWith("time_")) {
			return resolveTime(key.substring("time_".length()), now);
		}
		return null;
	}

	private String resolveServer(String key, Player player) {
        return switch (key) {
            case "tps" -> NumberUtils.formatTps(this.plugin.getNMS().getNmsServer().getTpsInLastMinute());
            case "player_count" -> Integer.toString(Bukkit.getOnlinePlayers().size());
            case "village_count" -> Integer.toString(this.plugin.getVillageManager().countVillage());
            case "online" -> Long.toString(Bukkit.getOnlinePlayers().stream().filter(player::canSee).count());
            default -> null;
        };
	}

	private String resolvePlayer(String key, User user, Player player) {
		UserRank rank = user.getRank();
        return switch (key) {
            case "name" -> player.getName();
            case "display_name" -> player.getDisplayName();
            case "ping" -> Integer.toString(player.getPing());
            case "ping_format" -> formatRange(player.getPing(), TablistFormat.pingFormat, "PING");
            case "health" -> formatNumber(player.getHealth());
            case "address" -> Objects.toString(player.getAddress(), "");
            case "level" -> Integer.toString(player.getLevel());
            case "experience" -> formatNumber(player.getExp());
            case "world" -> player.getWorld().getName();
            case "worldguard_region" -> worldGuardRegions(player).stream().findFirst().orElse(TablistFormat.noValue);
            case "worldguard_regions" -> {
                List<String> regions = worldGuardRegions(player);
                yield regions.isEmpty() ? TablistFormat.noValue : String.join(", ", regions);
            }
            case "balance" -> this.plugin.getHookManager().getEconomy().getActiveHook().isPresent()
                    ? String.format(Locale.US, "%.2f", this.plugin.getEconomy().getBalance(player))
                    : "";
            case "has_village" -> Boolean.toString(user.hasVillage());
            case "specialization" -> user.getSpecialization()
                    .map(this.plugin.getSpecializationManager()::getDisplayName)
                    .orElse(TablistFormat.noValue);
            case "role" -> user.hasVillage()
                    ? this.plugin.getRoleManager().getRole(user).getName()
                    : TablistFormat.noValue;
            case "position" -> Integer.toString(rank.getPosition(DefaultTops.USER_POINTS_TOP));
            case "points" -> Integer.toString(rank.getPoints());
            case "points_format" -> formatRange(rank.getPoints(), TablistFormat.pointsFormat, "POINTS");
            case "kills" -> Integer.toString(rank.getKills());
            case "deaths" -> Integer.toString(rank.getDeaths());
            case "assists" -> Integer.toString(rank.getAssists());
            case "kdr" -> formatNumber(rank.getKDR());
            case "kda" -> formatNumber(rank.getKDA());
            default -> null;
        };
	}

	private String resolveTime(String key, ZonedDateTime now) {
		Locale language = languageLocale();
		switch (key) {
			case "hour":
				return twoDigits(now.getHour());
			case "minute":
				return twoDigits(now.getMinute());
			case "second":
				return twoDigits(now.getSecond());
			case "day_of_week":
				return now.getDayOfWeek().getDisplayName(TextStyle.FULL, language);
			case "day_of_month":
				return twoDigits(now.getDayOfMonth());
			case "month":
				return now.getMonth().getDisplayName(TextStyle.FULL, language);
			case "month_number":
				return twoDigits(now.getMonthValue());
			case "year":
				return Integer.toString(now.getYear());
			default:
				return null;
		}
	}

	private String resolveVillage(String key, Village village) {
		if (village == null) {
			return villageFallback(key);
		}

		VillageRank rank = village.getRank();
		switch (key) {
			case "name":
				return village.getName();
			case "tag":
				return village.getTag();
			case "owner":
				return village.getOwner().getName();
			case "level":
				return village.getLevel() == null ? "0" : Integer.toString(village.getLevel().getLevel());
			case "members":
				return village.getMembers().stream()
						.map(member -> member.isOnline() ? "&a" + member.getName() + "&r" : member.getName())
						.collect(Collectors.joining(", "));
			case "members_online":
				return Integer.toString(village.getOnlineMembers().size());
			case "members_all":
				return Integer.toString(village.getMembers().size());
			case "allies":
				return Integer.toString(this.plugin.getDiplomacyManager().getAllies(village).size());
			case "allies_tag":
				return this.plugin.getDiplomacyManager().getAlliesTags(village);
			case "wars":
				return Integer.toString(this.plugin.getDiplomacyManager().countCurrentWars(village));
			case "region_size":
				return village.getRegion().map(VillageRegion::getSize).map(String::valueOf).orElse(TablistFormat.noValue);
			case "upkeep_cost":
				return this.plugin.getUpkeepManager().isEnabled()
						? Integer.toString(this.plugin.getUpkeepManager().calculateCost(village)) : "0";
			case "upkeep_time":
				return this.plugin.getUpkeepManager().isEnabled()
						? this.plugin.getVillageMessages().formatDuration(this.plugin.getUpkeepManager().getRemaining(village))
						: TablistFormat.noValue;
			case "upkeep_missed":
				return this.plugin.getUpkeepManager().isEnabled()
						? Integer.toString(this.plugin.getUpkeepManager().getMissedPayments(village)) : "0";
			case "pvp":
				String pvpOn = plugin.getVillageMessages().textOrDefault(Lang.ON, "&aON");
				String pvpOff = plugin.getVillageMessages().textOrDefault(Lang.OFF, "&cOFF");
				return village.hasPvPEnabled() ? pvpOn : pvpOff;
			case "protection":
				return formatProtection(village.getProtection(), false);
			case "protection_time":
				return formatProtection(village.getProtection(), true);
			case "lives":
				return Integer.toString(village.getLives());
			case "lives_symbol":
				return VillageUtils.getLivesSymbol(village.getLives(), true);
			case "lives_symbol_all":
				return VillageUtils.getLivesSymbol(village.getLives(), false);
			case "position":
				return this.plugin.getVillageRankManager().isRankedVillage(village)
						? Integer.toString(rank.getPosition(DefaultTops.VILLAGE_AVG_POINTS_TOP))
						: TablistFormat.noValue;
			case "points":
				return Integer.toString(rank.getPoints());
			case "avg_points":
				return Integer.toString(rank.getAveragePoints());
			case "points_format":
				return formatRange(rank.getAveragePoints(), TablistFormat.pointsFormat, "POINTS");
			case "kills":
				return Integer.toString(rank.getKills());
			case "avg_kills":
				return Integer.toString(rank.getAverageKills());
			case "deaths":
				return Integer.toString(rank.getDeaths());
			case "avg_deaths":
				return Integer.toString(rank.getAverageDeaths());
			case "assists":
				return Integer.toString(rank.getAssists());
			case "avg_assists":
				return Integer.toString(rank.getAverageAssists());
			case "kdr":
				return formatNumber(rank.getKDR());
			case "avg_kdr":
				return formatNumber(rank.getAverageKDR());
			case "kda":
				return formatNumber(rank.getKDA());
			case "avg_kda":
				return formatNumber(rank.getAverageKDA());
			default:
				return null;
		}
	}

	private static String villageFallback(String key) {
		switch (key) {
			case "members-online":
			case "members_all":
			case "allies":
			case "wars":
			case "lives":
			case "points":
			case "avg_points":
			case "kills":
			case "avg_kills":
			case "deaths":
			case "avg_deaths":
			case "assists":
			case "avg-assists":
			case "kdr":
			case "avg_kdr":
			case "kda":
			case "avg_kda":
			case "pvp":
			case "upkeep_cost":
			case "upkeep_missed":
				return "0";
			default:
				return TablistFormat.noValue;
		}
	}

	private static String formatRange(Number value, List<RangeFormatting> ranges, String placeholder) {
		String format = NumberRange.inRangeToString(value, ranges);
		return Formater.format(format, "%" + placeholder + "%", value);
	}

	private List<String> worldGuardRegions(Player player) {
		if (!this.plugin.getHookManager().getWorldGuard().isEnabled()) {
			return List.of();
		}
		List<String> names = this.plugin.getHookManager().getWorldGuard().getRegionNames(player.getLocation());
		return names == null ? List.of() : names;
	}

	private String formatProtection(Instant protection, boolean remainingTime) {
		if (protection == null || !protection.isAfter(Instant.now())) {
			return TablistFormat.noValue;
		}
		return remainingTime
				? this.plugin.getVillageMessages().formatDuration(Duration.between(Instant.now(), protection))
				: DATE_FORMAT.withZone(configuredZoneId()).format(protection);
	}

	private static String twoDigits(int value) {
		return value < 10 ? "0" + value : Integer.toString(value);
	}

	private static Locale languageLocale() {
		String language = Settings.LANGUAGE_MODE.getString();
		return Locale.forLanguageTag(language == null ? "en-US" : language.replace('_', '-'));
	}

	private static ZoneId configuredZoneId() {
		return TimeUtils.readZoneId(Settings.TIME_ZONE.getString());
	}

	private static String formatNumber(Number value) {
		return NumberUtils.formatNumber(value, 2);
	}
}
