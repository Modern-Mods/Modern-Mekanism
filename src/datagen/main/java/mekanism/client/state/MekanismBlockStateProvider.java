package mekanism.client.state;

import java.util.Map;
import mekanism.client.model.MekanismBlockModelProvider;
import mekanism.common.Mekanism;
import mekanism.common.registries.MekanismBlocks;
import mekanism.common.registries.MekanismFluids;
import mekanism.common.resource.IResource;
import mekanism.common.resource.ore.OreBlockType;
import mekanism.common.resource.ore.OreType;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

public class MekanismBlockStateProvider extends BaseBlockStateProvider<MekanismBlockModelProvider> {

    public MekanismBlockStateProvider(PackOutput output, ResourceManager resourceManager) {
        super(output, Mekanism.MODID, resourceManager, MekanismBlockModelProvider::new);
    }

    @Override
    protected void registerStatesAndModels() {
        registerFluidBlockStates(MekanismFluids.FLUIDS);

        for (Map.Entry<IResource, ? extends Holder<Block>> entry : MekanismBlocks.PROCESSED_RESOURCE_BLOCKS.entrySet()) {
            String registrySuffix = entry.getKey().getRegistrySuffix();
            Identifier texture = modLoc("block/block_" + registrySuffix);
            Identifier file;
            if (models().textureExists(texture)) {
                //If we have an override we can just use a basic cube that has no color tints in it
                file = models().cubeAll("block/storage/" + registrySuffix, texture);
            } else {
                //If the texture does not exist fallback to the default texture and use a colorable base model
                file = models().model("block/storage/" + registrySuffix, modLoc("block/colored_cube"), "all", modLoc("block/resource_block"));
            }
            simpleBlock(entry.getValue(), file);

            models().model("item/block_" + registrySuffix, file);
        }
        for (Map.Entry<OreType, OreBlockType> entry : MekanismBlocks.ORES.entrySet()) {
            String registrySuffix = entry.getKey().getResource().getRegistrySuffix();
            OreBlockType oreBlockType = entry.getValue();
            addOreBlock(oreBlockType.stone(), "block/ore/" + registrySuffix);
            addOreBlock(oreBlockType.deepslate(), "block/deepslate_ore/" + registrySuffix);
        }

        String barrelName = MekanismBlocks.PERSONAL_BARREL.getName();
        Identifier barrelModel = models().cubeBottomTop("block/" + barrelName,
              Mekanism.rl("block/personal_barrel/side"),
              Mekanism.rl("block/personal_barrel/bottom"),
              Mekanism.rl("block/personal_barrel/top")
        );
        Identifier openBarrel = models().model("block/" + barrelName + "_open", barrelModel, "top", Mekanism.rl("block/personal_barrel/top_open"));
        blockState(MultiVariantGenerator.dispatch(MekanismBlocks.PERSONAL_BARREL.value())
              .with(PropertyDispatch.initial(BlockStateProperties.FACING, BlockStateProperties.OPEN).generate((dir, open) -> rotated(open ? openBarrel : barrelModel,
                    dir == Direction.DOWN ? 180 : dir.getAxis().isHorizontal() ? 90 : 0,
                    dir.getAxis().isVertical() ? 0 : (((int) dir.toYRot()) + 180) % 360,
                    false))));
        simpleBlockItem(MekanismBlocks.PERSONAL_BARREL, barrelModel);

        String stabilizerName = MekanismBlocks.DIMENSIONAL_STABILIZER.getName();
        Identifier stabilizerModel = models().cubeBottomTop("block/" + stabilizerName,
              Mekanism.rl("block/dimensional_stabilizer/side"),
              Mekanism.rl("block/dimensional_stabilizer/bottom"),
              Mekanism.rl("block/dimensional_stabilizer/top")
        );
        Identifier activeStabilizer = models().model("block/" + stabilizerName + "_active", stabilizerModel,
              "top", Mekanism.rl("block/dimensional_stabilizer/top_active"),
              "side", Mekanism.rl("block/dimensional_stabilizer/side_active"));
        simpleBlockItem(MekanismBlocks.DIMENSIONAL_STABILIZER, stabilizerModel);
        Block stabilizer = MekanismBlocks.DIMENSIONAL_STABILIZER.value();
        BooleanProperty active = (BooleanProperty) stabilizer.getStateDefinition().getProperty("active");
        blockState(MultiVariantGenerator.dispatch(stabilizer)
              .with(PropertyDispatch.initial(active).generate(isActive -> variant(isActive ? activeStabilizer : stabilizerModel))));
    }

    private void addOreBlock(Holder<Block> oreBlock, String path) {
        Identifier file = models().cubeAll(path, modLoc("block/" + getPath(oreBlock)));
        simpleBlock(oreBlock, file);
        simpleBlockItem(oreBlock, file);
    }
}
