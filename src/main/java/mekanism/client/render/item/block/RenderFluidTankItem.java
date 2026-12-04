package mekanism.client.render.item.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.world.phys.Vec3;
import mekanism.client.render.MekanismRenderType;
import com.mojang.blaze3d.vertex.PoseStack;
import mekanism.api.fluid.IMekanismFluidHandler;
import mekanism.client.render.MekanismRenderer;
import mekanism.client.render.RenderResizableCuboid;
import mekanism.client.render.RenderResizableCuboid.FaceDisplay;
import mekanism.client.render.item.MekanismISTER;
import mekanism.client.render.tileentity.RenderFluidTank;
import mekanism.common.attachments.containers.ContainerType;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.NotNull;

public class RenderFluidTankItem extends MekanismISTER {


        @Override
    protected void renderByItem(@NotNull ItemStack stack, @NotNull PoseStack matrix, @NotNull MultiBufferSource renderer, @NotNull SubmitNodeCollector collector,
          int light, int overlayLight, boolean hasFoil) {
        IMekanismFluidHandler attachment = ContainerType.FLUID.createHandler(stack);
        if (attachment != null) {
            FluidStack fluid = attachment.getFluidInTank(0);
            if (!fluid.isEmpty()) {
                float fluidScale = (float) fluid.getAmount() / attachment.getTankCapacity(0);
                if (fluidScale > 0) {
                    //TODO(port26): the camera position is no longer known here, front faces are determined relative to the origin
                    RenderResizableCuboid.renderCube(RenderFluidTank.getFluidModel(fluid, fluidScale), matrix.last(), renderer.getBuffer(MekanismRenderType.BLOCK_TRANSLUCENT), MekanismRenderer.getColorARGB(fluid, fluidScale), MekanismRenderer.calculateGlowLight(light, fluid), overlayLight, FaceDisplay.BOTH, Vec3.ZERO, null);
                }
            }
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
        public RenderFluidTankItem bake(@NotNull SpecialModelRenderer.BakingContext context) {
            return new RenderFluidTankItem();
        }
    }
}
