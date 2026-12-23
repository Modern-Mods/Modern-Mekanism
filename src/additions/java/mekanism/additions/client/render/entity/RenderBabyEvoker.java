package mekanism.additions.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EvokerRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.monster.Evoker;
import org.jetbrains.annotations.NotNull;

/**
 * Vanilla's Evoker renderer, scaled down to baby size.
 */
public class RenderBabyEvoker extends EvokerRenderer<Evoker> {

    public RenderBabyEvoker(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius *= BabyRenderScale.SCALE;
        BabyRenderScale.enlargeHead(this.model.getHead());
    }

    @Override
    protected void scale(@NotNull Evoker entity, @NotNull PoseStack poseStack, float partialTickTime) {
        super.scale(entity, poseStack, partialTickTime);
        BabyRenderScale.scale(poseStack);
    }
}
