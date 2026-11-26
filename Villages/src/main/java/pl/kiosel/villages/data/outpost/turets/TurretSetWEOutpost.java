package pl.kiosel.villages.data.outpost.turets;

import org.bukkit.Material;
import org.bukkit.World;
import pl.kiosel.villages.data.village.turets.Turret;

public class TurretSetWEOutpost extends Turret {

	@Override
	public void setTurret(World world, int x, int y, int z) {
		set(world, x, y, z, Material.LODESTONE);
	}
}
