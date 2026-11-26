package pl.kiosel.villages.data.village.features.diplomacy;

import java.time.Instant;
import java.util.UUID;

public record VillageAlliance(UUID id, UUID firstVillageId, UUID secondVillageId, Instant createdAt) {

	public VillageAlliance(UUID id, UUID firstVillageId, UUID secondVillageId, Instant createdAt) {
		this.id = id == null ? UUID.randomUUID() : id;
		this.firstVillageId = firstVillageId;
		this.secondVillageId = secondVillageId;
		this.createdAt = createdAt == null ? Instant.now() : createdAt;
	}

	public boolean contains(UUID villageId) {
		return this.firstVillageId.equals(villageId) || this.secondVillageId.equals(villageId);
	}

	public UUID getOther(UUID villageId) {
		if (this.firstVillageId.equals(villageId)) {
			return this.secondVillageId;
		}
		if (this.secondVillageId.equals(villageId)) {
			return this.firstVillageId;
		}
		return null;
	}
}
