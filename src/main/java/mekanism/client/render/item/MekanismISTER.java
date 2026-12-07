package mekanism.client.render.item;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.function.Consumer;
import mekanism.client.render.lib.RecordingBufferSource;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/**
 * Base for our special item model renderers.
 */
public abstract class MekanismISTER implements SpecialModelRenderer<ItemStack> {

    @Override
    public ItemStack extractArgument(@NotNull ItemStack stack) {
        //Copy, as the render state outlives the stack: the item pickup particle keeps drawing it after the real one was emptied
        return stack.copy();
    }

    @Override
    public void submit(@Nullable ItemStack stack, @NotNull PoseStack matrix, @NotNull SubmitNodeCollector collector, int light, int overlayLight, boolean hasFoil,
          int outlineColor) {
        if (stack != null) {
            RecordingBufferSource source = new RecordingBufferSource();
            renderByItem(stack, matrix, source, collector, light, overlayLight, hasFoil);
            source.submit(collector);
        }
    }

    @Override
    public void getExtents(@NotNull Consumer<Vector3fc> output) {
        output.accept(new Vector3f(0, 0, 0));
        output.accept(new Vector3f(1, 1, 1));
    }

    protected abstract void renderByItem(@NotNull ItemStack stack, @NotNull PoseStack matrix, @NotNull MultiBufferSource renderer, @NotNull SubmitNodeCollector collector,
          int light, int overlayLight, boolean hasFoil);
}
