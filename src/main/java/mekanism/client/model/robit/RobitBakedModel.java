package mekanism.client.model.robit;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.BiPredicate;
import mekanism.api.annotations.NothingNullByDefault;
import mekanism.api.robit.RobitSkin;
import mekanism.client.RobitSpriteUploader;
import mekanism.client.model.MekanismModelCache;
import mekanism.client.model.baked.ExtensionOverrideBakedModel;
import mekanism.client.render.entity.RenderRobit;
import mekanism.client.render.lib.QuadTransformation;
import mekanism.client.render.lib.QuadTransformation.TextureFilteredTransformation;
import mekanism.client.render.lib.QuadUtils;
import mekanism.common.entity.EntityRobit;
import mekanism.common.item.ItemRobit;
import mekanism.common.registries.MekanismDataComponents;
import mekanism.common.registries.MekanismRobitSkins;
import mekanism.common.registries.MekanismRobitSkins.SkinLookup;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.ChatFormatting;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;
import org.jetbrains.annotations.Nullable;

@NothingNullByDefault
public class RobitBakedModel extends ExtensionOverrideBakedModel<RobitBakedModel.RobitModelKey> {

    /**
     * @param texture Texture of the skin to use.
     * @param tinted  If the body of the robit (everything but its face) uses the tint index of the item.
     * @param upsideDown If the robit is upside down (named "Dinnerbone" or "Grumm").
     */
    public record RobitModelKey(ResourceLocation texture, boolean tinted, boolean upsideDown) {
    }

    private static final ModelProperty<Boolean> UPSIDE_DOWN_PROPERTY = new ModelProperty<>();
    private static final BiPredicate<RobitModelKey, RobitModelKey> DATA_EQUALITY_CHECK = Objects::equals;

    public RobitBakedModel(BakedModel original) {
        super(original, RobitItemOverrideList::new);
    }

    @Override
    public List<BakedQuad> createQuads(QuadsKey<RobitModelKey> key) {
        List<BakedQuad> quads = key.getQuads();
        RobitModelKey data = key.getData();
        if (RobitSpriteUploader.UPLOADER != null) {
            ResourceLocation selectedTexture = data.texture();
            //Only replace missing textures (which should in general be #robit in the actual json without a mapping to it)
            //TODO: This technically doesn't behave quite right for textures that are not replaced given the sprites on the
            // model likely are on a different atlas than the robit textures, so the render type will be wrong
            QuadTransformation transformation = QuadTransformation.texture(RobitSpriteUploader.UPLOADER.getSprite(selectedTexture));
            transformation = TextureFilteredTransformation.of(transformation, rl -> rl.getPath().equals("missingno"));
            quads = QuadUtils.transformBakedQuads(quads, transformation);
        }
        if (data.tinted()) {
            //Everything but the face uses tint index 0, which the item color handler turns into the tint of the robit
            List<BakedQuad> tintedQuads = new ArrayList<>(quads.size());
            for (BakedQuad quad : quads) {
                if (RenderRobit.isFace(quad)) {
                    tintedQuads.add(quad);
                } else {
                    tintedQuads.add(new BakedQuad(quad.getVertices(), 0, quad.getDirection(), quad.getSprite(), quad.isShade(), quad.hasAmbientOcclusion()));
                }
            }
            quads = tintedQuads;
        }
        if (data.upsideDown()) {
            //Same as the entity: rotated half a turn
            quads = QuadUtils.transformBakedQuads(quads, QuadTransformation.rotate(0, 0, 180));
        }
        return quads;
    }

    @Nullable
    @Override
    public QuadsKey<RobitModelKey> createKey(QuadsKey<RobitModelKey> key, ModelData data) {
        ResourceLocation skinTexture = data.get(EntityRobit.SKIN_TEXTURE_PROPERTY);
        if (skinTexture == null) {
            return null;
        }
        RobitModelKey modelKey = new RobitModelKey(skinTexture, Boolean.TRUE.equals(data.get(EntityRobit.TINTED_PROPERTY)), Boolean.TRUE.equals(data.get(UPSIDE_DOWN_PROPERTY)));
        return key.data(modelKey, modelKey.hashCode(), DATA_EQUALITY_CHECK);
    }

    @Override
    protected RobitBakedModel wrapModel(BakedModel model) {
        return new RobitBakedModel(model);
    }

