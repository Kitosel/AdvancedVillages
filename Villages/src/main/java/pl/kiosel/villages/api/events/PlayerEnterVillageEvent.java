package pl.kiosel.villages.api.events;

import lombok.Getter;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;
import pl.kiosel.villages.data.village.Village;

@Getter
public class PlayerEnterVillageEvent extends VillageEvent {

    private static final HandlerList HANDLERS_LIST = new HandlerList();

    public PlayerEnterVillageEvent(Village village, Player player) {
        super(village, player);
    }

	@Override
    public @NotNull HandlerList getHandlers() {
        return HANDLERS_LIST;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS_LIST;
    }
}