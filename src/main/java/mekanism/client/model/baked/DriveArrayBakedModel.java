package mekanism.client.model.baked;

import java.util.ArrayList;
import java.util.List;
import mekanism.api.annotations.NothingNullByDefault;
import mekanism.client.model.MekanismModelCache;
import mekanism.client.render.lib.Quad;
import mekanism.client.render.lib.QuadTransformation;
import mekanism.common.block.attribute.Attribute;
import mekanism.common.tile.qio.TileEntityQIODriveArray;
import mekanism.common.tile.qio.TileEntityQIODriveArray.DriveStatus;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.DelegateBlockStateModel;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import mekanism.client.model.QuadListPart;

public class DriveArrayBakedModel extends DelegateBlockStateModel {

    private static final float[][] DRIVE_PLACEMENTS = {
          {0, 6F / 16}, {-2F / 16, 6F / 16}, {-4F / 16, 6F / 16}, {-7F / 16, 6F / 16}, {-9F / 16, 6F / 16}, {-11F / 16, 6F / 16},
          {0, 0}, {-2F / 16, 0}, {-4F / 16, 0}, {-7F / 16, 0}, {-9F / 16, 0}, {-11F / 16, 0}
    };

    public DriveArrayBakedModel(BlockStateModel original) {
        super(original);
    }

    @Override
    public void collectParts(@NotNull BlockAndTintGetter level, @NotNull BlockPos pos, @NotNull BlockState state, @NotNull RandomSource random,
          @NotNull List<BlockStateModelPart> parts) {
        super.collectParts(level, pos, state, random, parts);
        byte[] driveStatus = level.getModelData(pos).get(TileEntityQIODriveArray.DRIVE_STATUS_PROPERTY);
        if (driveStatus != null) {
            List<BakedQuad> driveQuads = getDriveQuads(driveStatus, Attribute.getFacing(state));
            if (!driveQuads.isEmpty()) {
                parts.add(new QuadListPart(driveQuads, false, particleMaterial(level, pos, state)));
            }
        }
    }

    @Nullable
    @Override
    public Object createGeometryKey(@NotNull BlockAndTintGetter level, @NotNull BlockPos pos, @NotNull BlockState state, @NotNull RandomSource random) {
        return null;
    }

    public static List<BakedQuad> getDriveQuads(byte[] driveStatus, Direction facing) {
        QuadTransformation rotation = QuadTransformation.rotate(facing);
        List<BakedQuad> driveQuads = new ArrayList<>();
        for (int i = 0; i < driveStatus.length; i++) {
            DriveStatus status = DriveStatus.BY_ID.apply(driveStatus[i]);
            if (status != DriveStatus.NONE) {
                float[] translation = DRIVE_PLACEMENTS[i];
                QuadTransformation transformation = QuadTransformation.translate(translation[0], translation[1], 0);
                for (BakedQuad bakedQuad : MekanismModelCache.INSTANCE.QIO_DRIVES[status.ordinal()].getQuads()) {
                    Quad quad = new Quad(bakedQuad);
                    if (quad.transform(transformation, rotation)) {
                        //Bake and add the quad if we transformed it
                        driveQuads.add(quad.bake());
                    } else {
                        // otherwise, just add the source quad
                        driveQuads.add(bakedQuad);
                    }
                }
            }
        }
        return driveQuads;
    }
}
