package pl.kiosel.villages.data;

import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

public interface MutableEntity {

	void markChanged();

	void markUnchanged();

	default boolean markUnchanged(long expectedVersion) {
		if (this.getChangeVersion() != expectedVersion) {
			return false;
		}
		this.markUnchanged();
		return true;
	}

	boolean wasChanged();

	default long getChangeVersion() {
		return this.wasChanged() ? 1L : 0L;
	}

	UnitType getType();

	String getName();

	default String getIdentityKey() {
		return this.getType() + ":" + this.getName();
	}

	static <T extends MutableEntity> Set<String> names(Iterable<T> entities) {
		return StreamSupport.stream(entities.spliterator(), false)
				.map(MutableEntity::getName)
				.collect(Collectors.toSet());
	}

	enum UnitType {
		VILLAGE,
		OUTPOST,
		OFFLINE_USER,
		RANK,
		REGION,
		USER
	}

}
