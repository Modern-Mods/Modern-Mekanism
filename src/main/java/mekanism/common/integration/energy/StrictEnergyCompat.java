package mekanism.common.integration.energy;

import mekanism.api.annotations.NothingNullByDefault;
import mekanism.api.energy.IStrictEnergyHandler;
import mekanism.common.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.ICapabilityProvider;

@NothingNullByDefault
public class StrictEnergyCompat implements IEnergyCompat {

    private static final IEnergyCapability CAPABILITY = IEnergyCapability.of(Capabilities.STRICT_ENERGY);

    @Override
    public boolean isUsable() {
        return true;
    }

    @Override
    public IEnergyCapability getCapability() {
        return CAPABILITY;
    }

    @Override
    public <OBJECT, CONTEXT> ICapabilityProvider<OBJECT, CONTEXT, IStrictEnergyHandler> getProviderAs(ICapabilityProvider<OBJECT, CONTEXT, IStrictEnergyHandler> provider) {
        return provider;
    }

    @Override
    public IStrictEnergyHandler wrapStrictEnergyHandler(IStrictEnergyHandler handler) {
        return handler;
    }

    @Override
    public IStrictEnergyHandler wrapAsStrictEnergyHandler(Object handler) {
        return (IStrictEnergyHandler) handler;
    }
}