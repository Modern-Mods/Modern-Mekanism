package mekanism.common.registries;

import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import mekanism.api.MekanismAPI;
import mekanism.api.robit.AdvancementBasedRobitSkin;
import mekanism.api.robit.RobitSkin;
import mekanism.api.robit.RobitSkinSerializationHelper;
import mekanism.common.Mekanism;
import mekanism.common.entity.RobitPrideSkinData;
import mekanism.common.registration.DatapackDeferredRegister;
import mekanism.common.registration.DeferredMapCodecHolder;
import mekanism.common.util.EnumUtils;
import net.minecraft.Util;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;

public class MekanismRobitSkins {

    private MekanismRobitSkins() {
    }

    private static final DatapackDeferredRegister<RobitSkin> ROBIT_SKINS = DatapackDeferredRegister.robitSkins(Mekanism.MODID);

    public static final DeferredMapCodecHolder<RobitSkin, RobitSkin> BASIC_SERIALIZER = ROBIT_SKINS.registerCodec("basic", () -> RobitSkinSerializationHelper.NETWORK_CODEC);
    public static final DeferredMapCodecHolder<RobitSkin, AdvancementBasedRobitSkin> ADVANCEMENT_BASED_SERIALIZER = ROBIT_SKINS.registerCodec("advancement_based", () -> RobitSkinSerializationHelper.ADVANCEMENT_BASED_ROBIT_SKIN_CODEC);

    public static final ResourceKey<RobitSkin> BASE = ROBIT_SKINS.dataKey("robit");
    public static final ResourceKey<RobitSkin> ALLAY = ROBIT_SKINS.dataKey("allay");

    public static final Map<RobitPrideSkinData, ResourceKey<RobitSkin>> PRIDE_SKINS = Util.make(() -> {
        Map<RobitPrideSkinData, ResourceKey<RobitSkin>> internal = new EnumMap<>(RobitPrideSkinData.class);
        for (RobitPrideSkinData data : EnumUtils.PRIDE_SKINS) {
            internal.put(data, ROBIT_SKINS.dataKey(data.lowerCaseName()));
        }
        return Collections.unmodifiableMap(internal);
    });

    /**
     * Skins based on player skins, keyed by their skin and mapped to the name that is displayed for them.
     */
    public static final Map<ResourceKey<RobitSkin>, String> CHARACTER_SKINS = Util.make(() -> {
        Map<ResourceKey<RobitSkin>, String> internal = new LinkedHashMap<>();
        String[][] skins = {
              {"arrivedbog", "Arrivedbog"}, {"chill", "Chill"}, {"cult_lovato", "Cult Lovato"}, {"cult_owner", "Cult Owner"}, {"goten", "Goten"},
              {"herobrine", "Herobrine"}, {"herobrine_builder", "Herobrine Builder"}, {"herobrine_mage", "Herobrine Mage"}, {"herobrine_spy", "Herobrine Spy"},
              {"herobrine_stalker", "Herobrine Stalker"}, {"herobrine_warrior", "Herobrine Warrior"}, {"joanfo", "Joanfo"}, {"matheu", "Matheu"},
              {"miguel", "Miguel"}, {"mushashi", "Mushashi"}, {"pikachu_empresario", "Pikachu Empresario"}, {"srnadien", "SrNadien"}, {"troe", "Troe"}
        };
        for (String[] skin : skins) {
            internal.put(ROBIT_SKINS.dataKey(skin[0]), skin[1]);
        }
        return Collections.unmodifiableMap(internal);
    });

    public static final ResourceKey<RobitSkin> SRNADIEN = ROBIT_SKINS.dataKey("srnadien");
    public static final ResourceKey<RobitSkin> JOANFO = ROBIT_SKINS.dataKey("joanfo");

    public static void createAndRegisterDatapack(IEventBus modEventBus) {
        ROBIT_SKINS.createAndRegisterDatapack(modEventBus, RobitSkinSerializationHelper.DIRECT_CODEC, RobitSkinSerializationHelper.NETWORK_CODEC.codec(),
              registryBuilder -> registryBuilder.defaultKey(BASE));
    }

    public static SkinLookup lookup(RegistryAccess registryAccess, ResourceKey<RobitSkin> key) {
        Registry<RobitSkin> robitSkins = registryAccess.registryOrThrow(MekanismAPI.ROBIT_SKIN_REGISTRY_NAME);
        Optional<RobitSkin> skin = robitSkins.getOptional(key);
        //noinspection OptionalIsPresent - Capturing lambda
        if (skin.isEmpty()) {
            return new SkinLookup(BASE, robitSkins.getOrThrow(BASE));
        }
        return new SkinLookup(key, skin.get());
    }

    public record SkinLookup(ResourceKey<RobitSkin> name, RobitSkin skin) {

        public ResourceLocation location() {
            return name.location();
        }
    }
}