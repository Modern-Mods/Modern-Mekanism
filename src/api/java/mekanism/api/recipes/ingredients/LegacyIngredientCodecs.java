package mekanism.api.recipes.ingredients;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import java.util.List;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.ToIntFunction;
import mekanism.api.annotations.NothingNullByDefault;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.crafting.FluidIngredient;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

/**
 * Codecs that keep the "flat" JSON format that NeoForge's sized ingredients used on Minecraft 1.21.1 (and that Mekanism recipes use), where the count/amount is stored
 * next to the ingredient's own fields, for example {@code {"item": "minecraft:apple", "count": 2}} or {@code {"tag": "c:ingots/iron", "count": 2}}.
 * <p>
 * Newer NeoForge versions removed the flat codecs and changed the format of ingredients themselves (strings such as {@code "minecraft:apple"} and
 * {@code "#c:ingots/iron"}, and {@code "neoforge:ingredient_type"} instead of {@code "type"} for custom ingredients). When decoding, these codecs convert the old format
 * to the current one before handing it to the vanilla/NeoForge codec; the current format and the nested format ({@code {"ingredient": ..., "count": ...}}) are also
 * accepted. When encoding, the old flat format is written so that generated data stays identical to previous versions.
 */
@NothingNullByDefault
final class LegacyIngredientCodecs {

    private static final String CURRENT_TYPE_KEY = "neoforge:ingredient_type";
    private static final String LEGACY_TYPE_KEY = "type";
    private static final String COMPOUND_TYPE = "neoforge:compound";
    private static final String NESTED_KEY = "ingredient";
    private static final String CHILDREN_KEY = "children";
    private static final String INGREDIENTS_KEY = "ingredients";
    private static final String BASE_KEY = "base";
    private static final String SUBTRACTED_KEY = "subtracted";

    static final Codec<SizedIngredient> SIZED_ITEM = sized(Ingredient.CODEC, SizedIngredient.NESTED_CODEC, "item", "count", 1, SizedIngredient::new,
          SizedIngredient::ingredient, SizedIngredient::count);
    static final Codec<SizedFluidIngredient> SIZED_FLUID = sized(FluidIngredient.CODEC, SizedFluidIngredient.CODEC, "fluid", "amount", FluidType.BUCKET_VOLUME,
          SizedFluidIngredient::new, SizedFluidIngredient::ingredient, SizedFluidIngredient::amount);

    private LegacyIngredientCodecs() {
    }

    private static <INGREDIENT, SIZED> Codec<SIZED> sized(Codec<INGREDIENT> ingredientCodec, Codec<SIZED> nestedCodec, String idKey, String countKey, int defaultCount,
          BiFunction<INGREDIENT, Integer, SIZED> factory, Function<SIZED, INGREDIENT> ingredientGetter, ToIntFunction<SIZED> countGetter) {
        return new Codec<>() {
            @Override
            public <T> DataResult<Pair<SIZED, T>> decode(DynamicOps<T> ops, T input) {
                Dynamic<T> dynamic = new Dynamic<>(ops, input);
                if (dynamic.get(NESTED_KEY).result().isPresent()) {
                    //Nested format
                    return nestedCodec.decode(ops, input);
                }
                int count = defaultCount;
                Optional<Dynamic<T>> countValue = dynamic.get(countKey).result();
                if (countValue.isPresent()) {
                    Optional<Number> number = countValue.get().asNumber().result();
                    if (number.isEmpty()) {
                        return DataResult.error(() -> "Expected '" + countKey + "' to be a number");
                    }
                    count = number.get().intValue();
                    if (count <= 0) {
                        return DataResult.error(() -> "Expected '" + countKey + "' to be positive");
                    }
                    dynamic = dynamic.remove(countKey);
                }
                Dynamic<T> current = toCurrent(dynamic, idKey);
                int finalCount = count;
                return ingredientCodec.decode(ops, current.getValue()).map(result -> Pair.of(factory.apply(result.getFirst(), finalCount), input));
            }

            @Override
            public <T> DataResult<T> encode(SIZED sized, DynamicOps<T> ops, T prefix) {
                int count = countGetter.applyAsInt(sized);
                return ingredientCodec.encodeStart(ops, ingredientGetter.apply(sized)).flatMap(encoded -> {
                    Dynamic<T> legacy = toLegacy(new Dynamic<>(ops, encoded), idKey);
                    if (legacy.asStreamOpt().result().isPresent()) {
                        //List of ingredients, wrap in a compound ingredient so that the count can be stored next to it
                        legacy = legacy.emptyMap().set(LEGACY_TYPE_KEY, legacy.createString(COMPOUND_TYPE)).set(CHILDREN_KEY, legacy);
                    }
                    if (legacy.asMapOpt().result().isEmpty()) {
                        return DataResult.error(() -> "Unable to encode ingredient in the flat format");
                    }
                    return ops.mergeToPrimitive(prefix, legacy.set(countKey, legacy.createInt(count)).getValue());
                });
            }
        };
    }

