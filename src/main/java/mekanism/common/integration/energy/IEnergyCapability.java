package mekanism.common.integration.energy;

import java.util.function.BooleanSupplier;
import mekanism.common.capabilities.BridgedCapability;
import mekanism.common.capabilities.MultiTypeCapability;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.capabilities.EntityCapability;
import net.neoforged.neoforge.capabilities.ItemCapability;
import org.jetbrains.annotations.Nullable;

/**
 * Common view over the different kinds of capabilities the energy compats are for.
 */
public interface IEnergyCapability {

    static IEnergyCapability of(MultiTypeCapability<?> capability) {
        return new IEnergyCapability() {
            @Override
            public BlockCapability<?, @Nullable Direction> block() {
                return capability.block();
            }

            @Override
            public ItemCapability<?, ?> item() {
                return capability.item();
            }

            @Override
            public EntityCapability<?, ?> entity() {
                return capability.entity();
            }

            @Nullable
            @Override
            public Object getCapability(ItemStack stack) {
                return capability.getCapability(stack);
            }

            @Nullable
            @Override
            public Object getCapability(Entity entity) {
                return capability.getCapability(entity);
            }

            @Nullable
            @Override
            public Object getCapabilityIfLoaded(Level level, BlockPos pos, @Nullable BlockState state, @Nullable BlockEntity tile, @Nullable Direction side) {
                return capability.getCapabilityIfLoaded(level, pos, state, tile, side);
            }
        };
    }

    static IEnergyCapability of(BridgedCapability<?, ?, ?> capability) {
        return new IEnergyCapability() {
            @Override
            public BlockCapability<?, @Nullable Direction> block() {
                return capability.block();
            }

            @Override
            public ItemCapability<?, ?> item() {
                return capability.item();
            }

            @Override
            public EntityCapability<?, ?> entity() {
                return capability.entity();
            }

            @Nullable
            @Override
            public Object getCapability(ItemStack stack) {
                return capability.getCapability(stack);
            }

            @Nullable
            @Override
            public Object getCapability(Entity entity) {
                return capability.getCapability(entity);
            }

            @Nullable
            @Override
            public Object getCapabilityIfLoaded(Level level, BlockPos pos, @Nullable BlockState state, @Nullable BlockEntity tile, @Nullable Direction side) {
                return capability.getCapabilityIfLoaded(level, pos, state, tile, side);
            }
        };
    }

    BlockCapability<?, @Nullable Direction> block();

    ItemCapability<?, ?> item();

    EntityCapability<?, ?> entity();

    @Nullable
    Object getCapability(ItemStack stack);

    @Nullable
    Object getCapability(Entity entity);

    @Nullable
    Object getCapabilityIfLoaded(Level level, BlockPos pos, @Nullable BlockState state, @Nullable BlockEntity tile, @Nullable Direction side);

    default BlockCapabilityCache<?, @Nullable Direction> createCache(ServerLevel level, BlockPos pos, @Nullable Direction context, BooleanSupplier isValid,
          Runnable invalidationListener) {
        return BlockCapabilityCache.create(block(), level, pos, context, isValid, invalidationListener);
    }
}
