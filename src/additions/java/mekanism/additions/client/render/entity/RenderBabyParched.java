package mekanism.additions.client.render.entity;

import mekanism.additions.client.model.BabySkeletonLayers;
import mekanism.additions.common.entity.baby.EntityBabyParched;
import net.minecraft.client.renderer.entity.AbstractSkeletonRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.SkeletonRenderState;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;

/**
 * Copy of {@link net.minecraft.client.renderer.entity.ParchedRenderer} but with the model layers replaced with our baby variants.
 */
public class RenderBabyParched extends AbstractSkeletonRenderer<EntityBabyParched, SkeletonRenderState> {

    private static final Identifier TEXTURE = Identifier.withDefaultNamespace("textures/entity/skeleton/parched.png");

    public RenderBabyParched(EntityRendererProvider.Context context) {
        super(context, BabySkeletonLayers.PARCHED, BabySkeletonLayers.PARCHED_ARMOR);
    }

    @NotNull
    @Override
    public SkeletonRenderState createRenderState() {
        return new SkeletonRenderState();
    }

    @Override
    public void extractRenderState(@NotNull EntityBabyParched entity, @NotNull SkeletonRenderState state, float partialTicks) {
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
