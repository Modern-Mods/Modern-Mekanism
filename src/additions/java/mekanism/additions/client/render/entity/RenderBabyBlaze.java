package mekanism.additions.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.BlazeRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.monster.Blaze;
import org.jetbrains.annotations.NotNull;

/**
 * Vanilla's blaze renderer, but scaled down to be a baby.
 */
public class RenderBabyBlaze extends BlazeRenderer {

    public RenderBabyBlaze(EntityRendererProvider.Context context) {
        super(context);
        BabyRenderUtil.enlargeHead(this.model.root().getChild("head"));
    }

    @Override
    protected void scale(@NotNull LivingEntityRenderState state, @NotNull PoseStack poseStack) {
        super.scale(state, poseStack);
        BabyRenderUtil.scale(poseStack);
    }

    @Override
    protected float getShadowRadius(@NotNull LivingEntityRenderState state) {
        return super.getShadowRadius(state) * BabyRenderUtil.SCALE;
    }

    @Override
    public void extractRenderState(@NotNull Blaze entity, @NotNull LivingEntityRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        //Our baby scaling is handled by the scale method, so we do not want vanilla's baby adjustments (such as the item in hand offset)
        state.isBaby = false;
    }
}
