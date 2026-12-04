package mekanism.common.recipe.serializer;

import net.minecraft.world.item.ItemStackTemplate;
import com.mojang.datafixers.util.Function4;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import mekanism.api.SerializationConstants;
import mekanism.api.SerializerHelper;
import mekanism.api.annotations.NothingNullByDefault;
import mekanism.api.recipes.SawmillRecipe;
import mekanism.api.recipes.basic.BasicSawmillRecipe;
import mekanism.api.recipes.ingredients.ItemStackIngredient;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.RecipeSerializer;

@NothingNullByDefault
public class SawmillRecipeSerializer {

    private final StreamCodec<RegistryFriendlyByteBuf, BasicSawmillRecipe> streamCodec;
    private final MapCodec<BasicSawmillRecipe> codec;

    private SawmillRecipeSerializer(Function4<ItemStackIngredient, ItemStackTemplate, ItemStackTemplate, Double, BasicSawmillRecipe> factory) {
        Codec<Double> chanceCodec = Codec.DOUBLE.validate(d -> d > 0 && d <= 1 ? DataResult.success(d) : DataResult.error(() -> "Expected secondaryChance to be greater than zero, and less than or equal to one. Found " + d));
        MapCodec<Optional<Double>> secondaryChanceFieldBase = chanceCodec.optionalFieldOf(SerializationConstants.SECONDARY_CHANCE);
        MapCodec<Optional<ItemStackTemplate>> mainOutputFieldBase = ItemStackTemplate.CODEC.optionalFieldOf(SerializationConstants.MAIN_OUTPUT);
        RecordCodecBuilder<BasicSawmillRecipe, Optional<ItemStackTemplate>> secondaryOutputField = ItemStackTemplate.CODEC.optionalFieldOf(SerializationConstants.SECONDARY_OUTPUT).forGetter(BasicSawmillRecipe::getSecondaryOutputTemplate);

        this.codec = RecordCodecBuilder.mapCodec(instance -> instance.group(
              ItemStackIngredient.CODEC.fieldOf(SerializationConstants.INPUT).forGetter(SawmillRecipe::getInput),
              SerializerHelper.oneRequired(secondaryOutputField, mainOutputFieldBase, BasicSawmillRecipe::getMainOutputTemplate),
              secondaryOutputField,
              SerializerHelper.dependentOptionality(secondaryOutputField, secondaryChanceFieldBase, sawmillRecipe -> {
                  double secondaryChance = sawmillRecipe.getSecondaryChance();
                  return secondaryChance == 0 ? Optional.empty() : Optional.of(secondaryChance);
              })
        ).apply(instance, (input, mainOutput, secondaryOutput, secondChance) ->
              factory.apply(input, mainOutput.orElse(null), secondaryOutput.orElse(null), secondChance.orElse(0D))
        ));
        this.streamCodec = StreamCodec.composite(
              ItemStackIngredient.STREAM_CODEC, SawmillRecipe::getInput,
              ByteBufCodecs.optional(ItemStackTemplate.STREAM_CODEC), BasicSawmillRecipe::getMainOutputTemplate,
              ByteBufCodecs.optional(ItemStackTemplate.STREAM_CODEC), BasicSawmillRecipe::getSecondaryOutputTemplate,
              ByteBufCodecs.DOUBLE, SawmillRecipe::getSecondaryChance,
              (input, mainOutput, secondaryOutput, secondChance) -> factory.apply(input, mainOutput.orElse(null), secondaryOutput.orElse(null), secondChance)
        );
    }

    public static RecipeSerializer<BasicSawmillRecipe> create(Function4<ItemStackIngredient, ItemStackTemplate, ItemStackTemplate, Double, BasicSawmillRecipe> factory) {
        SawmillRecipeSerializer serializer = new SawmillRecipeSerializer(factory);
        return new RecipeSerializer<>(serializer.codec, serializer.streamCodec);
    }
}