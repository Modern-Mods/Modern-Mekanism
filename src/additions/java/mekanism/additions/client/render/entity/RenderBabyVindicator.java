package mekanism.additions.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.VindicatorRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.monster.Vindicator;
import org.jetbrains.annotations.NotNull;

/**
 * Vanilla's Vindicator renderer, scaled down to baby size.
 */
public class RenderBabyVindicator extends VindicatorRenderer {

    public RenderBabyVindicator(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius *= BabyRenderScale.SCALE;
        BabyRenderScale.enlargeHead(this.model.getHead());
    }

    @Override
    protected void scale(@NotNull Vindicator entity, @NotNull PoseStack poseStack, float partialTickTime) {
        super.scale(entity, poseStack, partialTickTime);
        BabyRenderScale.scale(poseStack);
    }
}
