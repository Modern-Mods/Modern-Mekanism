package mekanism.common.util;

import java.nio.ByteBuffer;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import it.unimi.dsi.fastutil.bytes.ByteConsumer;
import it.unimi.dsi.fastutil.floats.FloatConsumer;
import it.unimi.dsi.fastutil.shorts.ShortConsumer;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.IntConsumer;
import java.util.function.IntFunction;
import java.util.function.LongConsumer;
import mekanism.api.SerializerHelper;
import mekanism.api.annotations.ParametersAreNotNullByDefault;
import mekanism.api.chemical.ChemicalStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.neoforged.neoforge.common.util.ValueIOSerializable;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

@ParametersAreNotNullByDefault
public class NBTUtils {

    private NBTUtils() {
    }

    public static IntArrayTag writeBlockPositions(Collection<BlockPos> positions) {
        return new IntArrayTag(toIntArray(positions));
    }

    private static int[] toIntArray(Collection<BlockPos> positions) {
        int[] list = new int[3 * positions.size()];
        int i = 0;
        for (BlockPos pos : positions) {
            list[i++] = pos.getX();
            list[i++] = pos.getY();
            list[i++] = pos.getZ();
        }
        return list;
    }

    /**
     * Gets everything stored at the current level of the input as a tag.
     */
    @SuppressWarnings("deprecation")
    public static CompoundTag toTag(ValueInput input) {
        return input.read(MapCodec.assumeMapUnsafe(CompoundTag.CODEC)).orElseGet(CompoundTag::new);
    }

    public static void writeByteArray(ValueOutput output, String key, byte[] bytes) {
        output.store(key, Codec.BYTE_BUFFER, ByteBuffer.wrap(bytes));
    }

    public static byte[] getByteArray(ValueInput input, String key) {
        return input.read(key, Codec.BYTE_BUFFER).map(buffer -> {
            byte[] bytes = new byte[buffer.remaining()];
            buffer.duplicate().get(bytes);
            return bytes;
        }).orElseGet(() -> new byte[0]);
    }

    public static void writeBlockPositions(ValueOutput output, String key, Collection<BlockPos> positions) {
        output.putIntArray(key, toIntArray(positions));
    }

    public static void readBlockPositions(CompoundTag nbt, String key, Collection<BlockPos> positions) {
        nbt.getIntArray(key).ifPresent(list -> readBlockPositions(list, positions));
    }

    public static void readBlockPositions(ValueInput input, String key, Collection<BlockPos> positions) {
        input.getIntArray(key).ifPresent(list -> readBlockPositions(list, positions));
    }

    private static void readBlockPositions(int[] list, Collection<BlockPos> positions) {
        if (list.length % 3 == 0) {
            for (int i = 0; i < list.length;) {
                positions.add(new BlockPos(list[i++], list[i++], list[i++]));
            }
        }
    }

    // ---------------------------------------------------------------------------------------------------------------
    // CompoundTag based helpers
    // ---------------------------------------------------------------------------------------------------------------

    public static void setByteIfPresent(CompoundTag nbt, String key, ByteConsumer setter) {
        nbt.getByte(key).ifPresent(setter::accept);
    }

    public static void setBooleanIfPresent(CompoundTag nbt, String key, BooleanConsumer setter) {
        nbt.getBoolean(key).ifPresent(setter::accept);
    }

    public static void setBooleanIfPresentElse(CompoundTag nbt, String key, boolean fallback, BooleanConsumer setter) {
        setter.accept(nbt.getBooleanOr(key, fallback));
    }

    public static void setShortIfPresent(CompoundTag nbt, String key, ShortConsumer setter) {
        nbt.getShort(key).ifPresent(setter::accept);
    }

    public static void setIntIfPresent(CompoundTag nbt, String key, IntConsumer setter) {
        nbt.getInt(key).ifPresent(setter::accept);
    }

    public static void setLongIfPresent(CompoundTag nbt, String key, LongConsumer setter) {
        nbt.getLong(key).ifPresent(setter::accept);
    }

    public static void setFloatIfPresent(CompoundTag nbt, String key, FloatConsumer setter) {
        nbt.getFloat(key).ifPresent(setter::accept);
    }

    public static void setDoubleIfPresent(CompoundTag nbt, String key, DoubleConsumer setter) {
        nbt.getDouble(key).ifPresent(setter::accept);
    }

    public static void setByteArrayIfPresent(CompoundTag nbt, String key, Consumer<byte[]> setter) {
        nbt.getByteArray(key).ifPresent(setter);
    }

