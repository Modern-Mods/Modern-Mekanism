package mekanism.client.render.lib;

import java.util.function.Consumer;
import mekanism.common.lib.Color;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Vec3i;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.util.ARGB;
import net.neoforged.neoforge.client.model.quad.MutableQuad;
import org.joml.Vector3f;

public class Quad {

    private final Vertex[] vertices;
    private Direction side;
    private TextureAtlasSprite sprite;
    private int tintIndex;
    private boolean shade;
    private boolean hasAmbientOcclusion;

    public Quad(TextureAtlasSprite sprite, Direction side, Vertex[] vertices) {
        this(sprite, side, vertices, -1, false, true);
    }

    public Quad(TextureAtlasSprite sprite, Direction side, Vertex[] vertices, int tintIndex, boolean shade, boolean hasAmbientOcclusion) {
        this.sprite = sprite;
        this.side = side;
        this.vertices = vertices;
        this.tintIndex = tintIndex;
        this.shade = shade;
        this.hasAmbientOcclusion = hasAmbientOcclusion;
    }

    public Quad(BakedQuad quad) {
        MutableQuad mutable = new MutableQuad().setFrom(quad);
        side = mutable.direction();
        sprite = mutable.sprite();
        tintIndex = mutable.tintIndex();
        shade = mutable.shade();
        hasAmbientOcclusion = mutable.hasAmbientOcclusion();
        int emission = mutable.lightEmission() << 4;
        vertices = new Vertex[4];
        for (int i = 0; i < vertices.length; i++) {
            Vertex vertex = new Vertex().pos(mutable.copyPosition(i)).normal(mutable.copyNormal(i));
            int color = mutable.color(i);
            vertex.color(ARGB.red(color), ARGB.green(color), ARGB.blue(color), ARGB.alpha(color));
            vertex.texRaw(mutable.u(i), mutable.v(i));
            vertex.overlay(OverlayTexture.NO_WHITE_U, OverlayTexture.WHITE_OVERLAY_V);
            vertex.lightRaw(emission, emission);
            vertices[i] = vertex;
        }
    }

    public TextureAtlasSprite getTexture() {
        return sprite;
    }

    public void setTexture(TextureAtlasSprite sprite) {
        this.sprite = sprite;
    }

    public int getTint() {
        return tintIndex;
    }

    public void setTint(int tintIndex) {
        this.tintIndex = tintIndex;
    }

    public void vertexTransform(Consumer<Vertex> transformation) {
        for (Vertex v : vertices) {
            transformation.accept(v);
        }
    }

    public boolean transform(QuadTransformation... transformations) {
        boolean transformed = false;
        for (QuadTransformation transform : transformations) {
            transformed |= transform.transform(this);
        }
        return transformed;
    }

    public Vertex[] getVertices() {
        return vertices;
    }

    public void setSide(Direction side) {
        this.side = side;
    }

    public Direction getSide() {
        return side;
    }

    public boolean isShade() {
        return shade;
    }

    public void setShade(boolean shade) {
        this.shade = shade;
    }

    public boolean hasAmbientOcclusion() {
        return hasAmbientOcclusion;
    }

    public void setHasAmbientOcclusion(boolean hasAmbientOcclusion) {
        this.hasAmbientOcclusion = hasAmbientOcclusion;
    }

    public BakedQuad bake() {
        MutableQuad quad = new MutableQuad()
              .setSprite(new Material.Baked(sprite, false))
              .setDirection(side)
              .setTintIndex(tintIndex)
              .setShade(shade)
              .setAmbientOcclusion(hasAmbientOcclusion);
        int light = 0;
        for (int i = 0; i < vertices.length; i++) {
            Vertex vertex = vertices[i];
            Vector3f pos = vertex.getPos();
            Vector3f normal = vertex.getNormal();
            quad.setPosition(i, pos.x, pos.y, pos.z);
            quad.setUv(i, vertex.getTexU(), vertex.getTexV());
            quad.setNormal(i, normal.x, normal.y, normal.z);
            quad.setColor(i, vertex.getRed(), vertex.getGreen(), vertex.getBlue(), vertex.getAlpha());
            light = Math.max(light, Math.max(vertex.getRawLightU(), vertex.getRawLightV()));
        }
        return quad.setLightEmission(Math.min(light >> 4, 15)).toBakedQuad();
    }

