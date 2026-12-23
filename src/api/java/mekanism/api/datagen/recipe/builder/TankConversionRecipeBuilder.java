package mekanism.api.datagen.recipe.builder;

import mekanism.api.annotations.NothingNullByDefault;
import mekanism.api.datagen.recipe.MekanismRecipeBuilder;
import mekanism.api.recipes.TankConversionRecipe;
import mekanism.api.recipes.basic.BasicTankConversionRecipe;
import mekanism.api.recipes.ingredients.FluidStackIngredient;
import mekanism.api.recipes.ingredients.ItemStackIngredient;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.item.ItemStack;

@NothingNullByDefault
public class TankConversionRecipeBuilder extends MekanismRecipeBuilder<TankConversionRecipeBuilder> {

    private final ItemStackIngredient itemInput;
    private final FluidStackIngredient fluidInput;
    private final ItemStack output;

    protected TankConversionRecipeBuilder(ItemStackIngredient itemInput, FluidStackIngredient fluidInput, ItemStack output) {
        this.itemInput = itemInput;
        this.fluidInput = fluidInput;
        this.output = output;
    }

    /**
     * Creates a Fluid Tank converting recipe builder.
     *
     * @param itemInput  Item input.
     * @param fluidInput Fluid input, the amount is consumed from the tank on each conversion.
     * @param output     Output.
     */
    public static TankConversionRecipeBuilder converting(ItemStackIngredient itemInput, FluidStackIngredient fluidInput, ItemStack output) {
        if (output.isEmpty()) {
            throw new IllegalArgumentException("This tank converting recipe requires a non empty item output.");
        }
        return new TankConversionRecipeBuilder(itemInput, fluidInput, output);
    }

    @Override
    protected TankConversionRecipe asRecipe() {
        return new BasicTankConversionRecipe(itemInput, fluidInput, output);
    }

    /**
     * Builds this recipe using the output item's name as the recipe name.
     *
     * @param recipeOutput Finished Recipe Consumer.
     */
    public void build(RecipeOutput recipeOutput) {
        build(recipeOutput, output.getItemHolder());
    }
}
