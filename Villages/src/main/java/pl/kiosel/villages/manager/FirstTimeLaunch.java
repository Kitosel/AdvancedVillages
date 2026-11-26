package pl.kiosel.villages.manager;

import org.bukkit.entity.Player;
import pl.kiosel.rosacore.dependencies.adventure.adventure.text.Component;
import pl.kiosel.rosacore.dependencies.adventure.adventure.text.event.ClickEvent;
import pl.kiosel.villages.AdvancedVillages;
import pl.kiosel.villages.config.CommandLang;
import pl.kiosel.villages.config.Lang;
import pl.kiosel.villages.config.Settings;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class FirstTimeLaunch {

	private final AdvancedVillages plugin;
	private final Set<UUID> notifiedPlayers = new HashSet<>();

	public FirstTimeLaunch(AdvancedVillages plugin) {
		this.plugin = plugin;
	}

	public boolean isSetupPending() {
		return !Settings.FIRST_STEPS.getBoolean();
	}

	public void notifyIfNeeded(Player player) {
		if (!canOpenSetup(player)) return;
		if (!isSetupPending() || !this.notifiedPlayers.add(player.getUniqueId())) return;

		String text = plugin.getMessages().message(Lang.FIRST_START_CLICK).prefixedLegacy();
		String cmd = "/" + plugin.getCommandLang().getCommandName() + " " +
				plugin.getCommandLang().getCommand(CommandLang.ADMIN) + " " +
				plugin.getCommandLang().getCommand(CommandLang.ADMIN_SETTINGS) + " DoNTusEThISPLs";

		Component component = Component
				.text(text)
				.clickEvent(ClickEvent.runCommand(cmd));

		plugin.getMessages().message(Lang.FIRST_START).sendPrefixed(player);
		plugin.getMessenger().sendComponent(player, component);
	}

	public void saveIfNotified() {
		if (notifiedPlayers.isEmpty()) return;

		this.plugin.getCoreConfig().set(Settings.FIRST_STEPS.getPath(), true);
	}

	private boolean canOpenSetup(Player player) {
		return player.isOp() || (player.hasPermission("advancedvillages.admin")
				&& player.hasPermission("advancedvillages.command.settings"));
	}
}
