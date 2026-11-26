package pl.kiosel.villages.data.village.features.development;

import java.util.*;

public record DevelopmentNode(String id, int cost, int requiredVillageLevel, Set<String> requirements,
							  Map<DevelopmentBonus, Integer> bonuses) {

	public DevelopmentNode(String id, int cost, int requiredVillageLevel,
						   Set<String> requirements, Map<DevelopmentBonus, Integer> bonuses) {
		this.id = id;
		this.cost = cost;
		this.requiredVillageLevel = requiredVillageLevel;
		this.requirements = Collections.unmodifiableSet(new LinkedHashSet<>(requirements));
		this.bonuses = Collections.unmodifiableMap(new EnumMap<>(bonuses));
	}
}
