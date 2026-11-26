package pl.kiosel.villages.config;

import pl.kiosel.rosacore.config.setting.SettingKey;
import pl.kiosel.rosacore.config.setting.SettingsSchema;
import pl.kiosel.rosacore.hook.RosaHook;
import pl.kiosel.rosacore.hook.economy.EconomyManager;
import pl.kiosel.villages.AdvancedVillages;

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

	public static final SettingKey<Boolean> FIRST_STEPS = SettingKey.booleanValue("first-steps-completed", false).build();

	public static SettingsSchema SCHEMA = SettingsSchema.builder()
			.addAll(
					ECONOMY_PLUGIN, WORLDEDIT, LANGUAGE_MODE,
					TIME_ZONE, UPDATE_CHECKER, FIRST_STEPS,

					ADDONS_ANTYLOGOUT_ENABLE, ADDONS_SCOREBOARD_ENABLE,
					ADDONS_TABLIST_ENABLE, ADDONS_SPAWN_ENABLE,

					TELEPORT_CANCEL_ON_MOVE, TELEPORT_BETWEEN_COOLDOWN,
					TELEPORT_COOLDOWN,

					CHAT_FORMAT_ENABLED, CHAT_FORMAT_VILLAGE, CHAT_FORMAT_NO_VILLAGE
			).build();
}
