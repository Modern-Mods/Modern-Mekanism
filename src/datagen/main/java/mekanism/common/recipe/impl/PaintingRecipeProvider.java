package mekanism.common.recipe.impl;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;
import mekanism.api.datagen.recipe.builder.ItemStackChemicalToItemStackRecipeBuilder;
import mekanism.api.recipes.ingredients.creator.IngredientCreatorAccess;
import mekanism.common.recipe.RecipeProviderUtil;
import mekanism.common.recipe.DataGenIngredients;
import mekanism.api.text.EnumColor;
import mekanism.common.Mekanism;
import mekanism.common.recipe.BaseRecipeProvider;
import mekanism.common.recipe.ISubRecipeProvider;
import mekanism.common.registries.MekanismChemicals;
import mekanism.common.registries.MekanismItems;
import mekanism.common.tags.MekanismTags;
import mekanism.common.util.EnumUtils;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

class PaintingRecipeProvider implements ISubRecipeProvider {

    private static final Map<EnumColor, Item> BEDS = new EnumMap<>(EnumColor.class);
    private static final Map<EnumColor, Item> CANDLES = new EnumMap<>(EnumColor.class);
    private static final Map<EnumColor, Item> CONCRETE = new EnumMap<>(EnumColor.class);
    private static final Map<EnumColor, Item> CONCRETE_POWDER = new EnumMap<>(EnumColor.class);
    private static final Map<EnumColor, Item> CARPETS = new EnumMap<>(EnumColor.class);
    private static final Map<EnumColor, Item> STAINED_GLASS = new EnumMap<>(EnumColor.class);
    private static final Map<EnumColor, Item> STAINED_GLASS_PANES = new EnumMap<>(EnumColor.class);
    private static final Map<EnumColor, Item> TERRACOTTA = new EnumMap<>(EnumColor.class);
    private static final Map<EnumColor, Item> WOOL = new EnumMap<>(EnumColor.class);

