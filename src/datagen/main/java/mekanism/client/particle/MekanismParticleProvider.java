package mekanism.client.particle;

import mekanism.common.Mekanism;
import mekanism.common.registries.MekanismParticleTypes;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.common.data.ParticleDescriptionProvider;

public class MekanismParticleProvider extends ParticleDescriptionProvider {

    public MekanismParticleProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, existingFileHelper);
    }

    @Override
    protected void addDescriptions() {
        sprite(MekanismParticleTypes.LASER.get(), Mekanism.rl("laser"));
        sprite(MekanismParticleTypes.JETPACK_FLAME.get(), ResourceLocation.withDefaultNamespace("flame"));
        spriteSet(MekanismParticleTypes.JETPACK_SMOKE.get(), ResourceLocation.withDefaultNamespace("generic"), 8, true);
        sprite(MekanismParticleTypes.SCUBA_BUBBLE.get(), ResourceLocation.withDefaultNamespace("bubble"));
        spriteSet(MekanismParticleTypes.RADIATION.get(), ResourceLocation.withDefaultNamespace("generic"), 8, true);
    }
}
