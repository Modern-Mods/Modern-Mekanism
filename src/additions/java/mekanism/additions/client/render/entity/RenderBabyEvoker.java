package mekanism.additions.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Objects;
import mekanism.additions.client.model.BabyMobLayers;
import mekanism.additions.client.model.ModelBabyIllager;
import mekanism.additions.common.entity.baby.EntityBabyEvoker;
import net.minecraft.client.model.monster.illager.IllagerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.IllagerRenderer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.state.EvokerRenderState;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;

/**
 * Copy of {@link net.minecraft.client.renderer.entity.EvokerRenderer} but with our baby model layer.
 */
public class RenderBabyEvoker extends IllagerRenderer<EntityBabyEvoker, EvokerRenderState> {

    private static final Identifier TEXTURE = Identifier.withDefaultNamespace("textures/entity/illager/evoker.png");

    public RenderBabyEvoker(EntityRendererProvider.Context context) {
        super(context, new ModelBabyIllager<>(context.bakeLayer(BabyMobLayers.ILLAGER)), 0.5F * BabyMobLayers.RENDER_SCALE);
        this.addLayer(new ItemInHandLayer<EvokerRenderState, IllagerModel<EvokerRenderState>>(this) {
            {
                Objects.requireNonNull(RenderBabyEvoker.this);
            }

            @Override
            public void submit(@NotNull PoseStack poseStack, @NotNull SubmitNodeCollector submitNodeCollector, int lightCoords, @NotNull EvokerRenderState state,
                  float yRot, float xRot) {
                if (state.isCastingSpell) {
                    super.submit(poseStack, submitNodeCollector, lightCoords, state, yRot, xRot);
                }
            }
        });
    }

    @NotNull
    @Override
    public Identifier getTextureLocation(@NotNull EvokerRenderState state) {
        return TEXTURE;
    }

    @NotNull
    @Override
    public EvokerRenderState createRenderState() {
        return new EvokerRenderState();
    }

    @Override
    public void extractRenderState(@NotNull EntityBabyEvoker entity, @NotNull EvokerRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.isCastingSpell = entity.isCastingSpell();
    }
}
