package pl.kiosel.villages.manager;

import pl.kiosel.rosacore.scheduler.RosaTask;
import pl.kiosel.villages.AdvancedVillages;
import pl.kiosel.villages.data.DataSaveTask;

public class VillageDataTaskHandler {

	private final AdvancedVillages plugin;
	private volatile RosaTask dataTask;

	public VillageDataTaskHandler(AdvancedVillages plugin) {
		this.plugin = plugin;
	}

	public synchronized void startHandler() {
		plugin.getDebug().debug("Starting task handler");

		if (isRunning()) {
			shutdown();
		}
		long dataInterval = plugin.getDatabaseConfig().getLong("Saving-interval", 60L) * 20L;

		DataSaveTask dataSaveTask = new DataSaveTask(plugin, false);
		this.dataTask = plugin.getRosaScheduler().runAsyncTimer(dataSaveTask, dataInterval, dataInterval);
	}

	public synchronized void shutdown() {
		plugin.getDebug().debug("Stop task handler");
		if (this.dataTask != null) {
			this.dataTask.cancel();
			this.dataTask = null;
		}
	}

	public void reload() {
		plugin.getDebug().debug("Reload task handler");
		this.shutdown();
		this.startHandler();
	}

	private boolean isRunning() {
		return this.dataTask != null;
	}
}
