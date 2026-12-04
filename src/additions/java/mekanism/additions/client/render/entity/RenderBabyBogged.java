package mekanism.additions.client.render.entity;

import mekanism.additions.client.model.BabySkeletonLayers;
import mekanism.additions.common.entity.baby.EntityBabyBogged;
import net.minecraft.client.model.monster.skeleton.BoggedModel;
import net.minecraft.client.renderer.entity.AbstractSkeletonRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.SkeletonClothingLayer;
import net.minecraft.client.renderer.entity.state.BoggedRenderState;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;

public class RenderBabyBogged extends AbstractSkeletonRenderer<EntityBabyBogged, BoggedRenderState> {

    private static final Identifier TEXTURE = Identifier.withDefaultNamespace("textures/entity/skeleton/bogged.png");
    private static final Identifier OUTER_TEXTURE = Identifier.withDefaultNamespace("textures/entity/skeleton/bogged_overlay.png");

    public RenderBabyBogged(EntityRendererProvider.Context context) {
        super(context, BabySkeletonLayers.BOGGED_ARMOR, new BoggedModel(context.bakeLayer(BabySkeletonLayers.BOGGED)));
        this.addLayer(new SkeletonClothingLayer<>(this, context.getModelSet(), BabySkeletonLayers.BOGGED_OUTER, OUTER_TEXTURE));
    }

    @NotNull
    @Override
    public BoggedRenderState createRenderState() {
        return new BoggedRenderState();
    }

    @Override
    public void extractRenderState(@NotNull EntityBabyBogged entity, @NotNull BoggedRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.isSheared = entity.isSheared();
        //Our models already have the baby transform applied, so we want to use the adult armor textures
        state.isBaby = false;
    }

    @NotNull
    @Override
    public Identifier getTextureLocation(@NotNull BoggedRenderState state) {
        return TEXTURE;
    }
}
