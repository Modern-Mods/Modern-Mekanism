package mekanism.client.model.data;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import mekanism.api.annotations.NothingNullByDefault;
import mekanism.client.model.QuadListPart;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.DelegateBlockStateModel;
import net.neoforged.neoforge.model.data.ModelData;
import net.neoforged.neoforge.model.data.ModelProperty;
import org.jetbrains.annotations.Nullable;

@NothingNullByDefault
public class DataBasedBakedModel extends DelegateBlockStateModel {

    /**
     * Data of the baked data based geometries, keyed by their first quad.
     */
    private static final Map<BakedQuad, Map<ModelProperty<Void>, QuadCollection>> BAKED = new ConcurrentHashMap<>();

    static void capture(QuadCollection noData, Map<ModelProperty<Void>, QuadCollection> propertyBased) {
        List<BakedQuad> all = noData.getAll();
        if (!all.isEmpty()) {
            BAKED.put(all.getFirst(), propertyBased);
        }
    }

    /**
     * @return The wrapped model if the given model was baked using the data based geometry, otherwise the original model.
     */
    public static BlockStateModel wrap(BlockStateModel model) {
        List<BlockStateModelPart> parts = new ArrayList<>();
        model.collectParts(RandomSource.create(42), parts);
        for (BlockStateModelPart part : parts) {
            Map<ModelProperty<Void>, QuadCollection> data = find(part);
            if (data != null) {
                return new DataBasedBakedModel(model, data, part.useAmbientOcclusion());
            }
        }
        return model;
    }

    @Nullable
    private static Map<ModelProperty<Void>, QuadCollection> find(BlockStateModelPart part) {
        for (BakedQuad quad : part.getQuads(null)) {
            Map<ModelProperty<Void>, QuadCollection> data = BAKED.get(quad);
            if (data != null) {
                return data;
            }
        }
        for (Direction direction : Direction.values()) {
            for (BakedQuad quad : part.getQuads(direction)) {
                Map<ModelProperty<Void>, QuadCollection> data = BAKED.get(quad);
                if (data != null) {
                    return data;
                }
            }
        }
        return null;
    }

    private final Map<ModelProperty<Void>, QuadCollection> propertyBased;
    private final boolean ambientOcclusion;

    private DataBasedBakedModel(BlockStateModel delegate, Map<ModelProperty<Void>, QuadCollection> propertyBased, boolean ambientOcclusion) {
        super(delegate);
        this.propertyBased = propertyBased;
        this.ambientOcclusion = ambientOcclusion;
    }

    @Override
    public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, List<BlockStateModelPart> parts) {
        ModelData data = level.getModelData(pos);
        //TODO: Allow supporting multiple properties at once to combine a result?
        for (Map.Entry<ModelProperty<Void>, QuadCollection> entry : propertyBased.entrySet()) {
            if (data.has(entry.getKey())) {
                parts.add(new QuadListPart(entry.getValue().getAll(), ambientOcclusion, particleMaterial(level, pos, state)));
                return;
            }
        }
        super.collectParts(level, pos, state, random, parts);
    }

    @Nullable
    @Override
    public Object createGeometryKey(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random) {
        return null;
    }
}
