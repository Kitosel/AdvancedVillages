package pl.kiosel.villages.integrations;

import lombok.Getter;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginManager;
import pl.kiosel.villages.AdvancedVillages;
import pl.kiosel.villages.integrations.tablist.AdvancedPlayerListIntegration;
import pl.kiosel.villages.integrations.tablist.TABIntegration;

import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;

public class IntegrationManager {

	private final AdvancedVillages plugin;
	@Getter private Map<Tablists, TabListIntegration> tabListIntegration = new HashMap<>();

	public IntegrationManager(AdvancedVillages plugin) {
		this.plugin = plugin;
	}

	public void register() {
		PluginManager pluginManager = plugin.getServer().getPluginManager();
		if (pluginManager.isPluginEnabled(Tablists.TAB.getName())) {
			tabListIntegration.put(Tablists.TAB, new TABIntegration(plugin));
			enableTablistIntegration(Tablists.TAB);
		}

		Plugin aplplugin = pluginManager.getPlugin(Tablists.ADVANCEDPLAYERLIST.getName());

		if (pluginManager.isPluginEnabled(Tablists.ADVANCEDPLAYERLIST.getName())
				&& aplplugin != null) {
			if (isVersionNewerThan(aplplugin.getDescription().getVersion(), "1.2.0")) {
				tabListIntegration.put(Tablists.ADVANCEDPLAYERLIST, new AdvancedPlayerListIntegration(plugin));
				enableTablistIntegration(Tablists.ADVANCEDPLAYERLIST);
			} else {
				plugin.getRosaLogger().warning("AdvancedPlayerList version is too old (1.2.1 or lower required/not supported)!");
			}
		}
	}

	private void enableTablistIntegration(Tablists tablists) {
		tabListIntegration.get(tablists).enable();
	}

	private void disableTablistIntegration(Tablists tablists) {
		tabListIntegration.get(tablists).disable();
	}

	public void handleDataReady() {
		if (!this.tabListIntegration.isEmpty())
			for (TabListIntegration tab : tabListIntegration.values())
				tab.handleDataReady();
	}

	public void handleConfigReload() {
		if (!this.tabListIntegration.isEmpty())
			for (TabListIntegration tab : tabListIntegration.values())
				tab.handleConfigReload();
	}

	public void handleJoin(Player player) {
		if (!this.tabListIntegration.isEmpty())
			for (TabListIntegration tab : tabListIntegration.values())
				tab.handleJoin(player);
	}

	public void handleQuit(Player player) {
		if (!this.tabListIntegration.isEmpty())
			for (TabListIntegration tab : tabListIntegration.values())
				tab.handleQuit(player);
	}

	private boolean isVersionNewerThan(String currentVersion, String targetVersion) {
		String[] currentParts = currentVersion.split("\\.");
		String[] targetParts = targetVersion.split("\\.");

		int length = Math.max(currentParts.length, targetParts.length);
		for (int i = 0; i < length; i++) {
			int currentPart = i < currentParts.length ? Integer.parseInt(currentParts[i].replaceAll("[^0-9]", "")) : 0;
			int targetPart = i < targetParts.length ? Integer.parseInt(targetParts[i].replaceAll("[^0-9]", "")) : 0;

			if (currentPart > targetPart) return true;
			if (currentPart < targetPart) return false;
		}
		return false;
	}

	public void disable() {
		if (!this.tabListIntegration.isEmpty())
			for (TabListIntegration tab : tabListIntegration.values())
				tab.disable();
	}

	public enum Tablists {
		TAB("TAB"),
		ADVANCEDPLAYERLIST("AdvancedPlayerList");

		@Getter private final String name;

		Tablists(String name) {
			this.name = name;
		}
	}
}
