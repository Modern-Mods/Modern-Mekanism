package mekanism.common.item.gear;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import org.jetbrains.annotations.NotNull;

/**
 * Replacement for the old {@code ArmorItem}, which no longer exists as of 26.1. Armor is now defined purely via data components, so this applies the same ones vanilla would
 * ({@link Item.Properties#humanoidArmor(ArmorMaterial, ArmorType)}) except that it only sets a durability and enchantability when the material actually has them.
 */
public abstract class ItemSpecialArmor extends Item {

    protected final ArmorMaterial material;
    protected final ArmorType armorType;

    protected ItemSpecialArmor(ArmorMaterial material, ArmorType armorType, Properties properties) {
        super(applyArmor(properties, material, armorType));
        this.material = material;
        this.armorType = armorType;
    }

    public static Properties applyArmor(Properties properties, ArmorMaterial material, ArmorType armorType) {
        if (material.durability() > 0) {
            properties.durability(armorType.getDurability(material.durability()));
        }
        properties.attributes(material.createAttributes(armorType));
        if (material.enchantmentValue() > 0) {
            properties.enchantable(material.enchantmentValue());
        }
        return properties.component(DataComponents.EQUIPPABLE, Equippable.builder(armorType.getSlot()).setEquipSound(material.equipSound()).setAsset(material.assetId()).build());
    }

    public ArmorType getType() {
        return armorType;
    }

    public ArmorMaterial getMaterial() {
        return material;
    }

    public EquipmentSlot getEquipmentSlot() {
        return armorType.getSlot();
    }

    public boolean isEnchantable(@NotNull ItemStack stack) {
        return material.enchantmentValue() > 0 && stack.getMaxStackSize() == 1;
    }

    @Override
    public boolean isPrimaryItemFor(@NotNull ItemStack stack, @NotNull Holder<Enchantment> enchantment) {
        return isEnchantable(stack) && super.isPrimaryItemFor(stack, enchantment);
    }

    @Override
    public boolean supportsEnchantment(@NotNull ItemStack stack, @NotNull Holder<Enchantment> enchantment) {
        return isEnchantable(stack) && super.supportsEnchantment(stack, enchantment);
    }
}
