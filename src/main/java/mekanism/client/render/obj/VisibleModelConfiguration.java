package mekanism.client.render.obj;

import java.util.Collection;
import mekanism.client.model.MekanismGeometryConfig;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;

/**
 * Only bakes the given groups, using a single texture for all of them.
 */
public record VisibleModelConfiguration(Collection<String> visibleGroups, Identifier texture) implements MekanismGeometryConfig {

    @Override
    public boolean isPartVisible(@NotNull String part) {
        return visibleGroups.contains(part);
    }

    @Override
    public Identifier getTexture(@NotNull String slot) {
        return texture;
    }
}
