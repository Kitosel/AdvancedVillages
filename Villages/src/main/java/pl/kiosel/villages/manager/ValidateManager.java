package pl.kiosel.villages.manager;

import pl.kiosel.villages.AdvancedVillages;

public class ValidateManager {

	private ValidateManager() {}

	public static ValidTag validateVillageTag(String tag, int maxLength) {
		if (tag == null || tag.isEmpty())
			return ValidTag.EMPTY;

		if (tag.contains(" "))
			return ValidTag.HAS_SPACES;

		if (maxLength > 0 && tag.length() > maxLength)
			return ValidTag.TOO_LONG;

		if (!tag.matches("^[a-zA-Z0-9_]+$"))
			return ValidTag.INVALID_CHARACTERS;

		if (AdvancedVillages.getInstance().getVillageManager().tagExists(tag))
			return ValidTag.OCCUPIED;
		return ValidTag.VALID;
	}

	public static ValidTag validateOutpostName(String tag, int maxLength) {
		if (tag == null || tag.isEmpty())
			return ValidTag.EMPTY;

		if (tag.contains(" "))
			return ValidTag.HAS_SPACES;

		if (maxLength > 0 && tag.length() > maxLength)
			return ValidTag.TOO_LONG;

		if (!tag.matches("^[a-zA-Z0-9_]+$"))
			return ValidTag.INVALID_CHARACTERS;

		//if (AdvancedVillages.getInstance().getOutpostManager().count(tag))
		//	return ValidTag.OCCUPIED;
		return ValidTag.VALID;
	}

	public enum ValidTag {
		VALID, EMPTY, HAS_SPACES, TOO_LONG, INVALID_CHARACTERS, OCCUPIED
	}
}