    public static void setStringIfPresent(CompoundTag nbt, String key, Consumer<String> setter) {
        nbt.getString(key).ifPresent(setter);
    }

    public static void setListIfPresent(CompoundTag nbt, String key, int type, Consumer<ListTag> setter) {
        nbt.getList(key).ifPresent(setter);
    }

    public static void setCompoundIfPresent(CompoundTag nbt, String key, Consumer<CompoundTag> setter) {
        nbt.getCompound(key).ifPresent(setter);
    }

    public static void setIntArrayIfPresent(CompoundTag nbt, String key, Consumer<int[]> setter) {
        nbt.getIntArray(key).ifPresent(setter);
    }

    public static void setLongArrayIfPresent(CompoundTag nbt, String key, Consumer<long[]> setter) {
        nbt.getLongArray(key).ifPresent(setter);
    }

    public static void setUUIDIfPresent(CompoundTag nbt, String key, Consumer<UUID> setter) {
        nbt.read(key, UUIDUtil.CODEC).ifPresent(setter);
    }

    public static void setUUIDIfPresentElse(CompoundTag nbt, String key, Consumer<UUID> setter, Runnable notPresent) {
        nbt.read(key, UUIDUtil.CODEC).ifPresentOrElse(setter, notPresent);
    }

    public static void writeUUID(CompoundTag nbt, String key, UUID uuid) {
        nbt.store(key, UUIDUtil.CODEC, uuid);
    }

    public static void setBlockPosIfPresent(CompoundTag nbt, String key, Consumer<BlockPos> setter) {
        nbt.read(key, BlockPos.CODEC).ifPresent(setter);
    }

    public static void setFluidStackIfPresent(HolderLookup.Provider provider, CompoundTag nbt, String key, Consumer<FluidStack> setter) {
        nbt.read(key, FluidStack.OPTIONAL_CODEC, provider.createSerializationContext(NbtOps.INSTANCE)).ifPresent(setter);
    }

    public static void setChemicalStackIfPresent(HolderLookup.Provider provider, CompoundTag nbt, String key, Consumer<ChemicalStack> setter) {
        nbt.read(key, ChemicalStack.OPTIONAL_CODEC, provider.createSerializationContext(NbtOps.INSTANCE)).ifPresent(setter);
    }

    //TODO - 1.22: Replace with using setLongIfPresent
    public static void setLegacyEnergyIfPresent(CompoundTag nbt, String key, LongConsumer setter) {
        Tag raw = nbt.get(key);
        if (raw instanceof NumericTag number) {
            setter.accept(number.longValue());
        } else if (raw instanceof StringTag stringTag) {
            try {
                //Copy of legacy logic from floating long parsing
                String string = stringTag.value();
                long value;
                int index = string.indexOf('.');
                if (index == -1) {
                    value = Long.parseUnsignedLong(string);
                } else {
                    value = Long.parseUnsignedLong(string.substring(0, index));
                }
                if (value < 0) {
                    //Clamp unsigned to signed
                    value = Long.MAX_VALUE;
                }
                setter.accept(value);
            } catch (NumberFormatException e) {
                setter.accept(0);
            }
        }
    }

    public static void setItemStackIfPresent(HolderLookup.Provider provider, CompoundTag nbt, String key, Consumer<ItemStack> setter) {
        nbt.read(key, ItemStack.OPTIONAL_CODEC, provider.createSerializationContext(NbtOps.INSTANCE)).ifPresent(setter);
    }

    public static void setItemStackOrEmpty(HolderLookup.Provider provider, CompoundTag nbt, String key, Consumer<ItemStack> setter) {
        setter.accept(nbt.read(key, ItemStack.OPTIONAL_CODEC, provider.createSerializationContext(NbtOps.INSTANCE)).orElse(ItemStack.EMPTY));
    }

    public static void setResourceLocationIfPresent(CompoundTag nbt, String key, Consumer<Identifier> setter) {
        nbt.getString(key).map(Identifier::tryParse).ifPresent(setter);
    }

    public static void setResourceLocationIfPresentElse(CompoundTag nbt, String key, Consumer<Identifier> setter, Runnable notPresent) {
        Optional<String> string = nbt.getString(key);
        if (string.isPresent()) {
            Identifier value = Identifier.tryParse(string.get());
            if (value == null) {
                notPresent.run();
            } else {
                setter.accept(value);
            }
        }
    }

    public static <REG> void setRegistryEntryIfPresentElse(CompoundTag nbt, String key, Registry<REG> registry, Consumer<REG> setter, Runnable notPresent) {
        setResourceLocationIfPresentElse(nbt, key, rl -> {
            Optional<REG> reg = registry.getOptional(rl);
            if (reg.isEmpty()) {
                notPresent.run();
            } else {
                setter.accept(reg.get());
            }
        }, notPresent);
    }

