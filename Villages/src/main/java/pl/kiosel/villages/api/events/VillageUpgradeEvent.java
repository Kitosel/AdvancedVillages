package pl.kiosel.villages.api.events;

import lombok.Getter;
import lombok.Setter;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.inventory.ItemStack;
import pl.kiosel.villages.data.village.Upgrade;
import pl.kiosel.villages.data.village.Village;

import java.util.List;

public class VillageUpgradeEvent extends VillageEvent implements Cancellable {

    private boolean cancelled;
	@Getter @Setter
	private Upgrade actualUpgrade;
	@Getter @Setter
	private Upgrade nextUpgrade;
	@Getter @Setter
	private int moneyCost;
	@Getter @Setter
	private List<ItemStack> items;

    public VillageUpgradeEvent(Village village, Player player, Upgrade actualUpgrade, Upgrade nextUpgrade,
							   int moneyCost, List<ItemStack> items) {
        super(village, player);
		this.actualUpgrade = actualUpgrade;
		this.nextUpgrade = nextUpgrade;
		this.moneyCost = moneyCost;
		this.items = items;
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
