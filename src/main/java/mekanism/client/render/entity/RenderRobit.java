package mekanism.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import mekanism.api.robit.RobitSkin;
import mekanism.client.RobitSpriteUploader;
import mekanism.client.model.MekanismModelCache;
import mekanism.client.render.MekanismRenderer;
import mekanism.client.render.lib.QuadTransformation;
import mekanism.client.render.lib.QuadUtils;
import mekanism.client.render.lib.Vertex;
import mekanism.common.Mekanism;
import mekanism.common.entity.EntityRobit;
import mekanism.common.registries.MekanismRobitSkins;
import mekanism.common.registries.MekanismRobitSkins.SkinLookup;
import net.minecraft.ChatFormatting;
import net.minecraft.core.RegistryAccess;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import org.joml.Vector3fc;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class RenderRobit extends MobRenderer<EntityRobit, RenderRobit.RobitRenderState, RenderRobit.EmptyRobitModel> {

    /**
     * Plain white texture used for the eyes with a color of their own. The eye of a skin is a bright green pixel, and multiplying green by another color gives almost
     * black, so the eyes are drawn with this texture to show the chosen color as it is.
     */
    private static final RenderType EYE_RENDER_TYPE = RenderTypes.entityCutout(Mekanism.rl("textures/entity/robit_eye.png"));

    public RenderRobit(EntityRendererProvider.Context context) {
        super(context, new EmptyRobitModel(), 0.5F);
    }

    @NotNull
    @Override
    public RobitRenderState createRenderState() {
        return new RobitRenderState();
    }

    @Override
    public void extractRenderState(@NotNull EntityRobit robit, @NotNull RobitRenderState state, float partialTick) {
        super.extractRenderState(robit, state, partialTick);
        state.skin = MekanismRobitSkins.lookup(robit.level().registryAccess(), robit.getSkin());
        state.textureIndex = robit.getModelData().get(EntityRobit.SKIN_TEXTURE_PROPERTY);
        state.tintColor = -1;
        state.eyeTintColor = robit.isEyeTinted() ? ARGB.opaque(robit.getEyeTintColor()) : -1;
        state.playerTexture = null;
        //Easter eggs based on the name of the robit (ignoring capitalization)
        String name = robit.hasCustomName() ? ChatFormatting.stripFormatting(robit.getName().getString()) : null;
        if (name != null) {
            String lowerName = name.toLowerCase(Locale.ROOT);
            ResourceKey<RobitSkin> nameSkin = null;
            for (ResourceKey<RobitSkin> key : MekanismRobitSkins.CHARACTER_SKINS.keySet()) {
                if (key.identifier().getPath().equals(lowerName)) {
                    nameSkin = key;
                    break;
                }
            }
            if (nameSkin != null && nameSkin != robit.getSkin()) {
                //Take that skin completely, keeping the same frame of the animation as the skin that is currently selected
                List<Identifier> currentTextures = state.skin.skin().textures();
                SkinLookup override = MekanismRobitSkins.lookup(robit.level().registryAccess(), nameSkin);
                List<Identifier> textures = override.skin().textures();
                int index = Math.max(0, currentTextures.indexOf(state.textureIndex));
                state.skin = override;
                state.textureIndex = textures.get(Math.min(index, textures.size() - 1));
            }
            boolean specialName = lowerName.equals("dinnerbone") || lowerName.equals("grumm") || lowerName.equals("jeb_");
            if (nameSkin == null && !specialName) {
                //No built in skin has that name, if it is the name of a premium account the robit takes the skin of that player
                List<Identifier> playerTextures = RobitPlayerSkins.get(name);
                if (playerTextures != null) {
                    int index = Math.max(0, state.skin.skin().textures().indexOf(state.textureIndex));
                    state.playerTexture = playerTextures.get(Math.min(index, playerTextures.size() - 1));
                }
            }
            if (lowerName.equals("dinnerbone") || lowerName.equals("grumm")) {
                //Vanilla only checks the exact capitalization, but the name should work however it was typed
                state.isUpsideDown = true;
            }
            if (lowerName.equals("jeb_")) {
                //Same rainbow as jeb_ sheep, but with a smooth blend between the colors
                state.tintColor = ARGB.opaque(Mth.hsvToRgb(((state.ageInTicks + robit.getId() * 7) / 100F) % 1F, 1, 1));
                return;
            }
        }
        if (robit.isTinted()) {
            state.tintColor = ARGB.opaque(robit.getTintColor());
        }
    }

    @Override
    public void submit(@NotNull RobitRenderState state, @NotNull PoseStack matrix, @NotNull SubmitNodeCollector collector, @NotNull CameraRenderState camera) {
        super.submit(state, matrix, collector, camera);
        SkinLookup skin = state.skin;
        if (skin == null || state.isInvisible) {
            return;
        }
        matrix.pushPose();
        matrix.mulPose(Axis.YP.rotationDegrees(180 - state.bodyRot));
        if (state.isUpsideDown) {
            matrix.translate(0, state.boundingBoxHeight + 0.1F, 0);
            matrix.mulPose(Axis.ZP.rotationDegrees(180));
        }
        matrix.scale(-1, -1, 1);
        matrix.translate(0, -1.501, 0);
        matrix.mulPose(Axis.XP.rotationDegrees(180));
        matrix.translate(-0.5, -1.5, -0.5);
        int overlay = getOverlayCoords(state, 0);
        Identifier texture = state.textureIndex;
        Identifier playerTexture = state.playerTexture;
        if (playerTexture != null) {
            collector.submitCustomGeometry(matrix, RenderTypes.entityCutout(playerTexture),
                  (pose, buffer) -> renderPlayerSkin(skin, pose, buffer, state.lightCoords, overlay, state.tintColor, state.eyeTintColor));
        } else {
            collector.submitCustomGeometry(matrix, RobitSpriteUploader.RENDER_TYPE,
                  (pose, buffer) -> renderSkin(skin, texture, pose, buffer, state.lightCoords, overlay, state.tintColor, state.eyeTintColor));
        }
        if (state.eyeTintColor != -1) {
            //The eyes with a color of their own are drawn apart, with a white texture so the color is shown as it is
            collector.submitCustomGeometry(matrix, EYE_RENDER_TYPE,
                  (pose, buffer) -> renderEyes(skin, pose, buffer, state.lightCoords, overlay, state.eyeTintColor));
        }
        matrix.popPose();
    }

    /**
     * Creates a render state for drawing the robit with a specific skin inside a gui.
     */
    public static RobitRenderState createGuiState(EntityRobit robit, SkinLookup skin, Identifier texture) {
        RobitRenderState state = new RobitRenderState();
        state.entityType = robit.getType();
        state.lightCoords = LightCoordsUtil.FULL_BRIGHT;
        state.skin = skin;
        state.textureIndex = texture;
        return state;
    }

    /**
     * @param textureIndex Index of the skin texture to use, ignored if the skin does not have that many textures.
     */
    public static void renderSkin(SkinLookup skinLookup, int textureIndex, PoseStack.Pose pose, MultiBufferSource renderer, int light, int overlay, int color, int eyeColor) {
        RobitSkin skin = skinLookup.skin();
        if (!skin.textures().isEmpty()) {
            renderSkin(skinLookup, skin.textures().get(textureIndex < skin.textures().size() ? textureIndex : 0), pose,
                  renderer.getBuffer(RobitSpriteUploader.RENDER_TYPE), light, overlay, color, eyeColor);
            if (eyeColor != -1) {
                renderEyes(skinLookup, pose, renderer.getBuffer(EYE_RENDER_TYPE), light, overlay, eyeColor);
            }
        }
    }

    /**
     * Draws only the eyes of the robit with a color of their own, on a white texture so that the color is not multiplied with the green of the skin.
     */
    private static void renderEyes(SkinLookup skinLookup, PoseStack.Pose pose, VertexConsumer buffer, int light, int overlay, int eyeColor) {
        List<BakedQuad> eyes = MekanismModelCache.INSTANCE.getRobitSkin(skinLookup).stream()
              .filter(RenderRobit::isEye)
              .toList();
        MekanismRenderer.putQuads(buffer, pose, eyes, light, overlay, eyeColor);
    }

    /**
     * Draws the robit of an item. If its name is the name of a built in skin or of a premium account the robit takes that skin, like the robit entity does.
     */
    public static void renderSkinNamed(RegistryAccess access, SkinLookup skinLookup, @Nullable String name, PoseStack.Pose pose, MultiBufferSource renderer, int light, int overlay,
          int color, int eyeColor) {
        if (name != null) {
            String lowerName = name.toLowerCase(Locale.ROOT);
            boolean builtIn = false;
            for (ResourceKey<RobitSkin> key : MekanismRobitSkins.CHARACTER_SKINS.keySet()) {
                if (key.identifier().getPath().equals(lowerName)) {
                    skinLookup = MekanismRobitSkins.lookup(access, key);
                    builtIn = true;
                    break;
                }
            }
            boolean specialName = lowerName.equals("dinnerbone") || lowerName.equals("grumm") || lowerName.equals("jeb_");
            if (builtIn || specialName) {
                renderSkin(skinLookup, 0, pose, renderer, light, overlay, color, eyeColor);
                return;
            }
            List<Identifier> playerTextures = RobitPlayerSkins.get(name);
            if (playerTextures != null) {
                renderPlayerSkin(skinLookup, pose, renderer.getBuffer(RenderTypes.entityCutout(playerTextures.getFirst())), light, overlay, color, eyeColor);
                if (eyeColor != -1) {
                    renderEyes(skinLookup, pose, renderer.getBuffer(EYE_RENDER_TYPE), light, overlay, eyeColor);
                }
                return;
            }
        }
        renderSkin(skinLookup, 0, pose, renderer, light, overlay, color, eyeColor);
    }

    private static void renderSkin(SkinLookup skinLookup, @Nullable Identifier texture, PoseStack.Pose pose, VertexConsumer buffer, int light, int overlay, int color, int eyeColor) {
        if (texture == null) {
            if (skinLookup.skin().textures().isEmpty()) {
                return;
            }
            texture = skinLookup.skin().textures().getFirst();
        }
        TextureAtlasSprite sprite = RobitSpriteUploader.UPLOADER.getSprite(texture);
        List<BakedQuad> quads = MekanismModelCache.INSTANCE.getRobitSkin(skinLookup).stream()
              .map(quad -> retexture(quad, sprite))
              .toList();
        putTinted(quads, buffer, pose, light, overlay, color, eyeColor);
    }

    /**
     * Draws the robit with a texture of its own (the model uses the whole texture) instead of one of the sprites of the atlas.
     */
    private static void renderPlayerSkin(SkinLookup skinLookup, PoseStack.Pose pose, VertexConsumer buffer, int light, int overlay, int color, int eyeColor) {
        List<BakedQuad> quads = MekanismModelCache.INSTANCE.getRobitSkin(skinLookup).stream()
              .map(RenderRobit::retextureToWholeTexture)
              .toList();
        putTinted(quads, buffer, pose, light, overlay, color, eyeColor);
    }

    private static BakedQuad retextureToWholeTexture(BakedQuad quad) {
        TextureAtlasSprite missing = quad.materialInfo().sprite();
        if (!missing.contents().name().getPath().equals("missingno")) {
            return quad;
        }
        float u0 = missing.getU0(), u1 = missing.getU1(), v0 = missing.getV0(), v1 = missing.getV1();
        QuadTransformation transformation = changed -> {
            for (Vertex vertex : changed.getVertices()) {
                vertex.texRaw((vertex.getTexU() - u0) / (u1 - u0), (vertex.getTexV() - v0) / (v1 - v0));
            }
            return true;
        };
        return QuadUtils.transformBakedQuads(List.of(quad), transformation).getFirst();
    }

    private static void putTinted(List<BakedQuad> quads, VertexConsumer buffer, PoseStack.Pose pose, int light, int overlay, int color, int eyeColor) {
        if (color == -1 && eyeColor == -1) {
            MekanismRenderer.putQuads(buffer, pose, quads, light, overlay, -1);
            return;
        }
        //When tinted the whole skin takes the color (including its white parts), except for the face, which keeps the face of the skin.
        // The eyes with a color of their own are not drawn here, they are drawn apart by renderEyes
        List<BakedQuad> face = new ArrayList<>();
        List<BakedQuad> rest = new ArrayList<>();
        for (BakedQuad quad : quads) {
            if (eyeColor != -1 && isEye(quad)) {
                continue;
            } else if (color != -1 && !isFace(quad)) {
                rest.add(quad);
            } else {
                face.add(quad);
            }
        }
        MekanismRenderer.putQuads(buffer, pose, rest, light, overlay, color);
        MekanismRenderer.putQuads(buffer, pose, face, light, overlay, -1);
    }

    /**
     * The eyes are the two small squares in front of the face.
     */
    private static boolean isEye(BakedQuad quad) {
        if (quad.direction() != Direction.SOUTH) {
            return false;
        }
        boolean left = true;
        boolean right = true;
        for (int i = 0; i < BakedQuad.VERTEX_COUNT; i++) {
            Vector3fc position = quad.position(i);
            if (position.z() < 11.005F / 16 || position.y() < 7.99F / 16 || position.y() > 9.01F / 16) {
                return false;
            }
            left &= position.x() >= 5.49F / 16 && position.x() <= 6.51F / 16;
            right &= position.x() >= 9.49F / 16 && position.x() <= 10.51F / 16;
        }
        return left || right;
    }

    /**
     * The face is the front of the head of the robit and its eyes.
     */
    private static boolean isFace(BakedQuad quad) {
        if (quad.direction() != Direction.SOUTH) {
            return false;
        }
        for (int i = 0; i < BakedQuad.VERTEX_COUNT; i++) {
            Vector3fc position = quad.position(i);
            if (position.z() < 10F / 16 || position.y() < 6.99F / 16 || position.y() > 10.01F / 16 || position.x() < 4.49F / 16 || position.x() > 11.51F / 16) {
                return false;
            }
        }
        return true;
    }

    private static BakedQuad retexture(BakedQuad quad, TextureAtlasSprite sprite) {
        //Only replace missing textures (which should in general be #robit in the actual json without a mapping to it)
        if (!quad.materialInfo().sprite().contents().name().getPath().equals("missingno")) {
            return quad;
        }
        QuadTransformation transformation = QuadTransformation.texture(sprite);
        return QuadUtils.transformBakedQuads(List.of(quad), transformation).getFirst();
    }

    @NotNull
    @Override
    public Identifier getTextureLocation(@NotNull RobitRenderState state) {
        return RobitSpriteUploader.ATLAS_LOCATION;
    }

    public static class RobitRenderState extends LivingEntityRenderState {

        @Nullable
        private SkinLookup skin;
        @Nullable
        private Identifier textureIndex;
        /**
         * Color (as an argb value) the robit is tinted with, or -1 if it is not tinted.
         */
        private int tintColor = -1;
        /**
         * Color (as an argb value) of the eyes of the robit, or -1 if the eyes do not have a tint of their own.
         */
        private int eyeTintColor = -1;
        /**
         * Texture made from the skin of a premium account, if the robit is named after one.
         */
        @Nullable
        private Identifier playerTexture;
    }

    /**
     * Model without any parts, the robit is drawn from its block style quads.
     */
    public static class EmptyRobitModel extends EntityModel<RobitRenderState> {

        private EmptyRobitModel() {
            super(new ModelPart(List.of(), Map.of()));
        }
    }
}