    static {
        addTypes(EnumColor.WHITE, Items.BED.white(), Items.DYED_CANDLE.white(), Items.CONCRETE.white(), Items.CONCRETE_POWDER.white(), Items.CARPET.white(), Items.STAINED_GLASS.white(),
              Items.STAINED_GLASS_PANE.white(), Items.DYED_TERRACOTTA.white(), Items.WOOL.white());
        addTypes(EnumColor.ORANGE, Items.BED.orange(), Items.DYED_CANDLE.orange(), Items.CONCRETE.orange(), Items.CONCRETE_POWDER.orange(), Items.CARPET.orange(), Items.STAINED_GLASS.orange(),
              Items.STAINED_GLASS_PANE.orange(), Items.DYED_TERRACOTTA.orange(), Items.WOOL.orange());
        addTypes(EnumColor.PINK, Items.BED.magenta(), Items.DYED_CANDLE.magenta(), Items.CONCRETE.magenta(), Items.CONCRETE_POWDER.magenta(), Items.CARPET.magenta(), Items.STAINED_GLASS.magenta(),
              Items.STAINED_GLASS_PANE.magenta(), Items.DYED_TERRACOTTA.magenta(), Items.WOOL.magenta());
        addTypes(EnumColor.INDIGO, Items.BED.lightBlue(), Items.DYED_CANDLE.lightBlue(), Items.CONCRETE.lightBlue(), Items.CONCRETE_POWDER.lightBlue(), Items.CARPET.lightBlue(),
              Items.STAINED_GLASS.lightBlue(), Items.STAINED_GLASS_PANE.lightBlue(), Items.DYED_TERRACOTTA.lightBlue(), Items.WOOL.lightBlue());
        addTypes(EnumColor.YELLOW, Items.BED.yellow(), Items.DYED_CANDLE.yellow(), Items.CONCRETE.yellow(), Items.CONCRETE_POWDER.yellow(), Items.CARPET.yellow(), Items.STAINED_GLASS.yellow(),
              Items.STAINED_GLASS_PANE.yellow(), Items.DYED_TERRACOTTA.yellow(), Items.WOOL.yellow());
        addTypes(EnumColor.BRIGHT_GREEN, Items.BED.lime(), Items.DYED_CANDLE.lime(), Items.CONCRETE.lime(), Items.CONCRETE_POWDER.lime(), Items.CARPET.lime(), Items.STAINED_GLASS.lime(),
              Items.STAINED_GLASS_PANE.lime(), Items.DYED_TERRACOTTA.lime(), Items.WOOL.lime());
        addTypes(EnumColor.BRIGHT_PINK, Items.BED.pink(), Items.DYED_CANDLE.pink(), Items.CONCRETE.pink(), Items.CONCRETE_POWDER.pink(), Items.CARPET.pink(), Items.STAINED_GLASS.pink(),
              Items.STAINED_GLASS_PANE.pink(), Items.DYED_TERRACOTTA.pink(), Items.WOOL.pink());
        addTypes(EnumColor.DARK_GRAY, Items.BED.gray(), Items.DYED_CANDLE.gray(), Items.CONCRETE.gray(), Items.CONCRETE_POWDER.gray(), Items.CARPET.gray(), Items.STAINED_GLASS.gray(),
              Items.STAINED_GLASS_PANE.gray(), Items.DYED_TERRACOTTA.gray(), Items.WOOL.gray());
        addTypes(EnumColor.GRAY, Items.BED.lightGray(), Items.DYED_CANDLE.lightGray(), Items.CONCRETE.lightGray(), Items.CONCRETE_POWDER.lightGray(), Items.CARPET.lightGray(),
              Items.STAINED_GLASS.lightGray(), Items.STAINED_GLASS_PANE.lightGray(), Items.DYED_TERRACOTTA.lightGray(), Items.WOOL.lightGray());
        addTypes(EnumColor.DARK_AQUA, Items.BED.cyan(), Items.DYED_CANDLE.cyan(), Items.CONCRETE.cyan(), Items.CONCRETE_POWDER.cyan(), Items.CARPET.cyan(), Items.STAINED_GLASS.cyan(),
              Items.STAINED_GLASS_PANE.cyan(), Items.DYED_TERRACOTTA.cyan(), Items.WOOL.cyan());
        addTypes(EnumColor.PURPLE, Items.BED.purple(), Items.DYED_CANDLE.purple(), Items.CONCRETE.purple(), Items.CONCRETE_POWDER.purple(), Items.CARPET.purple(), Items.STAINED_GLASS.purple(),
              Items.STAINED_GLASS_PANE.purple(), Items.DYED_TERRACOTTA.purple(), Items.WOOL.purple());
        addTypes(EnumColor.DARK_BLUE, Items.BED.blue(), Items.DYED_CANDLE.blue(), Items.CONCRETE.blue(), Items.CONCRETE_POWDER.blue(), Items.CARPET.blue(), Items.STAINED_GLASS.blue(),
              Items.STAINED_GLASS_PANE.blue(), Items.DYED_TERRACOTTA.blue(), Items.WOOL.blue());
        addTypes(EnumColor.BROWN, Items.BED.brown(), Items.DYED_CANDLE.brown(), Items.CONCRETE.brown(), Items.CONCRETE_POWDER.brown(), Items.CARPET.brown(), Items.STAINED_GLASS.brown(),
              Items.STAINED_GLASS_PANE.brown(), Items.DYED_TERRACOTTA.brown(), Items.WOOL.brown());
        addTypes(EnumColor.DARK_GREEN, Items.BED.green(), Items.DYED_CANDLE.green(), Items.CONCRETE.green(), Items.CONCRETE_POWDER.green(), Items.CARPET.green(), Items.STAINED_GLASS.green(),
              Items.STAINED_GLASS_PANE.green(), Items.DYED_TERRACOTTA.green(), Items.WOOL.green());
        addTypes(EnumColor.RED, Items.BED.red(), Items.DYED_CANDLE.red(), Items.CONCRETE.red(), Items.CONCRETE_POWDER.red(), Items.CARPET.red(), Items.STAINED_GLASS.red(), Items.STAINED_GLASS_PANE.red(),
              Items.DYED_TERRACOTTA.red(), Items.WOOL.red());
        addTypes(EnumColor.BLACK, Items.BED.black(), Items.DYED_CANDLE.black(), Items.CONCRETE.black(), Items.CONCRETE_POWDER.black(), Items.CARPET.black(), Items.STAINED_GLASS.black(),
              Items.STAINED_GLASS_PANE.black(), Items.DYED_TERRACOTTA.black(), Items.WOOL.black());
    }

