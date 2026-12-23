package mekanism.additions.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.BreezeRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.BreezeRenderState;
import net.minecraft.world.entity.monster.breeze.Breeze;
import org.jetbrains.annotations.NotNull;

/**
 * Vanilla's breeze renderer, but scaled down to be a baby.
 */
public class RenderBabyBreeze extends BreezeRenderer {

    public RenderBabyBreeze(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void scale(@NotNull BreezeRenderState state, @NotNull PoseStack poseStack) {
        super.scale(state, poseStack);
        BabyRenderUtil.scale(poseStack);
    }

    @Override
    protected float getShadowRadius(@NotNull BreezeRenderState state) {
        return super.getShadowRadius(state) * BabyRenderUtil.SCALE;
    }

    @Override
    public void extractRenderState(@NotNull Breeze entity, @NotNull BreezeRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        //Our baby scaling is handled by the scale method, so we do not want vanilla's baby adjustments (such as the item in hand offset)
        state.isBaby = false;
    }
}
