package pl.kiosel.villages.data.village.features.quest;

import java.time.Duration;

public record VillageQuestView(QuestDefinition definition, int progress,
							   boolean completed, boolean active,
							   Duration untilReset) {

}
