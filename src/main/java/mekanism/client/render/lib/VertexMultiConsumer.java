package mekanism.client.render.lib;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;

/**
 * Port helper: replacement of vanilla's {@code VertexMultiConsumer} and {@code ItemFeatureRenderer#getFoilBuffer}, which were removed in 26.2.
 */
public final class VertexMultiConsumer {

    private VertexMultiConsumer() {
    }

    public static VertexConsumer create(VertexConsumer first, VertexConsumer second) {
        return new Double(first, second);
    }

    /**
     * @param sheeted {@code true} if the glint should use the sheeted (block) glint instead of the entity one.
     */
    public static VertexConsumer getFoilBuffer(MultiBufferSource source, RenderType renderType, boolean sheeted, boolean hasFoil) {
        return hasFoil ? create(source.getBuffer(sheeted ? RenderTypes.glint() : RenderTypes.entityGlint()), source.getBuffer(renderType)) : source.getBuffer(renderType);
    }

    private static class Double implements VertexConsumer {

        private final VertexConsumer first;
        private final VertexConsumer second;

        private Double(VertexConsumer first, VertexConsumer second) {
            if (first == second) {
                throw new IllegalArgumentException("Duplicate delegates");
            }
            this.first = first;
            this.second = second;
        }

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            first.addVertex(x, y, z);
            second.addVertex(x, y, z);
            return this;
        }

        @Override
        public VertexConsumer setColor(int r, int g, int b, int a) {
            first.setColor(r, g, b, a);
            second.setColor(r, g, b, a);
            return this;
        }

        @Override
        public VertexConsumer setColor(int color) {
            first.setColor(color);
            second.setColor(color);
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            first.setUv(u, v);
            second.setUv(u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            first.setUv1(u, v);
            second.setUv1(u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            first.setUv2(u, v);
            second.setUv2(u, v);
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            first.setNormal(x, y, z);
            second.setNormal(x, y, z);
            return this;
        }

        @Override
        public VertexConsumer setLineWidth(float width) {
            first.setLineWidth(width);
            second.setLineWidth(width);
            return this;
        }
    }
}
