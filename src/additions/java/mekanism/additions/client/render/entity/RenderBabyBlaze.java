package mekanism.additions.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import mekanism.additions.client.model.BabyMobLayers;
import mekanism.additions.common.entity.baby.EntityBabyBlaze;
import net.minecraft.client.model.monster.blaze.BlazeModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;

/**
 * Copy of {@link net.minecraft.client.renderer.entity.BlazeRenderer} but with our baby model layer and scaled down.
 */
public class RenderBabyBlaze extends MobRenderer<EntityBabyBlaze, LivingEntityRenderState, BlazeModel> {

    private static final Identifier TEXTURE = Identifier.withDefaultNamespace("textures/entity/blaze/blaze.png");

    public RenderBabyBlaze(EntityRendererProvider.Context context) {
        super(context, new BlazeModel(context.bakeLayer(BabyMobLayers.BLAZE)), 0.5F * BabyMobLayers.RENDER_SCALE);
    }

    @Override
    protected int getBlockLightLevel(@NotNull EntityBabyBlaze entity, @NotNull BlockPos blockPos) {
        return 15;
    }

    @Override
    protected void scale(@NotNull LivingEntityRenderState state, @NotNull PoseStack poseStack) {
        poseStack.scale(BabyMobLayers.RENDER_SCALE, BabyMobLayers.RENDER_SCALE, BabyMobLayers.RENDER_SCALE);
    }

    @NotNull
    @Override
    public Identifier getTextureLocation(@NotNull LivingEntityRenderState state) {
        return TEXTURE;
    }

    @NotNull
    @Override
    public LivingEntityRenderState createRenderState() {
        return new LivingEntityRenderState();
    }
}