    private static void addTypes(EnumColor color, Item bed, Item candle, Item concrete, Item concretePowder, Item carpet, Item stainedGlass, Item stainedGlassPane,
          Item terracotta, Item wool) {
        BEDS.put(color, bed);
        CANDLES.put(color, candle);
        CONCRETE.put(color, concrete);
        CONCRETE_POWDER.put(color, concretePowder);
        CARPETS.put(color, carpet);
        STAINED_GLASS.put(color, stainedGlass);
        STAINED_GLASS_PANES.put(color, stainedGlassPane);
        TERRACOTTA.put(color, terracotta);
        WOOL.put(color, wool);
    }

    @Override
    public void addRecipes(RecipeOutput consumer, HolderLookup.Provider registries) {
        String basePath = "painting/";
        addDyeRecipes(consumer, basePath);
        long oneAtATime = PigmentExtractingRecipeProvider.DYE_RATE;
        long eightAtATime = oneAtATime / 8;
        //Some base input tags are effectively duplicates of vanilla, but are done to make sure we don't change
        // things that make no sense to be colored, such as some sort of fancy carpets, or a unique type of glass that
        // is tagged as glass, but shouldn't be able to be converted directly into stained-glass
        addRecoloringRecipes(consumer, MekanismTags.Items.COLORABLE_WOOL, oneAtATime, WOOL, basePath + "wool/");
        addRecoloringRecipes(consumer, MekanismTags.Items.COLORABLE_CARPETS, eightAtATime, CARPETS, basePath + "carpet/");
        addRecoloringRecipes(consumer, MekanismTags.Items.COLORABLE_BEDS, oneAtATime, BEDS, basePath + "bed/");
        addRecoloringRecipes(consumer, MekanismTags.Items.COLORABLE_CANDLE, oneAtATime, CANDLES, basePath + "candle/");
        addRecoloringRecipes(consumer, MekanismTags.Items.COLORABLE_GLASS, eightAtATime, STAINED_GLASS, basePath + "glass/");
        addRecoloringRecipes(consumer, MekanismTags.Items.COLORABLE_GLASS_PANES, eightAtATime, STAINED_GLASS_PANES, basePath + "glass_pane/");
        addRecoloringRecipes(consumer, MekanismTags.Items.COLORABLE_TERRACOTTA, eightAtATime, TERRACOTTA, basePath + "terracotta/");
        addRecoloringRecipes(consumer, MekanismTags.Items.COLORABLE_CONCRETE, eightAtATime, CONCRETE, basePath + "concrete/");
        addRecoloringRecipes(consumer, MekanismTags.Items.COLORABLE_CONCRETE_POWDER, eightAtATime, CONCRETE_POWDER,
              basePath + "concrete_powder/");
        //TODO: Eventually we may want to consider taking patterns into account
        addRecoloringRecipes(consumer, MekanismTags.Items.COLORABLE_BANNERS, oneAtATime, RecipeProviderUtil::bannerByColor, basePath + "banner/");
    }

