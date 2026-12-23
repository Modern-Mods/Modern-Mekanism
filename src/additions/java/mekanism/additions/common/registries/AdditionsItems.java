package mekanism.additions.common.registries;

import net.minecraft.world.item.SpawnEggItem;
import java.util.EnumMap;
import java.util.Map;
import mekanism.additions.common.MekanismAdditions;
import mekanism.additions.common.item.ItemBalloon;
import mekanism.additions.common.item.ItemWalkieTalkie;
import mekanism.api.text.EnumColor;
import mekanism.common.registration.impl.ItemDeferredRegister;
import mekanism.common.registration.impl.ItemRegistryObject;
import mekanism.common.util.EnumUtils;

public class AdditionsItems {

    private AdditionsItems() {
    }

    public static final ItemDeferredRegister ITEMS = new ItemDeferredRegister(MekanismAdditions.MODID);

    public static final ItemRegistryObject<SpawnEggItem> BABY_BOGGED_SPAWN_EGG = ITEMS.registerSpawnEgg(AdditionsEntityTypes.BABY_BOGGED, 0x8FB85A, 0x1D3B06);
    public static final ItemRegistryObject<SpawnEggItem> BABY_BLAZE_SPAWN_EGG = ITEMS.registerSpawnEgg(AdditionsEntityTypes.BABY_BLAZE, 0xF6B201, 0xFFF87E);
    public static final ItemRegistryObject<SpawnEggItem> BABY_BREEZE_SPAWN_EGG = ITEMS.registerSpawnEgg(AdditionsEntityTypes.BABY_BREEZE, 0xAFB8E5, 0x9B7FE0);
    public static final ItemRegistryObject<SpawnEggItem> BABY_CREEPER_SPAWN_EGG = ITEMS.registerSpawnEgg(AdditionsEntityTypes.BABY_CREEPER, 0x31E02F, 0x1E1E1E);
    public static final ItemRegistryObject<SpawnEggItem> BABY_ENDERMAN_SPAWN_EGG = ITEMS.registerSpawnEgg(AdditionsEntityTypes.BABY_ENDERMAN, 0x242424, 0x1E1E1E);
    public static final ItemRegistryObject<SpawnEggItem> BABY_EVOKER_SPAWN_EGG = ITEMS.registerSpawnEgg(AdditionsEntityTypes.BABY_EVOKER, 0x959B9B, 0x1E1C1A);
    public static final ItemRegistryObject<SpawnEggItem> BABY_ILLUSIONER_SPAWN_EGG = ITEMS.registerSpawnEgg(AdditionsEntityTypes.BABY_ILLUSIONER, 0x4A5F9E, 0x7C8EC5);
    public static final ItemRegistryObject<SpawnEggItem> BABY_PARCHED_SPAWN_EGG = ITEMS.registerSpawnEgg(AdditionsEntityTypes.BABY_PARCHED, 0xA68B5B, 0xE8D8A0);
    public static final ItemRegistryObject<SpawnEggItem> BABY_PILLAGER_SPAWN_EGG = ITEMS.registerSpawnEgg(AdditionsEntityTypes.BABY_PILLAGER, 0x532F36, 0x959B9B);
    public static final ItemRegistryObject<SpawnEggItem> BABY_RAVAGER_SPAWN_EGG = ITEMS.registerSpawnEgg(AdditionsEntityTypes.BABY_RAVAGER, 0x757470, 0x5B5049);
    public static final ItemRegistryObject<SpawnEggItem> BABY_SKELETON_SPAWN_EGG = ITEMS.registerSpawnEgg(AdditionsEntityTypes.BABY_SKELETON, 0xFFFFFF, 0x800080);
    public static final ItemRegistryObject<SpawnEggItem> BABY_STRAY_SPAWN_EGG = ITEMS.registerSpawnEgg(AdditionsEntityTypes.BABY_STRAY, 0x7B9394, 0xF2FAFA);
    public static final ItemRegistryObject<SpawnEggItem> BABY_VINDICATOR_SPAWN_EGG = ITEMS.registerSpawnEgg(AdditionsEntityTypes.BABY_VINDICATOR, 0x959B9B, 0x275E61);
    public static final ItemRegistryObject<SpawnEggItem> BABY_WITCH_SPAWN_EGG = ITEMS.registerSpawnEgg(AdditionsEntityTypes.BABY_WITCH, 0x340000, 0x51A03E);
    public static final ItemRegistryObject<SpawnEggItem> BABY_WITHER_SKELETON_SPAWN_EGG = ITEMS.registerSpawnEgg(AdditionsEntityTypes.BABY_WITHER_SKELETON, 0x303030, 0x525454);
    public static final ItemRegistryObject<ItemWalkieTalkie> WALKIE_TALKIE = ITEMS.registerItem("walkie_talkie", ItemWalkieTalkie::new);

    public static final Map<EnumColor, ItemRegistryObject<ItemBalloon>> BALLOONS = new EnumMap<>(EnumColor.class);

    static {
        for (EnumColor color : EnumUtils.COLORS) {
            BALLOONS.put(color, ITEMS.registerItem(color.getRegistryPrefix() + "_balloon", properties -> new ItemBalloon(properties, color)));
        }
    }
}
