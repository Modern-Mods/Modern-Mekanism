package mekanism.common.registration.impl;

import com.mojang.serialization.MapCodec;
import java.util.function.Supplier;
import mekanism.api.annotations.NothingNullByDefault;
import mekanism.common.registration.MekanismDeferredHolder;
import mekanism.common.registration.MekanismDeferredRegister;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;

@NothingNullByDefault
public class LootFunctionDeferredRegister extends MekanismDeferredRegister<MapCodec<? extends LootItemFunction>> {

    public LootFunctionDeferredRegister(String modid) {
        super(Registries.LOOT_FUNCTION_TYPE, modid);
    }

    public <T extends LootItemFunction> MekanismDeferredHolder<MapCodec<? extends LootItemFunction>, MapCodec<T>> registerBasic(String name, Supplier<T> sup) {
        return registerCodec(name, () -> MapCodec.unit(sup.get()));
    }

    public <T extends LootItemFunction> MekanismDeferredHolder<MapCodec<? extends LootItemFunction>, MapCodec<T>> registerCodec(String name, Supplier<MapCodec<T>> sup) {
        return register(name, sup);
    }
}