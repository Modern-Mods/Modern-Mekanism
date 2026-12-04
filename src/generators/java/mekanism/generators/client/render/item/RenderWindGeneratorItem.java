package mekanism.generators.client.render.item;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mojang.serialization.MapCodec;
import java.util.function.Consumer;
import mekanism.api.MekanismAPITags;
import mekanism.client.render.MekanismRenderer;
import mekanism.client.render.lib.RecordingBufferSource;
import mekanism.generators.client.model.ModelWindGenerator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.special.NoDataSpecialModelRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3f;
import org.joml.Vector3fc;

//TODO(port26): the item definition of the wind generator (datagen) has to use this special renderer (mekanismgenerators:wind_generator)
public class RenderWindGeneratorItem implements NoDataSpecialModelRenderer {

    private static final int SPEED = 16;
    private static int lastTicksUpdated = 0;
    private static int angle = 0;
    private final ModelWindGenerator windGenerator;

    public RenderWindGeneratorItem(ModelWindGenerator windGenerator) {
        this.windGenerator = windGenerator;
    }

    @Override
    public void submit(@NotNull PoseStack matrix, @NotNull SubmitNodeCollector collector, int light, int overlayLight, boolean hasFoil, int outlineColor) {
        Minecraft minecraft = Minecraft.getInstance();
        boolean tickingNormally = MekanismRenderer.isRunningNormally();
        if (tickingNormally && minecraft.level != null) {
            //Only update the angle if we are in a world and that world is not blacklisted
            if (minecraft.level.dimensionTypeRegistration().is(MekanismAPITags.DimensionTypes.NO_WIND)) {
                //If the dimension is blacklisted, don't try to tick it at all
                tickingNormally = false;
            } else {
                int ticks = (int) minecraft.level.getGameTime();
                if (lastTicksUpdated != ticks) {
                    angle = (angle + SPEED) % 360;
                    lastTicksUpdated = ticks;
                }
            }
        }
        float renderAngle = angle;
        if (tickingNormally) {
            renderAngle = (renderAngle + SPEED * MekanismRenderer.getPartialTick()) % 360;
        }
        matrix.pushPose();
        matrix.translate(0.5, 0.5, 0.5);
        matrix.mulPose(Axis.ZP.rotationDegrees(180));
        RecordingBufferSource source = new RecordingBufferSource();
        windGenerator.render(matrix, source, renderAngle, light, overlayLight, hasFoil);
        source.submit(collector);
        matrix.popPose();
    }

    @Override
    public void getExtents(@NotNull Consumer<Vector3fc> output) {
        //Approximate bounds of the model including the blades
        output.accept(new Vector3f(-2, -1, -1));
        output.accept(new Vector3f(3, 6, 2));
    }

    public record Unbaked() implements NoDataSpecialModelRenderer.Unbaked {

        public static final MapCodec<Unbaked> CODEC = MapCodec.unit(new Unbaked());

        @NotNull
        @Override
        public MapCodec<Unbaked> type() {
            return CODEC;
        }

        @Override
        public RenderWindGeneratorItem bake(@NotNull SpecialModelRenderer.BakingContext context) {
            return new RenderWindGeneratorItem(new ModelWindGenerator(context.entityModelSet()));
        }
    }
}
