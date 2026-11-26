package pl.kiosel.villages.config;

import pl.kiosel.rosacore.config.setting.SettingKey;
import pl.kiosel.rosacore.config.setting.SettingsSchema;

import java.util.Arrays;
import java.util.List;

public class VillageSettings {

	public static final SettingKey<Integer> VILLAGE_MINIMAL_DISTANCE = SettingKey.integer("village-minimal-distance", 300).build();
	public static final SettingKey<Integer> VILLAGE_SPAWN_MINIMAL_DISTANCE = SettingKey.integer("spawn-minimal-distance", 1000).build();
	public static final SettingKey<Integer> VILLAGE_MAX_MEMBERS = SettingKey.integer("max-members", 7).build();
	public static final SettingKey<Integer> VILLAGE_MAX_TAG_LENGTH = SettingKey.integer("tag-max-length", 5).build();
	public static final SettingKey<String> VILLAGE_DESTROY_PROTECTION = SettingKey.string("destroy-protection", "12h").build();
	public static final SettingKey<Integer> VILLAGE_DEFAULT_LIVES = SettingKey.integer("default-lives", 3).build();
	public static final SettingKey<Integer> VILLAGE_MAX_LIVES = SettingKey.integer("max-lives", 3).build();
	public static final SettingKey<Boolean> VILLAGE_REMOVE_BEACONS = SettingKey.booleanValue("remove-beacons", true).build();
	public static final SettingKey<String> VILLAGE_INVITE_EXPIRE = SettingKey.string("invite-expire", "30").build();
	public static final SettingKey<Boolean> VILLAGE_CLEAR_AREA = SettingKey.booleanValue("clear-build-area", true).build();
	public static final SettingKey<Boolean> VILLAGE_UPGRADE_ECO = SettingKey.booleanValue("upgrade.eco", true).build();
	public static final SettingKey<Boolean> VILLAGE_UPGRADE_XP = SettingKey.booleanValue("upgrade.xp", false).build();
	public static final SettingKey<Boolean> VILLAGE_UPGRADE_ITEMS = SettingKey.booleanValue("upgrade.items", true).build();
	public static final SettingKey<Boolean> VILLAGE_UPGRADE_NO_TAG = SettingKey.booleanValue("upgrade-without-tag", false).build();
	public static final SettingKey<Boolean> VILLAGE_BLACKLIST_AS_WHITELIST = SettingKey.booleanValue("blacklist-as-whitelist", false).build();
	public static final SettingKey<List<String>> VILLAGE_BLACKLISTED_WORLDS = SettingKey.stringList("blacklisted-worlds",
			Arrays.asList("world_nether", "world_the_end", "world1", "world2")).build();
	public static final SettingKey<Boolean> VILLAGE_ATTACK_WHEN_OFFLINE = SettingKey.booleanValue("attack-when-offline", false).build();

	public static final SettingKey<Double> EFFECTS_REGENERATION_COST = SettingKey.number("effects.regeneration.cost", 125).build();
	public static final SettingKey<Integer> EFFECTS_REGENERATION_AMPLIFIER = SettingKey.integer("effects.regeneration.amplifier", 1).build();
	public static final SettingKey<Double> EFFECTS_SPEED_COST = SettingKey.number("effects.speed.cost", 225).build();
	public static final SettingKey<Integer> EFFECTS_SPEED_AMPLIFIER = SettingKey.integer("effects.speed.amplifier", 1).build();
	public static final SettingKey<Double> EFFECTS_JUMP_BOOST_COST = SettingKey.number("effects.jump-boost.cost", 350).build();
	public static final SettingKey<Integer> EFFECTS_JUMP_BOOST_AMPLIFIER = SettingKey.integer("effects.jump-boost.amplifier", 1).build();
	public static final SettingKey<Double> EFFECTS_HASTE_COST = SettingKey.number("effects.haste.cost", 500).build();
	public static final SettingKey<Integer> EFFECTS_HASTE_AMPLIFIER = SettingKey.integer("effects.haste.amplifier", 2).build();

	public static SettingsSchema SCHEMA = SettingsSchema.builder()
			.addAll(
					VILLAGE_MINIMAL_DISTANCE,
					VILLAGE_SPAWN_MINIMAL_DISTANCE,
					VILLAGE_MAX_MEMBERS,
					VILLAGE_MAX_TAG_LENGTH,
					VILLAGE_DESTROY_PROTECTION,
					VILLAGE_DEFAULT_LIVES,
					VILLAGE_MAX_LIVES,
					VILLAGE_REMOVE_BEACONS,
					VILLAGE_INVITE_EXPIRE,
					VILLAGE_CLEAR_AREA,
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
