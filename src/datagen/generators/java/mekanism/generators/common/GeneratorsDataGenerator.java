package mekanism.generators.common;

import mekanism.common.HandwrittenResourceProvider;
import mekanism.common.HandwrittenResources;
import mekanism.common.recipe.DataGenIngredients;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.PackType;
import java.util.concurrent.CompletableFuture;
import mekanism.common.BasePackMetadataGenerator;
import mekanism.common.MekanismDataGenerator;
import mekanism.common.PersistingDisabledProvidersProvider;
import mekanism.generators.client.GeneratorsBlockStateProvider;
import mekanism.generators.client.GeneratorsItemModelProvider;
import mekanism.generators.client.GeneratorsLangProvider;
import mekanism.generators.client.GeneratorsSoundProvider;
import mekanism.generators.client.GeneratorsSpriteSourceProvider;
import mekanism.generators.common.loot.GeneratorsLootProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;

@EventBusSubscriber(modid = MekanismGenerators.MODID)
public class GeneratorsDataGenerator {

    private GeneratorsDataGenerator() {
    }

    @SubscribeEvent
    public static void gatherData(GatherDataEvent.Client event) {
        MekanismDataGenerator.bootstrapConfigs(MekanismGenerators.MODID);
        PackOutput output = event.getGenerator().getPackOutput();
        ResourceManager resourceManager = event.getResourceManager(PackType.CLIENT_RESOURCES);
        GeneratorsDatapackRegistryProvider drProvider = new GeneratorsDatapackRegistryProvider(output, event.getLookupProvider());
        CompletableFuture<HolderLookup.Provider> lookupProvider = drProvider.getRegistryProvider().thenApply(DataGenIngredients::bootstrap);
        event.addProvider(new BasePackMetadataGenerator(output, GeneratorsLang.PACK_DESCRIPTION));
        //Client side data generators
        event.addProvider(new GeneratorsLangProvider(output));
        event.addProvider(new GeneratorsSoundProvider(output));
        event.addProvider(new GeneratorsSpriteSourceProvider(output, lookupProvider));
        event.addProvider(new GeneratorsItemModelProvider(output, resourceManager));
        event.addProvider(new HandwrittenResourceProvider(output, MekanismGenerators.MODID + " models", HandwrittenResources.handwritten(output, MekanismGenerators.MODID), ""));
        event.addProvider(new GeneratorsBlockStateProvider(output, resourceManager));
        //Server side data generators
        event.addProvider(new GeneratorsTagProvider(output, lookupProvider));
        event.addProvider(new GeneratorsLootProvider(output, lookupProvider));
        event.addProvider(drProvider);
        event.addProvider(new GeneratorsRecipeProvider.Runner(output, lookupProvider));
        event.addProvider(new GeneratorsAdvancementProvider(output, lookupProvider));
        //Data generator to help with persisting data when porting across MC versions when optional deps aren't updated yet
        // DO NOT ADD OTHERS AFTER THIS ONE
        PersistingDisabledProvidersProvider.addDisabledEmiProvider(event, MekanismGenerators.MODID);
    }
}