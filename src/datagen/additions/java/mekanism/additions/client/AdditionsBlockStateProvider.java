package mekanism.additions.client;

import java.util.Map;
import mekanism.additions.common.MekanismAdditions;
import mekanism.additions.common.block.BlockGlowPanel;
import mekanism.additions.common.block.plastic.BlockPlasticFenceGate;
import mekanism.additions.common.block.plastic.BlockPlasticStairs;
import mekanism.additions.common.registries.AdditionsBlocks;
import mekanism.client.state.BaseBlockStateProvider;
import mekanism.common.registration.impl.BlockRegistryObject;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.MultiVariant;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.state.properties.StairsShape;

public class AdditionsBlockStateProvider extends BaseBlockStateProvider<AdditionsBlockModelProvider> {

    public AdditionsBlockStateProvider(PackOutput output, ResourceManager resourceManager) {
        super(output, MekanismAdditions.MODID, resourceManager, AdditionsBlockModelProvider::new);
    }

    @Override
    protected void registerStatesAndModels() {
        glowPanels();
        coloredBlocks(AdditionsBlocks.PLASTIC_BLOCKS, "block");
        coloredBlocks(AdditionsBlocks.SLICK_PLASTIC_BLOCKS, "slick");
        coloredBlocks(AdditionsBlocks.PLASTIC_GLOW_BLOCKS, "glow");
        coloredBlocks(AdditionsBlocks.REINFORCED_PLASTIC_BLOCKS, "reinforced");
        coloredBlocks(AdditionsBlocks.PLASTIC_ROADS, "road");
        coloredBlocks(AdditionsBlocks.TRANSPARENT_PLASTIC_BLOCKS, "transparent");
        coloredSlabs(AdditionsBlocks.PLASTIC_SLABS, "", "block");
        coloredStairs(AdditionsBlocks.PLASTIC_STAIRS, "");
        coloredFences(AdditionsBlocks.PLASTIC_FENCES, "");
        coloredFenceGates(AdditionsBlocks.PLASTIC_FENCE_GATES, "");
        coloredSlabs(AdditionsBlocks.PLASTIC_GLOW_SLABS, "glow_", "glow");
        coloredStairs(AdditionsBlocks.PLASTIC_GLOW_STAIRS, "glow_");
        coloredSlabs(AdditionsBlocks.TRANSPARENT_PLASTIC_SLABS, "transparent_", "transparent");
        coloredStairs(AdditionsBlocks.TRANSPARENT_PLASTIC_STAIRS, "transparent_");
    }

    private void glowPanels() {
        Identifier model = modLoc("block/glow_panel");
        for (BlockRegistryObject<BlockGlowPanel, ?> blockRO : AdditionsBlocks.GLOW_PANELS.values()) {
            blockState(MultiVariantGenerator.dispatch(blockRO.value()).with(PropertyDispatch.initial(BlockStateProperties.FACING).generate(dir -> rotated(model,
                  dir == Direction.DOWN ? 180 : dir.getAxis().isHorizontal() ? 90 : 0,
                  dir.getAxis().isVertical() ? 0 : (((int) dir.toYRot()) + 180) % 360,
                  false))));
        }
    }

    private void coloredBlocks(Map<?, ? extends Holder<Block>> blocks, String modelName) {
        Identifier model = modLoc("block/plastic/" + modelName);
        for (Holder<Block> block : blocks.values()) {
            simpleBlock(block, model);
        }
    }

    private void coloredSlabs(Map<?, ? extends Holder<Block>> slabs, String existingPrefix, String doubleType) {
        MultiVariant bottomModel = variant(modLoc("block/plastic/" + existingPrefix + "slab"));
        MultiVariant topModel = variant(modLoc("block/plastic/" + existingPrefix + "slab_top"));
        MultiVariant doubleModel = variant(modLoc("block/plastic/" + doubleType));
        for (Holder<Block> slab : slabs.values()) {
            blockState(MultiVariantGenerator.dispatch(slab.value()).with(PropertyDispatch.initial(SlabBlock.TYPE)
                  .select(SlabType.BOTTOM, bottomModel)
                  .select(SlabType.TOP, topModel)
                  .select(SlabType.DOUBLE, doubleModel)));
        }
    }

    private void coloredStairs(Map<?, ? extends BlockRegistryObject<? extends BlockPlasticStairs, ?>> stairs, String existingPrefix) {
        Identifier stairsModel = modLoc("block/plastic/" + existingPrefix + "stairs");
        Identifier stairsInner = modLoc("block/plastic/" + existingPrefix + "stairs_inner");
        Identifier stairsOuter = modLoc("block/plastic/" + existingPrefix + "stairs_outer");
        for (BlockRegistryObject<? extends BlockPlasticStairs, ?> stair : stairs.values()) {
            //Copy of the vanilla stairs block state, only dispatches on the properties that affect the model (not fluid logging)
            blockState(MultiVariantGenerator.dispatch(stair.value()).with(PropertyDispatch.initial(StairBlock.FACING, StairBlock.HALF, StairBlock.SHAPE).generate((facing, half, shape) -> {
                int yRot = (int) facing.getClockWise().toYRot(); // Stairs model is rotated 90 degrees clockwise for some reason
                if (shape == StairsShape.INNER_LEFT || shape == StairsShape.OUTER_LEFT) {
                    yRot += 270; // Left facing stairs are rotated 90 degrees clockwise
                }
                if (shape != StairsShape.STRAIGHT && half == Half.TOP) {
                    yRot += 90; // Top stairs are rotated 90 degrees clockwise
                }
                yRot %= 360;
                boolean uvlock = yRot != 0 || half == Half.TOP; // Don't set uvlock for states that have no rotation
                Identifier model = shape == StairsShape.STRAIGHT ? stairsModel : shape == StairsShape.INNER_LEFT || shape == StairsShape.INNER_RIGHT ? stairsInner : stairsOuter;
                return rotated(model, half == Half.BOTTOM ? 0 : 180, yRot, uvlock);
            })));
        }
    }

    private void coloredFences(Map<?, ? extends Holder<Block>> fences, String existingPrefix) {
        MultiVariant post = variant(modLoc("block/plastic/" + existingPrefix + "fence_post"));
        MultiVariant side = variant(modLoc("block/plastic/" + existingPrefix + "fence_side"));
        for (Holder<Block> fence : fences.values()) {
            blockState(BlockModelGenerators.createFence(fence.value(), post, side));
        }
    }

    private void coloredFenceGates(Map<?, ? extends BlockRegistryObject<? extends BlockPlasticFenceGate, ?>> fenceGates, String existingPrefix) {
        Identifier gate = modLoc("block/plastic/" + existingPrefix + "fence_gate");
        Identifier gateOpen = modLoc("block/plastic/" + existingPrefix + "fence_gate_open");
        Identifier gateWall = modLoc("block/plastic/" + existingPrefix + "fence_gate_wall");
        Identifier gateWallOpen = modLoc("block/plastic/" + existingPrefix + "fence_gate_wall_open");
        for (BlockRegistryObject<? extends BlockPlasticFenceGate, ?> fenceGate : fenceGates.values()) {
            blockState(MultiVariantGenerator.dispatch(fenceGate.value()).with(PropertyDispatch.initial(FenceGateBlock.FACING, FenceGateBlock.IN_WALL, FenceGateBlock.OPEN)
                  .generate((facing, inWall, open) -> {
                      Identifier model = inWall ? (open ? gateWallOpen : gateWall) : (open ? gateOpen : gate);
                      return rotated(model, 0, (int) facing.toYRot(), true);
                  })));
        }
    }
}
