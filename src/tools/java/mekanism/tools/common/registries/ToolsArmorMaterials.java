package mekanism.tools.common.registries;

import java.util.EnumMap;
import mekanism.tools.common.MekanismTools;
import mekanism.tools.common.material.BaseMekanismMaterial;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;

/**
 * Armor materials are no longer registered, they are plain records. They are created lazily (when the items are created) so that the startup config values are available.
 */
public class ToolsArmorMaterials {

    private ToolsArmorMaterials() {
    }

    public static ResourceKey<EquipmentAsset> assetId(BaseMekanismMaterial material) {
        return ResourceKey.create(EquipmentAssets.ROOT_ID, MekanismTools.rl(material.getRegistryPrefix()));
    }

    public static ArmorMaterial create(BaseMekanismMaterial material) {
        EnumMap<ArmorType, Integer> defense = new EnumMap<>(ArmorType.class);
        for (ArmorType type : ArmorType.values()) {
            if (type != ArmorType.BODY) {
                int providedDefense = material.getDefense(type);
                if (providedDefense > 0) {
                    defense.put(type, providedDefense);
                }
            }
        }
        //Note: Durability is set per piece based on the config, so the durability multiplier of the material is not used
        return new ArmorMaterial(0, defense, material.getEnchantmentValue(), material.equipSound(), material.toughness(), material.knockbackResistance(),
              material.getRepairTag(), assetId(material));
    }
}
