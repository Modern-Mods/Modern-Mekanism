package mekanism.common.lib.transmitter.acceptor;

import java.util.function.Supplier;
import mekanism.api.annotations.NothingNullByDefault;
import mekanism.common.capabilities.BridgedCapability;
import mekanism.common.capabilities.LegacyCapabilityCache;
import mekanism.common.lib.transmitter.acceptor.AcceptorCache.CacheBasedInfo;
import mekanism.common.tile.transmitter.TileEntityTransmitter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import org.jetbrains.annotations.Nullable;

@NothingNullByDefault
public class AcceptorCache<ACCEPTOR> extends AbstractAcceptorCache<ACCEPTOR, CacheBasedInfo<ACCEPTOR>> {

    private final CacheCreator<ACCEPTOR> cacheCreator;

    public AcceptorCache(TileEntityTransmitter transmitterTile, BlockCapability<ACCEPTOR, @Nullable Direction> capability) {
        super(transmitterTile);
        this.cacheCreator = (level, pos, side, listener) -> {
            BlockCapabilityCache<ACCEPTOR, @Nullable Direction> cache = BlockCapabilityCache.create(capability, level, pos, side, listener, listener);
            return cache::getCapability;
        };
    }

    public AcceptorCache(TileEntityTransmitter transmitterTile, BridgedCapability<?, ACCEPTOR, ?> capability) {
        super(transmitterTile);
        this.cacheCreator = (level, pos, side, listener) -> {
            LegacyCapabilityCache<ACCEPTOR> cache = capability.createCache(level, pos, side, listener, listener);
            return cache::getCapability;
        };
    }

    @Override
    protected CacheBasedInfo<ACCEPTOR> initializeCache(ServerLevel level, BlockPos pos, Direction opposite, RefreshListener refreshListener) {
        return new CacheBasedInfo<>(cacheCreator.create(level, pos, opposite, refreshListener));
    }

    public record CacheBasedInfo<ACCEPTOR>(Supplier<@Nullable ACCEPTOR> cache) implements AcceptorInfo<ACCEPTOR> {

        @Nullable
        @Override
        public ACCEPTOR acceptor() {
            return cache.get();
        }
    }

    @FunctionalInterface
    private interface CacheCreator<ACCEPTOR> {

        Supplier<@Nullable ACCEPTOR> create(ServerLevel level, BlockPos pos, Direction side, RefreshListener listener);
    }
}
