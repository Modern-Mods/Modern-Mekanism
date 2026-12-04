package mekanism.additions.client.render.entity;

import mekanism.additions.client.model.BabySkeletonLayers;
import mekanism.additions.common.entity.baby.EntityBabyWitherSkeleton;
import net.minecraft.client.renderer.entity.AbstractSkeletonRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.SkeletonRenderState;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;

public class RenderBabyWitherSkeleton extends AbstractSkeletonRenderer<EntityBabyWitherSkeleton, SkeletonRenderState> {

    private static final Identifier TEXTURE = Identifier.withDefaultNamespace("textures/entity/skeleton/wither_skeleton.png");

    public RenderBabyWitherSkeleton(EntityRendererProvider.Context context) {
        super(context, BabySkeletonLayers.WITHER_SKELETON, BabySkeletonLayers.WITHER_SKELETON_ARMOR);
    }

    @NotNull
    @Override
    public SkeletonRenderState createRenderState() {
        return new SkeletonRenderState();
    }

    @Override
    public void extractRenderState(@NotNull EntityBabyWitherSkeleton entity, @NotNull SkeletonRenderState state, float partialTicks) {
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
