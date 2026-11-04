package pl.kiosel.villages.data.village.features.rent;

import org.bukkit.entity.Player;
import pl.kiosel.rosacore.scheduler.RosaTask;
import pl.kiosel.villages.AdvancedVillages;
import pl.kiosel.villages.config.Lang;
import pl.kiosel.villages.data.village.Village;
import pl.kiosel.villages.data.village.features.Feature;
import pl.kiosel.villages.data.village.features.logs.VillageLogType;
import pl.kiosel.villages.storage.UpkeepStorage;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;

public final class VillageUpkeepManager implements Feature {

	private final AdvancedVillages plugin;
	private final RentConfiguration configuration;
	private final UpkeepStorage storage;
	private final Map<UUID, VillageUpkeepState> states = new ConcurrentHashMap<>();
	private volatile RentSettings settings;
	private volatile RosaTask task;

	public VillageUpkeepManager(AdvancedVillages plugin, RentConfiguration configuration) {
		this.plugin = plugin;
		this.configuration = configuration;
		this.storage = new UpkeepStorage(plugin);
		this.settings = configuration.snapshot();
	}

	@Override
	public void load() {
		this.states.clear();
		this.storage.load(state -> {
			if (this.plugin.getVillageManager().findByUuid(state.getVillageId()).isPresent()) {
				this.states.put(state.getVillageId(), state);
			}
		});
		Instant now = Instant.now();
		for (Village village : this.plugin.getVillageManager().getVillages()) {
			this.states.computeIfAbsent(village.getUUID(), ignored ->
					new VillageUpkeepState(village.getUUID(), now.plus(this.settings.getInterval()), 0));
		}
	}

	@Override
	public synchronized void start() {
		this.shutdown();
		if (!this.isEnabled()) return;
		this.task = plugin.getRosaScheduler().runGlobalTimer(this::processDuePayments,
				20L * 30L, 20L * 60L);
	}

	@Override
	public synchronized void shutdown() {
		if (this.task != null) {
			this.task.cancel();
			this.task = null;
		}
	}

	@Override
	public void reload() {
		this.configuration.reload();
		this.settings = this.configuration.snapshot();
		if (this.plugin.isDataReady()) this.start();
	}

	@Override
	public boolean isEnabled() {
		return this.settings.isEnabled() && plugin.getEconomy() != null;
	}

	public boolean isAutomaticPayment(Village village) {
		return village != null && this.state(village).isAutomaticPayment();
	}

	public void setAutomaticPayment(Village village, boolean automaticPayment) {
		if (village == null) return;
		this.state(village).setAutomaticPayment(automaticPayment);
	}

	public boolean payNowBank(Village village, Player actor) {
		if (!this.canPayNow(village)) return false;
		int cost = this.calculateCost(village);
		if (village.getBank() < cost) return false;

		VillageUpkeepState state = this.state(village);
		village.removeBank(cost);
		this.completePayment(village, state, Instant.now().plus(this.settings.getInterval()), cost, actor,
				Lang.UPKEEP_SOURCE_BANK);
		return true;
	}

	public boolean payNowBalance(Village village, Player actor) {
		if (!this.canPayNow(village) || actor == null) return false;
		int cost = this.calculateCost(village);
		if (this.plugin.getEconomy() == null) return false;

		if (!this.plugin.getEconomy().hasBalance(actor, cost)
				|| !this.plugin.getEconomy().withdraw(actor, cost)) return false;

		VillageUpkeepState state = this.state(village);
		this.completePayment(village, state, Instant.now().plus(this.settings.getInterval()), cost, actor,
				Lang.UPKEEP_SOURCE_BALANCE);
		return true;
	}

	public boolean canPayNow(Village village) {
		if (!this.isEnabled() || village == null) return false;
		Instant paymentOpens = this.state(village).getNextPayment().minus(this.settings.getManualPaymentWindow());
		return !Instant.now().isBefore(paymentOpens);
	}

	public Duration getManualPaymentAvailableIn(Village village) {
		if (village == null) return Duration.ZERO;
		Instant paymentOpens = this.state(village).getNextPayment().minus(this.settings.getManualPaymentWindow());
		Duration remaining = Duration.between(Instant.now(), paymentOpens);
		return remaining.isNegative() ? Duration.ZERO : remaining;
	}

