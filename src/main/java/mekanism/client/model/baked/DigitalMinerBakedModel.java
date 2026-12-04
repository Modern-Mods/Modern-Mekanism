package mekanism.client.model.baked;

import mekanism.common.base.holiday.ClientHolidayInfo;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;

public class DigitalMinerBakedModel extends TransformedBlockStateModel {

    public DigitalMinerBakedModel(BlockStateModel original) {
        super(original, ClientHolidayInfo::getMinerTransform);
    }
}
