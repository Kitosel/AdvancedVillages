package pl.kiosel.villages.integrations.tablist;

import me.neznamy.tab.api.TabAPI;
import me.neznamy.tab.api.TabPlayer;
import me.neznamy.tab.api.placeholder.PlaceholderManager;
import me.neznamy.tab.api.tablist.layout.Layout;
import me.neznamy.tab.api.tablist.layout.LayoutManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import pl.kiosel.rosacore.scheduler.RosaTask;
import pl.kiosel.villages.AdvancedVillages;
import pl.kiosel.villages.addons.tablist.TablistFrame;
import pl.kiosel.villages.addons.tablist.TablistSnapshot;
import pl.kiosel.villages.data.user.User;
import pl.kiosel.villages.integrations.IntegrationManager;
import pl.kiosel.villages.integrations.TabListIntegration;

import java.util.*;

public final class TABIntegration implements TabListIntegration {

	private static final String LAYOUT_NAME = "AdvancedVillages";

	private final AdvancedVillages plugin;
	private final List<String> registeredPlaceholders = new ArrayList<>();
	private final Set<UUID> assignedPlayers = new HashSet<>();

	private TabAPI tabApi;
	private LayoutManager layoutManager;
	private Layout layout;
	private volatile TablistSnapshot snapshot;
	private RosaTask animationTask;
	private int frameIndex;
	private long frameTicks;
	private boolean installed;

	public TABIntegration(AdvancedVillages plugin) {
		this.plugin = plugin;
	}

	@Override
	public String getPluginName() {
		return getType().getName();
	}

	@Override
	public IntegrationManager.Tablists getType() {
		return IntegrationManager.Tablists.TAB;
	}

	@Override
	public void enable() {
		this.tabApi = TabAPI.getInstance();
		if (this.tabApi == null) {
			throw new IllegalStateException("TAB API is not initialized");
		}
		this.layoutManager = this.tabApi.getLayoutManager();
		if (this.layoutManager == null) {
			throw new IllegalStateException("TAB layouts are disabled in TAB's configuration");
		}

		this.snapshot = this.plugin.getTablistConfig().snapshot();
		this.ensureLayout();

		this.registerCellPlaceholders();
		this.startAnimation();
	}

	@Override
	public void handleDataReady() {
		this.installProfile();
	}

	@Override
	public void handleJoin(Player player) {
		if (!this.installed || this.snapshot == null || !this.snapshot.isEnabled()) return;
		this.sendLayout(player.getUniqueId(), 0);
	}

	@Override
	public void handleQuit(Player player) {
		this.assignedPlayers.remove(player.getUniqueId());
	}

	@Override
	public void handleConfigReload() {
		if (this.tabApi == null || this.layoutManager == null) return;

		if (this.animationTask != null) {
			this.animationTask.cancel();
			this.animationTask = null;
		}
		this.snapshot = this.plugin.getTablistConfig().snapshot();
		this.ensureLayout();
		this.frameIndex = 0;
		this.frameTicks = 0L;
		this.registerCellPlaceholders();
		this.startAnimation();
		if (this.installed) this.installProfile();
	}

	@Override
	public void disable() {
		if (this.animationTask != null) {
			this.animationTask.cancel();
			this.animationTask = null;
		}

		if (this.installed || !this.assignedPlayers.isEmpty()) {
			this.restorePreviousProfile();
		}
		if (this.tabApi != null) {
			PlaceholderManager placeholders = this.tabApi.getPlaceholderManager();
			for (String placeholder : this.registeredPlaceholders) {
				placeholders.unregisterPlaceholder(placeholder);
			}
		}
		this.registeredPlaceholders.clear();
	}

	@Override
	public void installProfile() {
		if (this.snapshot == null || !this.snapshot.isEnabled()) {
			if (this.installed || !this.assignedPlayers.isEmpty())
				this.restorePreviousProfile();
			return;
		}
		this.installed = true;
		for (Player player : Bukkit.getOnlinePlayers()) {
			this.sendLayout(player.getUniqueId(), 0);
		}
	}

	@Override
	public String restorePreviousProfile() {
		if (this.tabApi != null && this.layoutManager != null) {
			for (UUID playerId : new HashSet<>(this.assignedPlayers)) {
				TabPlayer tabPlayer = this.tabApi.getPlayer(playerId);
				if (tabPlayer != null) {
					this.layoutManager.resetLayout(tabPlayer);
				}
			}
		}
		this.assignedPlayers.clear();
		this.installed = false;
		return "TAB default layout";
	}

