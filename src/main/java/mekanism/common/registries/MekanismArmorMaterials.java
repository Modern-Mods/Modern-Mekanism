package mekanism.common.registries;

import java.util.Collections;
import java.util.Map;
import mekanism.common.Mekanism;
import mekanism.common.config.MekanismConfig;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;

/**
 * Note: Armor materials are no longer registered in 26.1, they are plain records. These are accessed lazily (when the items are created during item registration) so
 * the startup config values are available.
 */
public class MekanismArmorMaterials {

    private MekanismArmorMaterials() {
    }

    //Our armor does not support repairing via the repair tag (none of it has durability) so this is just a placeholder
    private static final TagKey<Item> NO_REPAIR = TagKey.create(Registries.ITEM, Mekanism.rl("repairs_nothing"));

    public static final ArmorMaterial HAZMAT = create("hazmat", Collections.emptyMap(), 0, 0, 0);
    public static final ArmorMaterial SCUBA_MASK = registerEnchantableSpecial("scuba_mask");
    public static final ArmorMaterial SCUBA_GEAR = registerBaseSpecial("scuba_gear");
    public static final ArmorMaterial FREE_RUNNERS = registerBaseSpecial("free_runners");
    public static final ArmorMaterial ARMORED_FREE_RUNNERS = create("armored_free_runners",
          Map.of(ArmorType.BOOTS, MekanismConfig.startup.armoredFreeRunnerArmor.get()), 0,
          MekanismConfig.startup.armoredFreeRunnerToughness.get(),
          MekanismConfig.startup.armoredFreeRunnerKnockbackResistance.get()
    );
    public static final ArmorMaterial JETPACK = registerBaseSpecial("jetpack");
    public static final ArmorMaterial ARMORED_JETPACK = create("armored_jetpack",
          Map.of(ArmorType.CHESTPLATE, MekanismConfig.startup.armoredJetpackArmor.get()), 0,
          MekanismConfig.startup.armoredJetpackToughness.get(),
          MekanismConfig.startup.armoredJetpackKnockbackResistance.get()
    );
    // This is unused for the most part; toughness / damage reduction is handled manually, though it can fall back to netherite values
    public static final ArmorMaterial MEKASUIT = create("mekasuit", Map.of(
                ArmorType.BOOTS, MekanismConfig.startup.mekaSuitBootsArmor.get(),
                ArmorType.LEGGINGS, MekanismConfig.startup.mekaSuitPantsArmor.get(),
                ArmorType.CHESTPLATE, MekanismConfig.startup.mekaSuitBodyArmorArmor.get(),
                ArmorType.HELMET, MekanismConfig.startup.mekaSuitHelmetArmor.get()
          ), 0,
          MekanismConfig.startup.mekaSuitToughness.get(),
          MekanismConfig.startup.mekaSuitKnockbackResistance.get()
    );

    private static ArmorMaterial registerBaseSpecial(String name) {
        return create(name, Collections.emptyMap(), 0, 0, 0);
    }

    private static ArmorMaterial registerEnchantableSpecial(String name) {
        //Same enchantment value as iron and turtle
        return create(name, Collections.emptyMap(), 9, 0, 0);
    }

    private static ArmorMaterial create(String name, Map<ArmorType, Integer> defense, int enchantmentValue, float toughness, float knockbackResistance) {
        ResourceKey<EquipmentAsset> assetId = ResourceKey.create(EquipmentAssets.ROOT_ID, Mekanism.rl(name));
        return new ArmorMaterial(0, defense, enchantmentValue, SoundEvents.ARMOR_EQUIP_GENERIC, toughness, knockbackResistance, NO_REPAIR, assetId);
    }
}
