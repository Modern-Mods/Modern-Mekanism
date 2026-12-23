package mekanism.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import mekanism.api.RelativeSide;
import mekanism.client.gui.GuiMekanism;
import mekanism.client.gui.GuiRadialSelector;
import mekanism.client.render.MekanismRenderer.Model3D;
import mekanism.client.render.RenderResizableCuboid.FaceDisplay;
import mekanism.client.render.armor.ISpecialGear;
import mekanism.client.render.armor.MekaSuitRenderer;
import mekanism.client.render.hud.RadiationOverlay;
import mekanism.client.render.lib.Outlines;
import mekanism.client.render.lib.Outlines.Line;
import mekanism.client.render.lib.effect.BoltRenderer;
import mekanism.client.render.tileentity.IWireFrameRenderer;
import mekanism.common.Mekanism;
import mekanism.common.base.ProfilerConstants;
import mekanism.common.block.BlockBounding;
import mekanism.common.block.attribute.Attribute;
import mekanism.common.block.attribute.AttributeCustomSelectionBox;
import mekanism.common.content.gear.IBlastingItem;
import mekanism.common.item.ItemConfigurator;
import mekanism.common.item.ItemConfigurator.ConfiguratorMode;
import mekanism.common.item.gear.ItemFlamethrower;
import mekanism.common.item.gear.ItemMekaSuitArmor;
import mekanism.common.lib.effect.BoltEffect;
import mekanism.common.lib.math.Pos3D;
import mekanism.common.lib.transmitter.TransmissionType;
import mekanism.common.registries.MekanismBlocks;
import mekanism.common.registries.MekanismParticleTypes;
import mekanism.common.tile.component.TileComponentConfig;
import mekanism.common.tile.component.config.ConfigInfo;
import mekanism.common.tile.interfaces.ISideConfiguration;
import mekanism.common.util.MekanismUtils;
import mekanism.common.util.WorldUtils;
import mezz.jei.api.runtime.IRecipesGui;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.util.LightCoordsUtil;
import mekanism.client.render.lib.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import mekanism.client.render.lib.RecordingBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderArmEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.ExtractBlockOutlineRenderStateEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import net.neoforged.neoforge.client.CustomBlockOutlineRenderer;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

public class RenderTickHandler {

    public static final Minecraft minecraft = Minecraft.getInstance();

    private static final Map<BlockState, List<Line>> cachedWireFrames = new Reference2ObjectOpenHashMap<>();
    private static final Map<Direction, Map<TransmissionType, Model3D>> cachedOverlays = new EnumMap<>(Direction.class);
    private static final List<LazyRender> transparentRenderers = new ArrayList<>();
    private static final BoltRenderer boltRenderer = new BoltRenderer();
    private static final Map<Class<?>, Boolean> IS_EMI_SCREEN = new HashMap<>();

    private boolean outliningArea = false;

    public static void clearQueued() {
        RadiationOverlay.INSTANCE.resetRadiation();
        transparentRenderers.clear();
    }

    public static void resetCached() {
        cachedOverlays.clear();
        cachedWireFrames.clear();
    }

    public static void renderBolt(Object renderer, BoltEffect bolt) {
        boltRenderer.update(renderer, bolt, MekanismRenderer.getPartialTick());
    }

    //Note: This listener is only registered if a recipe viewer is loaded
    public static void guiOpening(ScreenEvent.Opening event) {
        if (event.getCurrentScreen() instanceof GuiMekanism<?> screen) {
            if (Mekanism.hooks.jei.isLoaded()) {
                //If JEI is loaded and our current screen is a mekanism gui, check if the new screen is a JEI recipe screen
                if (event.getNewScreen() instanceof IRecipesGui) {
                    //If it is mark on our current screen that we are switching to JEI
                    screen.switchingToRecipeViewer = true;
                }
            }
            if (Mekanism.hooks.emi.isLoaded()) {
                //If Emi is loaded and our current screen is a mekanism gui, check if the new screen is an Emi recipe screen
                // https://github.com/emilyploszaj/emi/issues/481
                if (isEmiScreen(event.getNewScreen())) {
                    //If it is mark on our current screen that we are switching to EMI
                    screen.switchingToRecipeViewer = true;
                }
            }
        }
    }

