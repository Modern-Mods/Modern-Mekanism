package mekanism.api.recipes;

import mekanism.api.MekanismAPI;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeInput;
import org.jetbrains.annotations.NotNull;

/**
 * Base class for helping wrap our recipes into IRecipes.
 */
public abstract class MekanismRecipe<INPUT extends RecipeInput> implements Recipe<INPUT> {
    //TODO: Should we make implementations override equals and hashcode?

    @Override
    public boolean isSpecial() {
        //Note: If we make this non-dynamic, we can make it show in vanilla's crafting book and also then obey the recipe locking.
        // For now none of that works/makes sense in our concept so don't lock it
        return true;
    }

    @Override
    public boolean showNotification() {
        return false;
    }

    @NotNull
    @Override
    public String group() {
        return getGroup();
    }

    /**
     * Note: No longer part of vanilla's {@link Recipe} (replaced by {@link #group()}) but kept so that implementations can keep overriding it.
     */
    @NotNull
    public String getGroup() {
        return "";
    }

    /**
     * Note: No longer part of vanilla's {@link Recipe} but kept so that implementations can keep overriding it.
     */
    @NotNull
    public ItemStack getToastSymbol() {
        return new ItemStack(Items.CRAFTING_TABLE);
    }

    @NotNull
    @Override
    public PlacementInfo placementInfo() {
        return PlacementInfo.NOT_PLACEABLE;
    }

    @NotNull
    @Override
    public RecipeBookCategory recipeBookCategory() {
        //Never shown as we are special and have no placement info or display
        return RecipeBookCategories.CRAFTING_MISC;
    }

    //Force implementation of this method as our ingredients is always empty so the default would have all ours as incomplete
    public abstract boolean isIncomplete();

    //todo 1.21.5 or 1.22: make this abstract
    public void logMissingTags() {
        MekanismAPI.logger.error("Please implement logMissingTags(): {}", this);
    }

    @NotNull
    @Override
    public ItemStack assemble(@NotNull INPUT input) {
        return ItemStack.EMPTY;
    }

    /**
     * Note: No longer part of vanilla's {@link Recipe} but kept so that the result of recipes with a single item output can still be easily looked up.
     */
    @NotNull
    public ItemStack getResultItem(@NotNull HolderLookup.Provider provider) {
        return ItemStack.EMPTY;
    }

    /**
     * Note: No longer part of vanilla's {@link Recipe} but kept for backwards compatibility.
     */
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }
}
