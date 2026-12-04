package mekanism.additions.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import mekanism.additions.client.model.ModelBabyCreeper;
import mekanism.additions.client.render.entity.layer.BabyCreeperChargeLayer;
import mekanism.additions.common.entity.baby.EntityBabyCreeper;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.CreeperRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

/**
 * Copy of vanilla's creeper render, modified to use our own model/layer that is properly scaled
 */
public class RenderBabyCreeper extends MobRenderer<EntityBabyCreeper, CreeperRenderState, ModelBabyCreeper> {

    private static final Identifier CREEPER_TEXTURES = Identifier.withDefaultNamespace("textures/entity/creeper/creeper.png");

    public RenderBabyCreeper(EntityRendererProvider.Context context) {
        super(context, new ModelBabyCreeper(context.bakeLayer(ModelBabyCreeper.CREEPER_LAYER)), 0.5F);
        this.addLayer(new BabyCreeperChargeLayer(this, context.getModelSet()));
    }

    @NotNull
    @Override
    public CreeperRenderState createRenderState() {
        return new CreeperRenderState();
    }

    @Override
    public void extractRenderState(@NotNull EntityBabyCreeper creeper, @NotNull CreeperRenderState state, float partialTicks) {
        super.extractRenderState(creeper, state, partialTicks);
        state.swelling = creeper.getSwelling(partialTicks);
        state.isPowered = creeper.isPowered();
    }

    @Override
    protected void scale(CreeperRenderState state, PoseStack matrix) {
        float f = state.swelling;
        float f1 = 1.0F + Mth.sin(f * 100.0F) * f * 0.01F;
        f = Mth.clamp(f, 0.0F, 1.0F);
        f = f * f;
        f = f * f;
        float f2 = (1.0F + f * 0.4F) * f1;
        float f3 = (1.0F + f * 0.1F) / f1;
        matrix.scale(f2, f3, f2);
    }

    @Override
    protected float getWhiteOverlayProgress(CreeperRenderState state) {
        float f = state.swelling;
        return (int) (f * 10.0F) % 2 == 0 ? 0.0F : Mth.clamp(f, 0.5F, 1.0F);
    }

    @NotNull
    @Override
    public Identifier getTextureLocation(@NotNull CreeperRenderState state) {
        return CREEPER_TEXTURES;
    }
}
