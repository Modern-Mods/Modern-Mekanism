package mekanism.common.recipe.impl;

import java.util.Map;
import mekanism.api.datagen.recipe.builder.CombinerRecipeBuilder;
import mekanism.api.recipes.ingredients.ItemStackIngredient;
import mekanism.common.recipe.DataGenIngredients;
import mekanism.common.Mekanism;
import mekanism.common.recipe.ISubRecipeProvider;
import mekanism.common.tags.MekanismTags;
import mekanism.common.util.RegistryUtils;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.item.HoneycombItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.Tags;

class CombinerRecipeProvider implements ISubRecipeProvider {

    @Override
    public void addRecipes(RecipeOutput consumer, HolderLookup.Provider registries) {
        String basePath = "combining/";
        addCombinerDyeRecipes(consumer, basePath + "dye/");
        addCombinerGlowRecipes(consumer, basePath + "glow/");
        addCombinerWaxingRecipes(consumer, basePath + "wax/");
        //Gravel
        CombinerRecipeBuilder.combining(
              DataGenIngredients.item().from(Items.FLINT),
              DataGenIngredients.item().from(Tags.Items.COBBLESTONES_NORMAL),
              new ItemStack(Items.GRAVEL)
        ).build(consumer, Mekanism.rl(basePath + "gravel"));
        //Obsidian
        CombinerRecipeBuilder.combining(
              DataGenIngredients.item().from(MekanismTags.Items.DUSTS_OBSIDIAN, 4),
              DataGenIngredients.item().from(Tags.Items.COBBLESTONES_DEEPSLATE),
              new ItemStack(Items.OBSIDIAN)
        ).build(consumer, Mekanism.rl(basePath + "obsidian"));
        //Rooted Dirt
        CombinerRecipeBuilder.combining(
              DataGenIngredients.item().from(Items.HANGING_ROOTS, 3),
              DataGenIngredients.item().from(Items.DIRT),
              new ItemStack(Items.ROOTED_DIRT)
        ).build(consumer, Mekanism.rl(basePath + "rooted_dirt"));
        //Packed mud
        CombinerRecipeBuilder.combining(
              DataGenIngredients.item().from(Tags.Items.CROPS_WHEAT),
              DataGenIngredients.item().from(Items.MUD),
              new ItemStack(Items.PACKED_MUD)
        ).build(consumer, Mekanism.rl(basePath + "packed_mud"));
        //Muddy mangrove roots
        CombinerRecipeBuilder.combining(
              DataGenIngredients.item().from(Items.MANGROVE_ROOTS),
              DataGenIngredients.item().from(Items.MUD),
              new ItemStack(Items.MUDDY_MANGROVE_ROOTS)
        ).build(consumer, Mekanism.rl(basePath + "muddy_mangrove_roots"));
    }

