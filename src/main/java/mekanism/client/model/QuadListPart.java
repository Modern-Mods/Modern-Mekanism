package mekanism.client.model;

import java.util.List;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Direction;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Block state model part made of unculled quads.
 */
public record QuadListPart(List<BakedQuad> quads, boolean useAmbientOcclusion, Material.Baked particleMaterial) implements BlockStateModelPart {

    @NotNull
    @Override
    public List<BakedQuad> getQuads(@Nullable Direction direction) {
        return direction == null ? quads : List.of();
    }

    @Override
    public int materialFlags() {
        int flags = 0;
        for (BakedQuad quad : quads) {
            flags |= quad.materialInfo().flags();
        }
        return flags;
    }
}
