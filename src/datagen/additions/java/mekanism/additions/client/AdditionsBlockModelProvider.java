package mekanism.additions.client;

import java.util.function.BiConsumer;
import mekanism.client.model.BaseBlockModelProvider;
import mekanism.additions.common.MekanismAdditions;
import net.minecraft.client.data.models.model.ModelInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;

public class AdditionsBlockModelProvider extends BaseBlockModelProvider {

    public AdditionsBlockModelProvider(BiConsumer<Identifier, ModelInstance> output, ResourceManager resourceManager) {
        super(MekanismAdditions.MODID, output, resourceManager);
    }
}
