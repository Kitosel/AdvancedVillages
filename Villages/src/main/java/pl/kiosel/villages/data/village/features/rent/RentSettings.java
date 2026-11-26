package pl.kiosel.villages.data.village.features.rent;

import java.time.Duration;

public record RentSettings(boolean enabled, Duration interval, Duration manualPaymentWindow, boolean notifyPayment,
						   int baseCost, int costPerLevel, int costPerMember, int regionBlockUnit,
						   int costPerRegionUnit, int missedBeforePenalty, int lifePenalty) {
}
