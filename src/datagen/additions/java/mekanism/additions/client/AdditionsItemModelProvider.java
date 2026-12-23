package mekanism.additions.client;

import java.util.Set;
import java.util.Map;
import mekanism.additions.common.MekanismAdditions;
import mekanism.additions.common.registries.AdditionsBlocks;
import mekanism.additions.common.registries.AdditionsItems;
import mekanism.client.model.BaseItemModelProvider;
import mekanism.common.registration.INamedEntry;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.core.Holder;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.Item;

public class AdditionsItemModelProvider extends BaseItemModelProvider {

    public AdditionsItemModelProvider(PackOutput output, ResourceManager resourceManager) {
        super(output, MekanismAdditions.MODID, resourceManager);
    }

    //Items with a custom client item definition (items/*.json written by hand: special renderers, buckets, properties...)
    private static final Set<String> CUSTOM_DEFINITIONS = Set.of(
          "aqua_balloon", "black_balloon", "blue_balloon", "brown_balloon", "cyan_balloon", "dark_red_balloon", "gray_balloon", "green_balloon",
          "light_blue_balloon", "light_gray_balloon", "lime_balloon", "magenta_balloon", "orange_balloon", "pink_balloon", "purple_balloon",
          "red_balloon", "walkie_talkie", "white_balloon", "yellow_balloon",
          //Spawn eggs and obsidian tnt are registered below
          "baby_blaze_spawn_egg", "baby_bogged_spawn_egg", "baby_breeze_spawn_egg", "baby_creeper_spawn_egg", "baby_enderman_spawn_egg",
          "baby_evoker_spawn_egg", "baby_illusioner_spawn_egg", "baby_parched_spawn_egg", "baby_pillager_spawn_egg", "baby_ravager_spawn_egg",
          "baby_skeleton_spawn_egg", "baby_stray_spawn_egg", "baby_vindicator_spawn_egg", "baby_witch_spawn_egg", "baby_wither_skeleton_spawn_egg",
          "obsidian_tnt"
    );

    @Override
    protected void registerModels() {
        standardItemDefinitions(CUSTOM_DEFINITIONS, true);
        withParent(AdditionsBlocks.GLOW_PANELS, "item/glow_panel");
        withParent(AdditionsBlocks.PLASTIC_BLOCKS, "block/plastic/block");
        withParent(AdditionsBlocks.SLICK_PLASTIC_BLOCKS, "block/plastic/slick");
        withParent(AdditionsBlocks.PLASTIC_GLOW_BLOCKS, "block/plastic/glow");
        withParent(AdditionsBlocks.REINFORCED_PLASTIC_BLOCKS, "block/plastic/reinforced");
        withParent(AdditionsBlocks.PLASTIC_ROADS, "block/plastic/glow");
        withParent(AdditionsBlocks.TRANSPARENT_PLASTIC_BLOCKS, "block/plastic/transparent");
        withParent(AdditionsBlocks.PLASTIC_STAIRS, "block/plastic/stairs");
        withParent(AdditionsBlocks.PLASTIC_SLABS, "block/plastic/slab");
        withParent(AdditionsBlocks.PLASTIC_FENCES, "block/plastic/fence_inventory");
        withParent(AdditionsBlocks.PLASTIC_FENCE_GATES, "block/plastic/fence_gate");
        withParent(AdditionsBlocks.PLASTIC_GLOW_STAIRS, "block/plastic/glow_stairs");
        withParent(AdditionsBlocks.PLASTIC_GLOW_SLABS, "block/plastic/glow_slab");
        withParent(AdditionsBlocks.TRANSPARENT_PLASTIC_STAIRS, "block/plastic/transparent_stairs");
        withParent(AdditionsBlocks.TRANSPARENT_PLASTIC_SLABS, "block/plastic/transparent_slab");

        //Obsidian TNT has a model but no tints
        itemModelOutput.accept(AdditionsBlocks.OBSIDIAN_TNT.asItem(), ItemModelUtils.plainModel(modLoc("item/obsidian_tnt")));

        //Spawn eggs of the baby mobs
        spawnEgg(AdditionsItems.BABY_BOGGED_SPAWN_EGG, "bogged");
        spawnEgg(AdditionsItems.BABY_CREEPER_SPAWN_EGG, "creeper");
        spawnEgg(AdditionsItems.BABY_ENDERMAN_SPAWN_EGG, "enderman");
        spawnEgg(AdditionsItems.BABY_PARCHED_SPAWN_EGG, "parched");
        spawnEgg(AdditionsItems.BABY_SKELETON_SPAWN_EGG, "skeleton");
        spawnEgg(AdditionsItems.BABY_STRAY_SPAWN_EGG, "stray");
        spawnEgg(AdditionsItems.BABY_WITHER_SKELETON_SPAWN_EGG, "wither_skeleton");
        spawnEgg(AdditionsItems.BABY_BLAZE_SPAWN_EGG, "blaze");
        spawnEgg(AdditionsItems.BABY_BREEZE_SPAWN_EGG, "breeze");
        spawnEgg(AdditionsItems.BABY_EVOKER_SPAWN_EGG, "evoker");
        //Note: Vanilla does not have an illusioner spawn egg, so we reuse the evoker one until it gets a texture of its own
        spawnEgg(AdditionsItems.BABY_ILLUSIONER_SPAWN_EGG, "evoker");
        spawnEgg(AdditionsItems.BABY_PILLAGER_SPAWN_EGG, "pillager");
        spawnEgg(AdditionsItems.BABY_RAVAGER_SPAWN_EGG, "ravager");
        spawnEgg(AdditionsItems.BABY_VINDICATOR_SPAWN_EGG, "vindicator");
        spawnEgg(AdditionsItems.BABY_WITCH_SPAWN_EGG, "witch");
    }

    private void spawnEgg(Holder<Item> egg, String vanillaEgg) {
        Identifier model = model(getPath(egg), mcLoc("item/" + vanillaEgg + "_spawn_egg"));
        itemModelOutput.accept(egg.value(), ItemModelUtils.plainModel(model));
    }

    private void withParent(Map<?, ? extends INamedEntry> items, String modelName) {
        Identifier parent = modLoc(modelName);
        for (INamedEntry item : items.values()) {
            model(item.getName(), parent);
        }
    }
}
