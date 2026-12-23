package mekanism.additions.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.PillagerRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.monster.Pillager;
import org.jetbrains.annotations.NotNull;

/**
 * Vanilla's Pillager renderer, scaled down to baby size.
 */
public class RenderBabyPillager extends PillagerRenderer {

    public RenderBabyPillager(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius *= BabyRenderScale.SCALE;
        BabyRenderScale.enlargeHead(this.model.getHead());
    }

    @Override
    protected void scale(@NotNull Pillager entity, @NotNull PoseStack poseStack, float partialTickTime) {
        super.scale(entity, poseStack, partialTickTime);
        BabyRenderScale.scale(poseStack);
    }
}
