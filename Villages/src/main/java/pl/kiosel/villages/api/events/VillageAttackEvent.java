package pl.kiosel.villages.api.events;

import lombok.Getter;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import pl.kiosel.villages.data.village.Village;

public class VillageAttackEvent extends VillageEvent implements Cancellable {

    @Getter private Player attacker;
    private boolean cancelled;

    public VillageAttackEvent(Village village, Player player) {
        super(village, player);
        this.attacker = player;
    }

    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    @Override
    public void setCancelled(boolean cancel) {
        this.cancelled = cancel;
    }
}
