package mekanism.client.model;

import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

/**
 * Describes how an obj model should be baked at runtime. Implementations are used as cache keys, so they have to implement equals and hashCode.
 */
public interface MekanismGeometryConfig {

    boolean isPartVisible(String part);

    /**
     * @return The sprite (on the block atlas) to use for the given texture slot of the material library, or {@code null} to treat the slot name as the sprite itself.
     */
    @Nullable
    default Identifier getTexture(String slot) {
        return null;
    }
}
