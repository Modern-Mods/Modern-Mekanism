package mekanism.additions.client.render.entity.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import mekanism.additions.client.model.ModelBabyEnderman;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.EndermanRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import org.jetbrains.annotations.NotNull;

public class BabyEndermanHeldBlockLayer extends RenderLayer<EndermanRenderState, ModelBabyEnderman> {

    public BabyEndermanHeldBlockLayer(RenderLayerParent<EndermanRenderState, ModelBabyEnderman> renderer) {
        super(renderer);
    }

    @Override
    public void submit(@NotNull PoseStack matrix, @NotNull SubmitNodeCollector collector, int light, @NotNull EndermanRenderState state, float yRot, float xRot) {
        if (!state.carriedBlock.isEmpty()) {
            matrix.pushPose();
            matrix.translate(0, 0.6875, -0.75);
            matrix.mulPose(Axis.XP.rotationDegrees(20));
            matrix.mulPose(Axis.YP.rotationDegrees(45));
            matrix.translate(0.25, 0.1875, 0.25);
            //Modify scale of block to be 3/4 of what it is for the adult enderman
            float scale = 0.375F;
            matrix.scale(-scale, -scale, scale);
            matrix.mulPose(Axis.YP.rotationDegrees(90));
            //Adjust the position of the block to actually look more like it is in the enderman's hands
            matrix.translate(0, -1, 0.25);
            state.carriedBlock.submit(matrix, collector, light, OverlayTexture.NO_OVERLAY, state.outlineColor);
            matrix.popPose();
        }
    }
}
