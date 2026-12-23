package mekanism.tools.common;

import mekanism.common.HandwrittenResourceProvider;
import mekanism.common.HandwrittenResources;
import mekanism.common.recipe.DataGenIngredients;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.PackType;
import java.util.concurrent.CompletableFuture;
import mekanism.common.BasePackMetadataGenerator;
import mekanism.common.MekanismDataGenerator;
import mekanism.common.PersistingDisabledProvidersProvider;
import mekanism.tools.client.ToolsEquipmentAssetProvider;
import mekanism.tools.client.ToolsItemModelProvider;
import mekanism.tools.client.ToolsLangProvider;
import mekanism.tools.client.ToolsSpriteSourceProvider;
import mekanism.tools.common.recipe.ToolsRecipeProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;

@EventBusSubscriber(modid = MekanismTools.MODID)
public class ToolsDataGenerator {

    private ToolsDataGenerator() {
    }

    @SubscribeEvent
    public static void gatherData(GatherDataEvent.Client event) {
        MekanismDataGenerator.bootstrapConfigs(MekanismTools.MODID);
        PackOutput output = event.getGenerator().getPackOutput();
        ResourceManager resourceManager = event.getResourceManager(PackType.CLIENT_RESOURCES);
        CompletableFuture<HolderLookup.Provider> lookupProvider = event.getLookupProvider().thenApply(DataGenIngredients::bootstrap);
        event.addProvider(new BasePackMetadataGenerator(output, ToolsLang.PACK_DESCRIPTION));
        //Client side data generators
        event.addProvider(new ToolsLangProvider(output));
        event.addProvider(new ToolsSpriteSourceProvider(output, lookupProvider));
        event.addProvider(new ToolsItemModelProvider(output, resourceManager));
        event.addProvider(new HandwrittenResourceProvider(output, MekanismTools.MODID + " models", HandwrittenResources.handwritten(output, MekanismTools.MODID), ""));
        event.addProvider(new ToolsEquipmentAssetProvider(output));
        //Server side data generators
        event.addProvider(new ToolsTagProvider(output, lookupProvider));
        event.addProvider(new ToolsRecipeProvider.Runner(output, lookupProvider));
        event.addProvider(new ToolsAdvancementProvider(output, lookupProvider));
        //Data generator to help with persisting data when porting across MC versions when optional deps aren't updated yet
        // DO NOT ADD OTHERS AFTER THIS ONE
        PersistingDisabledProvidersProvider.addDisabledEmiProvider(event, MekanismTools.MODID);
    }
}