package mekanism.client.render.lib;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import mekanism.common.util.EnumUtils;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import org.joml.Math;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public class Outlines {

    public static List<Line> extract(List<BakedQuad> quads) {
        Set<Line> lines = new HashSet<>();
        VertexExtractor consumer = new VertexExtractor(lines);
        for (BakedQuad quad : quads) {
            consumer.unpack(quad);
        }
        return new ArrayList<>(lines);
    }

    public static List<Line> extract(BlockStateModel model, RandomSource rand) {
        Set<Line> lines = new HashSet<>();
        VertexExtractor consumer = new VertexExtractor(lines);
        List<BlockStateModelPart> parts = new ArrayList<>();
        model.collectParts(rand, parts);
        for (BlockStateModelPart part : parts) {
            for (Direction direction : EnumUtils.DIRECTIONS) {
                for (BakedQuad quad : part.getQuads(direction)) {
                    consumer.unpack(quad);
                }
            }
            for (BakedQuad quad : part.getQuads(null)) {
                consumer.unpack(quad);
            }
        }
        return new ArrayList<>(lines);
    }

    //modified version of VertexConsumer
    private static class VertexExtractor {

        final Set<Line> lines;
        final Vector3f[] vertices = new Vector3f[4];
        int vertexIndex = 0;

        private VertexExtractor(Set<Line> lines) {
            this.lines = lines;
        }

        public void vertex(float pX, float pY, float pZ) {
            vertices[vertexIndex++] = new Vector3f(pX, pY, pZ);
            if (vertexIndex == 4) {
                vertexIndex = 0;
                lines.add(Line.from(vertices[0], vertices[1]));
                lines.add(Line.from(vertices[1], vertices[2]));
                lines.add(Line.from(vertices[2], vertices[3]));
                lines.add(Line.from(vertices[3], vertices[0]));
                Arrays.fill(vertices, null);
            }
        }

        //Based on how QuadTransformers#applying extracts the vertex positions
        public void unpack(BakedQuad pQuad) {
            for (int i = 0; i < 4; i++) {
                Vector3fc position = pQuad.position(i);
                this.vertex(position.x(), position.y(), position.z());
            }
        }
    }

    public record Line(float x1, float y1, float z1, float x2, float y2, float z2, float nX, float nY, float nZ, int hash) {

        public static Line from(Vector3f v1, Vector3f v2) {
            // normalise by the distance between the points
            float nX = v2.x - v1.x;
            float nY = v2.y - v1.y;
            float nZ = v2.z - v1.z;
            float scalar = Math.invsqrt(Math.fma(nX, nX, Math.fma(nY, nY, nZ * nZ)));
            nX = nX * scalar;
            nY = nY * scalar;
            nZ = nZ * scalar;
            return new Line(v1.x, v1.y, v1.z, v2.x, v2.y, v2.z, nX, nY, nZ, calculateHash(v1.x, v1.y, v1.z, v2.x, v2.y, v2.z));
        }

        private static int calculateHash(float x1, float y1, float z1, float x2, float y2, float z2) {
            //Supports up to a scale of 0.005 in the json (which the miner uses for LEDs)
            int result = Long.hashCode((long) Math.min(x1, x2) * 3_200);
            result = 31 * result + Long.hashCode((long) Math.min(y1, y2) * 3_200);
            result = 31 * result + Long.hashCode((long) Math.min(z1, z2) * 3_200);
            result = 31 * result + Long.hashCode((long) Math.max(x1, x2) * 3_200);
            result = 31 * result + Long.hashCode((long) Math.max(x1, x2) * 3_200);
            result = 31 * result + Long.hashCode((long) Math.max(x1, x2) * 3_200);
            return result;
        }

        @Override
        public int hashCode() {
            return hash;
        }

        @SuppressWarnings("SuspiciousNameCombination")
        @Override
        public boolean equals(Object obj) {
            if (obj == this) {
                return true;
            } else if (obj == null || obj.getClass() != Line.class) {
                return false;
            }
            Line other = (Line) obj;
            return (Mth.equal(x1, other.x1) && Mth.equal(y1, other.y1) && Mth.equal(z1, other.z1) && Mth.equal(x2, other.x2) && Mth.equal(y2, other.y2) && Mth.equal(z2, other.z2)) ||
                   (Mth.equal(x1, other.x2) && Mth.equal(y1, other.y2) && Mth.equal(z1, other.z2) && Mth.equal(x2, other.x1) && Mth.equal(y2, other.y1) && Mth.equal(z2, other.z1));
        }
    }
}
