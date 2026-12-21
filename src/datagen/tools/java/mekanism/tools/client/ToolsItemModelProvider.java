package mekanism.tools.client;

import mekanism.client.model.BaseItemModelProvider;
import mekanism.common.Mekanism;
import mekanism.common.registration.INamedEntry;
import mekanism.tools.common.MekanismTools;
import mekanism.tools.common.item.ItemMekanismPaxel;
import mekanism.tools.common.item.ItemMekanismShield;
import mekanism.tools.common.registries.ToolsItems;
import net.minecraft.core.Holder;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.server.packs.resources.ResourceManager;

public class ToolsItemModelProvider extends BaseItemModelProvider {

    private static final String HORSE_ARMOR_SUFFIX = "_horse_armor";

    public ToolsItemModelProvider(PackOutput output, ResourceManager resourceManager) {
        super(output, MekanismTools.MODID, resourceManager);
    }

    @Override
    protected void registerModels() {
        //Shields
        addShieldModel(ToolsItems.BRONZE_SHIELD, Mekanism.rl("block/block_bronze"));
        addShieldModel(ToolsItems.LAPIS_LAZULI_SHIELD, mcLoc("block/lapis_block"));
        addShieldModel(ToolsItems.OSMIUM_SHIELD, Mekanism.rl("block/block_osmium"));
        addShieldModel(ToolsItems.REFINED_GLOWSTONE_SHIELD, Mekanism.rl("block/block_refined_glowstone"));
        addShieldModel(ToolsItems.REFINED_OBSIDIAN_SHIELD, Mekanism.rl("block/block_refined_obsidian"));
        addShieldModel(ToolsItems.STEEL_SHIELD, Mekanism.rl("block/block_steel"));
        //Armor items are generated textures, all other tools module items are handheld
        for (Holder<Item> holder : ToolsItems.ITEMS.getEntries()) {
            if (holder.value() instanceof ItemMekanismShield) {
                //Skip shields, we manually handle them above
                continue;
            }
            String name = getPath(holder);
            if (name.endsWith(HORSE_ARMOR_SUFFIX)) {
                //Horse armor is a flat generated model rather than handheld, and the texture is item/<material>/horse_armor
                generated(holder, modLoc("item/" + name.substring(0, name.length() - HORSE_ARMOR_SUFFIX.length()) + "/horse_armor"));
                continue;
            }
            Identifier texture;
            if (isVanilla(holder, name)) {
                texture = itemTexture(holder);
            } else {
                int index = name.lastIndexOf('_');
                texture = modLoc("item/" + name.substring(0, index) + '/' + name.substring(index + 1));
            }
            armorOrHandheld(holder, texture);
        }
    }

    private boolean isVanilla(Holder<Item> item, String name) {
        if (item.value() instanceof ItemMekanismPaxel) {
            return name.startsWith("netherite") || name.startsWith("diamond") || name.startsWith("gold") || name.startsWith("iron") ||
                   name.startsWith("stone") || name.startsWith("wood");
        }
        return false;
    }

    private void addShieldModel(INamedEntry shield, Identifier particle) {
        //Note: Which model is used (and the blocking state) is declared in the handwritten items/*.json
        model(shield.getName() + "_blocking", mcLoc("item/shield_blocking"), "particle", particle);
        model(shield.getName(), mcLoc("item/shield"), "particle", particle);
    }
}