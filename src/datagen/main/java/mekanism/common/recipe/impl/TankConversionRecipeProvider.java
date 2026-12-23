package mekanism.common.recipe.impl;

import mekanism.api.datagen.recipe.builder.TankConversionRecipeBuilder;
import mekanism.api.recipes.ingredients.creator.IngredientCreatorAccess;
import mekanism.common.Mekanism;
import mekanism.common.recipe.ISubRecipeProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

/**
 * Recipes processed in the input slot of Fluid Tanks using the fluid that is stored in the tank.
 */
class TankConversionRecipeProvider implements ISubRecipeProvider {

    /**
     * How much water is used to turn one concrete powder into concrete.
     */
    private static final int CONCRETE_WATER_AMOUNT = 125;

    @Override
    public void addRecipes(RecipeOutput consumer, HolderLookup.Provider registries) {
        String basePath = "tank_converting/";
        addConcrete(consumer, basePath, "white", Items.WHITE_CONCRETE_POWDER, Items.WHITE_CONCRETE);
        addConcrete(consumer, basePath, "orange", Items.ORANGE_CONCRETE_POWDER, Items.ORANGE_CONCRETE);
        addConcrete(consumer, basePath, "magenta", Items.MAGENTA_CONCRETE_POWDER, Items.MAGENTA_CONCRETE);
        addConcrete(consumer, basePath, "light_blue", Items.LIGHT_BLUE_CONCRETE_POWDER, Items.LIGHT_BLUE_CONCRETE);
        addConcrete(consumer, basePath, "yellow", Items.YELLOW_CONCRETE_POWDER, Items.YELLOW_CONCRETE);
        addConcrete(consumer, basePath, "lime", Items.LIME_CONCRETE_POWDER, Items.LIME_CONCRETE);
        addConcrete(consumer, basePath, "pink", Items.PINK_CONCRETE_POWDER, Items.PINK_CONCRETE);
        addConcrete(consumer, basePath, "gray", Items.GRAY_CONCRETE_POWDER, Items.GRAY_CONCRETE);
        addConcrete(consumer, basePath, "light_gray", Items.LIGHT_GRAY_CONCRETE_POWDER, Items.LIGHT_GRAY_CONCRETE);
        addConcrete(consumer, basePath, "cyan", Items.CYAN_CONCRETE_POWDER, Items.CYAN_CONCRETE);
        addConcrete(consumer, basePath, "purple", Items.PURPLE_CONCRETE_POWDER, Items.PURPLE_CONCRETE);
        addConcrete(consumer, basePath, "blue", Items.BLUE_CONCRETE_POWDER, Items.BLUE_CONCRETE);
        addConcrete(consumer, basePath, "brown", Items.BROWN_CONCRETE_POWDER, Items.BROWN_CONCRETE);
        addConcrete(consumer, basePath, "green", Items.GREEN_CONCRETE_POWDER, Items.GREEN_CONCRETE);
        addConcrete(consumer, basePath, "red", Items.RED_CONCRETE_POWDER, Items.RED_CONCRETE);
        addConcrete(consumer, basePath, "black", Items.BLACK_CONCRETE_POWDER, Items.BLACK_CONCRETE);
    }

    private void addConcrete(RecipeOutput consumer, String basePath, String color, ItemLike powder, ItemLike concrete) {
        TankConversionRecipeBuilder.converting(
              IngredientCreatorAccess.item().from(powder),
              IngredientCreatorAccess.fluid().from(FluidTags.WATER, CONCRETE_WATER_AMOUNT),
              new ItemStack(concrete)
        ).build(consumer, Mekanism.rl(basePath + color + "_concrete"));
    }
}
