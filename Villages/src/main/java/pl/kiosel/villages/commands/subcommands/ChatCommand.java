package pl.kiosel.villages.commands.subcommands;

import org.bukkit.entity.Player;
import pl.kiosel.villages.AdvancedVillages;
import pl.kiosel.villages.commands.AVSubCommand;
import pl.kiosel.villages.config.CommandLang;
import pl.kiosel.villages.config.Lang;
import pl.kiosel.villages.config.VillageMessage;
import pl.kiosel.villages.data.user.User;
import pl.kiosel.villages.data.user.VillagePermission;
import pl.kiosel.villages.data.village.Village;

public class ChatCommand extends AVSubCommand {

	@Override
	public String getDescription() { return "Chat command"; }

	@Override
	public String getUsage() { return getFixedUsage() + "*message*"; }

	@Override
	public String getPermission() { return "advancedvillages.command.chat"; }

	@Override
	public boolean requireVillage() { return true; }

	@Override
	public VillagePermission getVillagePermission() { return VillagePermission.UNSET; }

	private final AdvancedVillages plugin;

	public ChatCommand(AdvancedVillages plugin) {
		super(plugin, CommandLang.CHAT);
		this.plugin = plugin;
	}

	@Override
	public void run(Player player, User user, String[] args) {
		if (args.length < 2) {
			getMessage(Lang.COMMAND_USAGE_CHAT.getPath())
					.with("command", plugin.getCommandLang().getCommandName())
					.with("chat", getCommand(CommandLang.CHAT))
					.sendPrefixed(player);
			return;
		}
		Village village = user.getPresentVillage();
		if (village == null) return;

		String message = String.join(" ", args).substring(args[0].length()).trim();
		VillageMessage formatted = getMessage(Lang.VILLAGE_CHAT_FORMAT.getPath())
				.with("player", player.getName())
				.with("message", message)
				.with("role_color", plugin.getRoleManager().getRole(user).getColor())
				.with(plugin.getVillageMessages().playerPlaceholders(player))
				.with(plugin.getVillageMessages().villagePlaceholders(village));

		village.broadcast(formatted.toString());
	}
}
