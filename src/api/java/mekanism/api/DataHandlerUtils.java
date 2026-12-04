package mekanism.api;

import java.util.List;
import mekanism.api.annotations.NothingNullByDefault;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueInput.ValueInputList;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueOutput.ValueOutputList;
import net.neoforged.neoforge.common.util.ValueIOSerializable;

@NothingNullByDefault
public class DataHandlerUtils {

    private DataHandlerUtils() {
    }

    /**
     * Helper to read and load a list of handler contents from the list with the given name in the given input. If the list is not present, nothing is loaded.
     */
    public static void readContents(ValueInput input, String listName, List<? extends ValueIOSerializable> contents, String key) {
        readContents(input.childrenListOrEmpty(listName), contents, key);
    }

    /**
     * Helper to read and load a list of handler contents from a {@link ValueInputList}
     */
    public static void readContents(ValueInputList storedContents, List<? extends ValueIOSerializable> contents, String key) {
        int size = contents.size();
        for (ValueInput tagCompound : storedContents) {
            byte id = tagCompound.getByteOr(key, (byte) -1);
            if (id >= 0 && id < size) {
                contents.get(id).deserialize(tagCompound);
            }
        }
    }

    /**
     * Helper to save a list of handler contents to the list with the given name in the given output. If all the contents are empty, nothing is written.
     */
    public static void writeContents(ValueOutput output, String listName, List<? extends ValueIOSerializable> contents, String key) {
        ValueOutputList storedContents = output.childrenList(listName);
        writeContents(storedContents, contents, key);
        if (storedContents.isEmpty()) {
            output.discard(listName);
        }
    }

    /**
     * Helper to save a list of handler contents to a {@link ValueOutputList}. Empty contents are skipped.
     */
    public static void writeContents(ValueOutputList storedContents, List<? extends ValueIOSerializable> contents, String key) {
        for (int tank = 0; tank < contents.size(); tank++) {
            ValueOutput tagCompound = storedContents.addChild();
            contents.get(tank).serialize(tagCompound);
            if (tagCompound.isEmpty()) {
                storedContents.discardLast();
            } else {
                tagCompound.putByte(key, (byte) tank);
            }
        }
    }
}
