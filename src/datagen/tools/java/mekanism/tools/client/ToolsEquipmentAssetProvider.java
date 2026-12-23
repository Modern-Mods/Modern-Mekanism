package mekanism.tools.client;

import java.util.List;
import mekanism.client.equipment.BaseEquipmentAssetProvider;
import mekanism.tools.common.MekanismTools;
import net.minecraft.data.PackOutput;

public class ToolsEquipmentAssetProvider extends BaseEquipmentAssetProvider {

    private static final List<String> MATERIALS = List.of("bronze", "lapis_lazuli", "osmium", "refined_glowstone", "refined_obsidian", "steel");

    public ToolsEquipmentAssetProvider(PackOutput output) {
        super(output, MekanismTools.MODID);
    }

    @Override
    protected void registerAssets(List<Asset> assets) {
        for (String material : MATERIALS) {
            //Armor and horse armor use the same texture
            assets.add(new Asset(material).layer("horse_body", MekanismTools.rl(material)).humanoid(MekanismTools.rl(material)));
        }
    }
}
