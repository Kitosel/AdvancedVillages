package pl.kiosel.villages.commands.subcommands;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import pl.kiosel.rosacore.command.RosaSubCommand;
import pl.kiosel.villages.AdvancedVillages;
import pl.kiosel.villages.commands.subcommands.admin.*;
import pl.kiosel.villages.config.CommandLang;
import pl.kiosel.villages.config.Lang;
import pl.kiosel.villages.data.user.User;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public final class AdminCommand extends AdminSubCommand {

	public AdminCommand(AdvancedVillages plugin) {
		super(plugin, CommandLang.ADMIN);
		reloadArguments();
	}

	public synchronized void reloadArguments() {
		List<AdminSubCommand> refreshed = new ArrayList<>(Arrays.asList(
				new AdminReloadCommand(plugin),
				new AdminGiveCommand(plugin),
				new AdminManageCommand(plugin),
				new AdminDebugCommand(plugin),
				new AdminIntegrationCommand(plugin)
		));
		if (plugin.isDev())
			refreshed.add(new AdminSettingsCommand(plugin));
		setSubCommands(refreshed);
	}

	@Override
	public String getPermission() {
		return "advancedvillages.command.admin";
	}

	@Override
	public String getDescription() {
		return "Manages the AdvancedVillages plugin";
	}

	@Override
	public String getUsage() {
		return getFixedUsage() + "<" + this.getSubCommands().stream().map(RosaSubCommand::getName).collect(Collectors.joining("|")) + ">";
	}

	@Override
	public void run(Player player, User user, String[] args) {
		sendAdminUsage(player, Lang.COMMAND_ADMIN_USAGE_ROOT, null);
	}

	@Override
	protected void onUnknownSubCommand(CommandSender sender, String input) {
		sendLocalized(sender, Lang.COMMAND_UNKNOWN, "input", input);
	}
}
