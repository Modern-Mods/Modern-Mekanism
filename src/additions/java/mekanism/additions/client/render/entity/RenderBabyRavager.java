package mekanism.additions.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.RavagerRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.RavagerRenderState;
import net.minecraft.world.entity.monster.Ravager;
import org.jetbrains.annotations.NotNull;

/**
 * Vanilla's ravager renderer, but scaled down to be a baby.
 */
public class RenderBabyRavager extends RavagerRenderer {

    public RenderBabyRavager(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void scale(@NotNull RavagerRenderState state, @NotNull PoseStack poseStack) {
        super.scale(state, poseStack);
        BabyRenderUtil.scale(poseStack);
    }

    @Override
    protected float getShadowRadius(@NotNull RavagerRenderState state) {
        return super.getShadowRadius(state) * BabyRenderUtil.SCALE;
    }

    @Override
    public void extractRenderState(@NotNull Ravager entity, @NotNull RavagerRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        //Our baby scaling is handled by the scale method, so we do not want vanilla's baby adjustments (such as the item in hand offset)
        state.isBaby = false;
    }
}
