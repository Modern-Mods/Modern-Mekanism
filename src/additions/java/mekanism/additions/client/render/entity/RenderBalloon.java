package mekanism.additions.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.QuadInstance;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import mekanism.additions.client.model.AdditionsModelCache;
import mekanism.additions.common.entity.EntityBalloon;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public class RenderBalloon extends EntityRenderer<EntityBalloon, BalloonRenderState> {

    public RenderBalloon(EntityRendererProvider.Context context) {
        super(context);
    }

    @NotNull
    @Override
    public BalloonRenderState createRenderState() {
        return new BalloonRenderState();
    }

    @Override
    protected boolean affectedByCulling(@NotNull EntityBalloon balloon) {
        return false;
    }

    @Override
    public void extractRenderState(@NotNull EntityBalloon balloon, @NotNull BalloonRenderState state, float partialTick) {
        super.extractRenderState(balloon, state, partialTick);
        state.latched = balloon.isLatched();
        state.color = balloon.getColor();
        state.latchedOffset = Vec3.ZERO;
        if (balloon.isLatchedToEntity()) {
            //Shift the rendering of the balloon to be over the entity
            double x = balloon.latchedEntity.xOld + (balloon.latchedEntity.getX() - balloon.latchedEntity.xOld) * partialTick
                       - (balloon.xOld + (balloon.getX() - balloon.xOld) * partialTick);
            double y = balloon.latchedEntity.yOld + (balloon.latchedEntity.getY() - balloon.latchedEntity.yOld) * partialTick
                       - (balloon.yOld + (balloon.getY() - balloon.yOld) * partialTick)
                       + balloon.getAddedHeight();
            double z = balloon.latchedEntity.zOld + (balloon.latchedEntity.getZ() - balloon.latchedEntity.zOld) * partialTick
                       - (balloon.zOld + (balloon.getZ() - balloon.zOld) * partialTick);
            state.latchedOffset = new Vec3(x, y, z);
        }
    }

    @Override
    public void submit(@NotNull BalloonRenderState state, @NotNull PoseStack matrix, @NotNull SubmitNodeCollector collector, @NotNull CameraRenderState camera) {
        matrix.pushPose();
        matrix.translate(-0.5, -1, -0.5);
        matrix.translate(state.latchedOffset.x, state.latchedOffset.y, state.latchedOffset.z);

        QuadCollection model = Minecraft.getInstance().getModelManager()
              .getStandaloneModel(state.latched ? AdditionsModelCache.BALLOON : AdditionsModelCache.BALLOON_FREE);
        if (model != null) {
            Map<Identifier, List<BakedQuad>> quadsByAtlas = model.getAll().stream()
                  .collect(Collectors.groupingBy(quad -> quad.materialInfo().sprite().atlasLocation()));
            int balloonColor = state.color.getPackedColor();
            int light = state.lightCoords;
            for (Map.Entry<Identifier, List<BakedQuad>> entry : quadsByAtlas.entrySet()) {
                collector.submitCustomGeometry(matrix, RenderTypes.entityTranslucent(entry.getKey()), (pose, builder) -> {
                    QuadInstance instance = new QuadInstance();
                    instance.setLightCoords(light);
                    instance.setOverlayCoords(OverlayTexture.NO_OVERLAY);
                    for (BakedQuad quad : entry.getValue()) {
                        instance.setColor(quad.materialInfo().tintIndex() == 0 ? balloonColor : -1);
                        builder.putBakedQuad(pose, quad, instance);
                    }
                });
            }
        }
        matrix.popPose();
        super.submit(state, matrix, collector, camera);
    }
}
