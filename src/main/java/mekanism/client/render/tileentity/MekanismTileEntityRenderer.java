package mekanism.client.render.tileentity;

import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Set;
import mekanism.api.annotations.NothingNullByDefault;
import mekanism.client.render.MekanismRenderer;
import mekanism.client.render.MekanismRenderer.Model3D;
import mekanism.client.render.ModelRenderer;
import mekanism.client.render.RenderResizableCuboid.FaceDisplay;
import mekanism.client.render.data.FluidRenderData;
import mekanism.client.render.data.RenderData;
import mekanism.common.config.MekanismConfig;
import mekanism.common.lib.multiblock.IValveHandler.ValveData;
import mekanism.common.util.MekanismUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.util.LightCoordsUtil;
import mekanism.client.render.lib.RecordingBufferSource;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Base for all of Mekanism's block entity renderers.
 * <p>
 * Port note: in 26.1 block entities are rendered in two steps (extract/submit). To keep the amount of logic that has to be rewritten manageable, the render state
 * keeps a reference to the tile (render happens on the client thread right after extraction), and the subclasses draw by submitting custom geometry to the
 * {@link SubmitNodeCollector}.
 */
@NothingNullByDefault
public abstract class MekanismTileEntityRenderer<TILE extends BlockEntity> implements BlockEntityRenderer<TILE, MekanismTileEntityRenderer.RenderState<TILE>> {

    protected final BlockEntityRendererProvider.Context context;
    /**
     * Position of the camera for the render that is currently being submitted.
     */
    private Vec3 cameraPos = Vec3.ZERO;
    /**
     * Collector for the render that is currently being submitted, for the few things that can not be drawn using the recording buffers (items, text, models).
     */
    protected SubmitNodeCollector collector;
    protected CameraRenderState cameraState;

    protected MekanismTileEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.context = context;
    }

    @Override
    public int getViewDistance() {
        //Override and change the default range for TERs for mekanism tiles to the value defined in the config
        return MekanismConfig.client.berRange.get();
    }

    protected boolean isTickingNormally(TILE tile) {
        return !Minecraft.getInstance().isPaused() && MekanismUtils.isTickingNormally(tile.getLevel());
    }

    @Override
    public RenderState<TILE> createRenderState() {
        return new RenderState<>();
    }

    @Override
    public void extractRenderState(TILE tile, RenderState<TILE> state, float partialTick, Vec3 cameraPosition, @Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderState.extractBase(tile, state, breakProgress);
        state.tile = tile;
        state.partialTick = partialTick;
        state.cameraPos = cameraPosition;
    }

    @Override
    public void submit(RenderState<TILE> state, PoseStack matrix, SubmitNodeCollector collector, CameraRenderState camera) {
        TILE tile = state.tile;
        if (tile != null && tile.getLevel() != null) {
            cameraPos = camera.pos;
            this.collector = collector;
            cameraState = camera;
            RecordingBufferSource source = new RecordingBufferSource();
            ProfilerFiller profiler = Profiler.get();
            profiler.push(getProfilerSection());
            render(tile, state.partialTick, matrix, source, state.lightCoords, OverlayTexture.NO_OVERLAY, profiler);
            source.submit(collector);
            profiler.pop();
        }
    }

    protected void renderItem(ItemStack stack, ItemDisplayContext displayContext, PoseStack matrix, int light, int overlayLight, @Nullable Level level, int seed) {
        ItemStackRenderState itemState = new ItemStackRenderState();
        Minecraft.getInstance().getItemModelResolver().updateForTopItem(itemState, stack, displayContext, level, null, seed);
        itemState.submit(matrix, collector, light, overlayLight, 0);
    }

    protected abstract void render(TILE tile, float partialTick, PoseStack matrix, MultiBufferSource renderer, int light, int overlayLight, ProfilerFiller profiler);

    protected abstract String getProfilerSection();

    /**
     * @return The position of the camera.
     */
    protected Vec3 getCamera() {
        return cameraPos;
    }

    protected final boolean isInsideBounds(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
        return isInsideBounds(getCamera(), minX, minY, minZ, maxX, maxY, maxZ);
    }

    protected final boolean isInsideBounds(Vec3 projectedView, double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
        return minX <= projectedView.x && projectedView.x <= maxX &&
               minY <= projectedView.y && projectedView.y <= maxY &&
               minZ <= projectedView.z && projectedView.z <= maxZ;
    }

    protected final FaceDisplay getFaceDisplay(Vec3 camera, RenderData data, Model3D model) {
        return isInsideBounds(camera, data.location.getX(), data.location.getY(), data.location.getZ(),
              data.location.getX() + data.length, data.location.getY() + ModelRenderer.getActualHeight(model), data.location.getZ() + data.width)
               ? FaceDisplay.BACK : FaceDisplay.FRONT;
    }

    protected void renderObject(RenderData data, Set<ValveData> valves, BlockPos rendererPos, @NotNull PoseStack matrix, VertexConsumer buffer,
          int overlay, float scale) {
        Model3D model = ModelRenderer.getModel(data, scale);
        int glow = renderObject(data, rendererPos, model, matrix, buffer, overlay, scale);
        if (data instanceof FluidRenderData fluidRenderData && !valves.isEmpty()) {
            //Use the full multiblock's render data unlike getFaceDisplay which gets the current height for calculating if it is inside
            //If we are in the multiblock, render both faces of the valves as we may be "inside" of them or inside and outside them
            // if we aren't in the multiblock though we can just get away with only rendering the front faces
            FaceDisplay faceDisplay = isInsideBounds(data.location.getX(), data.location.getY(), data.location.getZ(), data.location.getX() + data.length,
                  data.location.getY() + data.height, data.location.getZ() + data.width) ? FaceDisplay.BOTH : FaceDisplay.FRONT;
            Vec3 camera = getCamera();
            float fluidHeight = model.maxY - model.minY;
            MekanismRenderer.renderValves(matrix.last(), buffer, valves, fluidRenderData, fluidHeight, rendererPos, glow, overlay, faceDisplay, camera);
        }
    }

    protected int renderObject(RenderData data, BlockPos rendererPos, @NotNull PoseStack matrix, VertexConsumer buffer, int overlay, float scale) {
        return renderObject(data, rendererPos, ModelRenderer.getModel(data, scale), matrix, buffer, overlay, scale);
    }

    protected int renderObject(RenderData data, BlockPos rendererPos, Model3D object, @NotNull PoseStack matrix, VertexConsumer buffer,
          int overlay, float scale) {
        int glow = data.calculateGlowLight(LightCoordsUtil.FULL_SKY);
        Vec3 camera = getCamera();
        matrix.pushPose();
        matrix.translate(data.location.getX() - rendererPos.getX(), data.location.getY() - rendererPos.getY(), data.location.getZ() - rendererPos.getZ());
        FaceDisplay faceDisplay = getFaceDisplay(camera, data, object);
        int color = data.getColorARGB(scale);
        MekanismRenderer.renderObject(object, matrix.last(), buffer, color, glow, overlay, faceDisplay, camera, data.location);
        matrix.popPose();
        return glow;
    }

    public static class RenderState<TILE extends BlockEntity> extends BlockEntityRenderState {

        @Nullable
        public TILE tile;
        public float partialTick;
        public Vec3 cameraPos = Vec3.ZERO;
    }
}
