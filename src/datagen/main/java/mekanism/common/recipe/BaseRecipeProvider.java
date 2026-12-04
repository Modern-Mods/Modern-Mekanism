package mekanism.common.recipe;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import mekanism.api.annotations.NothingNullByDefault;
import mekanism.common.resource.PrimaryResource;
import mekanism.common.resource.ResourceType;
import mekanism.common.tags.MekanismTags;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.crafting.CompoundIngredient;
import net.neoforged.neoforge.common.crafting.DifferenceIngredient;

@NothingNullByDefault
public abstract class BaseRecipeProvider extends RecipeProvider {

    protected BaseRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
        super(DataGenIngredients.bootstrap(registries), output);
    }

    @Override
    protected final void buildRecipes() {
        addRecipes(output, registries);
        for (ISubRecipeProvider subRecipeProvider : getSubRecipeProviders()) {
            subRecipeProvider.addRecipes(output, registries);
        }
    }

    protected abstract void addRecipes(RecipeOutput output, HolderLookup.Provider registries);

    /**
     * Gets all the sub/offloaded recipe providers that this recipe provider has.
     *
     * @implNote This is only called once per provider so there is no need to bother caching the list that this returns
     */
    protected List<ISubRecipeProvider> getSubRecipeProviders() {
        return Collections.emptyList();
    }

    public static Ingredient createIngredient(TagKey<Item> itemTag, Item... items) {
        Ingredient tagIngredient = DataGenIngredients.tag(itemTag);
        if (items.length == 0) {
            return tagIngredient;
        }
        return CompoundIngredient.of(tagIngredient, Ingredient.of(items));
    }

    @SafeVarargs
    public static Ingredient createIngredient(Holder<Item>... items) {
        return Ingredient.of(HolderSet.direct(Arrays.asList(items)));
    }

    public static Ingredient difference(TagKey<Item> base, Holder<Item> subtracted) {
        return DifferenceIngredient.of(DataGenIngredients.tag(base), Ingredient.of(subtracted.value()));
    }

    public static TagKey<Item> osmiumIngot() {
        return Objects.requireNonNull(MekanismTags.Items.PROCESSED_RESOURCES.get(ResourceType.INGOT, PrimaryResource.OSMIUM));
    }

    public static TagKey<Item> leadIngot() {
        return Objects.requireNonNull(MekanismTags.Items.PROCESSED_RESOURCES.get(ResourceType.INGOT, PrimaryResource.LEAD));
    }

    public static TagKey<Item> tinIngot() {
        return Objects.requireNonNull(MekanismTags.Items.PROCESSED_RESOURCES.get(ResourceType.INGOT, PrimaryResource.TIN));
    }
}