    private static boolean isEmiScreen(@Nullable Screen newScreen) {
        return newScreen != null && IS_EMI_SCREEN.computeIfAbsent(newScreen.getClass(), cl -> {
            if (cl.getName().startsWith("dev.emi.emi")) {
                return Boolean.TRUE;
            }
            return Boolean.FALSE;
        }) == Boolean.TRUE;
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void renderPostHighest(ScreenEvent.Render.Post event) {
        if (event.getScreen() instanceof GuiMekanism) {
            //Translate forward how far we go, so that things like recipe viewers draw far enough forward
            // Note: We will pop this in a listener at the lowest priority
            event.getGuiGraphics().nextStratum();
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void renderPostLowest(ScreenEvent.Render.Post event) {
        if (event.getScreen() instanceof GuiMekanism) {
            //Nothing to do, the push we used to do in renderPostHighest was replaced by a new stratum which does not need to be popped
        }
    }

    public static void addTransparentRenderer(LazyRender render) {
        transparentRenderers.add(render);
    }

    @SubscribeEvent
    public void renderWorld(SubmitCustomGeometryEvent event) {
        SubmitNodeCollector collector = event.getSubmitNodeCollector();
        CameraRenderState camera = event.getLevelRenderState().cameraRenderState;
        Vec3 cameraPos = camera.pos;
        float partialTick = MekanismRenderer.getPartialTick();
        //Only do matrix transforms and mess with buffers if we actually have any renders to render
        if (!transparentRenderers.isEmpty()) {
            int renderTick = minecraft.level == null ? 0 : (int) minecraft.level.getGameTime();
            ProfilerFiller profiler = Profiler.get();
            profiler.push(ProfilerConstants.DELAYED);
            if (transparentRenderers.size() > 1) {
                for (LazyRender render : transparentRenderers) {
                    Vec3 renderPos = render.getCenterPos(partialTick);
                    //Note: We can just use the distance sqr as we use it for both things, so they compare the same anyway
                    render.distance = cameraPos.distanceToSqr(renderPos);
                }
                //Sort in the order of furthest to closest (reverse of by closest)
                transparentRenderers.sort(Comparator.comparingDouble(info -> -info.distance));
            }
            for (LazyRender render : transparentRenderers) {
                //Note: The vertices are calculated relative to the camera, so the pose that is used when submitting is an empty one
                collector.submitCustomGeometry(new PoseStack(), render.getRenderType(), (pose, buffer) -> {
                    ProfilerFiller geometryProfiler = Profiler.get();
                    geometryProfiler.push(render.getProfilerSection());
                    render.render(cameraPos, buffer, new PoseStack(), renderTick, partialTick, geometryProfiler);
                    geometryProfiler.pop();
                });
            }
            transparentRenderers.clear();
            profiler.pop();
        }
        if (boltRenderer.hasBoltsToRender()) {
            RecordingBufferSource renderer = new RecordingBufferSource();
            boltRenderer.render(partialTick, new PoseStack(), renderer, cameraPos);
            renderer.submit(collector);
        }
    }

    @SubscribeEvent
    public void renderCrosshair(RenderGuiLayerEvent.Pre event) {
        if (event.getName().equals(VanillaGuiLayers.CROSSHAIR) && minecraft.gui.screen() instanceof GuiRadialSelector screen && screen.shouldHideCrosshair()) {
            //Hide the crosshair if we have a radial menu open and are drawing the back button
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void renderArm(RenderArmEvent<?> event) {
        Avatar player = event.getAvatar();
        ItemStack chestStack = player.getItemBySlot(EquipmentSlot.CHEST);
        if (chestStack.getItem() instanceof ItemMekaSuitArmor armorItem) {
            MekaSuitRenderer armor = (MekaSuitRenderer) ((ISpecialGear) IClientItemExtensions.of(armorItem)).gearModel();
            //TODO(port26): PlayerModel is no longer generic and the pose is driven by the player render state, the model of the player's renderer is used as is
            AvatarRenderer<AbstractClientPlayer> renderer = (AvatarRenderer<AbstractClientPlayer>) (Object) Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(player);
            PlayerModel model = renderer.getModel();
            boolean rightHand = event.getArm() == HumanoidArm.RIGHT;
            //TODO(port26): setupAnim now takes a HumanoidRenderState, the arm is rendered with the pose of the model as it currently is
            RecordingBufferSource recorder = new RecordingBufferSource();
            armor.renderArm(model, event.getPoseStack(), recorder, event.getLightCoords(), OverlayTexture.NO_OVERLAY, player, chestStack, rightHand);
            recorder.submit(event.getSubmitNodeCollector());
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void tickEnd(ClientTickEvent.Post event) {
        //Note: We check that the game mode is not null as if it is that means the world is unloading, and we don't actually want to be rendering
        // as our data may be out of date or invalid. For example configs could unload while it is still unloading
        Level world;
        //noinspection ConstantValue
        if (minecraft.player != null && (world = minecraft.player.level()) != null && minecraft.gameMode != null && MekanismRenderer.isRunningNormally()) {
            float partialTicks = minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(false);
            for (Player p : world.players()) {
                //Traverse active jetpacks and do animations
                if (Mekanism.playerState.isJetpackOn(p)) {
                    doJetpackRender(p, world, partialTicks);
                }

                if (world.getGameTime() % 4 == 0) {
                    //Traverse active scuba masks and do animations
                    if (Mekanism.playerState.isScubaMaskOn(p)) {
                        if (p.isInWater()) {
                            doScubaRender(p, world);
                        }
                    }

                    //Traverse players and do animations for idle flamethrowers
                    if (!p.swinging) {
                        if (p.isUsingItem()) {
                            InteractionHand usedHand = p.getUsedItemHand();
                            if (!(p.getItemInHand(usedHand).getItem() instanceof ItemFlamethrower)) {
                                //If we the used item isn't a flamethrower, grab the other hand's item for checks
                                // if it was an active flamethrower we just skip adding the idle particles
                                tryAddIdleFlamethrowerParticles(minecraft, p, usedHand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
                            }
                        } else if (!tryAddIdleFlamethrowerParticles(minecraft, p, InteractionHand.MAIN_HAND)) {
                            //If the player isn't using an item, try to first add particles for a flamethrower in the main hand
                            // and then add particles for a flamethrower in the offhand if we failed
                            tryAddIdleFlamethrowerParticles(minecraft, p, InteractionHand.OFF_HAND);
                        }
                    }
                }
            }
        }
    }

    private static void doScubaRender(Player p, Level world) {
        Pos3D vec = new Pos3D(0.4, 0.4, 0.4).multiply(p.getViewVector(1)).translate(0, -0.2, 0);
        Pos3D motion = vec.scale(0.2).translate(p.getDeltaMovement());
        Pos3D v = new Pos3D(p).translate(0, p.getEyeHeight(), 0).translate(vec);
        world.addParticle(MekanismParticleTypes.SCUBA_BUBBLE.get(), v.x, v.y, v.z, motion.x, motion.y + 0.2, motion.z);
    }

    private void doJetpackRender(Player p, Level world, float partialTicks) {
        Pos3D playerPos = new Pos3D(p).translate(0, p.getEyeHeight(), 0);
        //TODO - 1.21: Figure out why this is incorrect for other clients when they are hovering
        Vec3 playerMotion = p.getDeltaMovement();
        float random = (world.getRandom().nextFloat() - 0.5F) * 0.1F;
        //This positioning code is somewhat cursed, but it seems to be mostly working and entity pose code seems cursed in general
        float xRot;
        if (p.isCrouching()) {
            xRot = 20;
            playerPos = playerPos.translate(0, 0.125, 0);
        } else {
            float f = p.getSwimAmount(partialTicks);
            if (p.isFallFlying()) {
                float f1 = p.getFallFlyingTicks() + partialTicks;
                float f2 = Mth.clamp(f1 * f1 / 100.0F, 0.0F, 1.0F);
                xRot = f2 * (-90.0F - p.getXRot());
            } else {
                float f3 = p.isInWater() ? -90.0F - p.getXRot() : -90.0F;
                xRot = Mth.lerp(f, 0.0F, f3);
            }
            xRot = -xRot;
            Pos3D eyeAdjustments;
            if (p.isFallFlying() && (p != minecraft.player || !minecraft.options.getCameraType().isFirstPerson())) {
                eyeAdjustments = new Pos3D(0, p.getEyeHeight(Pose.STANDING), 0).xRot(xRot).yRot(p.yBodyRot);
            } else if (p.isVisuallySwimming()) {
                eyeAdjustments = new Pos3D(0, p.getEyeHeight(), 0).xRot(xRot).yRot(p.yBodyRot).translate(0, 0.5, 0);
            } else {
                eyeAdjustments = new Pos3D(0, p.getEyeHeight(), 0).xRot(xRot).yRot(p.yBodyRot);
            }
            playerPos = new Pos3D(p.getX() + eyeAdjustments.x, p.getY() + eyeAdjustments.y, p.getZ() + eyeAdjustments.z);
        }
        Pos3D vLeft = new Pos3D(-0.43, -0.55, -0.54).xRot(xRot).yRot(p.yBodyRot);
        renderJetpackSmoke(world, playerPos.translate(vLeft, playerMotion), vLeft.scale(0.2).translate(playerMotion, vLeft.scale(random)));
        Pos3D vRight = new Pos3D(0.43, -0.55, -0.54).xRot(xRot).yRot(p.yBodyRot);
        renderJetpackSmoke(world, playerPos.translate(vRight, playerMotion), vRight.scale(0.2).translate(playerMotion, vRight.scale(random)));
        Pos3D vCenter = new Pos3D((world.getRandom().nextFloat() - 0.5) * 0.4, -0.86, -0.30).xRot(xRot).yRot(p.yBodyRot);
        renderJetpackSmoke(world, playerPos.translate(vCenter, playerMotion), vCenter.scale(0.2).translate(playerMotion));
    }

    private static boolean tryAddIdleFlamethrowerParticles(Minecraft minecraft, Player player, InteractionHand hand) {
        if (!ItemFlamethrower.isIdleFlamethrower(player, hand)) {
            return false;
        }
        Pos3D flameVec;
        Entity vehicle = player.getVehicle();
        boolean rightHanded = MekanismUtils.isRightArm(player, hand);
        if (minecraft.player == player && minecraft.options.getCameraType().isFirstPerson()) {
            flameVec = new Pos3D(1, 1, 1)
                  .multiply(player.getViewVector(minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(false)))
                  .yRot(rightHanded ? 15 : -15)
                  .translate(0, player.getEyeHeight() - 0.1, 0);
        } else {
            double flameXCoord = rightHanded ? -0.2 : 0.2;
            double flameYCoord = 1;
            double flameZCoord = 1.2;
            if (player.isCrouching()) {
                flameYCoord -= 0.65;
                flameZCoord -= 0.15;
            } else if (vehicle != null) {
                Vec3 attachmentPoint = player.getVehicleAttachmentPoint(vehicle);
                flameXCoord -= attachmentPoint.x;
                flameYCoord -= attachmentPoint.y + 0.1;
                flameZCoord -= attachmentPoint.z;
            }
            flameVec = new Pos3D(flameXCoord, flameYCoord, flameZCoord).yRot(player.yBodyRot);
        }
        Vec3 motion = vehicle == null ? player.getDeltaMovement() : vehicle.getDeltaMovement();
        Vec3 flameMotion = new Vec3(motion.x(), player.onGround() || vehicle != null ? 0 : motion.y(), motion.z());
        Vec3 mergedVec = player.position().add(flameVec);
        player.level().addParticle(MekanismParticleTypes.JETPACK_FLAME.get(), mergedVec.x, mergedVec.y, mergedVec.z, flameMotion.x, flameMotion.y, flameMotion.z);
        return true;
    }

    @SubscribeEvent
    public void onBlockHover(ExtractBlockOutlineRenderStateEvent event) {
        Player player = minecraft.player;
        if (player == null) {
            return;
        }
        BlockHitResult rayTraceResult = event.getHitResult();
        if (rayTraceResult.getType() != Type.MISS) {
            Level world = player.level();
            BlockPos pos = rayTraceResult.getBlockPos();
            ProfilerFiller profiler = Profiler.get();
            BlockState blockState = world.getBlockState(pos);

            profiler.push(ProfilerConstants.AREA_MINE_OUTLINE);
            //TODO(port26): PENDIENTE: Outlines for area mining blocks (IBlastingItem). LevelRenderer#renderHitOutline and ClientHooks#onDrawHighlight no longer exist,
            // it has to be redone by adding a custom outline renderer that draws the outline of the shape of each blasted block with RenderTypes.lines()
            profiler.pop();

            boolean shouldCancel = false;
            profiler.push(ProfilerConstants.MEKANISM_OUTLINE);
            if (!blockState.isAir() && world.getWorldBorder().isWithinBounds(pos)) {
                BlockPos actualPos = pos;
                BlockState actualState = blockState;
                if (blockState.is(MekanismBlocks.BOUNDING_BLOCK)) {
                    BlockPos mainPos = BlockBounding.getMainBlockPos(world, pos);
                    if (mainPos != null) {
                        actualPos = mainPos;
                        actualState = world.getBlockState(actualPos);
                    }
                }
                AttributeCustomSelectionBox customSelectionBox = Attribute.get(actualState, AttributeCustomSelectionBox.class);
                if (customSelectionBox != null) {
                    BlockPos finalPos = actualPos;
                    BlockState finalState = actualState;
                    RandomSource random = world.getRandom();
                    if (customSelectionBox.isJavaModel()) {
                        //If we use a TER to render the wire frame, grab the tile
                        BlockEntity tile = WorldUtils.getTileEntity(world, actualPos);
                        if (tile != null) {
                            BlockEntityRenderer<BlockEntity, ?> tileRenderer = Minecraft.getInstance().getBlockEntityRenderDispatcher().getRenderer(tile);
                            if (tileRenderer instanceof IWireFrameRenderer wireFrameRenderer && wireFrameRenderer.hasSelectionBox(actualState)) {
                                float partialTick = MekanismRenderer.getPartialTick();
                                event.addCustomRenderer((renderState, collector, poseStack, levelRenderState) -> {
                                    RecordingBufferSource buffer = new RecordingBufferSource();
                                    poseStack.pushPose();
                                    Vec3 viewPosition = levelRenderState.cameraRenderState.pos;
                                    poseStack.translate(finalPos.getX() - viewPosition.x, finalPos.getY() - viewPosition.y, finalPos.getZ() - viewPosition.z);
                                    //0.4 Alpha
                                    VertexConsumer lines = buffer.getBuffer(RenderTypes.lines());
                                    if (wireFrameRenderer.isCombined()) {
                                        renderQuadsWireFrame(finalState, lines, poseStack, random);
                                    }
                                    wireFrameRenderer.renderWireFrame(tile, partialTick, poseStack, lines);
                                    poseStack.popPose();
                                    buffer.submit(collector);
                                    return true;
                                });
                                shouldCancel = true;
                            }
                        }
                    } else {
                        //Otherwise, skip getting the tile and just grab the model
                        event.addCustomRenderer((renderState, collector, poseStack, levelRenderState) -> {
                            RecordingBufferSource buffer = new RecordingBufferSource();
                            poseStack.pushPose();
                            Vec3 viewPosition = levelRenderState.cameraRenderState.pos;
                            poseStack.translate(finalPos.getX() - viewPosition.x, finalPos.getY() - viewPosition.y, finalPos.getZ() - viewPosition.z);
                            //0.4 Alpha
                            renderQuadsWireFrame(finalState, buffer.getBuffer(RenderTypes.lines()), poseStack, random);
                            poseStack.popPose();
                            buffer.submit(collector);
                            return true;
                        });
                        shouldCancel = true;
                    }
                }
            }
            profiler.pop();

            ItemStack stack = player.getMainHandItem();
            if (stack.isEmpty() || !(stack.getItem() instanceof ItemConfigurator)) {
                //If we are not holding a configurator, look if we are in the offhand
                stack = player.getOffhandItem();
                if (stack.isEmpty() || !(stack.getItem() instanceof ItemConfigurator)) {
                    return;
                }
            }
            profiler.push(ProfilerConstants.CONFIGURABLE_MACHINE);
            ConfiguratorMode state = ((ItemConfigurator) stack.getItem()).getMode(stack);
            if (state.isConfigurating()) {
                TransmissionType type = Objects.requireNonNull(state.getTransmission(), "Configurating state requires transmission type");
                BlockEntity tile = WorldUtils.getTileEntity(world, pos);
                if (tile instanceof ISideConfiguration configurable) {
                    TileComponentConfig config = configurable.getConfig();
                    if (config.supports(type)) {
                        Direction face = rayTraceResult.getDirection();
                        ConfigInfo configInfo = config.getConfig(type);
                        if (configInfo != null) {
                            RelativeSide side = RelativeSide.fromDirections(configurable.getDirection(), face);
                            if (configInfo.isSideEnabled(side)) {
                                //Note: Do not suppress the vanilla outline here
                                 Model3D object = getOverlayModel(face, type);
                                int argb = MekanismRenderer.getColorARGB(configInfo.getDataType(side).getColor(), 0.6F);
                                if (object != null) {
                                    event.addCustomRenderer((renderState, collector, poseStack, levelRenderState) -> {
                                        RecordingBufferSource buffer = new RecordingBufferSource();
                                        Vec3 viewPosition = levelRenderState.cameraRenderState.pos;
                                        poseStack.pushPose();
                                        poseStack.translate(pos.getX() - viewPosition.x, pos.getY() - viewPosition.y, pos.getZ() - viewPosition.z);
                                        VertexConsumer overlayBuffer = buffer.getBuffer(MekanismRenderType.BLOCK_TRANSLUCENT);
                                        RenderResizableCuboid.renderCube(object, poseStack.last(), overlayBuffer, argb, LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, FaceDisplay.FRONT,
                                              viewPosition, null);
                                        poseStack.popPose();
                                        buffer.submit(collector);
                                        return false;
                                    });
                                }
                            }
                        }
                    }
                }
            }
            profiler.pop();
        }
    }

    private void renderQuadsWireFrame(BlockState state, VertexConsumer buffer, PoseStack matrix, RandomSource rand) {
        List<Line> lines = cachedWireFrames.get(state);
        if (lines == null) {
            BlockStateModel bakedModel = minecraft.getModelManager().getBlockStateModelSet().get(state);
            //TODO: Eventually we may want to add support for Model data and maybe render type
            lines = Outlines.extract(bakedModel, rand);
            cachedWireFrames.put(state, lines);
        }
        PoseStack.Pose pose = matrix.last();
        renderVertexWireFrame(lines, buffer, pose.pose(), pose.normal());
    }

    public static void renderVertexWireFrame(Collection<Line> lines, VertexConsumer buffer, Matrix4f pose, Matrix3f poseNormal) {
        //tmp variables to avoid allocating each loop
        Vector4f pos = new Vector4f();
        Vector3f normal = new Vector3f();
        renderVertexWireFrame(lines, buffer, pose, poseNormal, pos, normal);
    }

    public static void renderVertexWireFrame(Collection<Line> lines, VertexConsumer buffer, Matrix4f pose, Matrix3f poseNormal, Vector4f pos, Vector3f normal) {
        //The lines render type requires the width of every vertex to be specified
        float width = Minecraft.getInstance().getWindow().getAppropriateLineWidth();
        for (Line line : lines) {
            poseNormal.transform(line.nX(), line.nY(), line.nZ(), normal);

            pose.transform(line.x1(), line.y1(), line.z1(), 1F, pos);
            buffer.addVertex(pos.x, pos.y, pos.z)
                  .setColor(0, 0, 0, 102)
                  .setNormal(normal.x, normal.y, normal.z)
                  .setLineWidth(width);

            pose.transform(line.x2(), line.y2(), line.z2(), 1F, pos);
            buffer.addVertex(pos.x, pos.y, pos.z)
                  .setColor(0, 0, 0, 102)
                  .setNormal(normal.x, normal.y, normal.z)
                  .setLineWidth(width);
        }
    }

    private void renderJetpackSmoke(Level world, Vec3 pos, Vec3 motion) {
        world.addParticle(MekanismParticleTypes.JETPACK_FLAME.get(), pos.x, pos.y, pos.z, motion.x, motion.y, motion.z);
        world.addParticle(MekanismParticleTypes.JETPACK_SMOKE.get(), pos.x, pos.y, pos.z, motion.x, motion.y, motion.z);
    }

    private Model3D getOverlayModel(Direction side, TransmissionType type) {
        Map<TransmissionType, Model3D> modelMap = cachedOverlays.computeIfAbsent(side, s -> new EnumMap<>(TransmissionType.class));
        Model3D model = modelMap.get(type);
        if (model == null) {
            model = new Model3D().setTexture(MekanismRenderer.overlays.get(type))
                  .prepSingleFaceModelSize(side);
            modelMap.put(type, model);
        }
        return model;
    }

    public abstract static class LazyRender {

        public double distance;

        public abstract void render(Vec3 camera, VertexConsumer buffer, PoseStack poseStack, int renderTick, float partialTick, ProfilerFiller profiler);

        @NotNull
        public abstract Vec3 getCenterPos(float partialTick);

        @NotNull
        public abstract String getProfilerSection();

        @NotNull
        public abstract RenderType getRenderType();
    }

}
