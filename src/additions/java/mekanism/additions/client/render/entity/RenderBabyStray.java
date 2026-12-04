package mekanism.additions.client.render.entity;

import mekanism.additions.client.model.BabySkeletonLayers;
import mekanism.additions.common.entity.baby.EntityBabyStray;
import net.minecraft.client.renderer.entity.AbstractSkeletonRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.SkeletonClothingLayer;
import net.minecraft.client.renderer.entity.state.SkeletonRenderState;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;

public class RenderBabyStray extends AbstractSkeletonRenderer<EntityBabyStray, SkeletonRenderState> {

    private static final Identifier TEXTURE = Identifier.withDefaultNamespace("textures/entity/skeleton/stray.png");
    private static final Identifier CLOTHES_TEXTURE = Identifier.withDefaultNamespace("textures/entity/skeleton/stray_overlay.png");

    public RenderBabyStray(EntityRendererProvider.Context context) {
        super(context, BabySkeletonLayers.STRAY, BabySkeletonLayers.STRAY_ARMOR);
        this.addLayer(new SkeletonClothingLayer<>(this, context.getModelSet(), BabySkeletonLayers.STRAY_OUTER, CLOTHES_TEXTURE));
    }

    @NotNull
    @Override
    public SkeletonRenderState createRenderState() {
        return new SkeletonRenderState();
    }

    @Override
    public void extractRenderState(@NotNull EntityBabyStray entity, @NotNull SkeletonRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        //Our models already have the baby transform applied, so we want to use the adult armor textures
        state.isBaby = false;
    }

    @NotNull
    @Override
    public Identifier getTextureLocation(@NotNull SkeletonRenderState state) {
        return TEXTURE;
    }
}
