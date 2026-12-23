package mekanism.additions.common.entity.baby;

import com.mojang.serialization.Codec;
import java.util.Locale;
import mekanism.api.MekanismAPITags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.structure.Structure;
import org.jetbrains.annotations.NotNull;

public enum BabyType implements StringRepresentable {
    BLAZE(MekanismAPITags.Biomes.BLACKLIST_BABY_BLAZES, MekanismAPITags.Structures.BLACKLIST_BABY_BLAZES),
    BOGGED(MekanismAPITags.Biomes.BLACKLIST_BABY_BOGGED, MekanismAPITags.Structures.BLACKLIST_BABY_BOGGED),
    BREEZE(MekanismAPITags.Biomes.BLACKLIST_BABY_BREEZES, MekanismAPITags.Structures.BLACKLIST_BABY_BREEZES),
    CREEPER(MekanismAPITags.Biomes.BLACKLIST_BABY_CREEPERS, MekanismAPITags.Structures.BLACKLIST_BABY_CREEPERS),
    ENDERMAN(MekanismAPITags.Biomes.BLACKLIST_BABY_ENDERMEN, MekanismAPITags.Structures.BLACKLIST_BABY_ENDERMEN),
    EVOKER(MekanismAPITags.Biomes.BLACKLIST_BABY_EVOKERS, MekanismAPITags.Structures.BLACKLIST_BABY_EVOKERS),
    ILLUSIONER(MekanismAPITags.Biomes.BLACKLIST_BABY_ILLUSIONERS, MekanismAPITags.Structures.BLACKLIST_BABY_ILLUSIONERS),
    PARCHED(MekanismAPITags.Biomes.BLACKLIST_BABY_PARCHED, MekanismAPITags.Structures.BLACKLIST_BABY_PARCHED),
    PILLAGER(MekanismAPITags.Biomes.BLACKLIST_BABY_PILLAGERS, MekanismAPITags.Structures.BLACKLIST_BABY_PILLAGERS),
    RAVAGER(MekanismAPITags.Biomes.BLACKLIST_BABY_RAVAGERS, MekanismAPITags.Structures.BLACKLIST_BABY_RAVAGERS),
    SKELETON(MekanismAPITags.Biomes.BLACKLIST_BABY_SKELETONS, MekanismAPITags.Structures.BLACKLIST_BABY_SKELETONS),
    STRAY(MekanismAPITags.Biomes.BLACKLIST_BABY_STRAYS, MekanismAPITags.Structures.BLACKLIST_BABY_STRAYS),
    VINDICATOR(MekanismAPITags.Biomes.BLACKLIST_BABY_VINDICATORS, MekanismAPITags.Structures.BLACKLIST_BABY_VINDICATORS),
    WITCH(MekanismAPITags.Biomes.BLACKLIST_BABY_WITCHES, MekanismAPITags.Structures.BLACKLIST_BABY_WITCHES),
    WITHER_SKELETON(MekanismAPITags.Biomes.BLACKLIST_BABY_WITHER_SKELETONS, MekanismAPITags.Structures.BLACKLIST_BABY_WITHER_SKELETONS);

    public static final Codec<BabyType> CODEC = StringRepresentable.fromEnum(BabyType::values);

    public final TagKey<Structure> structureBlacklist;
    public final TagKey<Biome> biomeBlacklist;
    private final String serializedName;

    BabyType(TagKey<Biome> biomeBlacklist, TagKey<Structure> structureBlacklist) {
        this.serializedName = name().toLowerCase(Locale.ROOT);
        this.biomeBlacklist = biomeBlacklist;
        this.structureBlacklist = structureBlacklist;

    }

    @NotNull
    @Override
    public String getSerializedName() {
        return serializedName;
    }
}