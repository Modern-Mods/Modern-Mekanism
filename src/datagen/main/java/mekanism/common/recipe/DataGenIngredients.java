package mekanism.common.recipe;

import com.mojang.serialization.Codec;
import java.util.List;
import mekanism.api.annotations.NothingNullByDefault;
import mekanism.api.recipes.ingredients.FluidStackIngredient;
import mekanism.api.recipes.ingredients.ItemStackIngredient;
import mekanism.api.recipes.ingredients.creator.IFluidStackIngredientCreator;
import mekanism.api.recipes.ingredients.creator.IItemStackIngredientCreator;
import mekanism.api.recipes.ingredients.creator.IngredientCreatorAccess;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.common.crafting.CompoundIngredient;
import net.neoforged.neoforge.fluids.crafting.FluidIngredient;
import org.jetbrains.annotations.Nullable;

/**
 * Datagen only helpers: tags are not bound to the builtin registries while generating data, so tag based ingredients have to be resolved through the datagen lookup
 * provider. Also takes care of binding the default data components, so that stacks can be created.
 */
@NothingNullByDefault
public class DataGenIngredients {

    @Nullable
    private static HolderLookup.Provider registries;

    private static final IItemStackIngredientCreator ITEM = new IItemStackIngredientCreator() {
        @Override
        public ItemStackIngredient from(TagKey<Item> tag, int amount) {
            return from(tag(tag), amount);
        }

        @Override
        public ItemStackIngredient from(int amount, List<TagKey<Item>> tags) {
            if (tags.isEmpty()) {
                throw new IllegalArgumentException("Attempted to create an ItemStackIngredient with no tags.");
            }
            return from(CompoundIngredient.of(tags.stream().map(DataGenIngredients::tag).toArray(Ingredient[]::new)), amount);
        }

        @Override
        public Codec<ItemStackIngredient> codec() {
            return IngredientCreatorAccess.item().codec();
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, ItemStackIngredient> streamCodec() {
            return IngredientCreatorAccess.item().streamCodec();
        }
    };

    private static final IFluidStackIngredientCreator FLUID = new IFluidStackIngredientCreator() {
        @Override
        public FluidStackIngredient from(TagKey<Fluid> tag, int amount) {
            return from(FluidIngredient.of(registries().lookupOrThrow(Registries.FLUID).getOrThrow(tag)), amount);
        }

        @Override
        public Codec<FluidStackIngredient> codec() {
            return IngredientCreatorAccess.fluid().codec();
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, FluidStackIngredient> streamCodec() {
            return IngredientCreatorAccess.fluid().streamCodec();
        }
    };

    private DataGenIngredients() {
    }

    /**
     * Stores the lookup provider and binds the default data components. Safe to call multiple times with the same provider.
     */
    public static synchronized HolderLookup.Provider bootstrap(HolderLookup.Provider provider) {
        if (registries != provider) {
            registries = provider;
            //Note: We can't run vanilla's component initializers here, as the datagen lookup is missing tags and elements that they need.
            // Binding the common item components is enough for creating the stacks used by the data generators
            bindMissingComponents(BuiltInRegistries.ITEM, DataComponents.COMMON_ITEM_COMPONENTS);
            bindMissingComponents(BuiltInRegistries.FLUID, DataComponentMap.EMPTY);
        }
        return provider;
    }

    private static <T> void bindMissingComponents(Registry<T> registry, DataComponentMap components) {
        registry.listElements().filter(holder -> !holder.areComponentsBound()).forEach(holder -> holder.bindComponents(components));
    }

    private static HolderLookup.Provider registries() {
        if (registries == null) {
            throw new IllegalStateException("Datagen registries have not been bootstrapped yet");
        }
        return registries;
    }

    public static Ingredient tag(TagKey<Item> tag) {
        return Ingredient.of(registries().lookupOrThrow(Registries.ITEM).getOrThrow(tag));
    }

    public static IItemStackIngredientCreator item() {
        return ITEM;
    }

    public static IFluidStackIngredientCreator fluid() {
        return FLUID;
    }
}
