package mekanism.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.List;
import java.util.Map;
import mekanism.api.robit.RobitSkin;
import mekanism.client.RobitSpriteUploader;
import mekanism.client.model.MekanismModelCache;
import mekanism.client.render.MekanismRenderer;
import mekanism.client.render.lib.QuadTransformation;
import mekanism.client.render.lib.QuadUtils;
import mekanism.common.entity.EntityRobit;
import mekanism.common.registries.MekanismRobitSkins;
import mekanism.common.registries.MekanismRobitSkins.SkinLookup;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class RenderRobit extends MobRenderer<EntityRobit, RenderRobit.RobitRenderState, RenderRobit.EmptyRobitModel> {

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
        matrix.scale(-1, -1, 1);
        matrix.translate(0, -1.501, 0);
        matrix.mulPose(Axis.XP.rotationDegrees(180));
        matrix.translate(-0.5, -1.5, -0.5);
        int overlay = getOverlayCoords(state, 0);
        Identifier texture = state.textureIndex;
        collector.submitCustomGeometry(matrix, RobitSpriteUploader.RENDER_TYPE,
              (pose, buffer) -> renderSkin(skin, texture, pose, buffer, state.lightCoords, overlay, -1));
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
    public static void renderSkin(SkinLookup skinLookup, int textureIndex, PoseStack.Pose pose, MultiBufferSource renderer, int light, int overlay, int color) {
        RobitSkin skin = skinLookup.skin();
        if (!skin.textures().isEmpty()) {
            renderSkin(skinLookup, skin.textures().get(textureIndex < skin.textures().size() ? textureIndex : 0), pose,
                  renderer.getBuffer(RobitSpriteUploader.RENDER_TYPE), light, overlay, color);
        }
    }

    private static void renderSkin(SkinLookup skinLookup, @Nullable Identifier texture, PoseStack.Pose pose, VertexConsumer buffer, int light, int overlay, int color) {
        if (texture == null) {
            if (skinLookup.skin().textures().isEmpty()) {
                return;
            }
            texture = skinLookup.skin().textures().getFirst();
        }
        TextureAtlasSprite sprite = RobitSpriteUploader.UPLOADER.getSprite(texture);
        MekanismRenderer.putQuads(buffer, pose, MekanismModelCache.INSTANCE.getRobitSkin(skinLookup).stream()
              .map(quad -> retexture(quad, sprite))
              .toList(), light, overlay, color);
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
