package mekanism.additions.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.IllusionerRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.monster.Illusioner;
import org.jetbrains.annotations.NotNull;

/**
 * Vanilla's Illusioner renderer, scaled down to baby size.
 */
public class RenderBabyIllusioner extends IllusionerRenderer {

    public RenderBabyIllusioner(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius *= BabyRenderScale.SCALE;
        BabyRenderScale.enlargeHead(this.model.getHead());
    }

    @Override
    protected void scale(@NotNull Illusioner entity, @NotNull PoseStack poseStack, float partialTickTime) {
        super.scale(entity, poseStack, partialTickTime);
        BabyRenderScale.scale(poseStack);
    }
}
