package mekanism.client.model;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import mekanism.common.HandwrittenResources;
import mekanism.common.item.ItemModule;
import mekanism.common.registration.impl.ItemDeferredRegister;
import mekanism.common.util.RegistryUtils;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ItemModelOutput;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.SelectItemModel;
import net.minecraft.client.renderer.item.properties.select.TrimMaterialProperty;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.trim.TrimMaterial;
import net.minecraft.world.item.equipment.trim.TrimMaterials;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.NotNull;

/**
 * Generates the models and the client item definitions (items/*.json) of the items of a module. Items that do not get an explicit definition get a plain one pointing
 * to their item model (see {@link #registerDefaultDefinitions()}), the items that need a special definition (specials, composites, fluid containers, ...) are
 * the only ones that are still written by hand.
 */
public abstract class BaseItemModelProvider extends ModelProvider {

    private static final List<ResourceKey<TrimMaterial>> TRIM_MATERIAL_KEYS = List.of(TrimMaterials.QUARTZ, TrimMaterials.IRON, TrimMaterials.NETHERITE,
          TrimMaterials.REDSTONE, TrimMaterials.COPPER, TrimMaterials.GOLD, TrimMaterials.EMERALD, TrimMaterials.DIAMOND, TrimMaterials.LAPIS, TrimMaterials.AMETHYST);

    private final ResourceManager resourceManager;
    private final Path handwritten;
    private final Set<Item> definedItems = new HashSet<>();
    private final Set<String> generatedItemModels = new HashSet<>();
    private ModelWriter writer;
    private ItemModelOutput itemModelOutput;

    protected BaseItemModelProvider(PackOutput output, String modid, ResourceManager resourceManager) {
        super(output, modid);
        this.resourceManager = resourceManager;
        this.handwritten = HandwrittenResources.handwritten(output, modid);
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
        itemModelOutput = itemModels.itemModelOutput;
        registerModels();
        registerDefaultDefinitions();
    }

    protected abstract void registerModels();

    /**
     * Tints that the default (plain) client item definition of an item gets, none by default.
     */
    protected List<ItemTintSource> defaultTints(Item item) {
        return List.of();
    }

    /**
     * Gives a plain client item definition (model item/&lt;name&gt;) to every item of this mod that has no explicit definition, has a model and does not have a
     * hand-written definition. The special definitions (specials, composites, fluid containers, ...) that are only available as json are emitted by the
     * {@link mekanism.common.HandwrittenResourceProvider}, so they are skipped here.
     */
    private void registerDefaultDefinitions() {
        for (Item item : BuiltInRegistries.ITEM) {
            Identifier id = BuiltInRegistries.ITEM.getKey(item);
            if (!id.getNamespace().equals(modId) || definedItems.contains(item)) {
                continue;
            }
            String name = id.getPath();
            if (!generatedItemModels.contains(name) && !handwrittenExists("models/item/" + name + ".json") &&
                resourceManager.getResource(modLoc("models/item/" + name + ".json")).isEmpty()) {
                //No model for this item
                continue;
            }
            if (handwrittenExists("items/" + name + ".json")) {
                continue;
            }
            define(item, ItemModelUtils.tintedModel(modLoc("item/" + name), defaultTints(item).toArray(new ItemTintSource[0])));
        }
    }

    private boolean handwrittenExists(String path) {
        return Files.exists(handwritten.resolve("assets").resolve(modId).resolve(path));
    }

    private void define(Item item, ItemModel.Unbaked model) {
        if (definedItems.add(item)) {
            itemModelOutput.accept(item, model);
        }
    }

    protected Identifier modLoc(String path) {
        return writer == null ? Identifier.fromNamespaceAndPath(modId, path) : writer.modLoc(path);
    }

    protected Identifier mcLoc(String path) {
        return writer.mcLoc(path);
    }

    public boolean textureExists(Identifier texture) {
        return writer.textureExists(texture);
    }

    protected Identifier model(String name, Identifier parent, Object... textures) {
        generatedItemModels.add(name);
        return writer.model("item/" + name, parent, textures);
    }

    /**
     * Generates the client item definition (items/*.json) of an item so that it uses the given model.
     */
    protected void itemDefinition(Holder<Item> item, Identifier model) {
        define(item.value(), ItemModelUtils.plainModel(model));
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
            List<SelectItemModel.SwitchCase<ResourceKey<TrimMaterial>>> cases = new ArrayList<>();
            for (ResourceKey<TrimMaterial> trim : TRIM_MATERIAL_KEYS) {
                String trimName = trim.identifier().getPath();
                Identifier trimModel = model(path + "_" + trimName + "_trim", mcLoc("item/generated"), "layer0", texture,
                      "layer1", mcLoc("trims/items/" + armorType.getName() + "_trim_" + trimName));
                cases.add(ItemModelUtils.when(trim, ItemModelUtils.plainModel(trimModel)));
            }
            //Armor changes its model depending on the trim material
            define(holder.value(), ItemModelUtils.select(new TrimMaterialProperty(), ItemModelUtils.plainModel(modLoc("item/" + path)), cases));
        } else {
            handheld(holder, texture);
        }
    }
}