    /**
     * @return The name of the robit the item was made from (without formatting and in lower case), or {@code null} if it has none.
     */
    @Nullable
    public static String getLowerName(ItemStack stack) {
        Component name = stack.get(MekanismDataComponents.ROBIT_NAME);
        return name == null ? null : ChatFormatting.stripFormatting(name.getString()).toLowerCase(Locale.ROOT);
    }

    /**
     * @return {@code true} if the body of the robit item is colored, either by its tint or because it is named "jeb_".
     */
    public static boolean isTinted(ItemStack stack) {
        return stack.getOrDefault(MekanismDataComponents.ROBIT_TINT_ENABLED, false) || "jeb_".equals(getLowerName(stack));
    }

    /**
     * @return {@code true} if the robit item is named "Dinnerbone" or "Grumm", which makes the robit upside down.
     */
    public static boolean isUpsideDown(ItemStack stack) {
        String lowerName = getLowerName(stack);
        return "dinnerbone".equals(lowerName) || "grumm".equals(lowerName);
    }

    /**
     * Same model (for the transforms of the item), but drawn by {@link mekanism.client.render.item.block.RenderRobitItem}.
     */
    private static class CustomRendererModel extends BakedModelWrapper<BakedModel> {

        CustomRendererModel(BakedModel originalModel) {
            super(originalModel);
        }

        @Override
        public boolean isCustomRenderer() {
            return true;
        }
    }

    private static class RobitItemOverrideList extends ExtendedItemOverrides {

        RobitItemOverrideList(ItemOverrides original) {
            super(original);
        }

        @Nullable
        @Override
        public BakedModel resolve(BakedModel model, ItemStack stack, @Nullable ClientLevel world, @Nullable LivingEntity entity, int seed) {
            if (!stack.isEmpty() && stack.getItem() instanceof ItemRobit) {
                RegistryAccess registryAccess;
                if (world != null) {
                    registryAccess = world.registryAccess();
                } else if (entity != null) {
                    registryAccess = entity.level().registryAccess();
                } else {
                    ClientLevel level = Minecraft.getInstance().level;
                    if (level == null) {
                        //Failed to lookup the skin so don't do any overrides
                        return original.resolve(model, stack, null, null, seed);
                    }
                    registryAccess = level.registryAccess();
                }
                ResourceKey<RobitSkin> skinKey = stack.getOrDefault(MekanismDataComponents.ROBIT_SKIN, MekanismRobitSkins.BASE);
                String lowerName = getLowerName(stack);
                if (lowerName != null) {
                    //A robit named after one of the character skins takes that skin completely (same as the entity)
                    for (ResourceKey<RobitSkin> characterSkin : MekanismRobitSkins.CHARACTER_SKINS.keySet()) {
                        if (characterSkin.location().getPath().equals(lowerName)) {
                            skinKey = characterSkin;
                            break;
                        }
                    }
                }
                SkinLookup skinLookup = MekanismRobitSkins.lookup(registryAccess, skinKey);
                RobitSkin skin = skinLookup.skin();
                if (skin.customModel() != null) {
                    //If the skin has a custom model look it up and if it isn't the model we are currently resolving for
                    // (to avoid stack overflow and recursion), then lookup the overrides of that model
                    BakedModel customModel = MekanismModelCache.INSTANCE.getRobitSkin(skinLookup);
                    if (customModel != null && customModel != model) {
                        return customModel.getOverrides().resolve(customModel, stack, world, entity, seed);
                    }
                }
                List<ResourceLocation> textures = skin.textures();
                if (!textures.isEmpty()) {
                    //Assuming the skin actually has textures (it should), grab the first texture as the model data
                    ModelData modelData = ModelData.builder()
                          .with(EntityRobit.SKIN_TEXTURE_PROPERTY, textures.getFirst())
                          .with(EntityRobit.TINTED_PROPERTY, isTinted(stack))
                          .with(UPSIDE_DOWN_PROPERTY, isUpsideDown(stack))
                          .build();
                    if (RenderRobit.needsItemRenderer(stack)) {
                        //The eyes with their own color and the skin of a premium account are drawn by the item renderer
                        return new CustomRendererModel(model);
                    }
                    return wrap(model, stack, world, entity, seed, modelData, RobitModelDataBakedModel::new);
                }
            }
            return original.resolve(model, stack, world, entity, seed);
        }
    }
}
