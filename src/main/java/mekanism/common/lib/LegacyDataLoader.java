package mekanism.common.lib;

import java.io.File;
import java.io.IOException;
import mekanism.common.Mekanism;
import mekanism.common.config.MekanismConfig;
import mekanism.common.registries.MekanismAttachmentTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NumericTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.attachment.AttachmentHolder;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/**
 * Loads data that 1.21.1 stored in a format that can no longer be read directly.
 */
@EventBusSubscriber(modid = Mekanism.MODID)
public class LegacyDataLoader {

    private static final String LEGACY_WORLD_GEN_VERSION = "mek_world_gen_version";
    private static final String RADIATION_KEY = Mekanism.MODID + ":radiation";

    private LegacyDataLoader() {
    }

    /**
     * 1.21.1 stored the radiation dose attachment as a plain number instead of a compound.
     */
    @SubscribeEvent
    public static void loadPlayer(PlayerEvent.LoadFromFile event) {
        //Note: The "dat" suffix is reserved by getPlayerFile, so resolve vanilla's player data file ourselves
        File file = new File(event.getPlayerDirectory(), event.getPlayerUUID() + ".dat");
        if (!file.exists() || event.getEntity().hasData(MekanismAttachmentTypes.RADIATION)) {
            return;
        }
        try {
            CompoundTag tag = NbtIo.readCompressed(file.toPath(), NbtAccounter.unlimitedHeap());
            if (tag.getCompoundOrEmpty(AttachmentHolder.ATTACHMENTS_NBT_KEY).get(RADIATION_KEY) instanceof NumericTag radiation) {
                event.getEntity().setData(MekanismAttachmentTypes.RADIATION, radiation.doubleValue());
            }
        } catch (IOException e) {
            Mekanism.logger.error("Failed to load legacy player data {}", file, e);
        }
    }

    /**
     * Gets the world gen version of a chunk, falling back to the value 1.21.1 stored in the root of the chunk data.
     */
    public static int getWorldGenVersion(ChunkAccess chunk, ServerLevel level) {
        if (!chunk.hasData(MekanismAttachmentTypes.WORLD_GEN_VERSION) && MekanismConfig.world.userGenVersion.get() > 0) {
            //Note: Only read the raw data from disk if the version can actually matter
            int version = level.getChunkSource().chunkMap.read(chunk.getPos()).join()
                  .map(tag -> tag.getIntOr(LEGACY_WORLD_GEN_VERSION, 0))
                  .orElse(0);
            if (version != 0) {
                chunk.setData(MekanismAttachmentTypes.WORLD_GEN_VERSION, version);
                return version;
            }
        }
        return chunk.getData(MekanismAttachmentTypes.WORLD_GEN_VERSION);
    }
}
