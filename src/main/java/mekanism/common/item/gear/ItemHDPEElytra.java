package mekanism.common.item.gear;

import mekanism.common.Mekanism;
import mekanism.common.registries.MekanismItems;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.item.enchantment.Repairable;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;

/**
 * Note: {@code ElytraItem} no longer exists, elytra behavior is now defined by data components (glider + equippable), so this applies the same ones vanilla's elytra uses.
 */
public class ItemHDPEElytra extends Item {

    private static final ResourceKey<EquipmentAsset> ASSET_ID = ResourceKey.create(EquipmentAssets.ROOT_ID, Mekanism.rl("hdpe_elytra"));

    public ItemHDPEElytra(Properties properties) {
        super(properties.component(DataComponents.GLIDER, Unit.INSTANCE)
              .component(DataComponents.EQUIPPABLE, Equippable.builder(EquipmentSlot.CHEST)
                    .setEquipSound(SoundEvents.ARMOR_EQUIP_ELYTRA)
                    .setAsset(ASSET_ID)
                    .setDamageOnHurt(false)
                    .build())
              .delayedComponent(DataComponents.REPAIRABLE, context -> new Repairable(HolderSet.direct(context.getOrThrow(MekanismItems.HDPE_SHEET.getKey()))))
        );
    }
}
