package mekanism.client.equipment;

import java.util.List;
import mekanism.common.Mekanism;
import net.minecraft.data.PackOutput;

public class MekanismEquipmentAssetProvider extends BaseEquipmentAssetProvider {

    public MekanismEquipmentAssetProvider(PackOutput output) {
        super(output, Mekanism.MODID);
    }

    @Override
    protected void registerAssets(List<Asset> assets) {
        assets.add(new Asset("hazmat").humanoid(Mekanism.rl("hazmat")));
        assets.add(new Asset("hdpe_elytra").wings(Mekanism.rl("hdpe_elytra")));
    }
}
