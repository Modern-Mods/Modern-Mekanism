package mekanism.client.render.item.gear;

import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.model.geom.EntityModelSet;
import com.mojang.serialization.MapCodec;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import mekanism.client.model.ModelFlamethrower;
import mekanism.client.render.item.MekanismISTER;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class RenderFlameThrower extends MekanismISTER {

    private ModelFlamethrower flamethrower;

    private RenderFlameThrower(EntityModelSet entityModels) {
        flamethrower = new ModelFlamethrower(entityModels);
    }

    @Override
    protected void renderByItem(@NotNull ItemStack stack, @NotNull PoseStack matrix, @NotNull MultiBufferSource renderer, @NotNull SubmitNodeCollector collector,
          int light, int overlayLight, boolean hasFoil) {
        matrix.pushPose();
        matrix.translate(0.5, 0.5, 0.5);
        matrix.mulPose(Axis.ZP.rotationDegrees(180));
        flamethrower.render(matrix, renderer, light, overlayLight, hasFoil);
        matrix.popPose();
    }

    public record Unbaked() implements SpecialModelRenderer.Unbaked<ItemStack> {

        public static final MapCodec<Unbaked> CODEC = MapCodec.unit(new Unbaked());

        @NotNull
        @Override
        public MapCodec<Unbaked> type() {
            return CODEC;
        }

        @Override
        public RenderFlameThrower bake(@NotNull SpecialModelRenderer.BakingContext context) {
            return new RenderFlameThrower(context.entityModelSet());
        }
    }
}
