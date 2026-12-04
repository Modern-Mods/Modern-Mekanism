package mekanism.client.render.item.gear;

import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.Codec;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.model.geom.EntityModelSet;
import com.mojang.serialization.MapCodec;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import mekanism.client.model.ModelArmoredJetpack;
import mekanism.client.model.ModelJetpack;
import mekanism.client.render.item.MekanismISTER;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class RenderJetpack extends MekanismISTER {


    private final boolean armored;
    private ModelJetpack jetpack;

    private RenderJetpack(EntityModelSet entityModels, boolean armored) {
        this.armored = armored;
        if (armored) {
            jetpack = new ModelArmoredJetpack(entityModels);
        } else {
            jetpack = new ModelJetpack(entityModels);
        }
    }

    @Override
    protected void renderByItem(@NotNull ItemStack stack, @NotNull PoseStack matrix, @NotNull MultiBufferSource renderer, @NotNull SubmitNodeCollector collector,
          int light, int overlayLight, boolean hasFoil) {
        matrix.pushPose();
        matrix.translate(0.5, 0.5, 0.5);
        matrix.mulPose(Axis.ZP.rotationDegrees(180));
        jetpack.render(matrix, renderer, light, overlayLight, hasFoil);
        matrix.popPose();
    }

    public record Unbaked(boolean armored) implements SpecialModelRenderer.Unbaked<ItemStack> {

        public static final MapCodec<Unbaked> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
              Codec.BOOL.optionalFieldOf("armored", false).forGetter(Unbaked::armored)
        ).apply(instance, Unbaked::new));

        @NotNull
        @Override
        public MapCodec<Unbaked> type() {
            return CODEC;
        }

        @Override
        public RenderJetpack bake(@NotNull SpecialModelRenderer.BakingContext context) {
            return new RenderJetpack(context.entityModelSet(), armored);
        }
    }
}
