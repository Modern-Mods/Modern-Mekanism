package mekanism.tools.common.material.impl.vanilla;

import mekanism.tools.common.material.VanillaPaxelMaterial;
import net.minecraft.world.item.ToolMaterial;

public class NetheritePaxelMaterialDefaults extends VanillaPaxelMaterial {

    @Override
    public ToolMaterial getVanillaTier() {
        return ToolMaterial.NETHERITE;
    }

    @Override
    public float getPaxelDamage() {
        return 6;
    }

    @Override
    public String getRegistryPrefix() {
        return "netherite";
    }
}
