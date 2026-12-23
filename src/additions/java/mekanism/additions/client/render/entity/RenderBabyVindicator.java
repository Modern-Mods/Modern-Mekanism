package mekanism.additions.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Objects;
import mekanism.additions.client.model.BabyMobLayers;
import mekanism.additions.client.model.ModelBabyIllager;
import mekanism.additions.common.entity.baby.EntityBabyVindicator;
import net.minecraft.client.model.monster.illager.IllagerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.IllagerRenderer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.state.IllagerRenderState;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;

/**
 * Copy of {@link net.minecraft.client.renderer.entity.VindicatorRenderer} but with our baby model layer.
 */
public class RenderBabyVindicator extends IllagerRenderer<EntityBabyVindicator, IllagerRenderState> {

    private static final Identifier TEXTURE = Identifier.withDefaultNamespace("textures/entity/illager/vindicator.png");

    public RenderBabyVindicator(EntityRendererProvider.Context context) {
        super(context, new ModelBabyIllager<>(context.bakeLayer(BabyMobLayers.ILLAGER)), 0.5F * BabyMobLayers.RENDER_SCALE);
        this.addLayer(new ItemInHandLayer<IllagerRenderState, IllagerModel<IllagerRenderState>>(this) {
            {
                Objects.requireNonNull(RenderBabyVindicator.this);
            }

            @Override
            public void submit(@NotNull PoseStack poseStack, @NotNull SubmitNodeCollector submitNodeCollector, int lightCoords, @NotNull IllagerRenderState state,
                  float yRot, float xRot) {
                if (state.isAggressive) {
                    super.submit(poseStack, submitNodeCollector, lightCoords, state, yRot, xRot);
                }
            }
        });
    }

    @NotNull
    @Override
    public Identifier getTextureLocation(@NotNull IllagerRenderState state) {
        return TEXTURE;
    }

    @NotNull
    @Override
    public IllagerRenderState createRenderState() {
        return new IllagerRenderState();
    }
}
