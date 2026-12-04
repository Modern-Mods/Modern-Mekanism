package mekanism.client.model.baked;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import mekanism.client.render.lib.QuadTransformation;
import mekanism.client.render.lib.QuadUtils;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.DelegateBlockStateModel;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Block state model that applies a transformation to the quads of the model it wraps.
 */
public class TransformedBlockStateModel extends DelegateBlockStateModel {

    private final Supplier<@Nullable QuadTransformation> transformation;

    public TransformedBlockStateModel(BlockStateModel original, QuadTransformation transformation) {
        this(original, () -> transformation);
    }

    public TransformedBlockStateModel(BlockStateModel original, Supplier<@Nullable QuadTransformation> transformation) {
        super(original);
        this.transformation = transformation;
    }

    @Override
    public void collectParts(@NotNull BlockAndTintGetter level, @NotNull BlockPos pos, @NotNull BlockState state, @NotNull RandomSource random,
          @NotNull List<BlockStateModelPart> parts) {
        QuadTransformation transform = transformation.get();
        if (transform == null) {
            super.collectParts(level, pos, state, random, parts);
            return;
        }
        List<BlockStateModelPart> original = new ArrayList<>();
        super.collectParts(level, pos, state, random, original);
        for (BlockStateModelPart part : original) {
            parts.add(new TransformedPart(part, transform));
        }
    }

    @Nullable
    @Override
    public Object createGeometryKey(@NotNull BlockAndTintGetter level, @NotNull BlockPos pos, @NotNull BlockState state, @NotNull RandomSource random) {
        return null;
    }

    private record TransformedPart(BlockStateModelPart part, QuadTransformation transform) implements BlockStateModelPart {

        @NotNull
        @Override
        public List<BakedQuad> getQuads(@Nullable Direction direction) {
            return QuadUtils.transformBakedQuads(part.getQuads(direction), transform);
        }

        @Override
        @SuppressWarnings("deprecation")
        public boolean useAmbientOcclusion() {
            return part.useAmbientOcclusion();
        }

        @NotNull
        @Override
        public Material.Baked particleMaterial() {
            return part.particleMaterial();
        }

        @Override
        public int materialFlags() {
            return part.materialFlags();
        }
    }
}