    private static void addDyeRecipes(RecipeOutput consumer, String basePath) {
        basePath += "dye/";
        addDyeRecipe(consumer, EnumColor.WHITE, Items.DYE.white(), basePath);
        addDyeRecipe(consumer, EnumColor.ORANGE, Items.DYE.orange(), basePath);
        addDyeRecipe(consumer, EnumColor.PINK, Items.DYE.magenta(), basePath);
        addDyeRecipe(consumer, EnumColor.INDIGO, Items.DYE.lightBlue(), basePath);
        addDyeRecipe(consumer, EnumColor.YELLOW, Items.DYE.yellow(), basePath);
        addDyeRecipe(consumer, EnumColor.BRIGHT_GREEN, Items.DYE.lime(), basePath);
        addDyeRecipe(consumer, EnumColor.BRIGHT_PINK, Items.DYE.pink(), basePath);
        addDyeRecipe(consumer, EnumColor.DARK_GRAY, Items.DYE.gray(), basePath);
        addDyeRecipe(consumer, EnumColor.GRAY, Items.DYE.lightGray(), basePath);
        addDyeRecipe(consumer, EnumColor.DARK_AQUA, Items.DYE.cyan(), basePath);
        addDyeRecipe(consumer, EnumColor.PURPLE, Items.DYE.purple(), basePath);
        addDyeRecipe(consumer, EnumColor.DARK_BLUE, Items.DYE.blue(), basePath);
        addDyeRecipe(consumer, EnumColor.BROWN, Items.DYE.brown(), basePath);
        addDyeRecipe(consumer, EnumColor.DARK_GREEN, Items.DYE.green(), basePath);
        addDyeRecipe(consumer, EnumColor.RED, Items.DYE.red(), basePath);
        addDyeRecipe(consumer, EnumColor.BLACK, Items.DYE.black(), basePath);
    }

    private static void addDyeRecipe(RecipeOutput consumer, EnumColor color, Item dye, String basePath) {
        ItemStackChemicalToItemStackRecipeBuilder.painting(
              DataGenIngredients.item().from(MekanismItems.DYE_BASE),
              IngredientCreatorAccess.chemicalStack().fromHolder(MekanismChemicals.PIGMENT_COLOR_LOOKUP.get(color), PigmentExtractingRecipeProvider.DYE_RATE),
              new ItemStack(dye),
              false
        ).build(consumer, Mekanism.rl(basePath + color.getRegistryPrefix()));
    }

    private static void addRecoloringRecipes(RecipeOutput consumer, TagKey<Item> input, long rate, Function<DyeColor, ItemLike> output, String basePath) {
        for (EnumColor color : EnumUtils.COLORS) {
            DyeColor dye = color.getDyeColor();
            if (dye != null) {
                addRecoloringRecipe(consumer, color, input, output.apply(dye).asItem().builtInRegistryHolder(), rate, basePath);
            }
        }
    }

    private static void addRecoloringRecipes(RecipeOutput consumer, TagKey<Item> input, long rate, Map<EnumColor, Item> outputs, String basePath) {
        for (Map.Entry<EnumColor, Item> entry : outputs.entrySet()) {
            addRecoloringRecipe(consumer, entry.getKey(), input, entry.getValue().builtInRegistryHolder(), rate, basePath);
        }
    }

    private static void addRecoloringRecipe(RecipeOutput consumer, EnumColor color, TagKey<Item> input, Holder<Item> result, long rate, String basePath) {
        ItemStackChemicalToItemStackRecipeBuilder.painting(
              DataGenIngredients.item().from(BaseRecipeProvider.difference(input, result)),
              IngredientCreatorAccess.chemicalStack().fromHolder(MekanismChemicals.PIGMENT_COLOR_LOOKUP.get(color), rate),
              new ItemStack(result),
              false
        ).build(consumer, Mekanism.rl(basePath + color.getRegistryPrefix()));
    }
}