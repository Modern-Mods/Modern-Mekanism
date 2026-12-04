package mekanism.common.integration.projecte;

import mekanism.common.Mekanism;
import mekanism.common.registration.DeferredMapCodecHolder;
import mekanism.common.registration.DeferredMapCodecRegister;
import com.yaskulsky.equivox.api.EquivoxRegistries;
import com.yaskulsky.equivox.api.nss.NormalizedSimpleStack;

public class MekanismNormalizedSimpleStacks {

    private MekanismNormalizedSimpleStacks() {
    }

    public static final DeferredMapCodecRegister<NormalizedSimpleStack> NSS_SERIALIZERS = new DeferredMapCodecRegister<>(EquivoxRegistries.NSS_SERIALIZER_NAME, Mekanism.MODID);

    public static final DeferredMapCodecHolder<NormalizedSimpleStack, NSSChemical> CHEMICAL = NSS_SERIALIZERS.registerCodec("chemical", () -> NSSChemical.CODEC);
}