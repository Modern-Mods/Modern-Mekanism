package mekanism.common.capabilities;

import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import org.jetbrains.annotations.Nullable;

/**
 * A {@link BlockCapabilityCache} that exposes the capability as the legacy handler type Mekanism uses internally.
 */
public class LegacyCapabilityCache<LEGACY> {

    private final BlockCapabilityCache<?, @Nullable Direction> cache;
    private final Function<Object, LEGACY> converter;
    @Nullable
    private Object lastHandler;
    @Nullable
    private LEGACY lastLegacy;

    <HANDLER> LegacyCapabilityCache(BlockCapabilityCache<HANDLER, @Nullable Direction> cache, Function<HANDLER, LEGACY> converter) {
        this.cache = cache;
        this.converter = (Function<Object, LEGACY>) converter;
    }

    @Nullable
    public LEGACY getCapability() {
        Object handler = cache.getCapability();
        if (handler != lastHandler) {
            lastHandler = handler;
            lastLegacy = handler == null ? null : converter.apply(handler);
        }
        return lastLegacy;
    }

    public ServerLevel level() {
        return cache.level();
    }

    public BlockPos pos() {
        return cache.pos();
    }

    @Nullable
    public Direction context() {
        return cache.context();
    }
}
