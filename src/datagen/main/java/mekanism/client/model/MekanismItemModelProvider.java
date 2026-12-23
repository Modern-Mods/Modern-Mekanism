package mekanism.client.model;

import com.google.common.collect.Table.Cell;
import java.util.Set;
import mekanism.common.Mekanism;
import mekanism.common.registration.impl.ItemRegistryObject;
import mekanism.common.registries.MekanismItems;
import mekanism.common.resource.PrimaryResource;
import mekanism.common.resource.ResourceType;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.server.packs.resources.ResourceManager;

public class MekanismItemModelProvider extends BaseItemModelProvider {

    public MekanismItemModelProvider(PackOutput output, ResourceManager resourceManager) {
        super(output, Mekanism.MODID, resourceManager);
    }

    //Items with a custom client item definition (items/*.json written by hand: special renderers, buckets, properties...)
    private static final Set<String> CUSTOM_DEFINITIONS = Set.of(
          "advanced_energy_cube", "advanced_fluid_tank", "atomic_disassembler", "basic_energy_cube", "basic_fluid_tank", "brine_bucket",
          "cardboard_box", "chlorine_bucket", "configuration_card", "configurator", "crafting_formula", "creative_energy_cube",
          "creative_fluid_tank", "electric_bow", "elite_energy_cube", "elite_fluid_tank", "ethene_bucket", "flamethrower", "free_runners",
          "free_runners_armored", "geiger_counter", "hdpe_elytra", "heavy_water_bucket", "hydrofluoric_acid_bucket", "hydrogen_bucket",
          "hydrogen_chloride_bucket", "jetpack", "jetpack_armored", "lithium_bucket", "meka_tool", "nutritional_paste_bucket", "oxygen_bucket",
          "qio_drive_array", "robit", "scuba_mask", "scuba_tank", "sodium_bucket", "steam_bucket", "sulfuric_acid_bucket", "sulfur_dioxide_bucket",
          "sulfur_trioxide_bucket", "superheated_sodium_bucket", "ultimate_energy_cube", "ultimate_fluid_tank", "uranium_hexafluoride_bucket",
          "uranium_oxide_bucket"
    );

    @Override
    protected void registerModels() {
        standardItemDefinitions(CUSTOM_DEFINITIONS, true);
        registerModules(MekanismItems.ITEMS);
        for (Cell<ResourceType, PrimaryResource, ItemRegistryObject<Item>> item : MekanismItems.PROCESSED_RESOURCES.cellSet()) {
            Identifier texture = itemTexture(item.getValue());
            if (textureExists(texture)) {
                generated(item.getValue(), texture);
            } else {
                //If the texture does not exist fallback to the default texture
                resource(item.getValue(), item.getRowKey().getRegistryPrefix());
            }
        }
    }
}