package mekanism.generators.client;

import java.util.Set;
import mekanism.client.model.BaseItemModelProvider;
import mekanism.generators.common.MekanismGenerators;
import mekanism.generators.common.registries.GeneratorsItems;
import net.minecraft.data.PackOutput;
import net.minecraft.server.packs.resources.ResourceManager;

public class GeneratorsItemModelProvider extends BaseItemModelProvider {

    public GeneratorsItemModelProvider(PackOutput output, ResourceManager resourceManager) {
        super(output, MekanismGenerators.MODID, resourceManager);
    }

    //Items with a custom client item definition (items/*.json written by hand: special renderers, buckets, properties...)
    private static final Set<String> CUSTOM_DEFINITIONS = Set.of(
          "advanced_solar_generator", "bioethanol_bucket", "deuterium_bucket", "fusion_fuel_bucket", "tritium_bucket", "wind_generator"
    );

    @Override
    protected void registerModels() {
        standardItemDefinitions(CUSTOM_DEFINITIONS, false);
        registerModules(GeneratorsItems.ITEMS);
        registerGenerated(GeneratorsItems.HOHLRAUM, GeneratorsItems.SOLAR_PANEL, GeneratorsItems.TURBINE_BLADE);
    }
}