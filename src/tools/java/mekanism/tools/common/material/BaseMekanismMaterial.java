package mekanism.tools.common.material;

import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.NotNull;

public interface BaseMekanismMaterial extends IPaxelMaterial {

    int getShieldDurability();

    int getUses();

    float getSpeed();

    float getAttackDamageBonus();

    int getEnchantmentValue();

    TagKey<Block> getIncorrectBlocksForDrops();

    TagKey<Item> getRepairTag();

    default ToolMaterial toToolMaterial() {
        return new ToolMaterial(getIncorrectBlocksForDrops(), getUses(), getSpeed(), getAttackDamageBonus(), getEnchantmentValue(), getRepairTag());
    }

    @Override
    default ToolMaterial toPaxelMaterial() {
        return new ToolMaterial(getIncorrectBlocksForDrops(), getPaxelDurability(), getPaxelEfficiency(), getAttackDamageBonus(), getPaxelEnchantability(), getRepairTag());
    }

    default float getSwordDamage() {
        return 3;
    }

    default float getSwordAtkSpeed() {
        return -2.4F;
    }

    default float getShovelDamage() {
        return 1.5F;
    }

    default float getShovelAtkSpeed() {
        return -3.0F;
    }

    float getAxeDamage();

    float getAxeAtkSpeed();

    default float getPickaxeDamage() {
        return 1;
    }

    default float getPickaxeAtkSpeed() {
        return -2.8F;
    }

    default float getHoeDamage() {
        //Default to match the vanilla hoe's implementation of being negative the attack damage of the material
        return -getAttackDamageBonus();
    }

    default float getHoeAtkSpeed() {
        return getAttackDamageBonus() - 3.0F;
    }

    @Override
    default float getPaxelDamage() {
        return getAxeDamage() + 1;
    }

    @Override
    default int getPaxelDurability() {
        return 2 * getUses();
    }

    @Override
    default float getPaxelEfficiency() {
        return getSpeed();
    }

    @Override
    default int getPaxelEnchantability() {
        return getEnchantmentValue();
    }

    String getRegistryPrefix();

    default boolean burnsInFire() {
        return true;
    }

    //Armor material related helpers
    float toughness();

    float knockbackResistance();

    Holder<SoundEvent> equipSound();

    int getDefense(ArmorType type);

    int getDurabilityForType(ArmorType type);
}
