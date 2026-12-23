package mekanism.common.recipe.impl;

import mekanism.api.datagen.recipe.builder.TankConversionRecipeBuilder;
import mekanism.common.Mekanism;
import mekanism.common.recipe.DataGenIngredients;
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
        addConcrete(consumer, basePath, "white", Items.CONCRETE_POWDER.white(), Items.CONCRETE.white());
        addConcrete(consumer, basePath, "orange", Items.CONCRETE_POWDER.orange(), Items.CONCRETE.orange());
        addConcrete(consumer, basePath, "magenta", Items.CONCRETE_POWDER.magenta(), Items.CONCRETE.magenta());
        addConcrete(consumer, basePath, "light_blue", Items.CONCRETE_POWDER.lightBlue(), Items.CONCRETE.lightBlue());
        addConcrete(consumer, basePath, "yellow", Items.CONCRETE_POWDER.yellow(), Items.CONCRETE.yellow());
        addConcrete(consumer, basePath, "lime", Items.CONCRETE_POWDER.lime(), Items.CONCRETE.lime());
        addConcrete(consumer, basePath, "pink", Items.CONCRETE_POWDER.pink(), Items.CONCRETE.pink());
        addConcrete(consumer, basePath, "gray", Items.CONCRETE_POWDER.gray(), Items.CONCRETE.gray());
        addConcrete(consumer, basePath, "light_gray", Items.CONCRETE_POWDER.lightGray(), Items.CONCRETE.lightGray());
        addConcrete(consumer, basePath, "cyan", Items.CONCRETE_POWDER.cyan(), Items.CONCRETE.cyan());
        addConcrete(consumer, basePath, "purple", Items.CONCRETE_POWDER.purple(), Items.CONCRETE.purple());
        addConcrete(consumer, basePath, "blue", Items.CONCRETE_POWDER.blue(), Items.CONCRETE.blue());
        addConcrete(consumer, basePath, "brown", Items.CONCRETE_POWDER.brown(), Items.CONCRETE.brown());
        addConcrete(consumer, basePath, "green", Items.CONCRETE_POWDER.green(), Items.CONCRETE.green());
        addConcrete(consumer, basePath, "red", Items.CONCRETE_POWDER.red(), Items.CONCRETE.red());
        addConcrete(consumer, basePath, "black", Items.CONCRETE_POWDER.black(), Items.CONCRETE.black());
    }

    private void addConcrete(RecipeOutput consumer, String basePath, String color, ItemLike powder, ItemLike concrete) {
        TankConversionRecipeBuilder.converting(
              DataGenIngredients.item().from(powder),
              DataGenIngredients.fluid().from(FluidTags.WATER, CONCRETE_WATER_AMOUNT),
              new ItemStack(concrete)
        ).build(consumer, Mekanism.rl(basePath + color + "_concrete"));
    }
}