    public static <REG> void setResourceKeyIfPresentElse(CompoundTag nbt, String key, ResourceKey<? extends Registry<REG>> registryName, Consumer<ResourceKey<REG>> setter,
          Runnable notPresent) {
        setResourceLocationIfPresentElse(nbt, key, rl -> setter.accept(ResourceKey.create(registryName, rl)), notPresent);
    }

    @Nullable
    public static <ENUM extends Enum<ENUM>> ENUM getEnum(CompoundTag nbt, String key, IntFunction<ENUM> indexLookup) {
        return nbt.getInt(key).map(indexLookup::apply).orElse(null);
    }

    public static <ENUM extends Enum<ENUM>> void setEnumIfPresent(CompoundTag nbt, String key, IntFunction<ENUM> indexLookup, Consumer<ENUM> setter) {
        nbt.getInt(key).ifPresent(i -> setter.accept(indexLookup.apply(i)));
    }

    public static void writeEnum(CompoundTag nbt, String key, Enum<?> e) {
        nbt.putInt(key, e.ordinal());
    }

    public static <V> V readRegistryEntry(CompoundTag nbt, String key, Registry<V> registry, V fallback) {
        Optional<Identifier> rl = nbt.getString(key).map(Identifier::tryParse);
        //Bypass it falling back to the default by using getOptional instead of get
        return rl.flatMap(registry::getOptional).orElse(fallback);
    }

    public static <V> void writeRegistryEntry(CompoundTag nbt, String key, Registry<V> registry, Holder<V> entry) {
        writeRegistryEntry(nbt, key, registry, entry.value());
    }

    public static <V> void writeRegistryEntry(CompoundTag nbt, String key, Registry<V> registry, V entry) {
        Identifier registryName = registry.getKeyOrNull(entry);
        if (registryName != null) {//We expect the registry to have the entry, but if it doesn't then don't add it
            nbt.putString(key, registryName.toString());
        }
    }

    public static void writeResourceKey(CompoundTag nbt, String key, ResourceKey<?> entry) {
        nbt.putString(key, entry.identifier().toString());
    }

