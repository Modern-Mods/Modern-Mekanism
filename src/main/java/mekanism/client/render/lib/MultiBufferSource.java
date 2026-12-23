package mekanism.client.render.lib;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.rendertype.RenderType;

/**
 * Port helper: vanilla removed {@code MultiBufferSource} in 26.2. Renderers that were written against that immediate API keep using this minimal replacement, which is
 * backed by {@link RecordingBufferSource} and replayed as custom geometry through the submit pipeline.
 */
public interface MultiBufferSource {

    VertexConsumer getBuffer(RenderType renderType);
}
