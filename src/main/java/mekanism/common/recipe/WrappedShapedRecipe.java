package mekanism.common.recipe;

import java.util.List;
import java.util.Optional;
import mekanism.api.annotations.NothingNullByDefault;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe.CraftingBookInfo;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe.CommonInfo;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.level.Level;

@NothingNullByDefault
public abstract class WrappedShapedRecipe extends ShapedRecipe {

    private final ShapedRecipe internal;

    protected WrappedShapedRecipe(ShapedRecipe internal) {
        //Note: We override all uses and calls to pattern and result, so we can just pass a placeholder result to it (templates cannot be empty)
        // Because pattern is AT'd to public however, we make use of it to pass it to super, in case another mod is querying the value
        super(new CommonInfo(internal.showNotification()), new CraftingBookInfo(internal.category(), internal.group()), internal.pattern, new ItemStackTemplate(Items.BARRIER));
        this.internal = internal;
    }

    public ShapedRecipe getInternal() {
        return internal;
    }

    @Override
    public abstract ItemStack assemble(CraftingInput input);

    @Override
    public boolean matches(CraftingInput input, Level world) {
        //Note: We do not override the matches method if it matches ignoring NBT,
        // to ensure that we return the proper value for if there is a match that gives a proper output
        return internal.matches(input, world) && !assemble(input).isEmpty();
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        return internal.getRemainingItems(input);
    }

    @Override
    public List<Optional<Ingredient>> getIngredients() {
        return internal.getIngredients();
    }

    @Override
    public List<RecipeDisplay> display() {
        return internal.display();
    }

    @Override
    public int getWidth() {
        return internal.getWidth();
    }

    @Override
    public int getHeight() {
        return internal.getHeight();
    }
}
