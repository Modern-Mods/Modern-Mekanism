package mekanism.client.render;

import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import mekanism.common.Mekanism;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPipelines;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;

/**
 * Holds the custom {@link RenderPipeline}s of Mekanism (replacement of the 1.21.1 ShaderInstances).
 * <p>
 * MekaSuit and SPS use custom GLSL (assets/mekanism/shaders/core/mekasuit and sps), flame and blade use vanilla shaders (flame has no fog fade).
 */
@EventBusSubscriber(modid = Mekanism.MODID, value = Dist.CLIENT)
public class MekanismShaders {

    //Copy of position_color_tex (with fog in 1.21.1)
    public static final RenderPipeline FLAME = RenderPipeline.builder(RenderPipelines.GUI_TEXTURED_SNIPPET)
          .withLocation(Mekanism.rl("pipeline/flame"))
          .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
          .withDepthStencilState(DepthStencilState.DEFAULT)
          .build();
    //Merge of position_tex_color and lightning, with fog
    public static final RenderPipeline SPS = RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
          .withLocation(Mekanism.rl("pipeline/sps"))
          .withVertexShader(Mekanism.rl("core/sps"))
          .withFragmentShader(Mekanism.rl("core/sps"))
          .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
          .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
          .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
          .withPrimitiveTopology(PrimitiveTopology.QUADS)
          .withDepthStencilState(DepthStencilState.DEFAULT)
          .build();
    //Like entity cutout, but only tints the gray parts of the texture (custom GLSL)
    public static final RenderPipeline MEKASUIT = RenderPipeline.builder(RenderPipelines.MATRICES_FOG_LIGHT_DIR_SNIPPET)
          .withLocation(Mekanism.rl("pipeline/mekasuit"))
          .withVertexShader(Mekanism.rl("core/mekasuit"))
          .withFragmentShader(Mekanism.rl("core/mekasuit"))
          .withBindGroupLayout(BindGroupLayouts.SAMPLER0_SAMPLER2)
          .withVertexBinding(0, DefaultVertexFormat.ENTITY)
          .withPrimitiveTopology(PrimitiveTopology.QUADS)
          .withDepthStencilState(DepthStencilState.DEFAULT)
          .withShaderDefine("PER_FACE_LIGHTING")
          .withBindGroupLayout(BindGroupLayouts.SAMPLER1)
          .withCull(false)
          .build();
    //Standard translucent pipeline without culling, based on vanilla ones
    public static final RenderPipeline BLADE = RenderPipeline.builder(RenderPipelines.ENTITY_SNIPPET)
          .withLocation(Mekanism.rl("pipeline/blade"))
          .withShaderDefine("ALPHA_CUTOUT", 0.1F)
          .withShaderDefine("PER_FACE_LIGHTING")
          .withBindGroupLayout(BindGroupLayouts.SAMPLER1)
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
