package mekanism.client.model;

import com.google.gson.JsonObject;
import java.util.function.BiConsumer;
import net.minecraft.client.data.models.model.ModelInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import org.jetbrains.annotations.Nullable;

/**
 * Helper for writing simple (parent + textures) models.
 */
public class ModelWriter {

    protected final String modid;
    private final BiConsumer<Identifier, ModelInstance> output;
    private final ResourceManager resourceManager;

    public ModelWriter(String modid, BiConsumer<Identifier, ModelInstance> output, ResourceManager resourceManager) {
        this.modid = modid;
        this.output = output;
        this.resourceManager = resourceManager;
    }

    public Identifier modLoc(String path) {
        return Identifier.fromNamespaceAndPath(modid, path);
    }

    public Identifier mcLoc(String path) {
        return Identifier.withDefaultNamespace(path);
    }

    public boolean textureExists(Identifier texture) {
        return resourceManager.getResource(texture.withPath(path -> "textures/" + path + ".png")).isPresent();
    }

    /**
     * @param name     Model path in this mod's namespace, including the folder (for example block/foo)
     * @param parent   Optional parent model
     * @param textures Pairs of texture key and texture
     */
    public Identifier model(String name, @Nullable Identifier parent, Object... textures) {
        Identifier id = modLoc(name);
        JsonObject json = new JsonObject();
        if (parent != null) {
            json.addProperty("parent", parent.toString());
        }
        if (textures.length > 0) {
            JsonObject textureJson = new JsonObject();
            for (int i = 0; i < textures.length; i += 2) {
                textureJson.addProperty((String) textures[i], textures[i + 1].toString());
            }
            json.add("textures", textureJson);
        }
        output.accept(id, () -> json);
        return id;
    }
}
