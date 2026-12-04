package mekanism.client.state;

import com.mojang.math.Quadrant;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.stream.Stream;
import mekanism.client.model.BaseBlockModelProvider;
import mekanism.common.registration.impl.FluidDeferredRegister;
import mekanism.common.registration.impl.FluidDeferredRegister.MekanismFluidType;
import mekanism.common.util.RegistryUtils;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.MultiVariant;
import net.minecraft.client.data.models.blockstates.BlockModelDefinitionGenerator;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.model.ModelInstance;
import net.minecraft.client.renderer.block.dispatch.Variant;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.jetbrains.annotations.NotNull;

/**
 * Generates block states and block models, the client item definitions (items/*.json) are written by hand.
 */
public abstract class BaseBlockStateProvider<PROVIDER extends BaseBlockModelProvider> extends ModelProvider {

    private final BiFunction<BiConsumer<Identifier, ModelInstance>, ResourceManager, PROVIDER> providerCreator;
    private final ResourceManager resourceManager;
    private BlockModelGenerators blockModels;
    private PROVIDER modelProvider;

    public BaseBlockStateProvider(PackOutput output, String modid, ResourceManager resourceManager,
          BiFunction<BiConsumer<Identifier, ModelInstance>, ResourceManager, PROVIDER> providerCreator) {
        super(output, modid);
        this.resourceManager = resourceManager;
        this.providerCreator = providerCreator;
    }

    @NotNull
    @Override
    public String getName() {
        return "Block state provider: " + modId;
    }

    @NotNull
    @Override
    protected Stream<? extends Holder<Block>> getKnownBlocks() {
        return Stream.empty();
    }

    @NotNull
    @Override
    protected Stream<? extends Holder<Item>> getKnownItems() {
        return Stream.empty();
    }

    @Override
    protected void registerModels(@NotNull BlockModelGenerators blockModels, @NotNull ItemModelGenerators itemModels) {
        this.blockModels = blockModels;
        this.modelProvider = providerCreator.apply(blockModels.modelOutput, resourceManager);
        registerStatesAndModels();
    }

    protected abstract void registerStatesAndModels();

    public PROVIDER models() {
        return modelProvider;
    }

    protected Identifier modLoc(String path) {
        return modelProvider.modLoc(path);
    }

    protected void blockState(BlockModelDefinitionGenerator generator) {
        blockModels.blockStateOutput.accept(generator);
    }

    protected String getPath(Holder<Block> holder) {
        return RegistryUtils.getName(holder, BuiltInRegistries.BLOCK).getPath();
    }

    protected static MultiVariant variant(Identifier model) {
        return BlockModelGenerators.plainVariant(model);
    }

    protected static MultiVariant rotated(Identifier model, int xRot, int yRot, boolean uvLock) {
        return new MultiVariant(WeightedList.of(new Variant(model)
              .withXRot(quadrant(xRot))
              .withYRot(quadrant(yRot))
              .withUvLock(uvLock)));
    }

    private static Quadrant quadrant(int degrees) {
        return Quadrant.values()[Math.floorMod(degrees, 360) / 90];
    }

    public void simpleBlock(Holder<Block> block, Identifier model) {
        blockState(MultiVariantGenerator.dispatch(block.value(), variant(model)));
    }

    /**
     * Generates the item model for a block, which just points at the block model
     */
    protected void simpleBlockItem(Holder<Block> block, Identifier model) {
        models().model("item/" + getPath(block), model);
    }

    protected void registerFluidBlockStates(FluidDeferredRegister register) {
        for (DeferredHolder<Block, ? extends Block> blockEntry : register.getBlockEntries()) {
            //Note: We expect this to always be the case
            if (blockEntry.value() instanceof LiquidBlock block && block.fluid.getFluidType() instanceof MekanismFluidType fluidType) {
                Identifier model = models().model("block/" + blockEntry.getId().getPath(), null, "particle", fluidType.stillTexture);
                blockState(MultiVariantGenerator.dispatch(block, variant(model)));
            }
        }
    }
}
