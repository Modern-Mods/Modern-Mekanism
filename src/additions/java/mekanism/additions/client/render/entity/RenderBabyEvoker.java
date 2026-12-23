package mekanism.additions.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import mekanism.additions.common.entity.baby.EntityBabyEvoker;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EvokerRenderer;
import net.minecraft.client.renderer.entity.state.EvokerRenderState;
import org.jetbrains.annotations.NotNull;

/**
 * Vanilla's evoker renderer, but scaled down to be a baby.
 */
public class RenderBabyEvoker extends EvokerRenderer<EntityBabyEvoker> {

    public RenderBabyEvoker(EntityRendererProvider.Context context) {
        super(context);
        BabyRenderUtil.enlargeHead(this.model.getHead());
    }

    @Override
    protected void scale(@NotNull EvokerRenderState state, @NotNull PoseStack poseStack) {
        super.scale(state, poseStack);
        BabyRenderUtil.scale(poseStack);
    }

    @Override
    protected float getShadowRadius(@NotNull EvokerRenderState state) {
        return super.getShadowRadius(state) * BabyRenderUtil.SCALE;
    }

    @Override
    public void extractRenderState(@NotNull EntityBabyEvoker entity, @NotNull EvokerRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        //Our baby scaling is handled by the scale method, so we do not want vanilla's baby adjustments (such as the item in hand offset)
        state.isBaby = false;
    }
}
