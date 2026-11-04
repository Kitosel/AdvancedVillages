package pl.kiosel.villages.data.village.features.rent;

import lombok.Getter;

import java.time.Duration;

@Getter
public final class RentSettings {
	private final boolean enabled;
	private final Duration interval;
	private final Duration manualPaymentWindow;
	private final boolean notifyPayment;
	private final int baseCost;
	private final int costPerLevel;
	private final int costPerMember;
	private final int regionBlockUnit;
	private final int costPerRegionUnit;
	private final int missedBeforePenalty;
	private final int lifePenalty;

	public RentSettings(boolean enabled, Duration interval, Duration manualPaymentWindow,
						boolean notifyPayment, int baseCost, int costPerLevel,
						int costPerMember, int regionBlockUnit, int costPerRegionUnit,
						int missedBeforePenalty, int lifePenalty) {
		this.enabled = enabled;
		this.interval = interval;
		this.manualPaymentWindow = manualPaymentWindow;
		this.notifyPayment = notifyPayment;
		this.baseCost = baseCost;
		this.costPerLevel = costPerLevel;
		this.costPerMember = costPerMember;
		this.regionBlockUnit = regionBlockUnit;
		this.costPerRegionUnit = costPerRegionUnit;
		this.missedBeforePenalty = missedBeforePenalty;
		this.lifePenalty = lifePenalty;
	}
}
