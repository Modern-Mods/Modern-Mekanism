package mekanism.client.model;

import java.util.function.BiConsumer;
import mekanism.common.Mekanism;
import net.minecraft.client.data.models.model.ModelInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;

public class MekanismBlockModelProvider extends BaseBlockModelProvider {

    public MekanismBlockModelProvider(BiConsumer<Identifier, ModelInstance> output, ResourceManager resourceManager) {
        super(Mekanism.MODID, output, resourceManager);
    }
}
