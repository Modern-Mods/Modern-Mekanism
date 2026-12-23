package mekanism.additions.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.IllusionerRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.IllusionerRenderState;
import net.minecraft.world.entity.monster.illager.Illusioner;
import org.jetbrains.annotations.NotNull;

/**
 * Vanilla's illusioner renderer, but scaled down to be a baby.
 */
public class RenderBabyIllusioner extends IllusionerRenderer {

    public RenderBabyIllusioner(EntityRendererProvider.Context context) {
        super(context);
        BabyRenderUtil.enlargeHead(this.model.getHead());
    }

    @Override
    protected void scale(@NotNull IllusionerRenderState state, @NotNull PoseStack poseStack) {
        super.scale(state, poseStack);
        BabyRenderUtil.scale(poseStack);
    }

    @Override
    protected float getShadowRadius(@NotNull IllusionerRenderState state) {
        return super.getShadowRadius(state) * BabyRenderUtil.SCALE;
    }

    @Override
    public void extractRenderState(@NotNull Illusioner entity, @NotNull IllusionerRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        //Our baby scaling is handled by the scale method, so we do not want vanilla's baby adjustments (such as the item in hand offset)
        state.isBaby = false;
    }
}
