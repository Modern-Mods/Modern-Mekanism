package mekanism.api.recipes;

import java.util.List;
import java.util.function.Predicate;
import mekanism.api.annotations.NothingNullByDefault;
import mekanism.api.recipes.ingredients.FluidStackIngredient;
import mekanism.api.recipes.ingredients.ItemStackIngredient;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

/**
 * Input: ItemStack + FluidStack (the fluid is taken from the Fluid Tank the item is inserted into)
 * <br>
 * Output: ItemStack
 *
 * @apiNote Processed in the input slot of Fluid Tanks. Each conversion consumes the item input and the amount of fluid of the fluid input, and places the output in the
 * output slot of the tank. For example turning concrete powder into concrete with water.
 */
@NothingNullByDefault
public abstract class TankConversionRecipe extends MekanismRecipe<SingleRecipeInput> implements Predicate<@NotNull ItemStack> {

    /**
     * Checks if the given item matches the item input of this recipe (the fluid is not checked).
     */
    @Override
    public abstract boolean test(ItemStack input);

    @NotNull
    @Override
    public ItemStack assemble(SingleRecipeInput input, HolderLookup.Provider provider) {
        if (!isIncomplete() && test(input.item())) {
            return getOutput(input.item());
        }
        return ItemStack.EMPTY;
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        //Don't match incomplete recipes or ones that don't match
        return !isIncomplete() && test(input.item());
    }

    /**
     * Gets the item input ingredient.
     */
    public abstract ItemStackIngredient getItemInput();

    /**
     * Gets the fluid input ingredient. The amount of it is how much fluid is consumed from the tank for each conversion.
     */
    public abstract FluidStackIngredient getFluidInput();

    /**
     * Gets a new output based on the given input.
     *
     * @param input Specific input.
     *
     * @return New output.
     *
     * @implNote The passed in input should <strong>NOT</strong> be modified.
     */
    @Contract(value = "_ -> new", pure = true)
    public abstract ItemStack getOutput(ItemStack input);

    @NotNull
    @Override
    public abstract ItemStack getResultItem(@NotNull HolderLookup.Provider provider);

    /**
     * For recipe viewers, gets the output representations to display.
     *
     * @return Representation of the output, <strong>MUST NOT</strong> be modified.
     */
    public abstract List<ItemStack> getOutputDefinition();

    @Override
    public boolean isIncomplete() {
        return getItemInput().hasNoMatchingInstances() || getFluidInput().hasNoMatchingInstances();
    }

    @Override
    public void logMissingTags() {
        getItemInput().logMissingTags();
        getFluidInput().logMissingTags();
    }

    @Override
    public final RecipeType<TankConversionRecipe> getType() {
        return MekanismRecipeTypes.TYPE_TANK_CONVERTING.value();
    }
}
