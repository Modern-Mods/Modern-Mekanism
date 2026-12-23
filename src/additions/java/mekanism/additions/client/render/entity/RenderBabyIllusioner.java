package mekanism.additions.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Arrays;
import java.util.Objects;
import mekanism.additions.client.model.BabyMobLayers;
import mekanism.additions.client.model.ModelBabyIllager;
import mekanism.additions.common.entity.baby.EntityBabyIllusioner;
import net.minecraft.client.model.monster.illager.IllagerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.IllagerRenderer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.state.IllusionerRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

/**
 * Copy of {@link net.minecraft.client.renderer.entity.IllusionerRenderer} but with our baby model layer.
 */
public class RenderBabyIllusioner extends IllagerRenderer<EntityBabyIllusioner, IllusionerRenderState> {

    private static final Identifier TEXTURE = Identifier.withDefaultNamespace("textures/entity/illager/illusioner.png");

    public RenderBabyIllusioner(EntityRendererProvider.Context context) {
        super(context, new ModelBabyIllager<>(context.bakeLayer(BabyMobLayers.ILLAGER)), 0.5F * BabyMobLayers.RENDER_SCALE);
        this.addLayer(new ItemInHandLayer<IllusionerRenderState, IllagerModel<IllusionerRenderState>>(this) {
            {
                Objects.requireNonNull(RenderBabyIllusioner.this);
            }

            @Override
            public void submit(@NotNull PoseStack poseStack, @NotNull SubmitNodeCollector submitNodeCollector, int lightCoords, @NotNull IllusionerRenderState state,
                  float yRot, float xRot) {
                if (state.isCastingSpell || state.isAggressive) {
                    super.submit(poseStack, submitNodeCollector, lightCoords, state, yRot, xRot);
                }
            }
        });
        this.model.getHat().visible = true;
    }

    @NotNull
    @Override
    public Identifier getTextureLocation(@NotNull IllusionerRenderState state) {
        return TEXTURE;
    }

    @NotNull
    @Override
    public IllusionerRenderState createRenderState() {
        return new IllusionerRenderState();
    }

    @Override
    public void extractRenderState(@NotNull EntityBabyIllusioner entity, @NotNull IllusionerRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        Vec3[] illusionOffsets = entity.getIllusionOffsets(partialTicks);
        state.illusionOffsets = Arrays.copyOf(illusionOffsets, illusionOffsets.length);
        state.isCastingSpell = entity.isCastingSpell();
    }

    @Override
    public void submit(@NotNull IllusionerRenderState state, @NotNull PoseStack poseStack, @NotNull SubmitNodeCollector submitNodeCollector,
          @NotNull CameraRenderState camera) {
        if (state.isInvisible) {
            Vec3[] offsets = state.illusionOffsets;
            for (int i = 0; i < offsets.length; i++) {
                poseStack.pushPose();
                poseStack.translate(
                      offsets[i].x + Mth.cos(i + state.ageInTicks * 0.5F) * 0.025,
                      offsets[i].y + Mth.cos(i + state.ageInTicks * 0.75F) * 0.0125,
                      offsets[i].z + Mth.cos(i + state.ageInTicks * 0.7F) * 0.025
                );
                super.submit(state, poseStack, submitNodeCollector, camera);
                poseStack.popPose();
            }
        } else {
            super.submit(state, poseStack, submitNodeCollector, camera);
        }
    }

    @Override
    protected boolean isBodyVisible(@NotNull IllusionerRenderState state) {
        return true;
    }

    @NotNull
    @Override
    protected AABB getBoundingBoxForCulling(@NotNull EntityBabyIllusioner entity) {
        return super.getBoundingBoxForCulling(entity).inflate(3, 0, 3);
    }
}
