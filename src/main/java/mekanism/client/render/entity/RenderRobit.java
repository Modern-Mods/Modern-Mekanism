package mekanism.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import mekanism.api.robit.RobitSkin;
import mekanism.client.RobitSpriteUploader;
import mekanism.client.model.MekanismModelCache;
import mekanism.client.render.MekanismRenderer;
import mekanism.client.render.entity.RenderRobit.RobitModelWrapper;
import mekanism.client.render.lib.QuadUtils;
import mekanism.client.render.lib.Vertex;
import mekanism.common.Mekanism;
import mekanism.common.entity.EntityRobit;
import mekanism.common.registries.MekanismRobitSkins;
import mekanism.common.registries.MekanismRobitSkins.SkinLookup;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import mekanism.common.registries.MekanismDataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class RenderRobit extends MobRenderer<EntityRobit, RobitModelWrapper> {

    /**
     * Plain white texture used for the eyes with a color of their own. The eye of a skin is a bright green pixel, and multiplying green by another color gives almost
     * black, so the eyes are drawn with this texture to show the chosen color as it is.
     */
    private static final RenderType EYE_RENDER_TYPE = RenderType.entityCutout(Mekanism.rl("textures/entity/robit_eye.png"));

    public RenderRobit(EntityRendererProvider.Context context) {
        super(context, new RobitModelWrapper(), 0.5F);
    }

    @Override
    public void render(@NotNull EntityRobit robit, float entityYaw, float partialTicks, @NotNull PoseStack matrix, @NotNull MultiBufferSource buffer, int light) {
        model.buffers = buffer;
        super.render(robit, entityYaw, partialTicks, matrix, buffer, light);
        model.buffers = null;
    }

    @Override
    protected void setupRotations(@NotNull EntityRobit robit, @NotNull PoseStack matrix, float bob, float yBodyRot, float partialTick, float scale) {
        super.setupRotations(robit, matrix, bob, yBodyRot, partialTick, scale);
        if (robit.deathTime <= 0 && !isEntityUpsideDown(robit)) {
            String lowerName = getLowerName(robit.hasCustomName() ? robit.getName().getString() : null);
            if ("dinnerbone".equals(lowerName) || "grumm".equals(lowerName)) {
                //Vanilla only checks the exact capitalization, but the name should work however it was typed
                matrix.translate(0.0F, (robit.getBbHeight() + 0.1F) / scale, 0.0F);
                matrix.mulPose(Axis.ZP.rotationDegrees(180.0F));
            }
        }
    }

    @NotNull
    @Override
    public ResourceLocation getTextureLocation(@NotNull EntityRobit robit) {
        ResourceLocation playerTexture = resolve(robit).playerTexture();
        return playerTexture == null ? RobitSpriteUploader.ATLAS_LOCATION : playerTexture;
    }

    @Nullable
    private static String getLowerName(@Nullable String name) {
        return name == null ? null : ChatFormatting.stripFormatting(name).toLowerCase(Locale.ROOT);
    }

    @Nullable
    private static ResourceKey<RobitSkin> findCharacterSkin(@Nullable String lowerName) {
        if (lowerName != null) {
            for (ResourceKey<RobitSkin> key : MekanismRobitSkins.CHARACTER_SKINS.keySet()) {
                if (key.location().getPath().equals(lowerName)) {
                    return key;
                }
            }
        }
        return null;
    }

    private static boolean isSpecialName(@Nullable String lowerName) {
        return "dinnerbone".equals(lowerName) || "grumm".equals(lowerName) || "jeb_".equals(lowerName);
    }

    /**
     * Everything that decides how a robit looks like: skin, texture, tints and (if it is named after a premium account) the texture of that account.
     *
     * @param tint    Color (rgb) the robit is tinted with, or -1 if it is not tinted.
     * @param eyeTint Color (rgb) of the eyes of the robit, or -1 if the eyes do not have a tint of their own.
     */
    private record RobitLook(SkinLookup skin, ResourceLocation texture, @Nullable ResourceLocation playerTexture, int tint, int eyeTint) {
    }

    private static RobitLook resolve(EntityRobit robit) {
        SkinLookup skin = MekanismRobitSkins.lookup(robit.level().registryAccess(), robit.getSkin());
        ResourceLocation texture = robit.getModelData().get(EntityRobit.SKIN_TEXTURE_PROPERTY);
        if (texture == null) {
            texture = skin.skin().textures().isEmpty() ? RobitSpriteUploader.ATLAS_LOCATION : skin.skin().textures().getFirst();
        }
        ResourceLocation playerTexture = null;
        int tint = -1;
        int eyeTint = robit.isEyeTinted() ? robit.getEyeTintColor() : -1;
        //Easter eggs based on the name of the robit (ignoring capitalization)
        String name = robit.hasCustomName() ? ChatFormatting.stripFormatting(robit.getName().getString()) : null;
        String lowerName = getLowerName(name);
        if (lowerName != null) {
            ResourceKey<RobitSkin> nameSkin = findCharacterSkin(lowerName);
            if (nameSkin != null && nameSkin != robit.getSkin()) {
                //Take that skin completely, keeping the same frame of the animation as the skin that is currently selected
                List<ResourceLocation> currentTextures = skin.skin().textures();
                SkinLookup override = MekanismRobitSkins.lookup(robit.level().registryAccess(), nameSkin);
                List<ResourceLocation> textures = override.skin().textures();
                if (!textures.isEmpty()) {
                    int index = Math.max(0, currentTextures.indexOf(texture));
                    skin = override;
                    texture = textures.get(Math.min(index, textures.size() - 1));
                }
            }
            if (nameSkin == null && !isSpecialName(lowerName)) {
                //No built in skin has that name, if it is the name of a premium account the robit takes the skin of that player
                List<ResourceLocation> playerTextures = RobitPlayerSkins.get(name);
                if (playerTextures != null && !playerTextures.isEmpty()) {
                    int index = Math.max(0, skin.skin().textures().indexOf(texture));
                    playerTexture = playerTextures.get(Math.min(index, playerTextures.size() - 1));
                }
            }
            if ("jeb_".equals(lowerName)) {
                //Same rainbow as jeb_ sheep, but with a smooth blend between the colors
                tint = Mth.hsvToRgb(((Util.getMillis() / 50F + robit.getId() * 7) / 100F) % 1F, 1, 1);
                return new RobitLook(skin, texture, playerTexture, tint, eyeTint);
            }
        }
        if (robit.isTinted()) {
            tint = robit.getTintColor();
        }
        return new RobitLook(skin, texture, playerTexture, tint, eyeTint);
    }

    public static class RobitModelWrapper extends EntityModel<EntityRobit> {

        @Nullable
        private EntityRobit robit;
        @Nullable
        private MultiBufferSource buffers;

        RobitModelWrapper() {
        }

        @Override
        public void setupAnim(@NotNull EntityRobit robit, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            this.robit = robit;
        }

        @Override
        public void renderToBuffer(@NotNull PoseStack matrix, @NotNull VertexConsumer builder, int light, int overlayLight, int color) {
            if (robit == null) {
                //Setup didn't happen right
                return;
            }
            EntityRobit robit = this.robit;
            //Clear current robit after rendering it
            this.robit = null;
            RobitLook look = resolve(robit);
            SkinLookup skinLookup = look.skin();
            BakedModel model = MekanismModelCache.INSTANCE.getRobitSkin(skinLookup);
            if (model == null) {
                //No model means we can't render (this shouldn't happen as we try to fall back to the default skin)
                Mekanism.logger.warn("Robit with skin: {} does not have a model. If this happened during a resource reload this can be ignored.", skinLookup.location());
                return;
            }
            ModelData modelData = look.playerTexture() == null ? ModelData.of(EntityRobit.SKIN_TEXTURE_PROPERTY, look.texture()) : ModelData.EMPTY;
            List<BakedQuad> quads = model.getQuads(null, null, robit.level().random, modelData, null);
            if (look.playerTexture() != null) {
                quads = remapToWholeTexture(quads);
            }
            matrix.pushPose();
            matrix.mulPose(Axis.XP.rotationDegrees(180));
            matrix.translate(-0.5, -1.5, -0.5);
            PoseStack.Pose last = matrix.last();
            drawQuads(last, quads, builder, buffers, light, overlayLight, color, look.tint(), look.eyeTint());
            matrix.popPose();
        }
    }

    /**
     * Makes the quads that use the missing texture use the whole texture instead (the texture of a premium account is its own texture, not part of an atlas).
     */
    private static List<BakedQuad> remapToWholeTexture(List<BakedQuad> quads) {
        List<BakedQuad> result = new ArrayList<>(quads.size());
        for (BakedQuad quad : quads) {
            TextureAtlasSprite missing = quad.getSprite();
            if (missing.contents().name().getPath().equals("missingno")) {
                float u0 = missing.getU0(), u1 = missing.getU1(), v0 = missing.getV0(), v1 = missing.getV1();
                result.add(QuadUtils.transformBakedQuads(List.of(quad), changed -> {
                    for (Vertex vertex : changed.getVertices()) {
                        vertex.texRaw((vertex.getTexU() - u0) / (u1 - u0), (vertex.getTexV() - v0) / (v1 - v0));
                    }
                    return true;
                }).getFirst());
            } else {
                result.add(quad);
            }
        }
        return result;
    }

    private static void drawQuads(PoseStack.Pose last, List<BakedQuad> quads, VertexConsumer builder, @Nullable MultiBufferSource buffers, int light, int overlayLight,
          int color, int tint, int eyeTint) {
        float alpha = MekanismRenderer.getAlpha(color);
        float red = MekanismRenderer.getRed(color);
        float green = MekanismRenderer.getGreen(color);
        float blue = MekanismRenderer.getBlue(color);
        boolean tinted = tint != -1;
        boolean eyeTinted = eyeTint != -1;
        float tintRed = tinted ? red * MekanismRenderer.getRed(tint) : red;
        float tintGreen = tinted ? green * MekanismRenderer.getGreen(tint) : green;
        float tintBlue = tinted ? blue * MekanismRenderer.getBlue(tint) : blue;
        List<BakedQuad> eyes = eyeTinted ? new ArrayList<>() : List.of();
        for (BakedQuad quad : quads) {
            if (eyeTinted && isEye(quad)) {
                //The eyes with a color of their own are drawn apart
                eyes.add(quad);
            } else if (tinted && !isFace(quad)) {
                //When tinted the whole skin takes the color (including its white parts), except for the face, which keeps the face of the skin
                builder.putBulkData(last, quad, tintRed, tintGreen, tintBlue, alpha, light, overlayLight, false);
            } else {
                builder.putBulkData(last, quad, red, green, blue, alpha, light, overlayLight, false);
            }
        }
        if (!eyes.isEmpty() && buffers != null) {
            //Drawn with a white texture so the color is shown as it is instead of being multiplied with the green of the skin
            VertexConsumer eyeBuilder = buffers.getBuffer(EYE_RENDER_TYPE);
            float eyeRed = MekanismRenderer.getRed(eyeTint);
            float eyeGreen = MekanismRenderer.getGreen(eyeTint);
            float eyeBlue = MekanismRenderer.getBlue(eyeTint);
            for (BakedQuad quad : eyes) {
                eyeBuilder.putBulkData(last, quad, eyeRed, eyeGreen, eyeBlue, alpha, light, overlayLight, false);
            }
        }
    }

    @Nullable
    private static String getItemName(ItemStack stack) {
        Component name = stack.get(MekanismDataComponents.ROBIT_NAME);
        return name == null ? null : ChatFormatting.stripFormatting(name.getString());
    }

    /**
     * @return The textures of the premium account that gives its name to the robit item, or {@code null} if it is not named like one (or its skin is not downloaded yet).
     */
    @Nullable
    private static List<ResourceLocation> getItemPlayerTextures(ItemStack stack) {
        String name = getItemName(stack);
        String lowerName = getLowerName(name);
        if (lowerName == null || findCharacterSkin(lowerName) != null || isSpecialName(lowerName)) {
            return null;
        }
        List<ResourceLocation> textures = RobitPlayerSkins.get(name);
        return textures == null || textures.isEmpty() ? null : textures;
    }

    /**
     * @return {@code true} if the robit item has to be drawn by {@link #renderItem} instead of by its baked model: the eyes with a color of their own, and the skin of a
     * premium account, can't be shown by the baked quads.
     */
    public static boolean needsItemRenderer(ItemStack stack) {
        return stack.getOrDefault(MekanismDataComponents.ROBIT_EYE_TINT_ENABLED, false) || getItemPlayerTextures(stack) != null;
    }

    /**
     * Draws the robit item the same way the entity is drawn. The pose is the one of the baked model (origin in the corner of the block).
     */
    public static void renderItem(ItemStack stack, PoseStack matrix, MultiBufferSource buffers, int light, int overlayLight) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        RegistryAccess registryAccess = level.registryAccess();
        ResourceKey<RobitSkin> skinKey = stack.getOrDefault(MekanismDataComponents.ROBIT_SKIN, MekanismRobitSkins.BASE);
        String lowerName = getLowerName(getItemName(stack));
        ResourceKey<RobitSkin> nameSkin = findCharacterSkin(lowerName);
        if (nameSkin != null) {
            skinKey = nameSkin;
        }
        SkinLookup skin = MekanismRobitSkins.lookup(registryAccess, skinKey);
        BakedModel model = MekanismModelCache.INSTANCE.getRobitSkin(skin);
        if (model == null) {
            return;
        }
        List<ResourceLocation> textures = skin.skin().textures();
        ResourceLocation texture = textures.isEmpty() ? RobitSpriteUploader.ATLAS_LOCATION : textures.getFirst();
        List<ResourceLocation> playerTextures = getItemPlayerTextures(stack);
        ResourceLocation playerTexture = playerTextures == null ? null : playerTextures.getFirst();
        int tint = -1;
        if ("jeb_".equals(lowerName)) {
            tint = Mth.hsvToRgb((Util.getMillis() / 50F / 100F) % 1F, 1, 1);
        } else if (stack.getOrDefault(MekanismDataComponents.ROBIT_TINT_ENABLED, false)) {
            tint = stack.getOrDefault(MekanismDataComponents.ROBIT_TINT_COLOR, 0xFFFFFF);
        }
        int eyeTint = stack.getOrDefault(MekanismDataComponents.ROBIT_EYE_TINT_ENABLED, false) ? stack.getOrDefault(MekanismDataComponents.ROBIT_EYE_TINT_COLOR, 0xFFFFFF) : -1;
        ModelData modelData = playerTexture == null ? ModelData.of(EntityRobit.SKIN_TEXTURE_PROPERTY, texture) : ModelData.EMPTY;
        List<BakedQuad> quads = model.getQuads(null, null, level.random, modelData, null);
        if (playerTexture != null) {
            quads = remapToWholeTexture(quads);
        }
        matrix.pushPose();
        if ("dinnerbone".equals(lowerName) || "grumm".equals(lowerName)) {
            matrix.translate(0.5, 0.5, 0.5);
            matrix.mulPose(Axis.ZP.rotationDegrees(180));
            matrix.translate(-0.5, -0.5, -0.5);
        }
        VertexConsumer builder = buffers.getBuffer(RenderType.entityCutoutNoCull(playerTexture == null ? RobitSpriteUploader.ATLAS_LOCATION : playerTexture));
        drawQuads(matrix.last(), quads, builder, buffers, light, overlayLight, -1, tint, eyeTint);
        matrix.popPose();
    }

    private static float x(BakedQuad quad, int vertex) {
        return Float.intBitsToFloat(quad.getVertices()[vertex * 8]);
    }

    private static float y(BakedQuad quad, int vertex) {
        return Float.intBitsToFloat(quad.getVertices()[vertex * 8 + 1]);
    }

    private static float z(BakedQuad quad, int vertex) {
        return Float.intBitsToFloat(quad.getVertices()[vertex * 8 + 2]);
    }

    /**
     * The eyes are the two small squares in front of the face.
     */
    private static boolean isEye(BakedQuad quad) {
        if (quad.getDirection() != Direction.SOUTH) {
            return false;
        }
        boolean left = true;
        boolean right = true;
        for (int i = 0; i < 4; i++) {
            if (z(quad, i) < 11.005F / 16 || y(quad, i) < 7.99F / 16 || y(quad, i) > 9.01F / 16) {
                return false;
            }
            left &= x(quad, i) >= 5.49F / 16 && x(quad, i) <= 6.51F / 16;
            right &= x(quad, i) >= 9.49F / 16 && x(quad, i) <= 10.51F / 16;
        }
        return left || right;
    }

    /**
     * The face is the front of the head of the robit and its eyes.
     */
    public static boolean isFace(BakedQuad quad) {
        if (quad.getDirection() != Direction.SOUTH) {
            return false;
        }
        for (int i = 0; i < 4; i++) {
            if (z(quad, i) < 10F / 16 || y(quad, i) < 6.99F / 16 || y(quad, i) > 10.01F / 16 || x(quad, i) < 4.49F / 16 || x(quad, i) > 11.51F / 16) {
                return false;
            }
        }
        return true;
    }
}
