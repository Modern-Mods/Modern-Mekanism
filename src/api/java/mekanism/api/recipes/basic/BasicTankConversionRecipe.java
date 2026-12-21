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
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.RecipeSerializer;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

@NothingNullByDefault
public class BasicTankConversionRecipe extends TankConversionRecipe {

    protected final ItemStackIngredient itemInput;
    protected final FluidStackIngredient fluidInput;
    protected final ItemStackTemplate output;

    /**
     * @param itemInput  Item input.
     * @param fluidInput Fluid input, its amount is consumed from the tank on each conversion.
     * @param output     Output.
     */
    public BasicTankConversionRecipe(ItemStackIngredient itemInput, FluidStackIngredient fluidInput, ItemStack output) {
        this(itemInput, fluidInput, RecipeTemplates.require(output, "Output"));
    }

    /**
     * @param itemInput  Item input.
     * @param fluidInput Fluid input, its amount is consumed from the tank on each conversion.
     * @param output     Output.
     */
    public BasicTankConversionRecipe(ItemStackIngredient itemInput, FluidStackIngredient fluidInput, ItemStackTemplate output) {
        this.itemInput = Objects.requireNonNull(itemInput, "Item input cannot be null.");
        this.fluidInput = Objects.requireNonNull(fluidInput, "Fluid input cannot be null.");
        this.output = Objects.requireNonNull(output, "Output cannot be null.");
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
        return output.create();
    }

    @NotNull
    @Override
    public ItemStack getResultItem(@NotNull HolderLookup.Provider provider) {
        return output.create();
    }

    @Override
    public List<ItemStack> getOutputDefinition() {
        return Collections.singletonList(output.create());
    }

    /**
     * For Serializer use.
     */
    public ItemStackTemplate getOutputTemplate() {
        return output;
    }

    @Override
    public RecipeSerializer<BasicTankConversionRecipe> getSerializer() {
        return MekanismRecipeSerializers.TANK_CONVERTING.value();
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
        return itemInput.equals(other.itemInput) && fluidInput.equals(other.fluidInput) && output.equals(other.output);
    }

    @Override
    public int hashCode() {
        int hash = itemInput.hashCode();
        hash = 31 * hash + fluidInput.hashCode();
        hash = 31 * hash + output.hashCode();
        return hash;
    }
}
