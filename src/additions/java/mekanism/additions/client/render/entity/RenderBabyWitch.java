package mekanism.additions.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.WitchRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.monster.Witch;
import org.jetbrains.annotations.NotNull;

/**
 * Vanilla's Witch renderer, scaled down to baby size.
 */
public class RenderBabyWitch extends WitchRenderer {

    public RenderBabyWitch(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius *= BabyRenderScale.SCALE;
        BabyRenderScale.enlargeHead(this.model.getHead());
    }

    @Override
    protected void scale(@NotNull Witch entity, @NotNull PoseStack poseStack, float partialTickTime) {
        super.scale(entity, poseStack, partialTickTime);
        BabyRenderScale.scale(poseStack);
    }
}
