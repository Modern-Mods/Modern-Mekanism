package mekanism.common.integration.framedblocks;

import mekanism.api.MekanismAPI;
import mekanism.api.chemical.Chemical;
import net.minecraft.core.Holder;
import net.neoforged.neoforge.transfer.resource.Resource;

record ChemicalResource(Holder<Chemical> chemical) implements Resource {

    @Override
    public boolean isEmpty() {
        return chemical.is(MekanismAPI.EMPTY_CHEMICAL_KEY);
    }
}