    /**
     * Copies the contents of one serializable to another by round-tripping through NBT.
     */
    public static void copyViaNbt(HolderLookup.Provider provider, ValueIOSerializable from, ValueIOSerializable to) {
        TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, provider);
        from.serialize(output);
        to.deserialize(TagValueInput.create(ProblemReporter.DISCARDING, provider, output.buildResult()));
    }

    // ---------------------------------------------------------------------------------------------------------------
    // ValueInput / ValueOutput based helpers
    // ---------------------------------------------------------------------------------------------------------------

    public static void setByteIfPresent(ValueInput input, String key, ByteConsumer setter) {
        input.read(key, Codec.BYTE).ifPresent(setter::accept);
    }

    public static void setBooleanIfPresent(ValueInput input, String key, BooleanConsumer setter) {
        input.read(key, Codec.BOOL).ifPresent(setter::accept);
    }

    public static void setBooleanIfPresentElse(ValueInput input, String key, boolean fallback, BooleanConsumer setter) {
        setter.accept(input.getBooleanOr(key, fallback));
    }

    public static void setShortIfPresent(ValueInput input, String key, ShortConsumer setter) {
        input.read(key, Codec.SHORT).ifPresent(setter::accept);
    }

    public static void setIntIfPresent(ValueInput input, String key, IntConsumer setter) {
        input.getInt(key).ifPresent(setter::accept);
    }

    public static void setLongIfPresent(ValueInput input, String key, LongConsumer setter) {
        input.getLong(key).ifPresent(setter::accept);
    }

    public static void setFloatIfPresent(ValueInput input, String key, FloatConsumer setter) {
        input.read(key, Codec.FLOAT).ifPresent(setter::accept);
    }

    public static void setDoubleIfPresent(ValueInput input, String key, DoubleConsumer setter) {
        input.read(key, Codec.DOUBLE).ifPresent(setter::accept);
    }

    public static void setStringIfPresent(ValueInput input, String key, Consumer<String> setter) {
        input.getString(key).ifPresent(setter);
    }

    public static void setIntArrayIfPresent(ValueInput input, String key, Consumer<int[]> setter) {
        input.getIntArray(key).ifPresent(setter);
    }

    public static void setUUIDIfPresent(ValueInput input, String key, Consumer<UUID> setter) {
        input.read(key, UUIDUtil.CODEC).ifPresent(setter);
    }

    public static void setUUIDIfPresentElse(ValueInput input, String key, Consumer<UUID> setter, Runnable notPresent) {
        input.read(key, UUIDUtil.CODEC).ifPresentOrElse(setter, notPresent);
    }

    public static void writeUUID(ValueOutput output, String key, UUID uuid) {
        output.store(key, UUIDUtil.CODEC, uuid);
    }

    public static void setBlockPosIfPresent(ValueInput input, String key, Consumer<BlockPos> setter) {
        input.read(key, BlockPos.CODEC).ifPresent(setter);
    }

    public static void setFluidStackIfPresent(ValueInput input, String key, Consumer<FluidStack> setter) {
        input.read(key, FluidStack.OPTIONAL_CODEC).ifPresent(setter);
    }

    public static void setChemicalStackIfPresent(ValueInput input, String key, Consumer<ChemicalStack> setter) {
        input.read(key, ChemicalStack.OPTIONAL_CODEC).ifPresent(setter);
    }

    //TODO - 1.22: Replace with using setLongIfPresent
    public static void setLegacyEnergyIfPresent(ValueInput input, String key, LongConsumer setter) {
        input.read(key, SerializerHelper.POSITIVE_LONG_CODEC_LEGACY).ifPresent(setter::accept);
    }

    public static void setItemStackIfPresent(ValueInput input, String key, Consumer<ItemStack> setter) {
        input.read(key, ItemStack.OPTIONAL_CODEC).ifPresent(setter);
    }

    public static void setItemStackOrEmpty(ValueInput input, String key, Consumer<ItemStack> setter) {
        setter.accept(input.read(key, ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY));
    }

    public static void setResourceLocationIfPresent(ValueInput input, String key, Consumer<Identifier> setter) {
        input.getString(key).map(Identifier::tryParse).ifPresent(setter);
    }

    public static void setResourceLocationIfPresentElse(ValueInput input, String key, Consumer<Identifier> setter, Runnable notPresent) {
        Optional<String> string = input.getString(key);
        if (string.isPresent()) {
            Identifier value = Identifier.tryParse(string.get());
            if (value == null) {
                notPresent.run();
            } else {
                setter.accept(value);
            }
        }
    }

    public static <REG> void setRegistryEntryIfPresentElse(ValueInput input, String key, Registry<REG> registry, Consumer<REG> setter, Runnable notPresent) {
        setResourceLocationIfPresentElse(input, key, rl -> {
            Optional<REG> reg = registry.getOptional(rl);
            if (reg.isEmpty()) {
                notPresent.run();
            } else {
                setter.accept(reg.get());
            }
        }, notPresent);
    }

    public static <REG> void setResourceKeyIfPresentElse(ValueInput input, String key, ResourceKey<? extends Registry<REG>> registryName, Consumer<ResourceKey<REG>> setter,
          Runnable notPresent) {
        setResourceLocationIfPresentElse(input, key, rl -> setter.accept(ResourceKey.create(registryName, rl)), notPresent);
    }

    @Nullable
    public static <ENUM extends Enum<ENUM>> ENUM getEnum(ValueInput input, String key, IntFunction<ENUM> indexLookup) {
        return input.getInt(key).map(indexLookup::apply).orElse(null);
    }

    public static <ENUM extends Enum<ENUM>> void setEnumIfPresent(ValueInput input, String key, IntFunction<ENUM> indexLookup, Consumer<ENUM> setter) {
        input.getInt(key).ifPresent(i -> setter.accept(indexLookup.apply(i)));
    }

    public static void writeEnum(ValueOutput output, String key, Enum<?> e) {
        output.putInt(key, e.ordinal());
    }

    public static <V> V readRegistryEntry(ValueInput input, String key, Registry<V> registry, V fallback) {
        Optional<Identifier> rl = input.getString(key).map(Identifier::tryParse);
        return rl.flatMap(registry::getOptional).orElse(fallback);
    }

    public static <V> void writeRegistryEntry(ValueOutput output, String key, Registry<V> registry, Holder<V> entry) {
        writeRegistryEntry(output, key, registry, entry.value());
    }

    public static <V> void writeRegistryEntry(ValueOutput output, String key, Registry<V> registry, V entry) {
        Identifier registryName = registry.getKeyOrNull(entry);
        if (registryName != null) {//We expect the registry to have the entry, but if it doesn't then don't add it
            output.putString(key, registryName.toString());
        }
    }

    public static void writeResourceKey(ValueOutput output, String key, ResourceKey<?> entry) {
        output.putString(key, entry.identifier().toString());
    }
}
