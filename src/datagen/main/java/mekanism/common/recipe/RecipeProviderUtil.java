package mekanism.common.recipe;

import mekanism.api.annotations.NothingNullByDefault;
import mekanism.api.datagen.recipe.MekanismRecipeBuilder;
import mekanism.api.datagen.recipe.RecipeCriterion;
import mekanism.api.datagen.recipe.builder.ItemStackToItemStackRecipeBuilder;
import mekanism.api.datagen.recipe.builder.SawmillRecipeBuilder;
import mekanism.common.recipe.DataGenIngredients;
import mekanism.common.Mekanism;
import mekanism.common.recipe.builder.ExtendedCookingRecipeBuilder;
import mekanism.common.registries.MekanismItems;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.conditions.ICondition;
import org.jetbrains.annotations.Nullable;

/**
 * Class for helpers that are also used by some of our recipe compat providers for convenience
 */
@NothingNullByDefault
public class RecipeProviderUtil {

    private RecipeProviderUtil() {
    }

    public static Item bannerByColor(DyeColor color) {
        return BuiltInRegistries.ITEM.getValue(Identifier.withDefaultNamespace(color.getName() + "_banner"));
    }

    public static void addSmeltingBlastingRecipes(RecipeOutput consumer, Ingredient smeltingInput, Holder<Item> output, float experience, int smeltingTime,
          Identifier blastingLocation, Identifier smeltingLocation, RecipeCriterion... criteria) {
        ExtendedCookingRecipeBuilder blastingRecipe = ExtendedCookingRecipeBuilder.blasting(output, smeltingInput, smeltingTime / 2).experience(experience);
        ExtendedCookingRecipeBuilder smeltingRecipe = ExtendedCookingRecipeBuilder.smelting(output, smeltingInput, smeltingTime).experience(experience);
        //If there are any criteria add them
        for (RecipeCriterion criterion : criteria) {
            blastingRecipe.unlockedBy(criterion);
            smeltingRecipe.unlockedBy(criterion);
        }
        blastingRecipe.build(consumer, blastingLocation);
        smeltingRecipe.build(consumer, smeltingLocation);
    }

    public static void addPrecisionSawmillWoodTypeRecipes(RecipeOutput consumer, String basePath, ItemLike planks, @Nullable ItemLike boat,
          @Nullable ItemLike chestBoat, ItemLike door, ItemLike fenceGate, @Nullable TagKey<Item> log, ItemLike pressurePlate, ItemLike trapdoor,
          @Nullable ItemLike hangingSign, String name) {
        addPrecisionSawmillWoodTypeRecipes(consumer, basePath, planks, boat, chestBoat, door, fenceGate, log, pressurePlate, trapdoor, hangingSign, name, null);
    }

