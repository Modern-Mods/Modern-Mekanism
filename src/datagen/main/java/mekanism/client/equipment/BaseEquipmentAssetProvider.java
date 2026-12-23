package mekanism.client.equipment;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;

/**
 * Generates the equipment assets (assets/&lt;modid&gt;/equipment/*.json), the textures of the worn armor/elytra/horse armor layers.
 */
public abstract class BaseEquipmentAssetProvider implements DataProvider {

    private final PackOutput.PathProvider pathProvider;
    private final String modid;

    protected BaseEquipmentAssetProvider(PackOutput output, String modid) {
        this.pathProvider = output.createPathProvider(PackOutput.Target.RESOURCE_PACK, "equipment");
        this.modid = modid;
    }

    protected abstract void registerAssets(List<Asset> assets);

    @NotNull
    @Override
    public CompletableFuture<?> run(@NotNull CachedOutput cache) {
        List<Asset> assets = new ArrayList<>();
        registerAssets(assets);
        List<CompletableFuture<?>> futures = new ArrayList<>(assets.size());
        for (Asset asset : assets) {
            futures.add(DataProvider.saveStable(cache, asset.toJson(), pathProvider.json(Identifier.fromNamespaceAndPath(modid, asset.name))));
        }
        return CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new));
    }

    @NotNull
    @Override
    public String getName() {
        return "Equipment assets: " + modid;
    }

    /**
     * An equipment asset, the layers are keyed by the layer type (humanoid, humanoid_leggings, horse_body, wings, ...).
     */
    protected static class Asset {

        private final String name;
        private final Map<String, JsonObject> layers = new LinkedHashMap<>();

        public Asset(String name) {
            this.name = name;
        }

        public Asset layer(String type, Identifier texture) {
            JsonObject layer = new JsonObject();
            layer.addProperty("texture", texture.toString());
            layers.put(type, layer);
            return this;
        }

        /**
         * Layer that does not use the texture of the player (elytra wings default to it)
         */
        public Asset wings(Identifier texture) {
            layer("wings", texture);
            layers.get("wings").addProperty("use_player_texture", false);
            return this;
        }

        /**
         * Humanoid armor layers (outer layer and leggings) with the same texture.
         */
        public Asset humanoid(Identifier texture) {
            return layer("humanoid", texture).layer("humanoid_leggings", texture);
        }

        private JsonObject toJson() {
            JsonObject json = new JsonObject();
            JsonObject layersJson = new JsonObject();
            for (Map.Entry<String, JsonObject> entry : layers.entrySet()) {
                JsonArray array = new JsonArray();
                array.add(entry.getValue());
                layersJson.add(entry.getKey(), array);
            }
            json.add("layers", layersJson);
            return json;
        }
    }
}
