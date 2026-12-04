package mekanism.common.lib;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.function.Supplier;
import mekanism.common.Mekanism;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.SavedDataStorage;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.jetbrains.annotations.NotNull;

public abstract class MekanismSavedData extends SavedData {

    public abstract void load(@NotNull CompoundTag nbt, @NotNull HolderLookup.Provider provider);

    @NotNull
    public abstract CompoundTag save(@NotNull CompoundTag nbt, @NotNull HolderLookup.Provider provider);

    /**
     * Note: This should only be called from the server side
     */
    public static <DATA extends MekanismSavedData> DATA createSavedData(Supplier<DATA> createFunction, String name) {
        MinecraftServer currentServer = ServerLifecycleHooks.getCurrentServer();
        if (currentServer == null) {
            throw new IllegalStateException("Current server is null");
        }
        SavedDataStorage dataStorage = currentServer.overworld().getDataStorage();
        SavedDataType<DATA> type = new SavedDataType<>(Mekanism.rl(name.toLowerCase(Locale.ROOT)), (ServerLevel level) -> createFunction.get(),
              level -> CompoundTag.CODEC.xmap(tag -> {
                  DATA handler = createFunction.get();
                  handler.load(tag, currentServer.registryAccess());
                  return handler;
              }, handler -> handler.save(new CompoundTag(), currentServer.registryAccess())));
        DATA data = dataStorage.get(type);
        if (data == null) {
            data = createFunction.get();
            boolean migrated = loadLegacy(currentServer, data, name);
            dataStorage.set(type, data);
            //Note: Setting marks it as dirty, we only need to save it if we actually migrated something
            data.setDirty(migrated);
        }
        return data;
    }

    /**
     * Loads data that was saved with the pre 26.1 file layout ({@code data/mekanism_<name>.dat}).
     */
    private static boolean loadLegacy(MinecraftServer server, MekanismSavedData data, String name) {
        Path file = server.getWorldPath(LevelResource.ROOT).resolve("data").resolve(Mekanism.MODID + "_" + name + ".dat");
        if (Files.exists(file)) {
            try {
                CompoundTag tag = NbtIo.readCompressed(file, NbtAccounter.unlimitedHeap());
                data.load(tag.getCompoundOrEmpty("data"), server.registryAccess());
                return true;
            } catch (IOException e) {
                Mekanism.logger.error("Failed to load legacy saved data {}", file, e);
            }
        }
        return false;
    }
}
