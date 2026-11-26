package pl.kiosel.villages.data.village.features.diplomacy;

import java.time.Instant;
import java.util.UUID;

public record AllianceRequest(UUID senderVillageId, UUID targetVillageId, Instant createdAt, Instant expiresAt) {

	public AllianceRequest(UUID senderVillageId, UUID targetVillageId,
						   Instant createdAt, Instant expiresAt) {
		this.senderVillageId = senderVillageId;
		this.targetVillageId = targetVillageId;
		this.createdAt = createdAt == null ? Instant.now() : createdAt;
		this.expiresAt = expiresAt;
	}

	public boolean isExpired(Instant now) {
		return this.expiresAt == null || !this.expiresAt.isAfter(now);
	}
}
