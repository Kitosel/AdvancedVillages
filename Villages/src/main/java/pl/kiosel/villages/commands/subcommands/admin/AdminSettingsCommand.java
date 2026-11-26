package pl.kiosel.villages.commands.subcommands.admin;

import org.bukkit.entity.Player;
import pl.kiosel.villages.AdvancedVillages;
import pl.kiosel.villages.addons.firststeps.PluginSettingsGUI;
import pl.kiosel.villages.addons.firststeps.TutorialGUI;
import pl.kiosel.villages.config.CommandLang;
import pl.kiosel.villages.config.gui.GUIS;
import pl.kiosel.villages.data.user.User;

public class AdminSettingsCommand extends AdminSubCommand {

	private final AdvancedVillages plugin;

	public AdminSettingsCommand(AdvancedVillages plugin) {
		super(plugin, CommandLang.ADMIN_SETTINGS);
		this.plugin = plugin;
	}

	@Override
	public String getDescription() {
		return "Manage basic plugin settings";
	}

	@Override
	public String getUsage() {
		return getFixedUsage();
	}

	@Override
	public String getPermission() {
		return "advancedvillages.command.settings";
	}

	@Override
	public void run(Player player, User user, String[] args) {
		if (args.length > 1 && "DoNTusEThISPLs".equals(args[1])) {
			firstStartAnimation(player);
			return;
		}

		plugin.getGuiManager().showGUI(player, new PluginSettingsGUI(plugin));
	}

	private void firstStartAnimation(Player player) {
		plugin.getMessenger().animatedTitle(
				player,
				plugin.getGuiSettings().text(GUIS.TUTORIAL,"welcome.title",
						"&aThanks for using &f&lADVANCED&6&lVILLAGES"),
				plugin.getGuiSettings().text(GUIS.TUTORIAL,"welcome.subtitle",
						"&7Personalize your experience"),
				1
		);
		plugin.getRosaScheduler().runForEntityLater(player,
				() -> plugin.getGuiManager().openGUI(player, new TutorialGUI(plugin, true)),
				() -> {}, 4 * 20L);
	}

}
