package mekanism.common.lib.radiation;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import mekanism.api.SerializationConstants;
import mekanism.common.Mekanism;
import mekanism.common.registries.MekanismAttachmentTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.TagValueInput;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.util.ValueIOSerializable;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * Loads the radiation and meltdown level data written by 1.21.1, where each attachment was stored as a plain list in {@code data/neoforge_data_attachments.dat}.
 */
@EventBusSubscriber(modid = Mekanism.MODID)
public class LegacyRadiationDataLoader {

    private static final String LEGACY_FILE = "neoforge_data_attachments.dat";

    private LegacyRadiationDataLoader() {
    }

    @SubscribeEvent
    public static void serverStarted(ServerStartedEvent event) {
        MinecraftServer server = event.getServer();
        for (ServerLevel level : server.getAllLevels()) {
            Path file = findLegacyFile(server.getWorldPath(LevelResource.ROOT), level);
            if (file == null) {
                continue;
            }
            try {
                CompoundTag attachments = NbtIo.readCompressed(file, NbtAccounter.unlimitedHeap()).getCompoundOrEmpty("data");
                load(level, attachments, MekanismAttachmentTypes.RADIATION_LEVEL_DATA.get(), new RadiationLevelData());
                load(level, attachments, MekanismAttachmentTypes.MELTDOWN_DATA.get(), new MeltdownLevelData());
            } catch (IOException e) {
                Mekanism.logger.error("Failed to load legacy level attachments {}", file, e);
            }
        }
    }

    private static Path findLegacyFile(Path root, ServerLevel level) {
        Path folder;
        if (level.dimension() == Level.OVERWORLD) {
            folder = root;
        } else if (level.dimension() == Level.NETHER) {
            folder = root.resolve("DIM-1");
        } else if (level.dimension() == Level.END) {
            folder = root.resolve("DIM1");
        } else {
            folder = DimensionType.getStorageFolder(level.dimension(), root);
        }
        Path file = folder.resolve("data").resolve(LEGACY_FILE);
        return Files.exists(file) ? file : null;
    }

    private static <DATA extends ValueIOSerializable> void load(ServerLevel level, CompoundTag attachments, AttachmentType<DATA> type, DATA data) {
        //Note: Once the data exists in the new format we never look at the old data again
        if (level.getExistingDataOrNull(type) != null) {
            return;
        }
        String key = Mekanism.MODID + (type == MekanismAttachmentTypes.MELTDOWN_DATA.get() ? ":meltdown_data" : ":radiation_data");
        if (attachments.get(key) instanceof ListTag list && !list.isEmpty()) {
            CompoundTag wrapper = new CompoundTag();
            wrapper.put(SerializationConstants.DATA, list);
            data.deserialize(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), wrapper));
            level.setData(type, data);
        }
    }
}
