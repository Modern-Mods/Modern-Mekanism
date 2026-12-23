package mekanism.additions.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import mekanism.additions.client.model.BabyMobLayers;
import mekanism.additions.common.entity.baby.EntityBabyRavager;
import net.minecraft.client.model.monster.ravager.RavagerModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.RavagerRenderState;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;

/**
 * Copy of {@link net.minecraft.client.renderer.entity.RavagerRenderer} but with our baby model layer and scaled down.
 */
public class RenderBabyRavager extends MobRenderer<EntityBabyRavager, RavagerRenderState, RavagerModel> {

    private static final Identifier TEXTURE = Identifier.withDefaultNamespace("textures/entity/illager/ravager.png");

    public RenderBabyRavager(EntityRendererProvider.Context context) {
        super(context, new RavagerModel(context.bakeLayer(BabyMobLayers.RAVAGER)), 1.1F * BabyMobLayers.RENDER_SCALE);
    }

    @Override
    protected void scale(@NotNull RavagerRenderState state, @NotNull PoseStack poseStack) {
        poseStack.scale(BabyMobLayers.RENDER_SCALE, BabyMobLayers.RENDER_SCALE, BabyMobLayers.RENDER_SCALE);
    }

    @NotNull
    @Override
    public Identifier getTextureLocation(@NotNull RavagerRenderState state) {
        return TEXTURE;
    }

    @NotNull
    @Override
    public RavagerRenderState createRenderState() {
        return new RavagerRenderState();
    }

    @Override
    public void extractRenderState(@NotNull EntityBabyRavager entity, @NotNull RavagerRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.stunnedTicksRemaining = entity.getStunnedTick() > 0 ? entity.getStunnedTick() - partialTicks : 0;
        state.attackTicksRemaining = entity.getAttackTick() > 0 ? entity.getAttackTick() - partialTicks : 0;
        if (entity.getRoarTick() > 0) {
            state.roarAnimation = (20 - entity.getRoarTick() + partialTicks) / 20F;
        } else {
            state.roarAnimation = 0;
        }
    }
}
