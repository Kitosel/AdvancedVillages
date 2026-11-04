package pl.kiosel.villages.config;

import pl.kiosel.rosacore.config.setting.SettingKey;
import pl.kiosel.rosacore.config.setting.SettingsSchema;
import pl.kiosel.rosacore.hook.RosaHook;
import pl.kiosel.rosacore.hook.economy.EconomyManager;
import pl.kiosel.villages.AdvancedVillages;

import java.util.Arrays;
import java.util.List;

public class Settings {

	static final AdvancedVillages plugin = AdvancedVillages.getPlugin(AdvancedVillages.class);

	private static final EconomyManager ECONOMY_REGISTRY = plugin.getHookManager().getEconomy();
	
	public static final SettingKey<String> ECONOMY_PLUGIN = SettingKey.string("settings.economy", ECONOMY_REGISTRY.getActiveHook().map(RosaHook::getName).orElse("Vault")).build();
	public static final SettingKey<Boolean> WORLDEDIT = SettingKey.booleanValue("settings.use-worldedit", false).build();
	public static final SettingKey<String> LANGUAGE_MODE = SettingKey.string("settings.language", "en_US").build();
	public static final SettingKey<String> TIME_ZONE = SettingKey.string("settings.time-zone", "Europe/Warsaw").build();
	public static final SettingKey<Boolean> UPDATE_CHECKER = SettingKey.booleanValue("settings.update-checker", true).build();

	public static final SettingKey<Boolean> ADDONS_ANTYLOGOUT_ENABLE = SettingKey.booleanValue("addons.antylogout", true).build();
	public static final SettingKey<Boolean> ADDONS_SCOREBOARD_ENABLE = SettingKey.booleanValue("addons.scoreboard", true).build();
	public static final SettingKey<Boolean> ADDONS_TABLIST_ENABLE = SettingKey.booleanValue("addons.tablist", true).build();
	public static final SettingKey<Boolean> ADDONS_SPAWN_ENABLE = SettingKey.booleanValue("addons.spawn", true).build();

	public static final SettingKey<Boolean> TELEPORT_CANCEL_ON_MOVE = SettingKey.booleanValue("teleport.cancel-on-move", true).build();
	public static final SettingKey<String> TELEPORT_BETWEEN_COOLDOWN = SettingKey.string("teleport.between-cooldown", "60s").build();
	public static final SettingKey<String> TELEPORT_COOLDOWN = SettingKey.string("teleport.cooldown", "5s").build();

	public static final SettingKey<Boolean> CHAT_FORMAT_ENABLED = SettingKey.booleanValue("chat.enabled", false).build();
	public static final SettingKey<String> CHAT_FORMAT_VILLAGE = SettingKey.string("chat.format", "&7[&c%village_tag%&7] &r%player%&7: &r%message%").build();
	public static final SettingKey<String> CHAT_FORMAT_NO_VILLAGE = SettingKey.string("chat.format-novillage", "%player%&7: &r%message%").build();

	public static final SettingKey<Integer> VILLAGE_MINIMAL_DISTANCE = SettingKey.integer("village.village-minimal-distance", 300).build();
	public static final SettingKey<Integer> VILLAGE_SPAWN_MINIMAL_DISTANCE = SettingKey.integer("village.spawn-minimal-distance", 1000).build();
	public static final SettingKey<Integer> VILLAGE_MAX_MEMBERS = SettingKey.integer("village.max-members", 7).build();
	public static final SettingKey<Integer> VILLAGE_MAX_TAG_LENGTH = SettingKey.integer("village.tag-max-length", 5).build();
	public static final SettingKey<String> VILLAGE_DESTROY_PROTECTION = SettingKey.string("village.destroy-protection", "12h").build();
	public static final SettingKey<Integer> VILLAGE_DEFAULT_LIVES = SettingKey.integer("village.default-lives", 3).build();
	public static final SettingKey<Integer> VILLAGE_MAX_LIVES = SettingKey.integer("village.max-lives", 3).build();
	public static final SettingKey<Boolean> VILLAGE_REMOVE_BEACONS = SettingKey.booleanValue("village.remove-beacons", true).build();
	public static final SettingKey<String> VILLAGE_INVITE_EXPIRE = SettingKey.string("village.invite-expire", "30").build();
	public static final SettingKey<Boolean> VILLAGE_UPGRADE_ECO = SettingKey.booleanValue("village.upgrade.eco", true).build();
	public static final SettingKey<Boolean> VILLAGE_UPGRADE_XP = SettingKey.booleanValue("village.upgrade.xp", false).build();
	public static final SettingKey<Boolean> VILLAGE_UPGRADE_ITEMS = SettingKey.booleanValue("village.upgrade.items", true).build();
	public static final SettingKey<Boolean> VILLAGE_UPGRADE_NO_TAG = SettingKey.booleanValue("village.upgrade-without-tag", false).build();
	public static final SettingKey<Boolean> VILLAGE_BLACKLIST_AS_WHITELIST = SettingKey.booleanValue("village.blacklist-as-whitelist", false).build();
	public static final SettingKey<List<String>> VILLAGE_BLACKLISTED_WORLDS = SettingKey.stringList("village.blacklisted-worlds",
			Arrays.asList("world_nether", "world_the_end", "world1", "world2")).build();
	public static final SettingKey<Boolean> VILLAGE_ATTACK_WHEN_OFFLINE = SettingKey.booleanValue("village.attack-when-offline", false).build();

