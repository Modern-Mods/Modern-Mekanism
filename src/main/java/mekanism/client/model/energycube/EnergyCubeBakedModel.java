package mekanism.client.model.energycube;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import mekanism.client.model.QuadListPart;
import mekanism.client.render.lib.QuadUtils;
import mekanism.api.RelativeSide;
import mekanism.client.render.lib.QuadTransformation;
import mekanism.common.tile.TileEntityEnergyCube;
import mekanism.common.tile.TileEntityEnergyCube.CubeSideState;
import mekanism.common.util.EnumUtils;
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
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class EnergyCubeBakedModel extends DelegateBlockStateModel {

    private static final QuadTransformation LED_TRANSFORMS = QuadTransformation.list(QuadTransformation.fullbright, QuadTransformation.uvShift(-0.125F, 0));
    /**
     * Data of the baked energy cube geometries, keyed by their first quad.
     */
    private static final Map<BakedQuad, FaceData> BAKED = new ConcurrentHashMap<>();

    static void capture(QuadCollection frame, FaceData data) {
        List<BakedQuad> all = frame.getAll();
        if (!all.isEmpty()) {
            BAKED.put(all.getFirst(), data);
        }
    }

    /**
     * @return The wrapped model if the given model was baked using the energy cube geometry, otherwise the original model.
     */
    public static BlockStateModel wrap(BlockStateModel model) {
        List<BlockStateModelPart> parts = new ArrayList<>();
        model.collectParts(RandomSource.create(42), parts);
        for (BlockStateModelPart part : parts) {
            List<BakedQuad> quads = allQuads(part);
            if (!quads.isEmpty()) {
                for (BakedQuad quad : quads) {
                    FaceData data = BAKED.get(quad);
                    if (data != null) {
                        return new EnergyCubeBakedModel(model, data, part.useAmbientOcclusion());
                    }
                }
            }
        }
        return model;
    }

    private static List<BakedQuad> allQuads(BlockStateModelPart part) {
        List<BakedQuad> quads = new ArrayList<>(part.getQuads(null));
        for (Direction direction : EnumUtils.DIRECTIONS) {
            quads.addAll(part.getQuads(direction));
        }
        return quads;
    }

    private final Map<List<CubeSideState>, List<BakedQuad>> cache = new ConcurrentHashMap<>();
    private final FaceData data;
    private final boolean ambientOcclusion;

    private EnergyCubeBakedModel(BlockStateModel delegate, FaceData data, boolean ambientOcclusion) {
        super(delegate);
        this.data = data;
        this.ambientOcclusion = ambientOcclusion;
    }

    @Override
    public void collectParts(@NotNull BlockAndTintGetter level, @NotNull BlockPos pos, @NotNull BlockState state, @NotNull RandomSource random,
          @NotNull List<BlockStateModelPart> parts) {
        CubeSideState[] sideStates = level.getModelData(pos).get(TileEntityEnergyCube.SIDE_STATE_PROPERTY);
        parts.add(new QuadListPart(getQuads(sideStates), ambientOcclusion, particleMaterial(level, pos, state)));
    }

    @Nullable
    @Override
    public Object createGeometryKey(@NotNull BlockAndTintGetter level, @NotNull BlockPos pos, @NotNull BlockState state, @NotNull RandomSource random) {
        return null;
    }

    /**
     * @param sideStates State of each side, or {@code null} to treat every side as inactive.
     */
    public List<BakedQuad> getQuads(@Nullable CubeSideState[] sideStates) {
        if (sideStates == null || sideStates.length != EnumUtils.SIDES.length) {
            //If there is no side data then treat everything as inactive
            sideStates = new CubeSideState[EnumUtils.SIDES.length];
            Arrays.fill(sideStates, CubeSideState.INACTIVE);
        }
        return cache.computeIfAbsent(List.of(sideStates), this::createQuads);
    }

    private List<BakedQuad> createQuads(List<CubeSideState> states) {
        //Make the list of quads mutable so that we can add the proper extra portions to it
        List<BakedQuad> quads = new ArrayList<>(data.frame().getAll());
        for (int i = 0; i < EnumUtils.SIDES.length; i++) {
            RelativeSide dir = EnumUtils.SIDES[i];
            CubeSideState sideState = states.get(i);
            if (sideState == CubeSideState.ACTIVE_LIT) {
                quads.addAll(QuadUtils.transformBakedQuads(data.leds().get(dir).getAll(), LED_TRANSFORMS));
                quads.addAll(QuadUtils.transformBakedQuads(data.ports().get(dir).getAll(), QuadTransformation.filtered_fullbright));
            } else {
                quads.addAll(data.leds().get(dir).getAll());
                if (sideState == CubeSideState.ACTIVE_UNLIT) {
                    quads.addAll(data.ports().get(dir).getAll());
                }
            }
        }
        return quads;
    }

    record FaceData(QuadCollection frame, Map<RelativeSide, QuadCollection> leds, Map<RelativeSide, QuadCollection> ports) {
    }
}
