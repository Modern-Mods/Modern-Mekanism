package mekanism.additions.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.RavagerRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.monster.Ravager;
import org.jetbrains.annotations.NotNull;

/**
 * Vanilla's Ravager renderer, scaled down to baby size.
 */
public class RenderBabyRavager extends RavagerRenderer {

    public RenderBabyRavager(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius *= BabyRenderScale.SCALE;
    }

    @Override
    protected void scale(@NotNull Ravager entity, @NotNull PoseStack poseStack, float partialTickTime) {
        super.scale(entity, poseStack, partialTickTime);
        BabyRenderScale.scale(poseStack);
    }
}
