package mekanism.common.lib;

import java.util.Optional;
import it.unimi.dsi.fastutil.longs.LongList;
import mekanism.api.SerializationConstants;
import mekanism.common.content.transporter.TransporterPathfinder.Destination;
import mekanism.common.util.NBTUtils;
import mekanism.common.util.WorldUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import org.jetbrains.annotations.Nullable;

public record SidedBlockPos(long pos, Direction side) {

    public static SidedBlockPos get(Destination destination) {
        LongList path = destination.getPath();
        long pos = path.getLong(0);
        Direction sideOfDest = WorldUtils.sideDifference(path.getLong(1), pos);
        return new SidedBlockPos(pos, sideOfDest);
    }

    @Nullable
    public static SidedBlockPos deserialize(CompoundTag tag) {
        Optional<Integer> side = tag.getInt(SerializationConstants.SIDE);
        if (side.isPresent()) {
            //old version stored it as a block pos int array
            long pos = tag.read(SerializationConstants.POSITION, BlockPos.CODEC).map(BlockPos::asLong)
                  .orElseGet(() -> tag.getLong(SerializationConstants.POSITION).orElse(Long.MAX_VALUE));
            if (pos != Long.MAX_VALUE) {
                return new SidedBlockPos(pos, Direction.from3DDataValue(side.get()));
            }
        }
        return null;
    }

    public CompoundTag serialize() {
        CompoundTag target = new CompoundTag();
        target.putLong(SerializationConstants.POSITION, pos);
        NBTUtils.writeEnum(target, SerializationConstants.SIDE, side);
        return target;
    }
}