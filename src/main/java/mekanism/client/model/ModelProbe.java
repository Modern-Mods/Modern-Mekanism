package mekanism.client.model;

import java.util.ArrayList;
import java.util.List;
import mekanism.api.annotations.NothingNullByDefault;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.util.RandomSource;

/**
 * Helper for looking inside the models of every block while the models are being baked, to find the ones that were baked by one of our geometries.
 * <p>
 * Models of other mods are not guaranteed to be able to give their parts without a level (FramedBlocks, for example, throws), and a failure there must never
 * break the loading of all the models, so those models are just treated as not being ours.
 */
@NothingNullByDefault
public final class ModelProbe {

    private ModelProbe() {
    }

    public static List<BlockStateModelPart> collect(BlockStateModel model) {
        List<BlockStateModelPart> parts = new ArrayList<>();
        try {
            model.collectParts(RandomSource.create(42), parts);
        } catch (RuntimeException e) {
            return List.of();
        }
        return parts;
    }
}