	public static final SettingKey<Double> EFFECTS_REGENERATION_COST = SettingKey.number("village.effects.regeneration.cost", 125).build();
	public static final SettingKey<Integer> EFFECTS_REGENERATION_AMPLIFIER = SettingKey.integer("village.effects.regeneration.amplifier", 1).build();
	public static final SettingKey<Double> EFFECTS_SPEED_COST = SettingKey.number("village.effects.speed.cost", 225).build();
	public static final SettingKey<Integer> EFFECTS_SPEED_AMPLIFIER = SettingKey.integer("village.effects.speed.amplifier", 1).build();
	public static final SettingKey<Double> EFFECTS_JUMP_BOOST_COST = SettingKey.number("village.effects.jump-boost.cost", 350).build();
	public static final SettingKey<Integer> EFFECTS_JUMP_BOOST_AMPLIFIER = SettingKey.integer("village.effects.jump-boost.amplifier", 1).build();
	public static final SettingKey<Double> EFFECTS_HASTE_COST = SettingKey.number("village.effects.haste.cost", 500).build();
	public static final SettingKey<Integer> EFFECTS_HASTE_AMPLIFIER = SettingKey.integer("village.effects.haste.amplifier", 2).build();

	public static final SettingKey<Boolean> FIRST_STEPS = SettingKey.booleanValue("first-steps-completed", false).build();

	public static SettingsSchema SCHEMA = SettingsSchema.builder()
			.addAll(
					ECONOMY_PLUGIN, WORLDEDIT, LANGUAGE_MODE,
					TIME_ZONE, UPDATE_CHECKER, FIRST_STEPS,

					ADDONS_ANTYLOGOUT_ENABLE, ADDONS_SCOREBOARD_ENABLE,
					ADDONS_TABLIST_ENABLE, ADDONS_SPAWN_ENABLE,

					TELEPORT_CANCEL_ON_MOVE, TELEPORT_BETWEEN_COOLDOWN,
					TELEPORT_COOLDOWN,

					CHAT_FORMAT_ENABLED, CHAT_FORMAT_VILLAGE, CHAT_FORMAT_NO_VILLAGE,

					VILLAGE_MINIMAL_DISTANCE,
					VILLAGE_SPAWN_MINIMAL_DISTANCE,
					VILLAGE_MAX_MEMBERS,
					VILLAGE_MAX_TAG_LENGTH,
					VILLAGE_DESTROY_PROTECTION,
					VILLAGE_DEFAULT_LIVES,
					VILLAGE_MAX_LIVES,
					VILLAGE_REMOVE_BEACONS,
					VILLAGE_INVITE_EXPIRE,
					VILLAGE_UPGRADE_ECO,
					VILLAGE_UPGRADE_XP,
					VILLAGE_UPGRADE_ITEMS,
					VILLAGE_UPGRADE_NO_TAG,
					VILLAGE_BLACKLIST_AS_WHITELIST,
					VILLAGE_BLACKLISTED_WORLDS,
					VILLAGE_ATTACK_WHEN_OFFLINE,

					EFFECTS_REGENERATION_COST,
					EFFECTS_REGENERATION_AMPLIFIER,
					EFFECTS_SPEED_COST,
					EFFECTS_SPEED_AMPLIFIER,
					EFFECTS_JUMP_BOOST_COST,
					EFFECTS_JUMP_BOOST_AMPLIFIER,
					EFFECTS_HASTE_COST,
					EFFECTS_HASTE_AMPLIFIER
			).build();
}
