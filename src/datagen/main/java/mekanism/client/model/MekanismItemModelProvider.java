package mekanism.client.model;

import com.google.common.collect.Table.Cell;
import java.util.List;
import mekanism.client.ClientRegistrationUtil.MekanismItemTintSource;
import mekanism.common.Mekanism;
import mekanism.common.registration.impl.ItemRegistryObject;
import mekanism.common.registries.MekanismItems;
import mekanism.common.resource.PrimaryResource;
import mekanism.common.resource.ResourceType;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.server.packs.resources.ResourceManager;

public class MekanismItemModelProvider extends BaseItemModelProvider {

    public MekanismItemModelProvider(PackOutput output, ResourceManager resourceManager) {
        super(output, Mekanism.MODID, resourceManager);
    }

    @Override
    protected List<ItemTintSource> defaultTints(Item item) {
        //Every item of the main module that gets a default definition is tinted by the handlers
        return List.of(new MekanismItemTintSource(0), new MekanismItemTintSource(1));
    }

    @Override
    protected void registerModels() {
        registerModules(MekanismItems.ITEMS);
        for (Cell<ResourceType, PrimaryResource, ItemRegistryObject<Item>> item : MekanismItems.PROCESSED_RESOURCES.cellSet()) {
            Identifier texture = itemTexture(item.getValue());
            if (textureExists(texture)) {
                generated(item.getValue(), texture);
            } else {
                //If the texture does not exist fallback to the default texture
                resource(item.getValue(), item.getRowKey().getRegistryPrefix());
            }
        }
    }
}
