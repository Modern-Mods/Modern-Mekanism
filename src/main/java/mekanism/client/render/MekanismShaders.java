package mekanism.client.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import mekanism.common.Mekanism;
import net.minecraft.client.renderer.RenderPipelines;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;

/**
 * Holds the custom {@link RenderPipeline}s of Mekanism (replacement of the 1.21.1 ShaderInstances).
 * <p>
 * TODO(port26): PENDIENTE: the original custom GLSL (rendertype_flame/sps/mekasuit in assets/mekanism/shaders/core) still has to be rewritten for the 26.1 uniform buffer layout.
 * For now the vanilla shaders are used: MekaSuit has no "tint only gray parts" logic and flame/sps have no fog fade.
 */
@EventBusSubscriber(modid = Mekanism.MODID, value = Dist.CLIENT)
public class MekanismShaders {

    //Copy of position_color_tex (with fog in 1.21.1)
    public static final RenderPipeline FLAME = RenderPipeline.builder(RenderPipelines.MATRICES_PROJECTION_SNIPPET)
          .withLocation(Mekanism.rl("pipeline/flame"))
          .withVertexShader("core/position_tex_color")
          .withFragmentShader("core/position_tex_color")
          .withSampler("Sampler0")
          .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
          .withVertexFormat(DefaultVertexFormat.POSITION_TEX_COLOR, VertexFormat.Mode.QUADS)
          .withDepthStencilState(DepthStencilState.DEFAULT)
          .build();
    //Merge of position_color_tex and rendertype_lightning
    public static final RenderPipeline SPS = RenderPipeline.builder(RenderPipelines.MATRICES_PROJECTION_SNIPPET)
          .withLocation(Mekanism.rl("pipeline/sps"))
          .withVertexShader("core/position_tex_color")
          .withFragmentShader("core/position_tex_color")
          .withSampler("Sampler0")
          .withColorTargetState(new ColorTargetState(BlendFunction.LIGHTNING))
          .withVertexFormat(DefaultVertexFormat.POSITION_TEX_COLOR, VertexFormat.Mode.QUADS)
          .withDepthStencilState(DepthStencilState.DEFAULT)
          .build();
    public static final RenderPipeline MEKASUIT = RenderPipeline.builder(RenderPipelines.ENTITY_SNIPPET)
          .withLocation(Mekanism.rl("pipeline/mekasuit"))
          .withShaderDefine("ALPHA_CUTOUT", 0.5F)
          .withShaderDefine("PER_FACE_LIGHTING")
          .withSampler("Sampler1")
          .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
          .build();
    //Standard translucent pipeline without culling, based on vanilla ones
    public static final RenderPipeline BLADE = RenderPipeline.builder(RenderPipelines.ENTITY_SNIPPET)
          .withLocation(Mekanism.rl("pipeline/blade"))
          .withShaderDefine("ALPHA_CUTOUT", 0.1F)
          .withShaderDefine("PER_FACE_LIGHTING")
          .withSampler("Sampler1")
          .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT_PREMULTIPLIED_ALPHA))
          .withCull(false)
          .build();

    @SubscribeEvent
    public static void registerPipelines(RegisterRenderPipelinesEvent event) {
        event.registerPipeline(FLAME);
        event.registerPipeline(SPS);
        event.registerPipeline(MEKASUIT);
        event.registerPipeline(BLADE);
    }
}
