package pl.kiosel.villages.data.village.features;

public interface Feature {

	boolean isEnabled();

	void load();
	void start();
	void shutdown();
	void reload();

}
