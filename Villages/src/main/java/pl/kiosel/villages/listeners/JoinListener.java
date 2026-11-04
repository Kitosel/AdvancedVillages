package pl.kiosel.villages.listeners;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerJoinEvent;
import pl.kiosel.rosacore.compatibility.ZSound;
import pl.kiosel.rosacore.dependencies.adventure.adventure.text.Component;
import pl.kiosel.rosacore.dependencies.adventure.adventure.text.event.ClickEvent;
import pl.kiosel.rosacore.dependencies.adventure.adventure.text.event.HoverEvent;
import pl.kiosel.villages.AdvancedVillages;
import pl.kiosel.villages.addons.firststeps.TutorialGUI;
import pl.kiosel.villages.api.events.VillageListener;
import pl.kiosel.villages.config.Lang;
import pl.kiosel.villages.config.Settings;
import pl.kiosel.villages.config.gui.GUIS;
import pl.kiosel.villages.data.user.User;
import pl.kiosel.villages.data.user.UserManager;

public class JoinListener extends VillageListener {

	private final UserManager userManager;

    public JoinListener(AdvancedVillages plugin) {
		super(plugin);
		this.userManager = plugin.getUserManager();
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
		Player player = event.getPlayer();
		User user = this.userManager.getOrCreate(player);
		this.plugin.getScoreboardManager().createBoard(player);
		this.plugin.getTablistManager().handleJoin(player, user);

		if (Settings.UPDATE_CHECKER.getBoolean()) {
			if (!player.isOp() || !player.hasPermission("advancedvillages.admin")) return;
			
			getScheduler().runForEntityLater(player, () -> {
				String newVersion = plugin.getNewPluginVersion();
				if (newVersion == null || plugin.getDescription().getVersion().equals(newVersion)) return;

				ZSound.ENTITY_PLAYER_LEVELUP.play(player, 0.5f, 2f);

				String download = getMessage().text(Lang.DOWNLOAD);
				String update = getMessage().message(Lang.UPDATE).with("version", newVersion).with("download", download).prefixedLegacy();
				String url = "https://modrinth.com/plugin/advancedvillages";

				Component clickEvent = Component
						.text(update)
						.hoverEvent(HoverEvent.showText(Component.text(download)))
						.clickEvent(ClickEvent.clickEvent(ClickEvent.Action.OPEN_URL, url));

				getMessenger().sendComponent(player, clickEvent);
			}, () -> {
			}, 20L * 4);
		}

		if (!Settings.FIRST_STEPS.getBoolean() && (player.isOp() || player.hasPermission("advancedvillages.command.settings"))) {
			getMessenger().animatedTitle(
					player,
					plugin.getGuiSettings().text(GUIS.TUTORIAL,"welcome.title",
							"&aThanks for using &f&lADVANCED&6&lVILLAGES"),
					plugin.getGuiSettings().text(GUIS.TUTORIAL,"welcome.subtitle",
							"&7Personalize your experience"),
					1
			);
			getScheduler().runForEntityLater(player,
					() -> plugin.getGuiManager().openGUI(player, new TutorialGUI(plugin, true)),
					() -> {}, 4 * 20L);
		}
	}
}
