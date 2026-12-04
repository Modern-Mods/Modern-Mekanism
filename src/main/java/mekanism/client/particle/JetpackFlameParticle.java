package mekanism.client.particle;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.FlameParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;
import org.jetbrains.annotations.NotNull;

public class JetpackFlameParticle extends FlameParticle {

    private JetpackFlameParticle(ClientLevel world, double posX, double posY, double posZ, double velX, double velY, double velZ, TextureAtlasSprite sprite) {
        super(world, posX, posY, posZ, velX, velY, velZ, sprite);
    }

    @Override
    public int getLightCoords(float partialTick) {
        return 190 + (int) (20F * (1.0F - Minecraft.getInstance().options.gamma().get().floatValue()));
    }

    @Override
    public void extract(@NotNull QuadParticleRenderState renderState, @NotNull Camera camera, float partialTicks) {
        if (age > 0) {
            super.extract(renderState, camera, partialTicks);
        }
    }

    public static class Factory implements ParticleProvider<SimpleParticleType> {

        private final SpriteSet spriteSet;

        public Factory(SpriteSet spriteSet) {
            this.spriteSet = spriteSet;
        }

        @Override
        public Particle createParticle(@NotNull SimpleParticleType type, @NotNull ClientLevel world, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed,
              @NotNull RandomSource random) {
            return new JetpackFlameParticle(world, x, y, z, xSpeed, ySpeed, zSpeed, this.spriteSet.get(random));
        }
    }
}