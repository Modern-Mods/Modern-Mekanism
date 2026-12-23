package mekanism.additions.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.BreezeRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.monster.breeze.Breeze;
import org.jetbrains.annotations.NotNull;

/**
 * Vanilla's Breeze renderer, scaled down to baby size.
 */
public class RenderBabyBreeze extends BreezeRenderer {

    public RenderBabyBreeze(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius *= BabyRenderScale.SCALE;
    }

    @Override
    protected void scale(@NotNull Breeze entity, @NotNull PoseStack poseStack, float partialTickTime) {
        super.scale(entity, poseStack, partialTickTime);
        BabyRenderScale.scale(poseStack);
    }
}
