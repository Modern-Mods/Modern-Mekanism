package mekanism.client.particle;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import mekanism.common.lib.math.Pos3D;
import mekanism.common.particle.LaserParticleData;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Lasers are not square, so they can't make use of vanilla's quad particles and instead have their own particle group ({@link LaserParticleGroup}).
 */
public class LaserParticle extends Particle {

    private static final float RADIAN_45 = 45 * Mth.DEG_TO_RAD;
    private static final float RADIAN_90 = 90 * Mth.DEG_TO_RAD;
    //Note: Vanilla discards pieces from particles that are under the alpha of 0.1, due to floating point differences
    // of float and double if we set this to 0.1F, then it ends up getting discarded, so we just set this to 0.11F
    private static final float ALPHA = 0.11F;

    private final Direction direction;
    private final float halfLength;
    private final float quadSize;
    private final TextureAtlasSprite sprite;

    private LaserParticle(ClientLevel world, Vec3 start, Vec3 end, Direction dir, float energyScale, TextureAtlasSprite sprite) {
        super(world, (start.x + end.x) / 2D, (start.y + end.y) / 2D, (start.z + end.z) / 2D);
        lifetime = 5;
        quadSize = energyScale;
        halfLength = (float) (end.distanceTo(start) / 2);
        direction = dir;
        this.sprite = sprite;
        updateBoundingBox();
    }

    @NotNull
    @Override
    public ParticleRenderType getGroup() {
        return LaserParticleGroup.RENDER_TYPE;
    }

    TextureAtlasSprite getSprite() {
        return sprite;
    }

    /**
     * Calculates the vertices (relative to the camera) of the two quads that make up this laser.
     */
    Vector3f[][] getComponents(Camera camera, float partialTicks) {
        Vec3 view = camera.position();
        float newX = (float) (Mth.lerp(partialTicks, xo, x) - view.x());
        float newY = (float) (Mth.lerp(partialTicks, yo, y) - view.y());
        float newZ = (float) (Mth.lerp(partialTicks, zo, z) - view.z());
        Quaternionf quaternion = direction.getRotation();
        quaternion.mul(Axis.YP.rotation(RADIAN_45));
        Quaternionf quaternion2 = new Quaternionf(quaternion);
        quaternion2.mul(Axis.YP.rotation(RADIAN_90));
        return new Vector3f[][]{
              getResultVector(quaternion, newX, newY, newZ),
              getResultVector(quaternion2, newX, newY, newZ)
        };
    }

    private Vector3f[] getResultVector(Quaternionf quaternion, float newX, float newY, float newZ) {
        Vector3f[] resultVector = {
              new Vector3f(-quadSize, -halfLength, 0),
              new Vector3f(-quadSize, halfLength, 0),
              new Vector3f(quadSize, halfLength, 0),
              new Vector3f(quadSize, -halfLength, 0)
        };
        for (Vector3f vec : resultVector) {
            quaternion.transform(vec);
            vec.add(newX, newY, newZ);
        }
        return resultVector;
    }

    static void drawComponent(PoseStack.Pose pose, VertexConsumer vertexBuilder, Vector3f[] resultVector, TextureAtlasSprite sprite) {
        float uMin = sprite.getU0();
        float uMax = sprite.getU1();
        float vMin = sprite.getV0();
        float vMax = sprite.getV1();
        addVertex(pose, vertexBuilder, resultVector[0], uMax, vMax);
        addVertex(pose, vertexBuilder, resultVector[1], uMax, vMin);
        addVertex(pose, vertexBuilder, resultVector[2], uMin, vMin);
        addVertex(pose, vertexBuilder, resultVector[3], uMin, vMax);
        //Draw back faces
        addVertex(pose, vertexBuilder, resultVector[1], uMax, vMin);
        addVertex(pose, vertexBuilder, resultVector[0], uMax, vMax);
        addVertex(pose, vertexBuilder, resultVector[3], uMin, vMax);
        addVertex(pose, vertexBuilder, resultVector[2], uMin, vMin);
    }

    private static void addVertex(PoseStack.Pose pose, VertexConsumer vertexBuilder, Vector3f pos, float u, float v) {
        vertexBuilder.addVertex(pose, pos.x(), pos.y(), pos.z())
              .setUv(u, v)
              .setColor(1, 0, 0, ALPHA)
              .setLight(LightCoordsUtil.FULL_BRIGHT);
    }

    @Override
    protected void setSize(float particleWidth, float particleHeight) {
        if (particleWidth != this.bbWidth || particleHeight != this.bbHeight) {
            //Note: We don't actually have width or height affect our bounding box
            //TODO: Eventually we maybe should have it affect it at least to an extent?
            this.bbWidth = particleWidth;
            this.bbHeight = particleHeight;
        }
    }

    @Override
    public void setPos(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
        if (direction != null) {
            //Direction can be null when the super constructor is calling this method
            updateBoundingBox();
        }
    }

    private void updateBoundingBox() {
        float halfDiameter = quadSize / 2;
        setBoundingBox(switch (direction) {
            case DOWN, UP -> new AABB(x - halfDiameter, y - halfLength, z - halfDiameter, x + halfDiameter, y + halfLength, z + halfDiameter);
            case NORTH, SOUTH -> new AABB(x - halfDiameter, y - halfDiameter, z - halfLength, x + halfDiameter, y + halfDiameter, z + halfLength);
            case WEST, EAST -> new AABB(x - halfLength, y - halfDiameter, z - halfDiameter, x + halfLength, y + halfDiameter, z + halfDiameter);
        });
    }

    public static class Factory implements ParticleProvider<LaserParticleData> {

        private final SpriteSet spriteSet;

        public Factory(SpriteSet spriteSet) {
            this.spriteSet = spriteSet;
        }

        @Override
        public LaserParticle createParticle(LaserParticleData data, @NotNull ClientLevel world, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed,
              @NotNull RandomSource random) {
            Pos3D start = new Pos3D(x, y, z);
            Pos3D end = start.translate(data.direction(), data.distance());
            return new LaserParticle(world, start, end, data.direction(), data.energyScale(), spriteSet.get(random));
        }
    }
}
