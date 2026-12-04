package mekanism.api;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.SectionPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

/**
 * Chunk3D - a chunk position that also takes in account the dimension the chunk is in.
 * <p>
 * As of Minecraft 26.1 {@link ChunkPos} is a final record, so this no longer extends it. Use {@link #toChunkPos()} to get the plain chunk position.
 */
public final class Chunk3D {

    public final ResourceKey<Level> dimension;
    /**
     * Chunk X coordinate.
     */
    public final int x;
    /**
     * Chunk Z coordinate.
     */
    public final int z;

    /**
     * Creates a Chunk3D from the defined chunk x, chunk z, and dimension values.
     *
     * @param dimension Dimension ID
     * @param x         Chunk X coordinate
     * @param z         Chunk Z coordinate
     */
    public Chunk3D(ResourceKey<Level> dimension, int x, int z) {
        this.dimension = dimension;
        this.x = x;
        this.z = z;
    }

    /**
     * Creates a Chunk3D from the defined chunk position, and dimension values.
     *
     * @param dimension Dimension ID
     * @param chunkPos  Long representation of the chunk position
     *
     * @since 10.3.2
     */
    public Chunk3D(ResourceKey<Level> dimension, long chunkPos) {
        this(dimension, ChunkPos.getX(chunkPos), ChunkPos.getZ(chunkPos));
    }

    /**
     * Creates a Chunk3D from the defined chunk position, and dimension values.
     *
     * @param dimension Dimension ID
     * @param chunkPos  Chunk position
     */
    public Chunk3D(ResourceKey<Level> dimension, ChunkPos chunkPos) {
        this(dimension, chunkPos.x(), chunkPos.z());
    }

    /**
     * Creates a Chunk3D based on the positional information of the given global position.
     *
     * @param pos Position
     */
    public Chunk3D(GlobalPos pos) {
        this(pos.dimension(), SectionPos.blockToSectionCoord(pos.pos().getX()), SectionPos.blockToSectionCoord(pos.pos().getZ()));
    }

    /**
     * @return This chunk's position without the dimension.
     */
    public ChunkPos toChunkPos() {
        return new ChunkPos(x, z);
    }

    /**
     * @return The packed long representation of this chunk's position (without the dimension).
     */
    public long pack() {
        return ChunkPos.pack(x, z);
    }

    /**
     * @return Minimum block X coordinate of this chunk.
     */
    public int getMinBlockX() {
        return SectionPos.sectionToBlockCoord(x);
    }

    /**
     * @return Minimum block Z coordinate of this chunk.
     */
    public int getMinBlockZ() {
        return SectionPos.sectionToBlockCoord(z);
    }

    /**
     * @return Maximum block X coordinate of this chunk.
     */
    public int getMaxBlockX() {
        return SectionPos.sectionToBlockCoord(x, 15);
    }

    /**
     * @return Maximum block Z coordinate of this chunk.
     */
    public int getMaxBlockZ() {
        return SectionPos.sectionToBlockCoord(z, 15);
    }

    /**
     * Calculates the set of chunks in a given radius around this chunk.
     *
     * @param chunkRadius Radius in chunks.
     *
     * @return Set of chunks in the given radius centered on this chunk.
     */
    public Set<Chunk3D> expand(int chunkRadius) {
        if (chunkRadius < 0) {
            throw new IllegalArgumentException("Chunk radius cannot be negative.");
        } else if (chunkRadius == 1) {
            return Collections.singleton(this);
        }
        Set<Chunk3D> ret = new HashSet<>();
        for (int i = x - chunkRadius; i <= x + chunkRadius; i++) {
            for (int j = z - chunkRadius; j <= z + chunkRadius; j++) {
                ret.add(new Chunk3D(dimension, i, j));
            }
        }
        return ret;
    }

    @NotNull
    @Override
    public String toString() {
        return "[Chunk3D: " + x + ", " + z + ", dim=" + dimension.identifier() + "]";
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof Chunk3D other && other.x == x && other.z == z && other.dimension == dimension;
    }

    @Override
    public int hashCode() {
        int code = 1;
        code = 31 * code + x;
        code = 31 * code + z;
        code = 31 * code + dimension.hashCode();
        return code;
    }
}
