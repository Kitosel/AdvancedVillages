package pl.kiosel.villages.data.village.features.diplomacy;

import java.time.Duration;

public record DiplomacySettings(boolean enabled, boolean alliancesEnabled, int maximumAlliances,
								Duration requestExpiration, boolean preventAlliedFriendlyFire,
								boolean preventAlliedVillageAttacks, boolean warsEnabled, boolean requireWarToAttack,
								Duration preparationTime, Duration warDuration, Duration warCooldown, int maximumWars,
								int minimumMembers, int minimumOnlineMembers, int declarationCost, int killScore,
								int villageLifeScore, int winnerBankReward) {

	public DiplomacySettings(boolean enabled, boolean alliancesEnabled, int maximumAlliances,
							 Duration requestExpiration, boolean preventAlliedFriendlyFire,
							 boolean preventAlliedVillageAttacks, boolean warsEnabled,
							 boolean requireWarToAttack, Duration preparationTime,
							 Duration warDuration, Duration warCooldown, int maximumWars,
							 int minimumMembers, int minimumOnlineMembers, int declarationCost,
							 int killScore, int villageLifeScore, int winnerBankReward) {
		this.enabled = enabled;
		this.alliancesEnabled = alliancesEnabled;
		this.maximumAlliances = Math.max(0, maximumAlliances);
		this.requestExpiration = positive(requestExpiration, Duration.ofMinutes(10));
		this.preventAlliedFriendlyFire = preventAlliedFriendlyFire;
		this.preventAlliedVillageAttacks = preventAlliedVillageAttacks;
		this.warsEnabled = warsEnabled;
		this.requireWarToAttack = requireWarToAttack;
		this.preparationTime = nonNegative(preparationTime, Duration.ofMinutes(10));
		this.warDuration = positive(warDuration, Duration.ofHours(24));
		this.warCooldown = nonNegative(warCooldown, Duration.ofHours(12));
		this.maximumWars = Math.max(0, maximumWars);
		this.minimumMembers = Math.max(1, minimumMembers);
		this.minimumOnlineMembers = Math.max(0, minimumOnlineMembers);
		this.declarationCost = Math.max(0, declarationCost);
		this.killScore = Math.max(0, killScore);
		this.villageLifeScore = Math.max(0, villageLifeScore);
		this.winnerBankReward = Math.max(0, winnerBankReward);
	}

	private Duration positive(Duration value, Duration fallback) {
		return value == null || value.isZero() || value.isNegative() ? fallback : value;
	}

	private Duration nonNegative(Duration value, Duration fallback) {
		return value == null || value.isNegative() ? fallback : value;
	}
}
