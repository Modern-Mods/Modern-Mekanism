package mekanism.additions.common;

import mekanism.common.HandwrittenResourceProvider;
import mekanism.common.HandwrittenResources;
import mekanism.common.recipe.DataGenIngredients;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.PackType;
import java.util.concurrent.CompletableFuture;
import mekanism.additions.client.AdditionsBlockStateProvider;
import mekanism.additions.client.AdditionsItemModelProvider;
import mekanism.additions.client.AdditionsLangProvider;
import mekanism.additions.client.AdditionsSoundProvider;
import mekanism.additions.client.AdditionsSpriteSourceProvider;
import mekanism.additions.common.loot.AdditionsLootProvider;
import mekanism.additions.common.recipe.AdditionsRecipeProvider;
import mekanism.common.BasePackMetadataGenerator;
import mekanism.common.MekanismDataGenerator;
import mekanism.common.PersistingDisabledProvidersProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;

@EventBusSubscriber(modid = MekanismAdditions.MODID)
public class AdditionsDataGenerator {

    private AdditionsDataGenerator() {
    }

    @SubscribeEvent
    public static void gatherData(GatherDataEvent.Client event) {
        MekanismDataGenerator.bootstrapConfigs(MekanismAdditions.MODID);
        PackOutput output = event.getGenerator().getPackOutput();
        ResourceManager resourceManager = event.getResourceManager(PackType.CLIENT_RESOURCES);
        AdditionsDatapackRegistryProvider drProvider = new AdditionsDatapackRegistryProvider(output, event.getLookupProvider());
        CompletableFuture<HolderLookup.Provider> lookupProvider = drProvider.getRegistryProvider().thenApply(DataGenIngredients::bootstrap);
        event.addProvider(new BasePackMetadataGenerator(output, AdditionsLang.PACK_DESCRIPTION));
        //Client side data generators
        event.addProvider(new AdditionsLangProvider(output));
        event.addProvider(new AdditionsSoundProvider(output));
        event.addProvider(new AdditionsSpriteSourceProvider(output, lookupProvider));
        event.addProvider(new AdditionsItemModelProvider(output, resourceManager));
        event.addProvider(new HandwrittenResourceProvider(output, MekanismAdditions.MODID + " models", HandwrittenResources.handwritten(output, MekanismAdditions.MODID), ""));
        event.addProvider(new AdditionsBlockStateProvider(output, resourceManager));
        //Server side data generators
        event.addProvider(new AdditionsTagProvider(output, lookupProvider));
        event.addProvider(new AdditionsLootProvider(output, lookupProvider));
        event.addProvider(drProvider);
        event.addProvider(new AdditionsDataMapsProvider(output, lookupProvider));
        event.addProvider(new AdditionsRecipeProvider.Runner(output, lookupProvider));
        event.addProvider(new AdditionsAdvancementProvider(output, lookupProvider));
        //Data generator to help with persisting data when porting across MC versions when optional deps aren't updated yet
        // DO NOT ADD OTHERS AFTER THIS ONE
        PersistingDisabledProvidersProvider.addDisabledEmiProvider(event, MekanismAdditions.MODID);
    }
}