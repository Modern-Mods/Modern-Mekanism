package mekanism.api.recipes.basic;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import mekanism.api.annotations.NothingNullByDefault;
import mekanism.api.recipes.MekanismRecipeSerializers;
import mekanism.api.recipes.TankConversionRecipe;
import mekanism.api.recipes.ingredients.FluidStackIngredient;
import mekanism.api.recipes.ingredients.ItemStackIngredient;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

@NothingNullByDefault
public class BasicTankConversionRecipe extends TankConversionRecipe {

    protected final ItemStackIngredient itemInput;
    protected final FluidStackIngredient fluidInput;
    protected final ItemStack output;

    /**
     * @param itemInput  Item input.
     * @param fluidInput Fluid input, its amount is consumed from the tank on each conversion.
     * @param output     Output.
     */
    public BasicTankConversionRecipe(ItemStackIngredient itemInput, FluidStackIngredient fluidInput, ItemStack output) {
        this.itemInput = Objects.requireNonNull(itemInput, "Item input cannot be null.");
        this.fluidInput = Objects.requireNonNull(fluidInput, "Fluid input cannot be null.");
        Objects.requireNonNull(output, "Output cannot be null.");
        if (output.isEmpty()) {
            throw new IllegalArgumentException("Output cannot be empty.");
        }
        this.output = output.copy();
    }

    @Override
    public boolean test(ItemStack input) {
        return itemInput.test(input);
    }

    @Override
    public ItemStackIngredient getItemInput() {
        return itemInput;
    }

    @Override
    public FluidStackIngredient getFluidInput() {
        return fluidInput;
    }

    @Override
    @Contract(value = "_ -> new", pure = true)
    public ItemStack getOutput(ItemStack input) {
        return output.copy();
    }

    @NotNull
    @Override
    public ItemStack getResultItem(@NotNull HolderLookup.Provider provider) {
        return output.copy();
    }

    @Override
    public List<ItemStack> getOutputDefinition() {
        return Collections.singletonList(output);
    }

    /**
     * For Serializer use.
     */
    public ItemStack getOutputRaw() {
        return output;
    }

    @Override
    public RecipeSerializer<BasicTankConversionRecipe> getSerializer() {
        return MekanismRecipeSerializers.TANK_CONVERTING.get();
    }

    @Override
    public String getGroup() {
        return "fluid_tank";
    }

    @Override
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        } else if (o == null || getClass() != o.getClass()) {
            return false;
        }
        BasicTankConversionRecipe other = (BasicTankConversionRecipe) o;
        return itemInput.equals(other.itemInput) && fluidInput.equals(other.fluidInput) && ItemStack.matches(output, other.output);
    }

    @Override
    public int hashCode() {
        int hash = itemInput.hashCode();
        hash = 31 * hash + fluidInput.hashCode();
        hash = 31 * hash + ItemStack.hashItemAndComponents(output);
        hash = 31 * hash + output.getCount();
        return hash;
    }
}
