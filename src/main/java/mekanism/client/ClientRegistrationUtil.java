package mekanism.client;

import net.minecraft.world.entity.ItemOwner;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import java.util.concurrent.ConcurrentHashMap;
import mekanism.common.Mekanism;
import java.lang.ref.WeakReference;
import mekanism.api.text.EnumColor;
import mekanism.client.gui.machine.GuiAdvancedElectricMachine;
import mekanism.client.gui.machine.GuiElectricMachine;
import mekanism.client.render.MekanismRenderer;
import mekanism.client.render.RenderPropertiesProvider;
import mekanism.common.block.BlockMekanism;
import mekanism.common.block.interfaces.IColoredBlock;
import mekanism.common.inventory.container.tile.MekanismTileContainer;
import mekanism.common.item.interfaces.IColoredItem;
import mekanism.common.registration.impl.BlockDeferredRegister;
import mekanism.common.registration.impl.BlockRegistryObject;
import mekanism.common.registration.impl.ContainerTypeRegistryObject;
import mekanism.common.registration.impl.FluidDeferredRegister;
import mekanism.common.registration.impl.FluidDeferredRegister.MekanismFluidType;
import mekanism.common.registration.impl.TileEntityTypeRegistryObject;
import mekanism.common.registries.MekanismDataComponents;
import mekanism.common.tile.prefab.TileEntityAdvancedElectricMachine;
import mekanism.common.tile.prefab.TileEntityElectricMachine;
import net.minecraft.client.Camera;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.environment.FogEnvironment;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.client.event.RegisterFluidModelsEvent;
import net.neoforged.neoforge.client.fluid.FluidTintSource;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.joml.Vector4f;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens.ScreenConstructor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.util.ARGB;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.fluids.FluidType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ClientRegistrationUtil {

    /**
     * Replacement of the removed BlockColor, the result gets wrapped into {@link BlockTintSource}s.
     */
    @FunctionalInterface
    public interface BlockColor {

        int getColor(BlockState state, @Nullable BlockGetter level, @Nullable BlockPos pos, int tintIndex);
    }

    /**
     * Replacement of the removed ItemColor, the handlers are looked up by {@link MekanismItemTintSource}, which has to be referenced from the tints of the item definition.
     */
    @FunctionalInterface
    public interface ItemColor {

        int getColor(ItemStack stack, int tintIndex);
    }

    /**
     * Replacement of the removed ItemPropertyFunction, exposed to item definitions through {@link OverrideProperty}.
     */
    @FunctionalInterface
    public interface ItemPropertyFunction {

        float call(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity, int seed);
    }

    private static final Map<Item, ItemColor> ITEM_COLORS = new HashMap<>();

    /**
     * Item tint source that redirects to the {@link ItemColor} that was registered for the item.
     */
    public record MekanismItemTintSource(int index) implements ItemTintSource {

        public static final MapCodec<MekanismItemTintSource> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
              Codec.INT.optionalFieldOf("index", 0).forGetter(MekanismItemTintSource::index)
        ).apply(instance, MekanismItemTintSource::new));

        @Override
        public int calculate(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity) {
            ItemColor color = ITEM_COLORS.get(stack.getItem());
            return color == null ? -1 : color.getColor(stack, index);
        }

        @Override
        public MapCodec<? extends ItemTintSource> type() {
            return MAP_CODEC;
        }
    }

    private static final BlockColor COLORED_BLOCK_COLOR = (state, world, pos, tintIndex) -> {
        Block block = state.getBlock();
        if (block instanceof IColoredBlock coloredBlock) {
            return coloredBlock.getColor().getPackedColor();
        }
        return -1;
    };
    private static final ItemColor COLORED_BLOCK_ITEM_COLOR = (stack, tintIndex) -> {
        Item item = stack.getItem();
        if (item instanceof BlockItem blockItem) {
            Block block = blockItem.getBlock();
            if (block instanceof IColoredBlock coloredBlock) {
                return coloredBlock.getColor().getPackedColor();
            }
        }
        return -1;
    };
    private static final ItemColor COLORED_ITEM_COLOR = (stack, tintIndex) -> {
        Item item = stack.getItem();
        if (tintIndex == 1 && item instanceof IColoredItem) {
            EnumColor color = stack.get(MekanismDataComponents.COLOR);
            if (color == null) {
                return 0xFF555555;
            }
            int[] rgbCode = color.getRgbCode();
            return ARGB.color(255, rgbCode[0], rgbCode[1], rgbCode[2]);
        }
        return -1;
    };
    //TODO(port26): PENDIENTE: bucket tint (DynamicFluidContainerModel.Colors): the item definition of the buckets has to use the neoforge fluid container model with its tint source

    private ClientRegistrationUtil() {
    }

    @SafeVarargs
    public static <T extends BlockEntity, S extends BlockEntityRenderState> void bindTileEntityRenderer(EntityRenderersEvent.RegisterRenderers event, BlockEntityRendererProvider<T, S> rendererProvider,
          TileEntityTypeRegistryObject<? extends T>... tileEntityTypeROs) {
        if (tileEntityTypeROs.length == 0) {
            throw new IllegalArgumentException("No renderers provided.");
        } else if (tileEntityTypeROs.length == 1) {
            event.registerBlockEntityRenderer(tileEntityTypeROs[0].get(), rendererProvider);
        } else {
            BlockEntityRendererProvider<T, S> provider = new BlockEntityRendererProvider<>() {
                @Nullable
                private WeakReference<Context> cachedContext;
                @Nullable
                private WeakReference<BlockEntityRenderer<T, S>> cachedRenderer;

                @NotNull
                @Override
                public BlockEntityRenderer<T, S> create(@NotNull Context context) {
                    //If there is a cached context and renderer make use of it, otherwise create one and cache it
                    // this allows us to reduce the number of renderer classes we create
                    BlockEntityRenderer<T, S> renderer = cachedRenderer == null ? null : cachedRenderer.get();
                    if (cachedContext == null || cachedContext.get() != context || renderer == null) {
                        renderer = rendererProvider.create(context);
                        cachedContext = new WeakReference<>(context);
                        cachedRenderer = new WeakReference<>(renderer);
                    }
                    return renderer;
                }
            };
            for (TileEntityTypeRegistryObject<? extends T> tileTypeRO : tileEntityTypeROs) {
                event.registerBlockEntityRenderer(tileTypeRO.get(), provider);
            }
        }
    }

    public static void registerClientReloadListeners(AddClientReloadListenersEvent event, PreparableReloadListener... listeners) {
        for (int i = 0; i < listeners.length; i++) {
            event.addListener(Mekanism.rl("client_reload_listener_" + i), listeners[i]);
        }
    }

    public static <C extends AbstractContainerMenu, U extends Screen & MenuAccess<C>> void registerScreen(RegisterMenuScreensEvent event,
          ContainerTypeRegistryObject<C> type, ScreenConstructor<C, U> factory) {
        event.register(type.get(), factory);
    }

    //Helper method to register GuiElectricMachine due to generics not being able to be resolved through registerScreen
    @SuppressWarnings("RedundantTypeArguments")
    public static <TILE extends TileEntityElectricMachine, C extends MekanismTileContainer<TILE>> void registerElectricScreen(RegisterMenuScreensEvent event,
          ContainerTypeRegistryObject<C> type) {
        ClientRegistrationUtil.<C, GuiElectricMachine<TILE, C>>registerScreen(event, type, GuiElectricMachine::new);
    }

    //Helper method to register GuiAdvancedElectricMachine due to generics not being able to be resolved through registerScreen
    @SuppressWarnings("RedundantTypeArguments")
    public static <TILE extends TileEntityAdvancedElectricMachine, C extends MekanismTileContainer<TILE>> void registerAdvancedElectricScreen(RegisterMenuScreensEvent event,
          ContainerTypeRegistryObject<C> type) {
        ClientRegistrationUtil.<C, GuiAdvancedElectricMachine<TILE, C>>registerScreen(event, type, GuiAdvancedElectricMachine::new);
    }

    public static void registerKeyBindings(RegisterKeyMappingsEvent event, KeyMapping... keys) {
        for (KeyMapping key : keys) {
            event.register(key);
        }
    }

    private static final Map<Item, Map<Identifier, ItemPropertyFunction>> PROPERTY_OVERRIDES = new ConcurrentHashMap<>();

    public static void setPropertyOverride(Holder<Item> item, Identifier override, ItemPropertyFunction propertyGetter) {
        PROPERTY_OVERRIDES.computeIfAbsent(item.value(), key -> new ConcurrentHashMap<>()).put(override, propertyGetter);
    }

    /**
     * Range select property ({@code mekanism:override}) that redirects to the function registered via {@link #setPropertyOverride}.
     */
    public record OverrideProperty(Identifier key) implements RangeSelectItemModelProperty {

        public static final MapCodec<OverrideProperty> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
              Identifier.CODEC.fieldOf("key").forGetter(OverrideProperty::key)
        ).apply(instance, OverrideProperty::new));

        @Override
        public float get(ItemStack stack, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
            Map<Identifier, ItemPropertyFunction> functions = PROPERTY_OVERRIDES.get(stack.getItem());
            ItemPropertyFunction function = functions == null ? null : functions.get(key);
            return function == null ? 0 : function.call(stack, level, owner == null ? null : owner.asLivingEntity(), seed);
        }

        @Override
        public MapCodec<OverrideProperty> type() {
            return MAP_CODEC;
        }
    }

    public static void registerItemColorHandler(RegisterColorHandlersEvent.ItemTintSources event, ItemColor itemColor, ItemLike... items) {
        for (ItemLike itemProvider : items) {
            ITEM_COLORS.put(itemProvider.asItem(), itemColor);
        }
    }

    @SafeVarargs
    public static void registerBlockColorHandler(RegisterColorHandlersEvent.BlockTintSources event, BlockColor blockColor, Holder<Block>... blocks) {
        //Tint indices used by Mekanism blocks are 0 and 1
        List<BlockTintSource> tintSources = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            tintSources.add(new MekanismBlockTintSource(blockColor, i));
        }
        for (Holder<Block> blockProvider : blocks) {
            event.register(tintSources, blockProvider.value());
        }
    }

    private record MekanismBlockTintSource(BlockColor blockColor, int tintIndex) implements BlockTintSource {

        @Override
        public int color(BlockState state) {
            return blockColor.getColor(state, null, null, tintIndex);
        }

        @Override
        public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
            return blockColor.getColor(state, level, pos, tintIndex);
        }
    }

    public static void registerBucketColorHandler(RegisterColorHandlersEvent.ItemTintSources event, FluidDeferredRegister register) {
        //TODO(port26): PENDIENTE: see the bucket tint note above
    }

    public static void registerIColoredBlockHandler(RegisterColorHandlersEvent.BlockTintSources event, BlockRegistryObject<?, ?>... blocks) {
        registerBlockColorHandler(event, COLORED_BLOCK_COLOR, blocks);
    }

    public static void registerIColoredBlockHandler(RegisterColorHandlersEvent.ItemTintSources event, BlockRegistryObject<?, ?>... blocks) {
        registerItemColorHandler(event, COLORED_BLOCK_ITEM_COLOR, blocks);
    }

    public static void registerIColoredItemHandler(RegisterColorHandlersEvent.ItemTintSources event, ItemLike... items) {
        registerItemColorHandler(event, COLORED_ITEM_COLOR, items);
    }

    public static void registerItemExtensions(RegisterClientExtensionsEvent event, IClientItemExtensions extension, ItemLike... items) {
        for (ItemLike item : items) {
            event.registerItem(extension, item.asItem());
        }
    }

    public static void registerBlockExtensions(RegisterClientExtensionsEvent event, BlockDeferredRegister allBlocks) {
        for (Holder<Block> primaryEntry : allBlocks.getPrimaryEntries()) {
            if (primaryEntry.value() instanceof BlockMekanism) {
                event.registerBlock(RenderPropertiesProvider.PARTICLE_HANDLER, primaryEntry);
            }
        }
    }

    public static void registerFluidModels(RegisterFluidModelsEvent event, FluidDeferredRegister allFluids) {
        for (Holder<Fluid> fluidEntry : allFluids.getFluidEntries()) {
            Fluid fluid = fluidEntry.value();
            if (fluid.getFluidType() instanceof MekanismFluidType fluidType) {
                Material still = new Material(fluidType.stillTexture);
                Material flowing = new Material(fluidType.flowingTexture);
                Material overlay = new Material(fluidType.overlayTexture == null ? fluidType.stillTexture : fluidType.overlayTexture);
                FluidTintSource tintSource = state -> fluidType.color;
                event.register(new FluidModel.Unbaked(still, flowing, overlay, tintSource), fluid);
            }
        }
    }

    public static void registerFluidExtensions(RegisterClientExtensionsEvent event, FluidDeferredRegister allFluids) {
        for (Holder<FluidType> fluidTypeEntry : allFluids.getFluidTypeEntries()) {
            if (fluidTypeEntry.value() instanceof MekanismFluidType fluidType) {
                event.registerFluidType(new IClientFluidTypeExtensions() {
                    @Nullable
                    @Override
                    public Identifier getRenderOverlayTexture(Minecraft mc) {
                        return fluidType.renderOverlayTexture;
                    }

                    @Override
                    public void modifyFogColor(Camera camera, float partialTick, ClientLevel level, int renderDistance, float darkenWorldAmount, Vector4f fluidFogColor) {
                        fluidFogColor.set(MekanismRenderer.getRed(fluidType.color), MekanismRenderer.getGreen(fluidType.color), MekanismRenderer.getBlue(fluidType.color), fluidFogColor.w);
                    }

                    @Override
                    public void modifyFogRender(Camera camera, @Nullable FogEnvironment environment, float renderDistance, float partialTick, FogData fogData) {
                        //Copy of logic for water except always treating it as if it was a player who has no water vision
                        // and does not take the biome's closer water fog into account
                        fogData.environmentalStart = -8;
                        fogData.environmentalEnd = Math.min(24F, renderDistance);
                        fogData.skyEnd = fogData.environmentalEnd;
                        fogData.cloudEnd = fogData.environmentalEnd;
                    }
                }, fluidType);
            }
        }
    }
}
