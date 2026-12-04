package mekanism.common.integration.energy.forgeenergy;

import mekanism.api.annotations.NothingNullByDefault;
import mekanism.api.energy.IStrictEnergyHandler;
import mekanism.common.capabilities.Capabilities;
import mekanism.common.capabilities.adapter.EnergyStorageAdapter;
import mekanism.common.capabilities.adapter.LegacyAdapters;
import mekanism.common.integration.energy.IEnergyCapability;
import mekanism.common.integration.energy.IEnergyCompat;
import mekanism.common.util.UnitDisplayUtils.EnergyUnit;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.EntityCapability;
import net.neoforged.neoforge.capabilities.ICapabilityProvider;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;

@NothingNullByDefault
public class ForgeEnergyCompat implements IEnergyCompat {

    private static final IEnergyCapability CAPABILITY = IEnergyCapability.of(Capabilities.ENERGY);

    @Override
    public IEnergyCapability getCapability() {
        return CAPABILITY;
    }

    @Override
    public boolean isUsable() {
        return EnergyUnit.FORGE_ENERGY.isEnabled();
    }

    @Override
    public <OBJECT, CONTEXT> ICapabilityProvider<OBJECT, CONTEXT, IEnergyStorage> getProviderAs(ICapabilityProvider<OBJECT, CONTEXT, IStrictEnergyHandler> provider) {
        return (obj, ctx) -> {
            IStrictEnergyHandler handler = provider.getCapability(obj, ctx);
            return handler != null && isUsable() ? wrapStrictEnergyHandler(handler) : null;
        };
    }

    @Override
    public void registerItem(RegisterCapabilitiesEvent event, Item item, ICapabilityProvider<ItemStack, Void, IStrictEnergyHandler> provider) {
        ICapabilityProvider<ItemStack, Void, IEnergyStorage> legacy = getProviderAs(provider);
        event.registerItem(Capabilities.ENERGY.item(), (stack, access) -> {
            ItemStack current = access.getResource().toStack(access.getAmount());
            return legacy.getCapability(current, null) == null ? null : new ItemAccessEnergyBridge(access, copy -> legacy.getCapability(copy, null));
        }, item);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <ENTITY extends Entity> void registerEntity(RegisterCapabilitiesEvent event, EntityType<ENTITY> entityType,
          ICapabilityProvider<? super ENTITY, ?, IStrictEnergyHandler> provider) {
        ICapabilityProvider<ENTITY, Object, IStrictEnergyHandler> mekProvider = (ICapabilityProvider<ENTITY, Object, IStrictEnergyHandler>) (ICapabilityProvider<?, ?, ?>) provider;
        event.registerEntity((EntityCapability<EnergyHandler, Object>) (EntityCapability<EnergyHandler, ?>) Capabilities.ENERGY.entity(), entityType, (entity, ctx) -> {
            IEnergyStorage storage = getProviderAs(mekProvider).getCapability(entity, ctx);
            return storage == null ? null : new EnergyStorageAdapter(storage);
        });
    }

    @Override
    public IEnergyStorage wrapStrictEnergyHandler(IStrictEnergyHandler handler) {
        return new ForgeEnergyIntegration(handler);
    }

    @Override
    public IStrictEnergyHandler wrapAsStrictEnergyHandler(Object handler) {
        //Block capability caches provide the new handler type, other lookups the legacy one
        IEnergyStorage storage = handler instanceof EnergyHandler energyHandler ? LegacyAdapters.energy(energyHandler) : (IEnergyStorage) handler;
        return new ForgeStrictEnergyHandler(storage);
    }
}
