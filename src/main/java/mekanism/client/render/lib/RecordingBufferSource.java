package mekanism.client.render.lib;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.util.ARGB;

/**
 * Port helper: In 26.1 nothing can be drawn immediately to a {@link MultiBufferSource}, geometry has to be submitted to a {@link SubmitNodeCollector} with a callback.
 * Renderers that were written against the old immediate API (get a buffer for a render type, write vertices that are already transformed by the pose stack) write
 * into this source instead, and once they are done {@link #submit(SubmitNodeCollector)} replays all the recorded vertices as custom geometry.
 * <p>
 * Note: Because the vertices are already transformed by whatever pose stack the renderer was using, they are replayed using an identity pose.
 */
public class RecordingBufferSource implements MultiBufferSource {

    private final Map<RenderType, Recorder> recorders = new LinkedHashMap<>();

    @Override
    public VertexConsumer getBuffer(RenderType renderType) {
        return recorders.computeIfAbsent(renderType, rt -> new Recorder());
    }

    public boolean isEmpty() {
        return recorders.isEmpty();
    }

    /**
     * Submits all the vertices that were recorded to the given collector. Can only be called once.
     */
    public void submit(SubmitNodeCollector collector) {
        for (Map.Entry<RenderType, Recorder> entry : recorders.entrySet()) {
            Recorder recorder = entry.getValue();
            if (recorder.count > 0) {
                collector.submitCustomGeometry(new PoseStack(), entry.getKey(), (pose, buffer) -> recorder.replay(buffer));
            }
        }
        recorders.clear();
    }

    private static class Recorder implements VertexConsumer {

        private static final int HAS_COLOR = 1;
        private static final int HAS_UV = 2;
        private static final int HAS_UV1 = 4;
        private static final int HAS_UV2 = 8;
        private static final int HAS_NORMAL = 16;
        private static final int HAS_LINE_WIDTH = 32;

        private static final int FLOAT_STRIDE = 9;
        private static final int INT_STRIDE = 6;

        private float[] floats = new float[FLOAT_STRIDE * 64];
        private int[] ints = new int[INT_STRIDE * 64];
        private int count;

        private int floatBase() {
            return (count - 1) * FLOAT_STRIDE;
        }

        private int intBase() {
            return (count - 1) * INT_STRIDE;
        }

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            if (count * FLOAT_STRIDE >= floats.length) {
                floats = Arrays.copyOf(floats, floats.length * 2);
                ints = Arrays.copyOf(ints, ints.length * 2);
            }
            count++;
            int fBase = floatBase();
            int iBase = intBase();
            floats[fBase] = x;
            floats[fBase + 1] = y;
            floats[fBase + 2] = z;
            ints[iBase] = 0;
            ints[iBase + 5] = 0;
            return this;
        }

        @Override
        public VertexConsumer setColor(int red, int green, int blue, int alpha) {
            return setColor(ARGB.color(alpha, red, green, blue));
        }

        @Override
        public VertexConsumer setColor(int argb) {
            int iBase = intBase();
            ints[iBase] = argb;
            ints[iBase + 5] |= HAS_COLOR;
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            int fBase = floatBase();
            floats[fBase + 3] = u;
            floats[fBase + 4] = v;
            ints[intBase() + 5] |= HAS_UV;
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            int iBase = intBase();
            ints[iBase + 1] = u;
            ints[iBase + 2] = v;
            ints[iBase + 5] |= HAS_UV1;
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            int iBase = intBase();
            ints[iBase + 3] = u;
            ints[iBase + 4] = v;
            ints[iBase + 5] |= HAS_UV2;
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            int fBase = floatBase();
            floats[fBase + 5] = x;
            floats[fBase + 6] = y;
            floats[fBase + 7] = z;
            ints[intBase() + 5] |= HAS_NORMAL;
            return this;
        }

        @Override
        public VertexConsumer setLineWidth(float width) {
            floats[floatBase() + 8] = width;
            ints[intBase() + 5] |= HAS_LINE_WIDTH;
            return this;
        }

        private void replay(VertexConsumer buffer) {
            for (int i = 0; i < count; i++) {
                int fBase = i * FLOAT_STRIDE;
                int iBase = i * INT_STRIDE;
                int flags = ints[iBase + 5];
                buffer.addVertex(floats[fBase], floats[fBase + 1], floats[fBase + 2]);
                if ((flags & HAS_COLOR) != 0) {
                    buffer.setColor(ints[iBase]);
                }
                if ((flags & HAS_UV) != 0) {
                    buffer.setUv(floats[fBase + 3], floats[fBase + 4]);
                }
                if ((flags & HAS_UV1) != 0) {
                    buffer.setUv1(ints[iBase + 1], ints[iBase + 2]);
                }
                if ((flags & HAS_UV2) != 0) {
                    buffer.setUv2(ints[iBase + 3], ints[iBase + 4]);
                }
                if ((flags & HAS_NORMAL) != 0) {
                    buffer.setNormal(floats[fBase + 5], floats[fBase + 6], floats[fBase + 7]);
                }
                if ((flags & HAS_LINE_WIDTH) != 0) {
                    buffer.setLineWidth(floats[fBase + 8]);
                }
            }
        }
    }
}
