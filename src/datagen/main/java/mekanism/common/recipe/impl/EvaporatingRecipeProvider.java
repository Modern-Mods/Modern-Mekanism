package mekanism.common.recipe.impl;

import mekanism.api.datagen.recipe.builder.FluidToFluidRecipeBuilder;
import mekanism.common.recipe.DataGenIngredients;
import mekanism.common.Mekanism;
import mekanism.common.recipe.ISubRecipeProvider;
import mekanism.common.registries.MekanismFluids;
import mekanism.common.tags.MekanismTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.tags.FluidTags;

class EvaporatingRecipeProvider implements ISubRecipeProvider {

    @Override
    public void addRecipes(RecipeOutput consumer, HolderLookup.Provider registries) {
        String basePath = "evaporating/";
        //Brine
        FluidToFluidRecipeBuilder.evaporating(
              DataGenIngredients.fluid().from(FluidTags.WATER, 10),
              MekanismFluids.BRINE.asStack(1)
        ).build(consumer, Mekanism.rl(basePath + "brine"));
        //Lithium
        FluidToFluidRecipeBuilder.evaporating(
              DataGenIngredients.fluid().from(MekanismTags.Fluids.BRINE, 10),
              MekanismFluids.LITHIUM.asStack(1)
        ).build(consumer, Mekanism.rl(basePath + "lithium"));
    }
}