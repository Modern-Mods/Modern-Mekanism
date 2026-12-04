package mekanism.client.gui;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DestFactor;
import com.mojang.blaze3d.platform.SourceFactor;
import mekanism.common.Mekanism;
import net.minecraft.client.renderer.RenderPipelines;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;

/**
 * Custom gui render pipelines that replace the global blend state changes ({@code RenderSystem#blendFunc}) the gui used in 1.21.1.
 */
public class GuiPipelines {

    private GuiPipelines() {
    }

    /**
     * Textured gui pipeline that multiplies the destination by the texture color (the old {@code DST_COLOR, ZERO} blend func). Used for the warning overlays.
     */
    public static final RenderPipeline MULTIPLY_TEXTURED = RenderPipeline.builder(RenderPipelines.GUI_TEXTURED_SNIPPET)
          .withLocation(Mekanism.rl("pipeline/gui_multiply_textured"))
          .withColorTargetState(new ColorTargetState(new BlendFunction(SourceFactor.DST_COLOR, DestFactor.ZERO)))
          .build();

    /**
     * Registers our gui pipelines. Needs to be called from the mod bus handler of {@link RegisterRenderPipelinesEvent}.
     */
    public static void register(RegisterRenderPipelinesEvent event) {
        event.registerPipeline(MULTIPLY_TEXTURED);
    }
}