	@Override
	public boolean isProfileInstalled() {
		return this.layoutManager != null && this.layoutManager.getLayout(LAYOUT_NAME) != null;
	}

	@Override
	public boolean isProfileActive() {
		return !this.assignedPlayers.isEmpty();
	}

	@Override
	public String getActiveProfile() {
		return this.isProfileActive() ? LAYOUT_NAME : "TAB default layout";
	}

	private void registerCellPlaceholders() {
		Set<Integer> slots = new TreeSet<>();
		this.snapshot.getCells().forEach((slot, text) -> {
			if (text != null && !text.isEmpty()) slots.add(slot);
		});
		for (TablistFrame frame : this.snapshot.getFrames()) {
			frame.cells().forEach((slot, text) -> {
				if (text != null && !text.isEmpty()) slots.add(slot);
			});
		}

		PlaceholderManager placeholders = this.tabApi.getPlaceholderManager();
		int refreshTicks = this.snapshot.getUpdateInterval();
		for (int slot : slots) {
			String identifier = cellPlaceholder(slot);
			if (this.registeredPlaceholders.contains(identifier)) {
				this.layout.addFixedSlot(slot, identifier);
				continue;
			}
			if (placeholders.getPlaceholder(identifier) != null) {
				throw new IllegalStateException("TAB placeholder is already registered: " + identifier);
			}
			placeholders.registerPlayerPlaceholder(identifier, refreshTicks,
					tabPlayer -> this.renderCell(slot, tabPlayer));
			this.registeredPlaceholders.add(identifier);
			this.layout.addFixedSlot(slot, identifier);
		}
	}

	private void ensureLayout() {
		this.layout = this.layoutManager.getLayout(LAYOUT_NAME);
		if (this.layout == null) {
			this.layout = this.layoutManager.createNewLayout(LAYOUT_NAME, 80);
		}
	}

	private String renderCell(int slot, TabPlayer tabPlayer) {
		Player player = Bukkit.getPlayer(tabPlayer.getUniqueId());
		if (player == null || !player.isOnline() || this.plugin.getUserManager() == null) return "";

		User user = this.plugin.getUserManager().findByPlayer(player).orElse(null);
		if (user == null) return "";

		String text = this.snapshot.getCells().getOrDefault(slot, "");
		if (this.snapshot.isAnimated()) {
			TablistFrame frame = this.snapshot.getFrames().get(this.frameIndex);
			text = frame.cells().getOrDefault(slot, text);
		}

		String rendered = this.plugin.getTablistPlaceholdersService().format(text, user, player);
		if (this.plugin.isPlaceholder()) {
			rendered = this.plugin.getPlaceholder().replacePlaceholder(player, rendered);
		}
		return rendered;
	}

	private void sendLayout(UUID playerId, int retry) {
		if (!this.installed) return;
		Player player = Bukkit.getPlayer(playerId);
		if (player == null || !player.isOnline()) return;

		TabPlayer tabPlayer = this.tabApi.getPlayer(playerId);
		if (tabPlayer == null || !tabPlayer.isLoaded()) {
			if (retry < 20) {
				plugin.getRosaScheduler().runGlobalLater(
						() -> this.sendLayout(playerId, retry + 1), 1L
				);
			}
			return;
		}

		this.layoutManager.sendLayout(tabPlayer, this.layout);
		this.assignedPlayers.add(playerId);
	}

	private void startAnimation() {
		if (!this.snapshot.isAnimated()) return;
		long interval = this.snapshot.getUpdateInterval();
		this.animationTask = plugin.getRosaScheduler().runGlobalTimer(() -> {
			this.frameTicks += interval;
			long duration = this.snapshot.getFrames().get(this.frameIndex).durationTicks();
			while (this.frameTicks >= duration) {
				this.frameTicks -= duration;
				this.frameIndex = (this.frameIndex + 1) % this.snapshot.getFrames().size();
				duration = this.snapshot.getFrames().get(this.frameIndex).durationTicks();
			}
		}, interval, interval);
	}

	private String cellPlaceholder(int slot) {
		return "%advancedvillages_tab_cell_" + slot + "%";
	}
}
