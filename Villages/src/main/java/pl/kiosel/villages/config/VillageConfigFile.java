package pl.kiosel.villages.config;

import lombok.Getter;

public enum VillageConfigFile {

	CONFIG("config.yml"),
	DATABASE("database.yml", false),
	LEVELS("levels.yml"),
	COMMANDS("command.yml"),

	BUILD_EDITOR("addons/build-editor.yml"),
	SPAWN("addons/spawn.yml"),
	COMBAT("addons/antilogout.yml"),
	TABLIST("addons/tablist.yml"),
	SCOREBOARD("addons/scoreboard.yml"),

	GUI_COMMON("guis/common.yml"),
	GUI_SETTINGS("guis/settings.yml"),
	GUI_VILLAGE("guis/village.yml"),
	GUI_OUTPOST("guis/outpost.yml", true,true),

	VILLAGE("village/village.yml"),
	ANIMATIONS("village/animation.yml"),
	SPECIALIZATION("village/specializations.yml"),
	QUESTS("village/quests.yml"),
	LOGS("village/logs.yml"),
	DEVELOPMENT("village/development.yml"),
	OUTPOSTS("village/outposts.yml", true, true);

	@Getter private final String path;
	@Getter private final boolean editable;
	@Getter private final boolean developerOnly;

	VillageConfigFile(String path) {
		this(path, true);
	}

	VillageConfigFile(String path, boolean editable) {
		this(path, editable,false);
	}

	VillageConfigFile(String path, boolean editable, boolean developerOnly) {
		this.path = path;
		this.developerOnly = developerOnly;
		this.editable = editable;
	}
}
