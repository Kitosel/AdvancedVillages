package pl.kiosel.villages.data.village.features.logs;

import java.time.Instant;
import java.util.*;

public record VillageLogEntry(UUID id, UUID villageId, VillageLogType type, UUID actorId, String actorName,
							  Instant createdAt, Map<String, String> details) {

	public VillageLogEntry(UUID id, UUID villageId, VillageLogType type,
						   UUID actorId, String actorName, Instant createdAt,
						   Map<String, String> details) {
		this.id = Objects.requireNonNull(id, "id");
		this.villageId = Objects.requireNonNull(villageId, "villageId");
		this.type = Objects.requireNonNull(type, "type");
		this.actorId = actorId;
		this.actorName = actorName == null ? "" : actorName;
		this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
		this.details = Collections.unmodifiableMap(new LinkedHashMap<>(details));
	}
}
