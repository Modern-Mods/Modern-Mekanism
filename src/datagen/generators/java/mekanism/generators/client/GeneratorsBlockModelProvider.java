package mekanism.generators.client;

import java.util.function.BiConsumer;
import mekanism.client.model.BaseBlockModelProvider;
import mekanism.generators.common.MekanismGenerators;
import net.minecraft.client.data.models.model.ModelInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;

public class GeneratorsBlockModelProvider extends BaseBlockModelProvider {

    public GeneratorsBlockModelProvider(BiConsumer<Identifier, ModelInstance> output, ResourceManager resourceManager) {
        super(MekanismGenerators.MODID, output, resourceManager);
    }
}
