package pl.kiosel.villages.integrations;

import org.bukkit.entity.Player;

public interface TabListIntegration {

	IntegrationManager.Tablists getType();

	String getPluginName();

	default void handleDataReady() {
	}

	default void handleConfigReload() {
	}

	default void handleJoin(Player player) {
	}

	default void handleQuit(Player player) {
	}

	void enable();

	void disable();

	void installProfile();

	String restorePreviousProfile();

	boolean isProfileInstalled();

	boolean isProfileActive();

	String getActiveProfile();
}
