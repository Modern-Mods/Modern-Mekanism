package mekanism.client.render.item.block;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import mekanism.client.render.entity.RenderRobit;
import mekanism.client.render.item.MekanismISTER;
import mekanism.common.registries.MekanismDataComponents;
import mekanism.common.registries.MekanismRobitSkins;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class RenderRobitItem extends MekanismISTER {

    @Override
    protected void renderByItem(@NotNull ItemStack stack, @NotNull PoseStack matrix, @NotNull MultiBufferSource renderer, @NotNull SubmitNodeCollector collector,
          int light, int overlayLight, boolean hasFoil) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level != null) {
            //The item shows the tint of the robit it was picked up from
            int color = stack.getOrDefault(MekanismDataComponents.ROBIT_TINT_ENABLED, false) ?
                        ARGB.opaque(stack.getOrDefault(MekanismDataComponents.ROBIT_TINT_COLOR, 0xFFFFFF)) : -1;
            int eyeColor = stack.getOrDefault(MekanismDataComponents.ROBIT_EYE_TINT_ENABLED, false) ?
                           ARGB.opaque(stack.getOrDefault(MekanismDataComponents.ROBIT_EYE_TINT_COLOR, 0xFFFFFF)) : -1;
            Component nameComponent = stack.get(MekanismDataComponents.ROBIT_NAME);
            String name = nameComponent == null ? null : ChatFormatting.stripFormatting(nameComponent.getString());
            if ("jeb_".equalsIgnoreCase(name)) {
                //Same rainbow as the robit entity named like that
                color = ARGB.opaque(Mth.hsvToRgb((System.currentTimeMillis() / 50F / 100F) % 1F, 1, 1));
            }
            RenderRobit.renderSkinNamed(level.registryAccess(), MekanismRobitSkins.lookup(level.registryAccess(), stack.getOrDefault(MekanismDataComponents.ROBIT_SKIN, MekanismRobitSkins.BASE)),
                  name, matrix.last(), renderer, light, overlayLight, color, eyeColor);
        }
    }

    public record Unbaked() implements SpecialModelRenderer.Unbaked<ItemStack> {

        public static final MapCodec<Unbaked> CODEC = MapCodec.unit(new Unbaked());

        @NotNull
        @Override
        public MapCodec<Unbaked> type() {
            return CODEC;
        }

        @Override
        public RenderRobitItem bake(@NotNull SpecialModelRenderer.BakingContext context) {
            return new RenderRobitItem();
        }
    }
}
