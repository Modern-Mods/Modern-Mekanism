package mekanism.additions.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.BlazeRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.monster.Blaze;
import org.jetbrains.annotations.NotNull;

/**
 * Vanilla's Blaze renderer, scaled down to baby size.
 */
public class RenderBabyBlaze extends BlazeRenderer {

    public RenderBabyBlaze(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius *= BabyRenderScale.SCALE;
    }

    @Override
    protected void scale(@NotNull Blaze entity, @NotNull PoseStack poseStack, float partialTickTime) {
        super.scale(entity, poseStack, partialTickTime);
        BabyRenderScale.scale(poseStack);
    }
}