    public Quad copy() {
        Vertex[] newVertices = new Vertex[vertices.length];
        for (int i = 0; i < newVertices.length; i++) {
            newVertices[i] = vertices[i].copy(true);
        }
        return new Quad(sprite, side, newVertices, tintIndex, shade, hasAmbientOcclusion);
    }

    public Quad flip() {
        Vertex[] flipped = new Vertex[vertices.length];
        for (int i = 0; i < flipped.length; i++) {
            flipped[i] = vertices[i].flip();
        }
        return new Quad(sprite, side.getOpposite(), flipped, tintIndex, shade, hasAmbientOcclusion);
    }

    public static class Builder {

        private TextureAtlasSprite texture;
        private final Direction side;
        private Color color = Color.WHITE;

        private Vector3f vec1, vec2, vec3, vec4;

        private float minU, minV, maxU, maxV;
        private int lightU, lightV;

        private int tintIndex = -1;
        private boolean shade;
        private boolean hasAmbientOcclusion = true;
        private boolean contractUVs = true;

        public Builder(TextureAtlasSprite texture, Direction side) {
            this.texture = texture;
            this.side = side;
        }

        public Builder light(int light) {
            return light(LightCoordsUtil.block(light), LightCoordsUtil.sky(light));
        }

        public Builder light(int u, int v) {
            this.lightU = u;
            this.lightV = v;
            return this;
        }

        public Builder uv(float minU, float minV, float maxU, float maxV) {
            this.minU = minU;
            this.minV = minV;
            this.maxU = maxU;
            this.maxV = maxV;
            return this;
        }

        public Builder tex(TextureAtlasSprite texture) {
            this.texture = texture;
            return this;
        }

        public Builder tint(int tintIndex) {
            this.tintIndex = tintIndex;
            return this;
        }

        public Builder color(Color color) {
            this.color = color;
            return this;
        }

        public Builder setShade(boolean shade) {
            this.shade = shade;
            return this;
        }

        public Builder setHasAmbientOcclusion(boolean hasAmbientOcclusion) {
            this.hasAmbientOcclusion = hasAmbientOcclusion;
            return this;
        }

        public Builder contractUVs(boolean contractUVs) {
            this.contractUVs = contractUVs;
            return this;
        }

        public Builder pos(Vector3f tl, Vector3f bl, Vector3f br, Vector3f tr) {
            this.vec1 = tl;
            this.vec2 = bl;
            this.vec3 = br;
            this.vec4 = tr;
            return this;
        }

        public Builder rect(Vector3f start, float width, float height) {
            return rect(start, width, height, 1F / 16F); // default to 1/16 scale
        }

        // start = bottom left
        public Builder rect(Vector3f start, float width, float height, float scale) {
            start = start.mul(scale, scale, scale, new Vector3f());
            Vector3f end;
            if (side.getAxis().isHorizontal()) {
                Vec3i normal = side.getUnitVec3i();
                end = start.add(normal.getZ() * width * scale, 0, normal.getX() * width * scale, new Vector3f());
                if (side.getAxis() == Axis.X) {
                    //Wind vertices in a different order so that it faces the correct direction
                    return pos(start, start.add(0, height * scale, 0, new Vector3f()),
                          end.add(0, height * scale, 0, new Vector3f()), end);
                }
            } else {
                end = new Vector3f(start.x + width * scale, start.y, start.z);
            }
            return pos(start.add(0, height * scale, 0, new Vector3f()), start,
                  end, end.add(0, height * scale, 0, new Vector3f()));
        }

        public Quad build() {
            Vertex[] vertices = new Vertex[4];
            //Note: We don't need to create a new Vector3f for the cross multiplication, as it will just mutate the new one we used for the first subtraction
            Vector3f normal = vec3.sub(vec2, new Vector3f()).cross(vec1.sub(vec2,  new Vector3f())).normalize();
            vertices[0] = Vertex.create(vec1, normal, color, texture, minU, minV).light(lightU, lightV);
            vertices[1] = Vertex.create(vec2, normal, color, texture, minU, maxV).light(lightU, lightV);
            vertices[2] = Vertex.create(vec3, normal, color, texture, maxU, maxV).light(lightU, lightV);
            vertices[3] = Vertex.create(vec4, normal, color, texture, maxU, minV).light(lightU, lightV);
            Quad quad = new Quad(texture, side, vertices, tintIndex, shade, hasAmbientOcclusion);
            if (contractUVs) {
                QuadUtils.contractUVs(quad);
            }
            return quad;
        }
    }
}
