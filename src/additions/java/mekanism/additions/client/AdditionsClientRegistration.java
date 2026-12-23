package mekanism.additions.client;

import java.util.List;
import java.util.Map;
import mekanism.additions.client.model.AdditionsModelCache;
import mekanism.additions.client.model.BabyMobLayers;
import mekanism.additions.client.model.BabySkeletonLayers;
import mekanism.additions.client.model.ModelBabyCreeper;
import mekanism.additions.client.model.ModelBabyEnderman;
import mekanism.additions.client.render.entity.RenderBabyBlaze;
import mekanism.additions.client.render.entity.RenderBabyBogged;
import mekanism.additions.client.render.entity.RenderBabyBreeze;
import mekanism.additions.client.render.entity.RenderBabyCreeper;
import mekanism.additions.client.render.entity.RenderBabyEnderman;
import mekanism.additions.client.render.entity.RenderBabyEvoker;
import mekanism.additions.client.render.entity.RenderBabyIllusioner;
import mekanism.additions.client.render.entity.RenderBabyParched;
import mekanism.additions.client.render.entity.RenderBabyPillager;
import mekanism.additions.client.render.entity.RenderBabyRavager;
import mekanism.additions.client.render.entity.RenderBabySkeleton;
import mekanism.additions.client.render.entity.RenderBabyStray;
import mekanism.additions.client.render.entity.RenderBabyVindicator;
import mekanism.additions.client.render.entity.RenderBabyWitch;
import mekanism.additions.client.render.entity.RenderBabyWitherSkeleton;
import mekanism.additions.client.render.entity.RenderBalloon;
import mekanism.additions.common.MekanismAdditions;
import mekanism.additions.common.item.ItemBalloon;
import mekanism.additions.common.registries.AdditionsBlocks;
import mekanism.additions.common.registries.AdditionsEntityTypes;
import mekanism.additions.common.registries.AdditionsItems;
import mekanism.api.text.EnumColor;
import mekanism.client.ClientRegistrationUtil;
import mekanism.common.block.interfaces.IColoredBlock;
import mekanism.common.registration.impl.BlockRegistryObject;
import mekanism.common.registration.impl.ItemRegistryObject;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.renderer.entity.TntRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterRangeSelectItemModelPropertyEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

@EventBusSubscriber(modid = MekanismAdditions.MODID, value = Dist.CLIENT)
public class AdditionsClientRegistration {

    private AdditionsClientRegistration() {
    }

    @SubscribeEvent
    public static void registerItemModelProperties(RegisterRangeSelectItemModelPropertyEvent event) {
        event.register(MekanismAdditions.rl("channel"), WalkieChannelProperty.MAP_CODEC);
    }

    @SubscribeEvent
    public static void registerKeybindings(RegisterKeyMappingsEvent event) {
        AdditionsKeyHandler.registerKeybindings(event);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        //Register entity rendering handlers
        event.registerEntityRenderer(AdditionsEntityTypes.OBSIDIAN_TNT.get(), TntRenderer::new);
        event.registerEntityRenderer(AdditionsEntityTypes.BALLOON.get(), RenderBalloon::new);
        event.registerEntityRenderer(AdditionsEntityTypes.BABY_BLAZE.get(), RenderBabyBlaze::new);
        event.registerEntityRenderer(AdditionsEntityTypes.BABY_BREEZE.get(), RenderBabyBreeze::new);
        event.registerEntityRenderer(AdditionsEntityTypes.BABY_EVOKER.get(), RenderBabyEvoker::new);
        event.registerEntityRenderer(AdditionsEntityTypes.BABY_ILLUSIONER.get(), RenderBabyIllusioner::new);
        event.registerEntityRenderer(AdditionsEntityTypes.BABY_PILLAGER.get(), RenderBabyPillager::new);
        event.registerEntityRenderer(AdditionsEntityTypes.BABY_RAVAGER.get(), RenderBabyRavager::new);
        event.registerEntityRenderer(AdditionsEntityTypes.BABY_VINDICATOR.get(), RenderBabyVindicator::new);
        event.registerEntityRenderer(AdditionsEntityTypes.BABY_WITCH.get(), RenderBabyWitch::new);
        event.registerEntityRenderer(AdditionsEntityTypes.BABY_BOGGED.get(), RenderBabyBogged::new);
        event.registerEntityRenderer(AdditionsEntityTypes.BABY_CREEPER.get(), RenderBabyCreeper::new);
        event.registerEntityRenderer(AdditionsEntityTypes.BABY_ENDERMAN.get(), RenderBabyEnderman::new);
        event.registerEntityRenderer(AdditionsEntityTypes.BABY_PARCHED.get(), RenderBabyParched::new);
        event.registerEntityRenderer(AdditionsEntityTypes.BABY_SKELETON.get(), RenderBabySkeleton::new);
        event.registerEntityRenderer(AdditionsEntityTypes.BABY_STRAY.get(), RenderBabyStray::new);
        event.registerEntityRenderer(AdditionsEntityTypes.BABY_WITHER_SKELETON.get(), RenderBabyWitherSkeleton::new);
    }

