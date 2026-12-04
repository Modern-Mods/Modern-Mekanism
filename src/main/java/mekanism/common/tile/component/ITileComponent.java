package mekanism.common.tile.component;

import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.util.ProblemReporter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.HolderLookup;
import java.util.List;
import mekanism.common.inventory.container.MekanismContainer;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.common.util.ValueIOSerializable;
import org.jetbrains.annotations.NotNull;

public interface ITileComponent extends ValueIOSerializable {

    String getComponentKey();

    static CompoundTag saveToTag(HolderLookup.Provider provider, Iterable<? extends ITileComponent> components) {
        TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, provider);
        for (ITileComponent component : components) {
            component.write(output);
        }
        return output.buildResult();
    }

    static void loadFromTag(HolderLookup.Provider provider, CompoundTag tag, Iterable<? extends ITileComponent> components) {
        ValueInput input = TagValueInput.create(ProblemReporter.DISCARDING, provider, tag);
        for (ITileComponent component : components) {
            component.read(input);
        }
    }

    default void read(ValueInput input) {
        input.child(getComponentKey()).ifPresent(this::deserialize);
    }

    default void write(ValueOutput output) {
        ValueOutput componentOutput = output.child(getComponentKey());
        serialize(componentOutput);
        if (componentOutput.isEmpty()) {
            output.discard(getComponentKey());
        }
    }

    default void applyImplicitComponents(@NotNull DataComponentGetter input) {
    }

    default void collectImplicitComponents(DataComponentMap.Builder builder) {
    }

    default void addRemapEntries(List<DataComponentType<?>> remapEntries) {
    }

    /**
     * Called when the tile is removed, both permanently and during unloads.
     */
    default void invalidate() {
    }

    /**
     * Called when the tile is permanently removed
     */
    default void removed() {
    }

    default void trackForMainContainer(MekanismContainer container) {
    }

    default void addToUpdateTag(ValueOutput updateTag) {
    }

    default void readFromUpdateTag(ValueInput updateTag) {
    }
}
