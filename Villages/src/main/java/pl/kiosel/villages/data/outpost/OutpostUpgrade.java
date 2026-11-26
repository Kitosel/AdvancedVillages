package pl.kiosel.villages.data.outpost;

import lombok.Getter;
import org.bukkit.Material;
import pl.kiosel.rosacore.compatibility.ZMaterial;

public enum OutpostUpgrade {

    IRON(1, ZMaterial.IRON_INGOT),
    GOLD(2, ZMaterial.GOLD_INGOT),
    EMERALD(3, ZMaterial.EMERALD),
    DIAMOND(4, ZMaterial.DIAMOND),
	NETHERITE(5, ZMaterial.NETHERITE_INGOT),
	WORLDEDIT(73, ZMaterial.WOODEN_AXE),
	RESET(99, ZMaterial.BARRIER);

    @Getter private final int level;
    @Getter private final ZMaterial material;

    OutpostUpgrade(int level, ZMaterial material) {
        this.level = level;
        this.material = material;
    }

    public static Material getMaterialByLevel(int x) {
		return getByLevel(x).material.getMaterial().orElse(Material.STONE);
	}

	public static OutpostUpgrade getByLevel(int x) {
		for (OutpostUpgrade upgrade : values()) {
			if (upgrade.level == x)
				return upgrade;
		}
		return RESET;
	}
}
