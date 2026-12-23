package mekanism.client.render.item.block;

import com.mojang.blaze3d.vertex.PoseStack;
import mekanism.client.render.entity.RenderRobit;
import mekanism.client.render.item.MekanismISTER;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

/**
 * Draws the robit item when its baked model can't: the eyes with a color of their own, and the skin of a premium account (its texture is not part of the atlas of the
 * model).
 */
public class RenderRobitItem extends MekanismISTER {

    public static final RenderRobitItem RENDERER = new RenderRobitItem();

    @Override
    public void onResourceManagerReload(@NotNull ResourceManager resourceManager) {
    }

    @Override
    public void renderByItem(@NotNull ItemStack stack, @NotNull ItemDisplayContext displayContext, @NotNull PoseStack matrix, @NotNull MultiBufferSource renderer,
          int light, int overlayLight) {
        RenderRobit.renderItem(stack, matrix, renderer, light, overlayLight);
    }
}
