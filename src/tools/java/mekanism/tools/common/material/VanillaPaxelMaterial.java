package mekanism.tools.common.material;

import net.minecraft.world.item.ToolMaterial;

public abstract class VanillaPaxelMaterial implements IPaxelMaterial {

    public abstract ToolMaterial getVanillaTier();

    public abstract String getRegistryPrefix();

    @Override
    public int getPaxelDurability() {
        return 2 * getVanillaTier().durability();
    }

    @Override
    public float getPaxelEfficiency() {
        return getVanillaTier().speed();
    }

    @Override
    public int getPaxelEnchantability() {
        return getVanillaTier().enchantmentValue();
    }

    @Override
    public ToolMaterial toPaxelMaterial() {
        ToolMaterial tier = getVanillaTier();
        return new ToolMaterial(tier.incorrectBlocksForDrops(), getPaxelDurability(), getPaxelEfficiency(), tier.attackDamageBonus(), getPaxelEnchantability(), tier.repairItems());
    }
}
