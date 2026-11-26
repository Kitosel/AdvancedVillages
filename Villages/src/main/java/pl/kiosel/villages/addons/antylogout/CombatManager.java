package pl.kiosel.villages.addons.antylogout;

import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.projectiles.ProjectileSource;
import pl.kiosel.rosacore.scheduler.RosaTask;
import pl.kiosel.villages.AdvancedVillages;
import pl.kiosel.villages.config.Lang;
import pl.kiosel.villages.config.VillageMessages;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

public final class CombatManager {

	private static final long UPDATE_INTERVAL_TICKS = 20L;
	private static final long REGION_NOTIFICATION_COOLDOWN_MILLIS = 1000L;

	private final AdvancedVillages plugin;
	private final CombatConfig configuration;
	private final VillageMessages messages;
	private final Map<UUID, CombatSession> sessions = new HashMap<>();
	private final Map<UUID, Long> regionNotifications = new HashMap<>();

	@Getter
	private CombatSettings settings;
	private RosaTask updateTask;

	public CombatManager(AdvancedVillages plugin, CombatConfig configuration) {
		this.plugin = plugin;
		this.configuration = configuration;
		this.messages = plugin.getVillageMessages();
		this.settings = configuration.snapshot();
	}

	public void reload() {
		this.stopTask();
		this.configuration.reload();
		this.settings = this.configuration.snapshot();
		if (!this.settings.isEnabled()) {
			this.clear();
			this.plugin.getDebug().debug("Anti-logout reloaded: disabled");
			return;
		}

		this.refreshActiveSessions();
		this.updateTask = plugin.getRosaScheduler().runGlobalTimer(
				this::tick,
				UPDATE_INTERVAL_TICKS,
				UPDATE_INTERVAL_TICKS
		);
		this.plugin.getDebug().debug("Anti-logout reloaded: enabled, duration "
				+ this.settings.getDurationSeconds() + "s, active sessions " + this.sessions.size());
	}

	public void shutdown() {
		this.stopTask();
		this.clear();
	}

	public void handleDamage(Entity rawAttacker, Entity victim) {
		if (!this.settings.isEnabled() || !(victim instanceof LivingEntity)) {
			return;
		}

		LivingEntity attacker = this.resolveAttacker(rawAttacker);
		if (attacker == null || attacker.getUniqueId().equals(victim.getUniqueId())) {
			return;
		}

		boolean attackerIsPlayer = attacker instanceof Player;
		boolean victimIsPlayer = victim instanceof Player;
		if (!attackerIsPlayer && !victimIsPlayer) {
			return;
		}
		if (!this.settings.isCombatFromMobs() && !(attackerIsPlayer && victimIsPlayer)) {
			return;
		}

		if (attackerIsPlayer) {
			this.tag((Player) attacker, (LivingEntity) victim, true);
		}
		if (victimIsPlayer) {
			this.tag((Player) victim, attacker, false);
		}
	}

	public void handleQuit(Player player) {
		this.regionNotifications.remove(player.getUniqueId());
		CombatSession session = this.sessions.remove(player.getUniqueId());
		if (session == null || this.hasBypass(player)) {
			return;
		}
		if (this.settings.isQuitBroadcastEnabled()) {
			for (Player recipient : Bukkit.getOnlinePlayers()) {
				this.messages.send(recipient, Lang.ANTILOGOUT_QUIT_BROADCAST, "player", player.getName());
			}
		}
		if (this.settings.isRemoveOnOpponentDeath()) {
			this.endSessionsAgainst(player.getUniqueId(), player.getName());
		}
		if (!player.isDead() && player.getHealth() > 0.0D) {
			player.setHealth(0.0D);
		}
	}

	public boolean shouldBlockCommand(Player player, String rawCommand) {
		if (!this.settings.isEnabled()
				|| !this.settings.isCommandsBlocked()
				|| !this.isInCombat(player)
				|| this.hasBypass(player)) {
			return false;
		}

		String command = CombatSettings.normalizeCommand(rawCommand);
		if (command.isEmpty() || this.settings.isCommandAllowed(command)) {
			return false;
		}
		this.messages.sendPrefixed(player, Lang.ANTILOGOUT_BLOCK_COMMAND, "command", "/" + command);
		return true;
	}

	public void handleDeath(Entity entity) {
		if (entity == null) {
			return;
		}
		this.sessions.remove(entity.getUniqueId());
		this.regionNotifications.remove(entity.getUniqueId());
		if (this.settings.isRemoveOnOpponentDeath()) {
			this.endSessionsAgainst(entity.getUniqueId(), getEntityName(entity));
		}
	}

	public boolean isInCombat(Player player) {
		return player != null && this.sessions.containsKey(player.getUniqueId());
	}

	public boolean hasBypass(Player player) {
		return this.settings.isBypassEnabled()
				&& player.hasPermission(this.settings.getBypassPermission());
	}

