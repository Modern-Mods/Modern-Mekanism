package mekanism.client.mixin.jei;

import java.util.List;
import mezz.jei.api.ingredients.rendering.BatchRenderElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions.FontContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * JEI 26.2 draws the items of its ingredient list in batches with only {@link GuiGraphicsExtractor#fakeItem(ItemStack, int, int)}, so item decorations (bars of
 * energy cubes, chemical tanks, tools...) are never drawn there. This draws them after the items, the same way {@code ItemStackRenderer#render} does for single items.
 * <p>
 * The target is given as a string so JEI is not required: the mixin is in its own config (mekanism.jei.mixins.json, not required) and is only applied if the target
 * class is ever loaded, i.e. if JEI is present.
 */
@Mixin(targets = "mezz.jei.library.render.batch.SimpleItemStackBatchRenderer", remap = false)
public class SimpleItemStackBatchRendererMixin {

    @Inject(method = "renderBatch", at = @At("TAIL"), remap = false, require = 0)
    private void mekanism$renderItemDecorations(GuiGraphicsExtractor guiGraphics, @org.spongepowered.asm.mixin.injection.Coerce Object itemStackRenderer,
          List<?> elements, CallbackInfo ci) {
        Minecraft minecraft = Minecraft.getInstance();
        for (Object element : elements) {
            if (element instanceof BatchRenderElement<?> batchElement && batchElement.ingredient() instanceof ItemStack stack && !stack.isEmpty()) {
                Font font = IClientItemExtensions.of(stack).getFont(stack, FontContext.ITEM_COUNT);
                if (font == null) {
                    font = minecraft.font;
                }
                guiGraphics.itemDecorations(font, stack, batchElement.x(), batchElement.y());
            }
        }
    }
}
