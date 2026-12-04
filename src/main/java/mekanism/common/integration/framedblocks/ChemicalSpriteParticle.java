package mekanism.common.integration.framedblocks;

import mekanism.api.chemical.Chemical;
import mekanism.client.render.MekanismRenderer;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.core.Holder;
import net.minecraft.util.RandomSource;
import org.jetbrains.annotations.NotNull;

final class ChemicalSpriteParticle extends SingleQuadParticle {

    private final SingleQuadParticle.Layer layer;
    private final float uo;
    private final float vo;

    ChemicalSpriteParticle(ClientLevel level, double x, double y, double z, double sx, double sy, double sz, Holder<Chemical> chemical) {
        super(level, x, y, z, sx, sy, sz, MekanismRenderer.getChemicalTexture(chemical));
        this.gravity = 1F;
        this.quadSize /= 2F;
        this.uo = random.nextFloat() * 3F;
        this.vo = random.nextFloat() * 3F;

        int tint = MekanismRenderer.getTint(chemical);
        this.rCol = 0.6F * MekanismRenderer.getRed(tint);
        this.gCol = 0.6F * MekanismRenderer.getGreen(tint);
        this.bCol = 0.6F * MekanismRenderer.getBlue(tint);

        this.layer = SingleQuadParticle.Layer.bySprite(this.sprite);
    }

    @NotNull
    @Override
    protected SingleQuadParticle.Layer getLayer() {
        return layer;
    }

    @Override
    protected float getU0() {
        return sprite.getU((uo + 1.0F) / 4.0F);
    }

    @Override
    protected float getU1() {
        return sprite.getU(uo / 4.0F);
    }

    @Override
    protected float getV0() {
        return sprite.getV(vo / 4.0F);
    }

    @Override
    protected float getV1() {
        return sprite.getV((vo + 1.0F) / 4.0F);
    }

    static final class Provider implements ParticleProvider<ChemicalParticleOptions> {

        @Override
        public Particle createParticle(ChemicalParticleOptions type, ClientLevel level, double x, double y, double z, double sx, double sy, double sz, RandomSource random) {
            return new ChemicalSpriteParticle(level, x, y, z, sx, sy, sz, type.chemical());
        }
    }
}