    private void addCombinerDyeRecipes(RecipeOutput consumer, String basePath) {
        //Black + white -> light gray
        CombinerRecipeBuilder.combining(
              DataGenIngredients.item().from(Tags.Items.DYES_BLACK),
              DataGenIngredients.item().from(Tags.Items.DYES_WHITE, 2),
              new ItemStack(Items.DYE.lightGray(), 6)
        ).build(consumer, Mekanism.rl(basePath + "black_to_light_gray"));
        //Blue + green -> cyan
        CombinerRecipeBuilder.combining(
              DataGenIngredients.item().from(Tags.Items.DYES_BLUE),
              DataGenIngredients.item().from(Tags.Items.DYES_GREEN),
              new ItemStack(Items.DYE.cyan(), 4)
        ).build(consumer, Mekanism.rl(basePath + "cyan"));
        //Gray + white -> light gray
        CombinerRecipeBuilder.combining(
              DataGenIngredients.item().from(Tags.Items.DYES_GRAY),
              DataGenIngredients.item().from(Tags.Items.DYES_WHITE),
              new ItemStack(Items.DYE.lightGray(), 4)
        ).build(consumer, Mekanism.rl(basePath + "gray_to_light_gray"));
        //Blue + white -> light blue
        CombinerRecipeBuilder.combining(
              DataGenIngredients.item().from(Tags.Items.DYES_BLUE),
              DataGenIngredients.item().from(Tags.Items.DYES_WHITE),
              new ItemStack(Items.DYE.lightBlue(), 4)
        ).build(consumer, Mekanism.rl(basePath + "light_blue"));
        //Green + white -> lime
        CombinerRecipeBuilder.combining(
              DataGenIngredients.item().from(Tags.Items.DYES_GREEN),
              DataGenIngredients.item().from(Tags.Items.DYES_WHITE),
              new ItemStack(Items.DYE.lime(), 4)
        ).build(consumer, Mekanism.rl(basePath + "lime"));
        //Purple + pink -> magenta
        CombinerRecipeBuilder.combining(
              DataGenIngredients.item().from(Tags.Items.DYES_PURPLE),
              DataGenIngredients.item().from(Tags.Items.DYES_PINK),
              new ItemStack(Items.DYE.magenta(), 4)
        ).build(consumer, Mekanism.rl(basePath + "magenta"));
        //Red + yellow -> orange
        CombinerRecipeBuilder.combining(
              DataGenIngredients.item().from(Tags.Items.DYES_RED),
              DataGenIngredients.item().from(Tags.Items.DYES_YELLOW),
              new ItemStack(Items.DYE.orange(), 4)
        ).build(consumer, Mekanism.rl(basePath + "orange"));
        //Red + white -> pink
        CombinerRecipeBuilder.combining(
              DataGenIngredients.item().from(Tags.Items.DYES_RED),
              DataGenIngredients.item().from(Tags.Items.DYES_WHITE),
              new ItemStack(Items.DYE.pink(), 4)
        ).build(consumer, Mekanism.rl(basePath + "pink"));
        //Blue + red -> purple
        CombinerRecipeBuilder.combining(
              DataGenIngredients.item().from(Tags.Items.DYES_BLUE),
              DataGenIngredients.item().from(Tags.Items.DYES_RED),
              new ItemStack(Items.DYE.purple(), 4)
        ).build(consumer, Mekanism.rl(basePath + "purple"));
    }

    private void addCombinerGlowRecipes(RecipeOutput consumer, String basePath) {
        ItemStackIngredient glow = DataGenIngredients.item().from(Tags.Items.DUSTS_GLOWSTONE);
        //Sweet Berries -> Glow Berries
        CombinerRecipeBuilder.combining(
              DataGenIngredients.item().from(Items.SWEET_BERRIES),
              glow,
              new ItemStack(Items.GLOW_BERRIES)
        ).build(consumer, Mekanism.rl(basePath + "berries"));
        //Ink Sac -> Glow Ink Sac
        CombinerRecipeBuilder.combining(
              DataGenIngredients.item().from(Items.INK_SAC),
              glow,
              new ItemStack(Items.GLOW_INK_SAC)
        ).build(consumer, Mekanism.rl(basePath + "ink_sac"));
        //Item Frame -> Glow Item Frame
        CombinerRecipeBuilder.combining(
              DataGenIngredients.item().from(Items.ITEM_FRAME),
              glow,
              new ItemStack(Items.GLOW_ITEM_FRAME)
        ).build(consumer, Mekanism.rl(basePath + "item_frame"));
    }

    private void addCombinerWaxingRecipes(RecipeOutput consumer, String basePath) {
        //Generate baseline recipes from waxing recipe set
        ItemStackIngredient wax = DataGenIngredients.item().from(Items.HONEYCOMB);
        for (Map.Entry<Block, Block> entry : HoneycombItem.WAXABLES.get().entrySet()) {
            Block result = entry.getValue();
            CombinerRecipeBuilder.combining(
                  DataGenIngredients.item().from(entry.getKey()),
                  wax,
                  new ItemStack(result)
            ).build(consumer, Mekanism.rl(basePath + RegistryUtils.getPath(result)));
        }
    }
}