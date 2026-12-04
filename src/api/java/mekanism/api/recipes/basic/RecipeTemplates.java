package mekanism.api.recipes.basic;

import java.util.Objects;
import mekanism.api.annotations.NothingNullByDefault;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidStackTemplate;
import org.jetbrains.annotations.Nullable;

/**
 * Helpers to convert stack based recipe outputs to their templates.
 */
@NothingNullByDefault
final class RecipeTemplates {

    private RecipeTemplates() {
    }

    static ItemStackTemplate require(ItemStack stack, String name) {
        Objects.requireNonNull(stack, name + " cannot be null.");
        if (stack.isEmpty()) {
            throw new IllegalArgumentException(name + " cannot be empty.");
        }
        return ItemStackTemplate.fromNonEmptyStack(stack);
    }

    static FluidStackTemplate require(FluidStack stack, String name) {
        Objects.requireNonNull(stack, name + " cannot be null.");
        if (stack.isEmpty()) {
            throw new IllegalArgumentException(name + " cannot be empty.");
        }
        return FluidStackTemplate.fromNonEmptyStack(stack);
    }

    @Nullable
    static ItemStackTemplate optional(ItemStack stack, String name) {
        Objects.requireNonNull(stack, name + " cannot be null.");
        return stack.isEmpty() ? null : ItemStackTemplate.fromNonEmptyStack(stack);
    }

    static ItemStack create(@Nullable ItemStackTemplate template) {
        return template == null ? ItemStack.EMPTY : template.create();
    }
}
