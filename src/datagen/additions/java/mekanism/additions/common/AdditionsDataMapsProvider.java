package mekanism.additions.common;

import java.util.concurrent.CompletableFuture;
import mekanism.additions.common.registries.AdditionsEntityTypes;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.sounds.SoundEvents;
import net.neoforged.neoforge.common.data.DataMapProvider;
import net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps;
import net.neoforged.neoforge.registries.datamaps.builtin.ParrotImitation;
import org.jetbrains.annotations.NotNull;

public class AdditionsDataMapsProvider extends DataMapProvider {

    public AdditionsDataMapsProvider(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(packOutput, lookupProvider);
    }

    @Override
    protected void gather(@NotNull HolderLookup.Provider provider) {
        //Add parrot sound imitations for baby mobs
        //Note: There is no imitation sound for endermen
        builder(NeoForgeDataMaps.PARROT_IMITATIONS)
              .add(AdditionsEntityTypes.BABY_BOGGED, new ParrotImitation(SoundEvents.PARROT_IMITATE_BOGGED), false)
              .add(AdditionsEntityTypes.BABY_BLAZE, new ParrotImitation(SoundEvents.PARROT_IMITATE_BLAZE), false)
              .add(AdditionsEntityTypes.BABY_BREEZE, new ParrotImitation(SoundEvents.PARROT_IMITATE_BREEZE), false)
              .add(AdditionsEntityTypes.BABY_CREEPER, new ParrotImitation(SoundEvents.PARROT_IMITATE_CREEPER), false)
              .add(AdditionsEntityTypes.BABY_EVOKER, new ParrotImitation(SoundEvents.PARROT_IMITATE_EVOKER), false)
              .add(AdditionsEntityTypes.BABY_ILLUSIONER, new ParrotImitation(SoundEvents.PARROT_IMITATE_ILLUSIONER), false)
              .add(AdditionsEntityTypes.BABY_PARCHED, new ParrotImitation(SoundEvents.PARROT_IMITATE_PARCHED), false)
              .add(AdditionsEntityTypes.BABY_PILLAGER, new ParrotImitation(SoundEvents.PARROT_IMITATE_PILLAGER), false)
              .add(AdditionsEntityTypes.BABY_RAVAGER, new ParrotImitation(SoundEvents.PARROT_IMITATE_RAVAGER), false)
              .add(AdditionsEntityTypes.BABY_SKELETON, new ParrotImitation(SoundEvents.PARROT_IMITATE_SKELETON), false)
              .add(AdditionsEntityTypes.BABY_STRAY, new ParrotImitation(SoundEvents.PARROT_IMITATE_STRAY), false)
              .add(AdditionsEntityTypes.BABY_VINDICATOR, new ParrotImitation(SoundEvents.PARROT_IMITATE_VINDICATOR), false)
              .add(AdditionsEntityTypes.BABY_WITCH, new ParrotImitation(SoundEvents.PARROT_IMITATE_WITCH), false)
              .add(AdditionsEntityTypes.BABY_WITHER_SKELETON, new ParrotImitation(SoundEvents.PARROT_IMITATE_WITHER_SKELETON), false)
        ;
    }
}
