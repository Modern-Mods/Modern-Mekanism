package mekanism.common.capabilities;

import java.util.function.BiFunction;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import mekanism.common.capabilities.adapter.IItemAccessBridge;
import mekanism.common.util.WorldUtils;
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
import net.neoforged.neoforge.transfer.access.ItemAccess;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * NeoForge capability that Mekanism accesses through the legacy handler types.
 */
public class BridgedCapability<HANDLER, LEGACY, ITEM_LEGACY extends LEGACY> implements IItemCapabilityHolder {

    private final BlockCapability<HANDLER, @Nullable Direction> block;
    private final ItemCapability<HANDLER, ItemAccess> item;
    private final EntityCapability<HANDLER, ?> entity;
    private final Function<HANDLER, LEGACY> toLegacy;
    private final BiFunction<ItemStack, ItemCapability<HANDLER, ItemAccess>, ITEM_LEGACY> foreignItem;

    BridgedCapability(BlockCapability<HANDLER, @Nullable Direction> block, ItemCapability<HANDLER, ItemAccess> item, EntityCapability<HANDLER, ?> entity,
          Function<HANDLER, LEGACY> toLegacy, BiFunction<ItemStack, ItemCapability<HANDLER, ItemAccess>, ITEM_LEGACY> foreignItem) {
        this.block = block;
        this.item = item;
        this.entity = entity;
        this.toLegacy = toLegacy;
        this.foreignItem = foreignItem;
    }

    public BlockCapability<HANDLER, @Nullable Direction> block() {
        return block;
    }

    @Override
    public ItemCapability<HANDLER, ItemAccess> item() {
        return item;
    }

    public EntityCapability<HANDLER, ?> entity() {
        return entity;
    }

    public boolean is(BlockCapability<?, ?> capability) {
        return capability == block();
    }

    @Nullable
    public ITEM_LEGACY getCapability(ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        HANDLER handler = ItemAccess.forStack(stack).getCapability(item);
        if (handler == null) {
            return null;
        } else if (handler instanceof IItemAccessBridge<?> bridge) {
            //Our own items, bind directly to the stack so that it gets mutated in place
            return (ITEM_LEGACY) bridge.createFor(stack);
        }
        return foreignItem.apply(stack, item);
    }

    /**
     * @apiNote Only use this helper if you don't actually need the capability, otherwise prefer using {@link #getCapability(ItemStack)} and null checking.
     */
    public boolean hasCapability(ItemStack stack) {
        return getCapability(stack) != null;
    }

    @Nullable
    public LEGACY getCapability(@Nullable Entity entity) {
        if (entity == null) {
            return null;
        }
        HANDLER handler = entity.getCapability((EntityCapability<HANDLER, Object>) this.entity, null);
        return handler == null ? null : toLegacy.apply(handler);
    }

    @Nullable
    public LEGACY getCapabilityIfLoaded(@Nullable Level level, @NotNull BlockPos pos, @Nullable Direction side) {
        return getCapabilityIfLoaded(level, pos, null, null, side);
    }

    @Nullable
    public LEGACY getCapabilityIfLoaded(@Nullable Level level, @NotNull BlockPos pos, @Nullable BlockState state, @Nullable BlockEntity blockEntity,
          @Nullable Direction side) {
        HANDLER handler = WorldUtils.getCapability(level, block(), pos, state, blockEntity, side);
        return handler == null ? null : toLegacy.apply(handler);
    }

    public LegacyCapabilityCache<LEGACY> createCache(ServerLevel level, BlockPos pos, @Nullable Direction context) {
        return new LegacyCapabilityCache<>(BlockCapabilityCache.create(block(), level, pos, context), toLegacy);
    }

    public LegacyCapabilityCache<LEGACY> createCache(ServerLevel level, BlockPos pos, @Nullable Direction context, BooleanSupplier isValid, Runnable invalidationListener) {
        return new LegacyCapabilityCache<>(BlockCapabilityCache.create(block(), level, pos, context, isValid, invalidationListener), toLegacy);
    }

    public LegacyCapabilityCache<LEGACY> createCache(ServerLevel level, BlockPos pos, @Nullable Direction context, BooleanSupplier isValid) {
        return createCache(level, pos, context, isValid, () -> {});
    }
}