    /**
     * Converts an ingredient from the format used on 1.21.1 to the current one. Already current ingredients are left as is.
     */
    private static <T> Dynamic<T> toCurrent(Dynamic<T> legacy, String idKey) {
        if (legacy.asString().result().isPresent()) {
            return legacy;
        }
        Optional<List<Dynamic<T>>> list = legacy.asStreamOpt().result().map(stream -> stream.map(child -> toCurrent(child, idKey)).toList());
        if (list.isPresent()) {
            List<Dynamic<T>> children = list.get();
            if (children.size() == 1) {
                return children.getFirst();
            }
            return legacy.emptyMap().set(CURRENT_TYPE_KEY, legacy.createString(COMPOUND_TYPE)).set(CHILDREN_KEY, legacy.createList(children.stream()));
        } else if (legacy.asMapOpt().result().isEmpty()) {
            return legacy;
        }
        Optional<Dynamic<T>> type = legacy.get(LEGACY_TYPE_KEY).result();
        if (legacy.get(CURRENT_TYPE_KEY).result().isPresent() || type.isPresent()) {
            Dynamic<T> converted = legacy;
            if (type.isPresent()) {
                converted = converted.remove(LEGACY_TYPE_KEY);
                if (converted.get(CURRENT_TYPE_KEY).result().isEmpty()) {
                    converted = converted.set(CURRENT_TYPE_KEY, type.get());
                }
            }
            return updateChildren(converted, child -> toCurrent(child, idKey));
        }
        Optional<String> id = legacy.get(idKey).asString().result();
        if (id.isPresent()) {
            return legacy.createString(id.get());
        }
        Optional<String> tag = legacy.get("tag").asString().result();
        if (tag.isPresent()) {
            return legacy.createString("#" + tag.get());
        }
        return legacy;
    }

    /**
     * Converts an ingredient from the current format to the one used on 1.21.1.
     */
    private static <T> Dynamic<T> toLegacy(Dynamic<T> current, String idKey) {
        Optional<String> string = current.asString().result();
        if (string.isPresent()) {
            String value = string.get();
            if (!value.isEmpty() && value.charAt(0) == '#') {
                return current.emptyMap().set("tag", current.createString(value.substring(1)));
            }
            return current.emptyMap().set(idKey, current.createString(value));
        }
        Optional<List<Dynamic<T>>> list = current.asStreamOpt().result().map(stream -> stream.map(child -> toLegacy(child, idKey)).toList());
        if (list.isPresent()) {
            return current.createList(list.get().stream());
        } else if (current.asMapOpt().result().isEmpty()) {
            return current;
        }
        Optional<Dynamic<T>> type = current.get(CURRENT_TYPE_KEY).result();
        if (type.isPresent()) {
            Dynamic<T> converted = updateChildren(current.remove(CURRENT_TYPE_KEY), child -> toLegacy(child, idKey));
            return converted.set(LEGACY_TYPE_KEY, type.get());
        }
        return current;
    }

    private static <T> Dynamic<T> updateChildren(Dynamic<T> dynamic, Function<Dynamic<T>, Dynamic<T>> converter) {
        Dynamic<T> result = dynamic;
        for (String key : new String[]{CHILDREN_KEY, INGREDIENTS_KEY}) {
            Optional<Dynamic<T>> children = result.get(key).result();
            if (children.isPresent()) {
                Optional<List<Dynamic<T>>> childList = children.get().asStreamOpt().result().map(stream -> stream.map(converter).toList());
                if (childList.isPresent()) {
                    result = result.set(key, result.createList(childList.get().stream()));
                } else {
                    result = result.set(key, converter.apply(children.get()));
                }
            }
        }
        for (String key : new String[]{BASE_KEY, SUBTRACTED_KEY}) {
            Optional<Dynamic<T>> child = result.get(key).result();
            if (child.isPresent()) {
                result = result.set(key, converter.apply(child.get()));
            }
        }
        return result;
    }
}
