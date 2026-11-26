package pl.kiosel.villages.listeners;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerJoinEvent;
import pl.kiosel.rosacore.compatibility.ZSound;
import pl.kiosel.rosacore.dependencies.adventure.adventure.text.Component;
import pl.kiosel.rosacore.dependencies.adventure.adventure.text.event.ClickEvent;
import pl.kiosel.rosacore.dependencies.adventure.adventure.text.event.HoverEvent;
import pl.kiosel.villages.AdvancedVillages;
import pl.kiosel.villages.api.events.VillageListener;
import pl.kiosel.villages.config.Lang;
import pl.kiosel.villages.config.Settings;
import pl.kiosel.villages.data.user.User;

public class JoinListener extends VillageListener {

    public JoinListener(AdvancedVillages plugin) {
		super(plugin);
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
		Player player = event.getPlayer();
		User user = getUser(player);
		this.plugin.getScoreboardManager().createBoard(player);
		this.plugin.getTablistManager().handleJoin(player, user);
		this.plugin.getIntegrationManager().handleJoin(player);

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
						.clickEvent(ClickEvent.openUrl(url));

				getMessenger().sendComponent(player, clickEvent);
			}, () -> {
			}, 20L * 4);
		}

		this.plugin.getFirstTimeLaunch().notifyIfNeeded(player);
	}
}
