package mekanism.additions.client;

import java.util.List;
import java.util.Map;
import mekanism.additions.common.MekanismAdditions;
import mekanism.additions.common.registries.AdditionsBlocks;
import mekanism.additions.common.registries.AdditionsItems;
import mekanism.client.ClientRegistrationUtil.MekanismItemTintSource;
import mekanism.client.model.BaseItemModelProvider;
import mekanism.common.registration.INamedEntry;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.core.Holder;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;

public class AdditionsItemModelProvider extends BaseItemModelProvider {

    private static final String BABY_PREFIX = "baby_";
    private static final String SPAWN_EGG_SUFFIX = "_spawn_egg";

    public AdditionsItemModelProvider(PackOutput output, ResourceManager resourceManager) {
        super(output, MekanismAdditions.MODID, resourceManager);
    }

    @Override
    protected List<ItemTintSource> defaultTints(Item item) {
        if (item == AdditionsBlocks.OBSIDIAN_TNT.asItem()) {
            return List.of();
        }
        //All the other items that get a default definition (plastic, glow panels, ...) are tinted by the handlers
        return List.of(new MekanismItemTintSource(0), new MekanismItemTintSource(1));
    }

    @Override
    protected void registerModels() {
        for (Holder<Item> item : AdditionsItems.ITEMS.getEntries()) {
            if (item.value() instanceof SpawnEggItem) {
                //Same model as the spawn egg of the adult mob
                String name = getPath(item);
                spawnEgg(item, name.substring(BABY_PREFIX.length(), name.length() - SPAWN_EGG_SUFFIX.length()));
            }
        }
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
    }

    private void spawnEgg(Holder<Item> egg, String parentMob) {
        //Same model as the spawn egg of the adult mob
        itemDefinition(egg, model(getPath(egg), mcLoc("item/" + parentMob + "_spawn_egg")));
    }

    private void withParent(Map<?, ? extends INamedEntry> items, String modelName) {
        Identifier parent = modLoc(modelName);
        for (INamedEntry item : items.values()) {
            model(item.getName(), parent);
        }
    }
}
