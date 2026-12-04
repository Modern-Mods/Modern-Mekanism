package mekanism.client.model;

import java.util.function.BiConsumer;
import net.minecraft.client.data.models.model.ModelInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;

public abstract class BaseBlockModelProvider extends ModelWriter {

    public BaseBlockModelProvider(String modid, BiConsumer<Identifier, ModelInstance> output, ResourceManager resourceManager) {
        super(modid, output, resourceManager);
    }

    public Identifier cubeAll(String name, Identifier texture) {
        return model(name, mcLoc("block/cube_all"), "all", texture);
    }

    public Identifier cubeBottomTop(String name, Identifier side, Identifier bottom, Identifier top) {
        return model(name, mcLoc("block/cube_bottom_top"), "side", side, "bottom", bottom, "top", top);
    }

    public Identifier sideBottomTop(String name, Identifier parent, Identifier texture) {
        return model(name, parent, "side", texture, "bottom", texture, "top", texture);
    }
}