	public int calculateCost(Village village) {
		if (village == null) return 0;
		long level = village.getLevel() == null ? 1L : Math.max(1, village.getLevel().getLevel());
		long members = village.getMembers().size();
		long radius = village.getRegion().map(region -> (long) region.getSize())
				.orElseGet(() -> village.getLevel() == null ? 1L : (long) village.getLevel().getSize());
		radius = Math.min(1_000_000L, Math.max(0L, radius));
		long side = Math.max(1L, radius * 2L + 1L);
		long area = side * side;
		long regionUnits = (area + this.settings.getRegionBlockUnit() - 1L) / this.settings.getRegionBlockUnit();
		long result = this.settings.getBaseCost()
				+ level * this.settings.getCostPerLevel()
				+ members * this.settings.getCostPerMember()
				+ regionUnits * this.settings.getCostPerRegionUnit();
		return (int) Math.min(Integer.MAX_VALUE, Math.max(0L, result));
	}

	public Instant getNextPayment(Village village) {
		return this.state(village).getNextPayment();
	}

	public int getMissedPayments(Village village) {
		return this.state(village).getMissedPayments();
	}

	public Duration getRemaining(Village village) {
		Duration remaining = Duration.between(Instant.now(), this.getNextPayment(village));
		return remaining.isNegative() ? Duration.ZERO : remaining;
	}

	public void save(boolean ignoreUnchanged) {
		for (VillageUpkeepState state : this.states.values()) {
			if (ignoreUnchanged && !state.wasChanged()) continue;
			try {
				this.storage.save(state);
			} catch (RuntimeException exception) {
				this.plugin.getRosaLogger().log(Level.SEVERE,
						"Could not save upkeep state for village " + state.getVillageId(), exception);
			}
		}
	}

	public void delete(Village village) {
		if (village == null) return;
		this.states.remove(village.getUUID());
		this.storage.delete(village.getUUID());
	}

	private void processDuePayments() {
		if (!this.isEnabled()) return;
		Instant now = Instant.now();
		for (Village village : this.plugin.getVillageManager().getVillages()) {
			VillageUpkeepState state = this.state(village);
			if (!state.getNextPayment().isAfter(now)) {
				village.broadcast(this.plugin.getVillageMessages().prefixedText(Lang.UPKEEP_NEED_TO_PAY));
				this.charge(village, state, now);
			}
		}
	}

	private void charge(Village village, VillageUpkeepState state, Instant now) {
		if (!this.isEnabled()) return;
		int cost = this.calculateCost(village);
		int missed = state.getMissedPayments();
		if (state.isAutomaticPayment() && village.getBank() >= cost) {
			village.removeBank(cost);
			this.completePayment(village, state, now.plus(this.settings.getInterval()), cost, null,
					Lang.UPKEEP_SOURCE_BANK);
			return;
		} else {
			missed++;
			int missing = state.isAutomaticPayment() ? Math.max(0, cost - village.getBank()) : cost;
			this.plugin.getLogManager().recordSystem(village, VillageLogType.UPKEEP_MISSED,
					"amount", cost, "missing", missing, "missed", missed);
			village.broadcast(this.plugin.getVillageMessages().prefixedText(Lang.UPKEEP_MISSED,
					"cost", cost, "missing", missing, "missed", missed));
			if (this.settings.getLifePenalty() > 0 && missed >= this.settings.getMissedBeforePenalty()) {
				int lost = Math.min(village.getLives(), this.settings.getLifePenalty());
				village.updateLives(value -> value - lost);
				missed = 0;
				this.plugin.getLogManager().recordSystem(village, VillageLogType.UPKEEP_PENALTY,
						"lives", lost);
				village.broadcast(this.plugin.getVillageMessages().prefixedText(Lang.UPKEEP_PENALTY,
						"lives", lost));
			}
		}
		state.update(now.plus(this.settings.getInterval()), missed);
	}

	private void completePayment(Village village, VillageUpkeepState state, Instant nextPayment,
	                             int cost, Player actor, Lang source) {
		state.update(nextPayment, 0);
		if (actor == null) {
			this.plugin.getLogManager().recordSystem(village, VillageLogType.UPKEEP_PAID,
					"amount", cost);
		} else {
			this.plugin.getLogManager().record(village, VillageLogType.UPKEEP_PAID, actor,
					"amount", cost);
		}
		String sourceName = this.plugin.getVillageMessages().text(source);
		village.broadcast(this.plugin.getVillageMessages().prefixedText(Lang.UPKEEP_PAID,
				"cost", cost, "source", sourceName));
	}

	private VillageUpkeepState state(Village village) {
		if (village == null) throw new IllegalArgumentException("village cannot be null");
		return this.states.computeIfAbsent(village.getUUID(), ignored ->
				new VillageUpkeepState(village.getUUID(), Instant.now().plus(this.settings.getInterval()), 0));
	}
}
