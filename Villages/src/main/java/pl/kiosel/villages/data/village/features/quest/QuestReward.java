package pl.kiosel.villages.data.village.features.quest;

public record QuestReward(int bank, int experience, int points) {

	public QuestReward(int bank, int experience, int points) {
		this.bank = Math.max(0, bank);
		this.experience = Math.max(0, experience);
		this.points = Math.max(0, points);
	}

}
