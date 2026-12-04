package mekanism.common.registration;

import java.util.function.Supplier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.jetbrains.annotations.Nullable;

/**
 * Since 26.1 {@link BlockBehaviour.Properties#setId(ResourceKey)} must be called before a block is constructed. Mekanism's block classes build their own properties
 * inside their constructors, so while a block is being created by one of our deferred registers the id of the block being registered is available here and any
 * properties created through {@link #properties()} or {@link #legacyCopy(Block)} automatically have it applied.
 */
public final class BlockIdContext {

    @Nullable
    private static ResourceKey<Block> currentId;

    private BlockIdContext() {
    }

    /**
     * Runs the given supplier (normally a block factory) with the given block id as the "current" one.
     */
    public static <T> T withId(ResourceKey<Block> id, Supplier<? extends T> factory) {
        ResourceKey<Block> previous = currentId;
        currentId = id;
        try {
            return factory.get();
        } finally {
            currentId = previous;
        }
    }

    /**
     * Applies the id of the block currently being registered (if any) to the given properties.
     */
    public static BlockBehaviour.Properties applyId(BlockBehaviour.Properties properties) {
        if (currentId != null) {
            properties.setId(currentId);
        }
        return properties;
    }

    /**
     * Replacement for {@link BlockBehaviour.Properties#of()}.
     */
    public static BlockBehaviour.Properties properties() {
        return applyId(BlockBehaviour.Properties.of());
    }

    /**
     * Replacement for {@link BlockBehaviour.Properties#ofLegacyCopy(BlockBehaviour)}.
     */
    public static BlockBehaviour.Properties legacyCopy(BlockBehaviour block) {
        return applyId(BlockBehaviour.Properties.ofLegacyCopy(block));
    }

    /**
     * Replacement for {@link BlockBehaviour.Properties#ofFullCopy(BlockBehaviour)}.
     */
    public static BlockBehaviour.Properties fullCopy(BlockBehaviour block) {
        return applyId(BlockBehaviour.Properties.ofFullCopy(block));
    }
}