    @SubscribeEvent
    public static void registerLayer(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(ModelBabyCreeper.CREEPER_LAYER, () -> ModelBabyCreeper.createBodyLayer(CubeDeformation.NONE));
        //Note: Use 1 instead of 2 for size
        event.registerLayerDefinition(ModelBabyCreeper.ARMOR_LAYER, () -> ModelBabyCreeper.createBodyLayer(new CubeDeformation(1)));
        event.registerLayerDefinition(ModelBabyEnderman.ENDERMAN_LAYER, ModelBabyEnderman::createBabyLayer);
        BabySkeletonLayers.register(event);
        BabyMobLayers.register(event);
    }

    @SubscribeEvent
    public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        ClientRegistrationUtil.registerBlockExtensions(event, AdditionsBlocks.BLOCKS);
    }

    @SubscribeEvent
    public static void registerStandaloneModels(ModelEvent.RegisterStandalone event) {
        AdditionsModelCache.register(event);
    }

    @SubscribeEvent
    public static void registerBlockColorHandlers(RegisterColorHandlersEvent.BlockTintSources event) {
        for (Map<EnumColor, ? extends BlockRegistryObject<?, ?>> blockMap : coloredBlocks()) {
            for (BlockRegistryObject<?, ?> block : blockMap.values()) {
                ClientRegistrationUtil.registerBlockColorHandler(event, (state, world, pos, tintIndex) ->
                      state.getBlock() instanceof IColoredBlock coloredBlock ? coloredBlock.getColor().getPackedColor() : -1, block);
            }
        }
    }

    @SubscribeEvent
    public static void registerItemColorHandlers(RegisterColorHandlersEvent.ItemTintSources event) {
        for (Map<EnumColor, ? extends BlockRegistryObject<?, ?>> blockMap : coloredBlocks()) {
            for (Map.Entry<EnumColor, ? extends BlockRegistryObject<?, ?>> entry : blockMap.entrySet()) {
                int color = entry.getKey().getPackedColor();
                ClientRegistrationUtil.registerItemColorHandler(event, (stack, tintIndex) -> color, entry.getValue());
            }
        }
        for (ItemRegistryObject<ItemBalloon> balloon : AdditionsItems.BALLOONS.values()) {
            ClientRegistrationUtil.registerItemColorHandler(event,
                  (stack, tintIndex) -> stack.getItem() instanceof ItemBalloon item ? item.getColor().getPackedColor() : -1, balloon);
        }
    }

    private static List<Map<EnumColor, ? extends BlockRegistryObject<?, ?>>> coloredBlocks() {
        return List.of(AdditionsBlocks.GLOW_PANELS, AdditionsBlocks.PLASTIC_BLOCKS,
              AdditionsBlocks.SLICK_PLASTIC_BLOCKS, AdditionsBlocks.PLASTIC_GLOW_BLOCKS, AdditionsBlocks.REINFORCED_PLASTIC_BLOCKS, AdditionsBlocks.PLASTIC_ROADS,
              AdditionsBlocks.TRANSPARENT_PLASTIC_BLOCKS, AdditionsBlocks.PLASTIC_STAIRS, AdditionsBlocks.PLASTIC_SLABS, AdditionsBlocks.PLASTIC_FENCES,
              AdditionsBlocks.PLASTIC_FENCE_GATES, AdditionsBlocks.PLASTIC_GLOW_STAIRS, AdditionsBlocks.PLASTIC_GLOW_SLABS, AdditionsBlocks.TRANSPARENT_PLASTIC_STAIRS,
              AdditionsBlocks.TRANSPARENT_PLASTIC_SLABS);
    }
}
