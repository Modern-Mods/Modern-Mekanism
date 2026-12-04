package mekanism.client.model;

import java.util.List;
import java.util.stream.Stream;
import mekanism.common.item.ItemModule;
import mekanism.common.registration.impl.ItemDeferredRegister;
import mekanism.common.util.RegistryUtils;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.NotNull;

/**
 * Only generates models, the client item definitions (items/*.json) are written by hand.
 */
public abstract class BaseItemModelProvider extends ModelProvider {

    private static final List<String> TRIM_MATERIALS = List.of("quartz", "iron", "netherite", "redstone", "copper", "gold", "emerald", "diamond", "lapis", "amethyst");

    private final ResourceManager resourceManager;
    private ModelWriter writer;

    protected BaseItemModelProvider(PackOutput output, String modid, ResourceManager resourceManager) {
        super(output, modid);
        this.resourceManager = resourceManager;
    }

    @NotNull
    @Override
    public String getName() {
        return "Item model provider: " + modId;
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
        writer = new ModelWriter(modId, itemModels.modelOutput, resourceManager);
        registerModels();
    }

    protected abstract void registerModels();

    protected Identifier modLoc(String path) {
        return writer.modLoc(path);
    }

    protected Identifier mcLoc(String path) {
        return writer.mcLoc(path);
    }

    public boolean textureExists(Identifier texture) {
        return writer.textureExists(texture);
    }

    protected Identifier model(String name, Identifier parent, Object... textures) {
        return writer.model("item/" + name, parent, textures);
    }

    protected String getPath(Holder<Item> holder) {
        return RegistryUtils.getName(holder, BuiltInRegistries.ITEM).getPath();
    }

    protected Identifier itemTexture(Holder<Item> item) {
        return modLoc("item/" + getPath(item));
    }

    @SafeVarargs
    protected final void registerGenerated(Holder<Item>... items) {
        for (Holder<Item> item : items) {
            generated(item);
        }
    }

    protected void registerModules(ItemDeferredRegister register) {
        for (Holder<Item> itemProvider : register.getEntries()) {
            if (itemProvider.value() instanceof ItemModule) {
                generated(itemProvider);
            }
        }
    }

    protected void generated(Holder<Item> item) {
        generated(item, itemTexture(item));
    }

    protected void generated(Holder<Item> item, Identifier texture) {
        model(getPath(item), mcLoc("item/generated"), "layer0", texture);
    }

    protected void resource(Holder<Item> item, String type) {
        //TODO: Try to come up with a better solution to this. Currently we have an empty texture for layer zero so that we can set
        // the tint only on layer one so that we only end up having the tint show for this fallback texture
        Identifier overlay = modLoc("item/" + type + "_overlay");
        if (textureExists(overlay)) {
            //If we have an overlay type for that resource type then add that as another layer
            model(getPath(item), mcLoc("item/generated"), "layer0", modLoc("item/empty"), "layer1", modLoc("item/" + type), "layer2", overlay);
        } else {
            model(getPath(item), mcLoc("item/generated"), "layer0", modLoc("item/empty"), "layer1", modLoc("item/" + type));
        }
    }

    protected void handheld(Holder<Item> item, Identifier texture) {
        model(getPath(item), mcLoc("item/handheld"), "layer0", texture);
    }

    protected void armorOrHandheld(Holder<Item> holder, Identifier texture) {
        //Note: The default item components are not available during datagen, so the armor type is determined by the name of the item
        String path = getPath(holder);
        ArmorType armorType = null;
        for (ArmorType type : ArmorType.values()) {
            if (type != ArmorType.BODY && path.endsWith("_" + type.getName())) {
                armorType = type;
                break;
            }
        }
        if (armorType != null) {
            generated(holder, texture);
            for (String trim : TRIM_MATERIALS) {
                model(getPath(holder) + "_" + trim + "_trim", mcLoc("item/generated"), "layer0", texture,
                      "layer1", mcLoc("trims/items/" + armorType.getName() + "_trim_" + trim));
            }
        } else {
            handheld(holder, texture);
        }
    }
}
