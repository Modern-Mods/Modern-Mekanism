package mekanism.api.recipes.basic;


import org.jetbrains.annotations.Nullable;
import net.minecraft.world.item.ItemStackTemplate;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import mekanism.api.annotations.NothingNullByDefault;
import mekanism.api.recipes.MekanismRecipeSerializers;
import mekanism.api.recipes.SawmillRecipe;
import mekanism.api.recipes.ingredients.ItemStackIngredient;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import org.jetbrains.annotations.Contract;

@NothingNullByDefault
public class BasicSawmillRecipe extends SawmillRecipe {

    protected final ItemStackIngredient input;
    @Nullable
    protected final ItemStackTemplate mainOutput;
    @Nullable
    protected final ItemStackTemplate secondaryOutput;
    protected final double secondaryChance;

    /**
     * @param input           Input.
     * @param mainOutput      Main Output.
     * @param secondaryOutput Secondary Output (chance based).
     * @param secondaryChance Chance of the secondary output being produced. This must be at least zero and at most one.
     *
     * @apiNote At least one output must not be empty.
     */
    public BasicSawmillRecipe(ItemStackIngredient input, ItemStack mainOutput, ItemStack secondaryOutput, double secondaryChance) {
        this(input, RecipeTemplates.optional(mainOutput, "Main output"), RecipeTemplates.optional(secondaryOutput, "Secondary output"), secondaryChance);
    }

    /**
     * @apiNote At least one output must not be null.
     */
    public BasicSawmillRecipe(ItemStackIngredient input, @Nullable ItemStackTemplate mainOutput, @Nullable ItemStackTemplate secondaryOutput, double secondaryChance) {
        this.input = Objects.requireNonNull(input, "Input cannot be null.");
        if (mainOutput == null && secondaryOutput == null) {
            throw new IllegalArgumentException("At least one output must not be empty.");
        } else if (secondaryChance < 0 || secondaryChance > 1) {
            throw new IllegalArgumentException("Secondary output chance must be at least zero and at most one.");
        } else if (mainOutput == null) {
            if (secondaryChance == 0 || secondaryChance == 1) {
                throw new IllegalArgumentException("Secondary output must have a chance greater than zero and less than one.");
            }
        } else if (secondaryOutput == null && secondaryChance != 0) {
            throw new IllegalArgumentException("If there is no secondary output, the chance of getting the secondary output should be zero.");
        }
        this.mainOutput = mainOutput;
        this.secondaryOutput = secondaryOutput;
        this.secondaryChance = secondaryChance;
    }

    @Override
    public boolean test(ItemStack stack) {
        return this.input.test(stack);
    }

    @Override
    @Contract("_ -> new")
    public ChanceOutput getOutput(ItemStack input) {
        return new BasicChanceOutput(secondaryChance > 0 ? RANDOM.nextDouble() : 0);
    }

    @Override
    public List<ItemStack> getMainOutputDefinition() {
        return mainOutput == null ? Collections.emptyList() : Collections.singletonList(mainOutput.create());
    }

    @Override
    public List<ItemStack> getSecondaryOutputDefinition() {
        return secondaryOutput == null ? Collections.emptyList() : Collections.singletonList(secondaryOutput.create());
    }

    @Override
    public double getSecondaryChance() {
        return secondaryChance;
    }

    @Override
    public ItemStackIngredient getInput() {
        return input;
    }

    /**
     * For Serializer use. DO NOT MODIFY RETURN VALUE.
     *
     * @return the uncopied basic output, or empty if the value is ItemStack.EMPTY
     */
    public Optional<ItemStack> getMainOutputRaw() {
        return Optional.ofNullable(this.mainOutput).map(ItemStackTemplate::create);
    }

    /**
     * For Serializer use.
     */
    public Optional<ItemStackTemplate> getMainOutputTemplate() {
        return Optional.ofNullable(this.mainOutput);
    }

    /**
     * For Serializer use. DO NOT MODIFY RETURN VALUE.
     *
     * @return the uncopied basic output
     */
    public Optional<ItemStack> getSecondaryOutputRaw() {
        return Optional.ofNullable(this.secondaryOutput).map(ItemStackTemplate::create);
    }

    /**
     * For Serializer use.
     */
    public Optional<ItemStackTemplate> getSecondaryOutputTemplate() {
        return Optional.ofNullable(this.secondaryOutput);
    }

    @Override
    public RecipeSerializer<BasicSawmillRecipe> getSerializer() {
        return MekanismRecipeSerializers.SAWING.get();
    }

    @Override
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        } else if (o == null || getClass() != o.getClass()) {
            return false;
        }
        BasicSawmillRecipe other = (BasicSawmillRecipe) o;
        return secondaryChance == other.secondaryChance && input.equals(other.input) && Objects.equals(mainOutput, other.mainOutput) &&
               Objects.equals(secondaryOutput, other.secondaryOutput);
    }

    @Override
    public int hashCode() {
        int hash = 31 * input.hashCode() + Double.hashCode(secondaryChance);
        hash = 31 * hash + Objects.hashCode(mainOutput);
        hash = 31 * hash + Objects.hashCode(secondaryOutput);
        return hash;
    }

    public class BasicChanceOutput implements ChanceOutput {

        protected final double rand;

        protected BasicChanceOutput(double rand) {
            this.rand = rand;
        }

        @Override
        public ItemStack getMainOutput() {
            return RecipeTemplates.create(mainOutput);
        }

        @Override
        public ItemStack getMaxSecondaryOutput() {
            return secondaryChance > 0 ? RecipeTemplates.create(secondaryOutput) : ItemStack.EMPTY;
        }

        @Override
        public ItemStack getSecondaryOutput() {
            if (rand <= secondaryChance) {
                return RecipeTemplates.create(secondaryOutput);
            }
            return ItemStack.EMPTY;
        }

        @Override
        public ItemStack nextSecondaryOutput() {
            if (secondaryChance > 0) {
                double rand = RANDOM.nextDouble();
                if (rand <= secondaryChance) {
                    return RecipeTemplates.create(secondaryOutput);
                }
            }
            return ItemStack.EMPTY;
        }
    }
}