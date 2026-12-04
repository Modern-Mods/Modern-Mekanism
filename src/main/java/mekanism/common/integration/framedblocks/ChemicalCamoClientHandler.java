package mekanism.common.integration.framedblocks;

import io.github.xfacthd.framedblocks.api.camo.resource.ResourceCamoContentClientHandler;
import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.world.item.ItemStack;

final class ChemicalCamoClientHandler extends ResourceCamoContentClientHandler<ChemicalResource, ChemicalCamoContent> {

    static final ChemicalCamoClientHandler INSTANCE = new ChemicalCamoClientHandler();

    private ChemicalCamoClientHandler() { }

    @Override
    public ResourceModelSpec getModelSpec(ChemicalCamoContent camo) {
        Material material = new Material(camo.getChemicalHolder().value().getIcon(), true);
        return new ResourceModelSpec(material, material, true, null);
    }

    @Override
    public Particle makeHitDestroyParticle(ClientLevel level, double x, double y, double z, double sx, double sy, double sz, ChemicalCamoContent camo, BlockPos pos) {
        return new ChemicalSpriteParticle(level, x, y, z, sx, sy, sz, camo.getChemicalHolder());
    }

    @Override
    public int getTintCount(ChemicalCamoContent camo) {
        return 1;
    }

    @Override
    public void collectTintValues(ChemicalCamoContent camo, BlockAndTintGetter level, BlockPos pos, IntList tints) {
        tints.add(getParticleTintValue(camo));
    }

    @Override
    public void collectTintValues(ChemicalCamoContent camo, ItemStack stack, IntList tints) {
        tints.add(getParticleTintValue(camo));
    }

    @Override
    public int getParticleTintValue(ChemicalCamoContent camo) {
        return ARGB.opaque(camo.getChemicalHolder().value().getTint());
    }
}
