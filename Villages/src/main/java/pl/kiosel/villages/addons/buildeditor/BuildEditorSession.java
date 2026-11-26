package pl.kiosel.villages.addons.buildeditor;

import org.bukkit.Location;

import java.util.UUID;

record BuildEditorSession(UUID playerId, int level, Location origin, Location returnLocation, BuildEditorBounds bounds,
						  BuildEditorBounds cleanupBounds, BuildEditorPlayerState playerState, boolean newLevel,
						  BuildEditorType type) {

	BuildEditorSession(UUID playerId, int level, Location origin, Location returnLocation,
					   BuildEditorBounds bounds, BuildEditorBounds cleanupBounds,
					   BuildEditorPlayerState playerState, boolean newLevel, BuildEditorType type) {
		this.playerId = playerId;
		this.level = level;
		this.origin = origin.clone();
		this.returnLocation = returnLocation.clone();
		this.bounds = bounds;
		this.cleanupBounds = cleanupBounds;
		this.playerState = playerState;
		this.newLevel = newLevel;
		this.type = type;
	}

	public Location origin() {
		return origin.clone();
	}

	public Location returnLocation() {
		return returnLocation.clone();
	}

}
