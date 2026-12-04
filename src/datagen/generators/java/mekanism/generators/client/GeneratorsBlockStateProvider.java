package mekanism.generators.client;

import mekanism.client.state.BaseBlockStateProvider;
import mekanism.generators.common.MekanismGenerators;
import mekanism.generators.common.registries.GeneratorsFluids;
import net.minecraft.data.PackOutput;
import net.minecraft.server.packs.resources.ResourceManager;

public class GeneratorsBlockStateProvider extends BaseBlockStateProvider<GeneratorsBlockModelProvider> {

    public GeneratorsBlockStateProvider(PackOutput output, ResourceManager resourceManager) {
        super(output, MekanismGenerators.MODID, resourceManager, GeneratorsBlockModelProvider::new);
    }

    @Override
    protected void registerStatesAndModels() {
        registerFluidBlockStates(GeneratorsFluids.FLUIDS);
    }
}