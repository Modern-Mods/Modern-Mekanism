package mekanism.common.lib.inventory.personalstorage;

import mekanism.common.util.NBTUtils;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.UUID;
import mekanism.api.SerializationConstants;
import mekanism.api.annotations.NothingNullByDefault;
import mekanism.api.inventory.IInventorySlot;
import mekanism.common.Mekanism;
import mekanism.common.attachments.containers.ContainerType;
import mekanism.common.lib.MekanismSavedData;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import org.jetbrains.annotations.NotNull;

@NothingNullByDefault
class PersonalStorageData extends MekanismSavedData {

    private final Map<UUID, PersonalStorageItemInventory> inventoriesById = new HashMap<>();

    PersonalStorageItemInventory getOrAddInventory(UUID id) {
        return inventoriesById.computeIfAbsent(id, unused -> createInventory());
    }

    PersonalStorageItemInventory addInventory(HolderLookup.Provider provider, UUID id, List<IInventorySlot> contents) {
        PersonalStorageItemInventory inventory = inventoriesById.get(id);
        if (inventory == null) {
            inventory = createInventory();
            inventoriesById.put(id, inventory);
            List<IInventorySlot> inventorySlots = inventory.getInventorySlots(null);
            for (int i = 0, slots = contents.size(); i < slots; i++) {
                NBTUtils.copyViaNbt(provider, contents.get(i), inventorySlots.get(i));
            }
            setDirty();
        }
        return inventory;
    }

    void removeInventory(UUID id) {
        if (this.inventoriesById.remove(id) != null) {
            setDirty();
        }
    }

    @NotNull
    private PersonalStorageItemInventory createInventory() {
        return new PersonalStorageItemInventory(this::setDirty);
    }

    /**
     * {
     *     [NBTConstants.DATA]: [
     *          {
     *              [NBTConstants.PERSONAL_STORAGE_ID]: UUID,
     *              [NBTConstants.ITEMS]: PersonalStorageItemInventory
     *          }
     *     ]
     * }
     */
    @Override
    public void load(@NotNull CompoundTag nbt, @NotNull HolderLookup.Provider provider) {
        ListTag entries = nbt.getListOrEmpty(SerializationConstants.DATA);
        for (int i = 0; i < entries.size(); i++) {
            CompoundTag entry = entries.getCompoundOrEmpty(i);
            PersonalStorageItemInventory inv = createInventory();
            ContainerType.ITEM.readFrom(provider, entry, inv.getInventorySlots(null));
            NBTUtils.setUUIDIfPresent(entry, SerializationConstants.PERSONAL_STORAGE_ID, id -> inventoriesById.put(id, inv));
        }
    }

    @NotNull
    @Override
    public CompoundTag save(@NotNull CompoundTag compoundTag, @NotNull HolderLookup.Provider provider) {
        ListTag entries = new ListTag(inventoriesById.size());
        for (Entry<UUID, PersonalStorageItemInventory> entry : inventoriesById.entrySet()) {
            CompoundTag nbtEntry = new CompoundTag();
            NBTUtils.writeUUID(nbtEntry, SerializationConstants.PERSONAL_STORAGE_ID, entry.getKey());
            ContainerType.ITEM.saveTo(provider, nbtEntry, entry.getValue().getInventorySlots(null));
            entries.add(nbtEntry);
        }
        compoundTag.put(SerializationConstants.DATA, entries);
        return compoundTag;
    }
}