    public static void addPrecisionSawmillWoodTypeRecipes(RecipeOutput consumer, String basePath, ItemLike planks, @Nullable ItemLike boat,
          @Nullable ItemLike chestBoat, ItemLike door, ItemLike fenceGate, @Nullable TagKey<Item> log, ItemLike pressurePlate, ItemLike trapdoor,
          @Nullable ItemLike hangingSign, String name, @Nullable ICondition condition) {
        if (boat != null) {
            //Boat
            build(consumer, SawmillRecipeBuilder.sawing(
                  DataGenIngredients.item().from(boat),
                  new ItemStack(planks, 5)
            ), basePath + "boat/" + name, condition);
            if (chestBoat != null) {
                //Chest Boat
                build(consumer, SawmillRecipeBuilder.sawing(
                      DataGenIngredients.item().from(chestBoat),
                      new ItemStack(boat),
                      new ItemStack(Items.CHEST),
                      1
                ), basePath + "chest_boat/" + name, condition);
            }
        }
        //Door
        build(consumer, SawmillRecipeBuilder.sawing(
              DataGenIngredients.item().from(door),
              new ItemStack(planks, 2)
        ), basePath + "door/" + name, condition);
        //Fence Gate
        build(consumer, SawmillRecipeBuilder.sawing(
              DataGenIngredients.item().from(fenceGate),
              new ItemStack(planks, 2),
              new ItemStack(Items.STICK, 4),
              1
        ), basePath + "fence_gate/" + name, condition);
        if (log != null) {
            //Log
            build(consumer, SawmillRecipeBuilder.sawing(
                  DataGenIngredients.item().from(log),
                  new ItemStack(planks, 6),
                  MekanismItems.SAWDUST.asStack(),
                  0.25
            ), basePath + "log/" + name, condition);
        }
        if (hangingSign != null) {
            //Hanging sign
            build(consumer, SawmillRecipeBuilder.sawing(
                  DataGenIngredients.item().from(hangingSign),
                  new ItemStack(planks, 2),
                  MekanismItems.SAWDUST.asStack(),
                  0.5
            ), basePath + "hanging_sign/" + name, condition);
        }
        //Pressure plate
        build(consumer, SawmillRecipeBuilder.sawing(
              DataGenIngredients.item().from(pressurePlate),
              new ItemStack(planks, 1),
              MekanismItems.SAWDUST.asStack(2),
              0.25
        ), basePath + "pressure_plate/" + name, condition);
        //Trapdoor
        build(consumer, SawmillRecipeBuilder.sawing(
              DataGenIngredients.item().from(trapdoor),
              new ItemStack(planks, 3)
        ), basePath + "trapdoor/" + name, condition);
    }

    public static void addSandStoneToSandRecipe(RecipeOutput consumer, String path, @Nullable ICondition condition, ItemLike sand, TagKey<Item> sandstoneTag) {
        build(consumer, ItemStackToItemStackRecipeBuilder.crushing(
              DataGenIngredients.item().from(sandstoneTag),
              new ItemStack(sand, 2)
        ), path, condition);
    }

    @Deprecated
    public static void addSandStoneToSandRecipe(RecipeOutput consumer, String path, @Nullable ICondition condition, ItemLike sand, ItemLike... sandstones) {
        build(consumer, ItemStackToItemStackRecipeBuilder.crushing(
              DataGenIngredients.item().from(sandstones),
              new ItemStack(sand, 2)
        ), path, condition);
    }

    private static void build(RecipeOutput consumer, MekanismRecipeBuilder<?> builder, String path, @Nullable ICondition condition) {
        if (condition != null) {
            //If there is a condition, add it to the recipe builder
            builder.addCondition(condition);
        }
        builder.build(consumer, Mekanism.rl(path));
    }

    public static void addPrecisionSawmillBedRecipe(RecipeOutput consumer, String basePath, Item bed, DyeColor color) {
        SawmillRecipeBuilder.sawing(
              DataGenIngredients.item().from(bed),
              new ItemStack(Items.OAK_PLANKS, 3),
              new ItemStack(getWool(color), 3),
              1
        ).build(consumer, Mekanism.rl(basePath + color));
    }

    private static Item getWool(DyeColor color) {
        return switch (color) {
            case WHITE -> Items.WOOL.white();
            case ORANGE -> Items.WOOL.orange();
            case MAGENTA -> Items.WOOL.magenta();
            case LIGHT_BLUE -> Items.WOOL.lightBlue();
            case YELLOW -> Items.WOOL.yellow();
            case LIME -> Items.WOOL.lime();
            case PINK -> Items.WOOL.pink();
            case GRAY -> Items.WOOL.gray();
            case LIGHT_GRAY -> Items.WOOL.lightGray();
            case CYAN -> Items.WOOL.cyan();
            case PURPLE -> Items.WOOL.purple();
            case BLUE -> Items.WOOL.blue();
            case BROWN -> Items.WOOL.brown();
            case GREEN -> Items.WOOL.green();
            case RED -> Items.WOOL.red();
            case BLACK -> Items.WOOL.black();
        };
    }
}