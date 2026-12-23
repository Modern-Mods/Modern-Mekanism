package mekanism.additions.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.VindicatorRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.IllagerRenderState;
import net.minecraft.world.entity.monster.illager.Vindicator;
import org.jetbrains.annotations.NotNull;

/**
 * Vanilla's vindicator renderer, but scaled down to be a baby.
 */
public class RenderBabyVindicator extends VindicatorRenderer {

    public RenderBabyVindicator(EntityRendererProvider.Context context) {
        super(context);
        BabyRenderUtil.enlargeHead(this.model.getHead());
    }

    @Override
    protected void scale(@NotNull IllagerRenderState state, @NotNull PoseStack poseStack) {
        super.scale(state, poseStack);
        BabyRenderUtil.scale(poseStack);
    }

    @Override
    protected float getShadowRadius(@NotNull IllagerRenderState state) {
        return super.getShadowRadius(state) * BabyRenderUtil.SCALE;
    }

    @Override
    public void extractRenderState(@NotNull Vindicator entity, @NotNull IllagerRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        //Our baby scaling is handled by the scale method, so we do not want vanilla's baby adjustments (such as the item in hand offset)
        state.isBaby = false;
    }
}
