package pl.kiosel.villages.config;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import pl.kiosel.rosacore.dependencies.adventure.adventure.title.Title;
import pl.kiosel.rosacore.message.MessagePlaceholders;
import pl.kiosel.rosacore.utils.TimeUtils;
import pl.kiosel.villages.AdvancedVillages;
import pl.kiosel.villages.config.gui.GUIS;
import pl.kiosel.villages.data.outpost.Outpost;
import pl.kiosel.villages.data.village.Village;
import pl.kiosel.villages.manager.VillageUtils;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public final class VillageMessages {

	private final AdvancedVillages plugin;

	public VillageMessages(AdvancedVillages plugin) {
		this.plugin = plugin;
	}

	public VillageMessage get(Lang key) {
		Objects.requireNonNull(key, "Message key cannot be null");
		return this.get(key.getPath());
	}

	public VillageMessage get(String path) {
		return new VillageMessage(this.plugin, this.plugin.getLocale().message(path));
	}

	public VillageMessage raw(String text) {
		return new VillageMessage(this.plugin, this.plugin.getLocale().literal(text));
	}

	public VillageMessage format(Lang key, Object... placeholders) {
		return this.format(key.getPath(), placeholders);
	}

	public VillageMessage format(String path, Object... placeholders) {
		if (placeholders.length % 2 != 0) {
			throw new IllegalArgumentException("Placeholders must be provided as name/value pairs");
		}

		VillageMessage message = this.get(path);
		for (int index = 0; index < placeholders.length; index += 2) {
			Object replacement = placeholders[index + 1];
			message.with(
					String.valueOf(placeholders[index]),
					replacement == null ? "" : String.valueOf(replacement)
			);
		}
		return message;
	}

	public String text(Lang key, Object... placeholders) {
		return this.format(key, placeholders).toText();
	}

	public String textOrDefault(Lang key, String defaultValue, Object... placeholders) {
		return this.textOrDefault(key.getPath(), defaultValue, placeholders);
	}

	public String textOrDefault(String path, String defaultValue, Object... placeholders) {
		return new VillageMessage(this.plugin,
				this.plugin.getLocale().message(path, defaultValue).withPairs(placeholders)).toText();
	}

	public String formatDuration(Duration duration) {
		return TimeUtils.formatTime(duration, (division, amount) -> {
			String path = "general.time." + division.name().toLowerCase(Locale.ROOT)
					+ "." + division.getFormType(amount).getKey();
			String unit = this.textOrDefault(path, division.getForm(amount));
			return amount + " " + unit;
		});
	}

	public void sendTitle(Player player, Lang title, Lang subtitle, Title.Times times) {
		sendTitle(player, get(title).toText(), get(subtitle).toText(), times);
	}

	public void sendTitle(Player player, String title, String subtitle, Title.Times times) {
		this.plugin.getMessenger().title(player, title, subtitle,
				toTicks(times.fadeIn()), toTicks(times.stay()), toTicks(times.fadeOut()));
	}

	public String prefixedText(Lang key, Object... placeholders) {
		return this.format(key, placeholders).getPrefixedMessage();
	}

	public void send(Player sender, Lang key, Object... placeholders) {
		this.format(key, placeholders).with(playerPlaceholders(sender)).sendMessage(sender);
	}

	public void sendPrefixed(Player sender, Lang key, Object... placeholders) {
		this.format(key, placeholders).with(playerPlaceholders(sender)).sendPrefixed(sender);
	}

	public MessagePlaceholders villagePlaceholders(Village village) {
		if (village == null) return MessagePlaceholders.of("null", "null");
		String noTag = textOrDefault(Lang.TAG_NO, "&c-");
		String on = textOrDefault(Lang.ON, "&aON");
		String off = textOrDefault(Lang.OFF, "&cOFF");
		String attack = textOrDefault(Lang.VILLAGE_CAN_ATTACK, "");
		String noattack = textOrDefault(Lang.VILLAGE_CANT_ATTACK, "");
		int lives = village.getLives();

		return MessagePlaceholders.pairs(
				"village_level", village.getLevel().getLevel(),
				"village_next_level", village.getLevel().getLevel() + 1,
				"village_cost", village.getLevel().getCostEconomy(),
				"village_teleport", village.tpToString(),
				"village_name", village.getName(),
				"village_owner", village.getOwner().getName(),
				"village_bank", village.getBank(),
				"village_can_be_attacked", village.canBeAttacked() ? attack : noattack,
				"village_life", lives,
				"village_lives", lives,
				"village_life_as_symbol", VillageUtils.getLivesSymbol(village.getLives(), true),
				"village_size", village.getLevel().getSize(),
				"village_tag", village.isTag() ? village.getTag() : noTag,
				"village_pvp", village.isPvp() ? on : off,
				"village_tnt", village.isTnt() ? on : off,
				"village_animations", village.isAnimationsEnabled() ? on : off,
				"village_allies", plugin.getDiplomacyManager().getAllies(village).size(),
				"village_wars", plugin.getDiplomacyManager().countCurrentWars(village),
				"istagset", village.isTag()
						? plugin.getGuiSettings().text(GUIS.VILLAGE,"settings.tag.tag_set", "&7Set")
						: plugin.getGuiSettings().text(GUIS.VILLAGE,"settings.tag.tag_not_set", "&7Click to set")
		);
	}

	public MessagePlaceholders outpostPlaceholders(Outpost outpost) {
		if (outpost == null) return MessagePlaceholders.of("null", "null");

		return MessagePlaceholders.pairs(
				"outpost_name", outpost.getName(),
				"outpost_level", outpost.getLevel().getLevel(),
				"outpost_id", outpost.getID()
		);
	}

	public MessagePlaceholders playerPlaceholders(OfflinePlayer player) {
		String lastOnline = TimeUtils.getStringDate(player.getLastPlayed());
		String nowOnline = get(Lang.PLAYER_ONLINE).toString();
		String balance = "";
		if (plugin.getEconomy() != null) {
			balance = String.valueOf(plugin.getEconomy().getBalance(player));
		}
		MessagePlaceholders placeholders = MessagePlaceholders.pairs(
				"player", player.getName(),
				"player_name", player.getName(),
				"player_uuid", player.getUniqueId().toString(),
				"player_last_online", player.isOnline() ? nowOnline : lastOnline,
				"player_online", player.isOnline(),
				"player_money", balance,
				"player_balance", balance
		);
		if (player instanceof Player player2) {
			placeholders
					.with("player_displayname", player2.getDisplayName())
					.with("player_ping", player2.getPing())
					.with("player_world", player2.getWorld().getName())
					.with("player_health", player2.getHealth())
					.with("player_gamemode", player2.getGameMode().name());
		}
		return placeholders;
	}

	public MessagePlaceholders generalPlaceholders() {
		return MessagePlaceholders.pairs(
				"max_lives", VillageSettings.VILLAGE_MAX_LIVES.getInt(),
				"default_lives", VillageSettings.VILLAGE_DEFAULT_LIVES.getInt(),
				"separator", get(Lang.SEPARATOR).toText()
		);
	}

	// TODO make some server placeholders and add to somethinh,
	//  replace tablist/scoreboard placeholders for this placeholders?
	public MessagePlaceholders serverPlaceholders() {
		return MessagePlaceholders.pairs(
				"server_name", Bukkit.getServer().getName(),
				"server_version", Bukkit.getServer().getVersion(),
				"server_ip", Bukkit.getIp(),
				"server_port", String.valueOf(Bukkit.getServer().getPort()),
				"server_online_players", String.valueOf(Bukkit.getOnlinePlayers().size()),
				"server_max_players", String.valueOf(Bukkit.getMaxPlayers())
		);
	}

	public boolean reload(String language) {
		try {
			this.plugin.setLocale(language, "en_US");
			List<String> missing = this.getMissingKeys();
			if (!missing.isEmpty()) {
				this.plugin.getRosaLogger().warning("Language '" + language
						+ "' is missing message keys: " + String.join(", ", missing));
			}
			return true;
		} catch (RuntimeException exception) {
			this.plugin.getRosaLogger().warning("Could not load language '" + language + "': " + exception.getMessage());
			return false;
		}
	}

	public List<String> getMissingKeys() {
		return Arrays.stream(Lang.values())
				.filter(key -> key.getPath().equals(this.get(key).toText()))
				.map(Lang::getPath)
				.toList();
	}

	private int toTicks(Duration duration) {
		return Math.toIntExact(Math.max(0L, duration.toMillis() / 50L));
	}
}
