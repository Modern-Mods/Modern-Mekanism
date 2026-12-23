package mekanism.additions.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import mekanism.additions.client.model.BabyMobLayers;
import mekanism.additions.common.entity.baby.EntityBabyBreeze;
import net.minecraft.client.model.monster.breeze.BreezeModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.BreezeEyesLayer;
import net.minecraft.client.renderer.entity.layers.BreezeWindLayer;
import net.minecraft.client.renderer.entity.state.BreezeRenderState;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;

/**
 * Copy of {@link net.minecraft.client.renderer.entity.BreezeRenderer} but with our baby model layer and scaled down.
 */
public class RenderBabyBreeze extends MobRenderer<EntityBabyBreeze, BreezeRenderState, BreezeModel> {

    private static final Identifier TEXTURE = Identifier.withDefaultNamespace("textures/entity/breeze/breeze.png");

    public RenderBabyBreeze(EntityRendererProvider.Context context) {
        super(context, new BreezeModel(context.bakeLayer(BabyMobLayers.BREEZE)), 0.5F * BabyMobLayers.RENDER_SCALE);
        this.addLayer(new BreezeWindLayer(this, context.getModelSet()));
        this.addLayer(new BreezeEyesLayer(this, context.getModelSet()));
    }

    @Override
    protected void scale(@NotNull BreezeRenderState state, @NotNull PoseStack poseStack) {
        poseStack.scale(BabyMobLayers.RENDER_SCALE, BabyMobLayers.RENDER_SCALE, BabyMobLayers.RENDER_SCALE);
    }

    @NotNull
    @Override
    public Identifier getTextureLocation(@NotNull BreezeRenderState state) {
        return TEXTURE;
    }

    @NotNull
    @Override
    public BreezeRenderState createRenderState() {
        return new BreezeRenderState();
    }

    @Override
    public void extractRenderState(@NotNull EntityBabyBreeze entity, @NotNull BreezeRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.idle.copyFrom(entity.idle);
        state.shoot.copyFrom(entity.shoot);
        state.slide.copyFrom(entity.slide);
        state.slideBack.copyFrom(entity.slideBack);
        state.inhale.copyFrom(entity.inhale);
        state.longJump.copyFrom(entity.longJump);
    }
}
