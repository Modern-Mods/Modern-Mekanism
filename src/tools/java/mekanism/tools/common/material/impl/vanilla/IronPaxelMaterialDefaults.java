package mekanism.tools.common.material.impl.vanilla;

import mekanism.tools.common.material.VanillaPaxelMaterial;
import net.minecraft.world.item.ToolMaterial;

public class IronPaxelMaterialDefaults extends VanillaPaxelMaterial {

    @Override
    public ToolMaterial getVanillaTier() {
        return ToolMaterial.IRON;
    }

    @Override
    public float getPaxelDamage() {
        return 7;
    }

    @Override
    public String getRegistryPrefix() {
        return "iron";
    }
}
