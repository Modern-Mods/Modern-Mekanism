package mekanism.client.render.entity;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import mekanism.client.render.MekanismRenderType;
import mekanism.common.entity.EntityFlame;
import mekanism.common.util.MekanismUtils;
import mekanism.common.util.MekanismUtils.ResourceType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;

//Not named RenderFlame on purpose: Iris has a mixin into that name whose target does not exist in 26.1, which crashes the game
public class FlameEntityRenderer extends EntityRenderer<EntityFlame, FlameEntityRenderer.FlameRenderState> {

    private static final Identifier TEXTURE = MekanismUtils.getResource(ResourceType.RENDER, "flame.png");

    public FlameEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRender(EntityFlame flame, @NotNull Frustum camera, double camX, double camY, double camZ) {
        return flame.tickCount > 0 && super.shouldRender(flame, camera, camX, camY, camZ);
    }

    @NotNull
    @Override
    public FlameRenderState createRenderState() {
        return new FlameRenderState();
    }

    @Override
    public void extractRenderState(@NotNull EntityFlame flame, @NotNull FlameRenderState state, float partialTick) {
        super.extractRenderState(flame, state, partialTick);
        state.alpha = (flame.tickCount + partialTick) / EntityFlame.LIFESPAN;
        state.yRot = flame.yRotO + (flame.getYRot() - flame.yRotO) * partialTick;
        state.xRot = flame.xRotO + (flame.getXRot() - flame.xRotO) * partialTick;
    }

    @Override
    public void submit(@NotNull FlameRenderState state, @NotNull PoseStack matrix, @NotNull SubmitNodeCollector collector, @NotNull CameraRenderState camera) {
        super.submit(state, matrix, collector, camera);
        float alpha = state.alpha;
        float actualAlpha = 1 - alpha;
        if (actualAlpha <= 0) {
            return;
        }
        float size = (float) Math.pow(2 * alpha, 2);
        float f5 = 5 / 32F;
        float scale = 0.05625F * (0.8F + size);
        int alphaColor = (int) (actualAlpha * 255);
        matrix.pushPose();
        matrix.mulPose(Axis.YP.rotationDegrees(state.yRot - 90F));
        matrix.mulPose(Axis.ZP.rotationDegrees(state.xRot));
        matrix.mulPose(Axis.XP.rotationDegrees(45));
        matrix.scale(scale, scale, scale);
        matrix.translate(-4, 0, 0);
        collector.submitCustomGeometry(matrix, MekanismRenderType.FLAME.apply(TEXTURE), (basePose, builder) -> {
            PoseStack stack = new PoseStack();
            stack.last().set(basePose);
        for (int j = 0; j < 4; j++) {
                stack.mulPose(Axis.XP.rotationDegrees(90));
            builder.setNormal(stack.last(), 0, 0, scale);
            Matrix4f matrix4f = stack.last().pose();
            builder.addVertex(matrix4f, -8, -2, 0)
                  .setUv(0, 0)
                  .setColor(0xFF, 0xFF, 0xFF, alphaColor);
            builder.addVertex(matrix4f, 8, -2, 0)
                  .setUv(0.5F, 0)
                  .setColor(0xFF, 0xFF, 0xFF, alphaColor);
            builder.addVertex(matrix4f, 8, 2, 0)
                  .setUv(0.5F, f5)
                  .setColor(0xFF, 0xFF, 0xFF, alphaColor);
            builder.addVertex(matrix4f, -8, 2, 0)
                  .setUv(0, f5)
                  .setColor(0xFF, 0xFF, 0xFF, alphaColor);
        }
        });
        matrix.popPose();
    }

    public static class FlameRenderState extends EntityRenderState {

        private float alpha;
        private float yRot;
        private float xRot;
    }
}