	public void notifyBlockedRegion(Player player, String regionId) {
		long nowMillis = System.currentTimeMillis();
		Long lastNotification = this.regionNotifications.get(player.getUniqueId());
		if (lastNotification != null
				&& nowMillis - lastNotification < REGION_NOTIFICATION_COOLDOWN_MILLIS) {
			return;
		}
		this.regionNotifications.put(player.getUniqueId(), nowMillis);
		this.messages.sendPrefixed(player, Lang.ANTILOGOUT_BLOCKED_REGION,
				"region", regionId);

	}

	public void clear() {
		for (UUID playerId : this.sessions.keySet()) {
			Player player = Bukkit.getPlayer(playerId);
			if (player != null && player.isOnline()) {
				this.plugin.getMessenger().actionBar(player, "");
			}
		}
		this.sessions.clear();
		this.regionNotifications.clear();
	}

	private void tick() {
		long nowMillis = System.currentTimeMillis();
		Iterator<Map.Entry<UUID, CombatSession>> iterator = this.sessions.entrySet().iterator();
		while (iterator.hasNext()) {
			Map.Entry<UUID, CombatSession> entry = iterator.next();
			Player player = Bukkit.getPlayer(entry.getKey());
			if (player == null || !player.isOnline()) {
				iterator.remove();
				continue;
			}

			CombatSession session = entry.getValue();
			if (session.hasExpired(nowMillis)) {
				iterator.remove();
				this.messages.send(player, Lang.ANTILOGOUT_END_COMBAT);
				this.plugin.getMessenger().actionBar(player,
						this.messages.text(Lang.ANTILOGOUT_END_COMBAT));
				continue;
			}
			long remainingSeconds = session.getRemainingSeconds(nowMillis);
			this.plugin.getMessenger().actionBar(player,
					this.messages.text(Lang.ANTILOGOUT_ACTIONBAR_MESSAGE, "time", remainingSeconds));

		}
	}

	private void refreshActiveSessions() {
		long nowMillis = System.currentTimeMillis();
		Iterator<Map.Entry<UUID, CombatSession>> iterator = this.sessions.entrySet().iterator();
		while (iterator.hasNext()) {
			Map.Entry<UUID, CombatSession> entry = iterator.next();
			CombatSession session = entry.getValue();
			session.updateDuration(this.settings.getDurationSeconds());
			if (!session.hasExpired(nowMillis)) {
				continue;
			}
			iterator.remove();
			Player player = Bukkit.getPlayer(entry.getKey());
			if (player != null && player.isOnline()) {
				this.messages.send(player, Lang.ANTILOGOUT_END_COMBAT);
				this.plugin.getMessenger().actionBar(player,
						this.messages.text(Lang.ANTILOGOUT_END_COMBAT));
			}
		}
	}

	private LivingEntity resolveAttacker(Entity rawAttacker) {
		if (rawAttacker instanceof Projectile) {
			if (!this.settings.isCombatFromProjectiles()) {
				return null;
			}
			ProjectileSource shooter = ((Projectile) rawAttacker).getShooter();
			return shooter instanceof LivingEntity ? (LivingEntity) shooter : null;
		}
		return rawAttacker instanceof LivingEntity ? (LivingEntity) rawAttacker : null;
	}

	private void tag(Player player, LivingEntity opponent, boolean playerAttacked) {
		if (this.hasBypass(player)) {
			return;
		}

		UUID playerId = player.getUniqueId();
		boolean newlyTagged = !this.sessions.containsKey(playerId);
		this.sessions.put(playerId, new CombatSession(
				opponent.getUniqueId(),
				this.settings.getDurationSeconds(),
				System.currentTimeMillis()
		));

		if (!newlyTagged || !this.settings.isStartNotificationsEnabled()) {
			return;
		}
		String opponentName = getEntityName(opponent);
		if (playerAttacked) {
			this.messages.send(player, Lang.ANTILOGOUT_STARTED, "victim", opponentName);
		} else {
			this.messages.send(player, Lang.ANTILOGOUT_ATTACKED, "attacker", opponentName);
		}
	}

	private void endSessionsAgainst(UUID opponentId, String opponentName) {
		Iterator<Map.Entry<UUID, CombatSession>> iterator = this.sessions.entrySet().iterator();
		while (iterator.hasNext()) {
			Map.Entry<UUID, CombatSession> entry = iterator.next();
			if (!entry.getValue().getOpponent().equals(opponentId)) {
				continue;
			}
			iterator.remove();
			Player player = Bukkit.getPlayer(entry.getKey());
			if (player != null && player.isOnline()) {
				this.messages.send(player, Lang.ANTILOGOUT_REMOVE_COMBAT, "opponent", opponentName);
			}
		}
	}

	private void stopTask() {
		if (this.updateTask != null) {
			this.updateTask.cancel();
			this.updateTask = null;
		}
	}

	private String getEntityName(Entity entity) {
		if (entity instanceof Player) {
			return entity.getName();
		}
		if (entity instanceof LivingEntity) {
			LivingEntity livingEntity = (LivingEntity) entity;
			String customName = livingEntity.getCustomName();
			return customName == null
					? livingEntity.getType().name().toLowerCase().replace('_', ' ')
					: customName.trim();
		}
		return entity.getType().name().toLowerCase().replace('_', ' ');
	}
}
