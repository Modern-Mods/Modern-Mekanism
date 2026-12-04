package mekanism.client.model.data;

import java.util.HashMap;
import java.util.Map;
import mekanism.api.annotations.NothingNullByDefault;
import net.minecraft.client.renderer.block.dispatch.ModelState;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelDebugName;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.client.resources.model.geometry.UnbakedGeometry;
import net.minecraft.client.resources.model.sprite.TextureSlots;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.model.AbstractUnbakedModel;
import net.neoforged.neoforge.client.model.StandardModelParameters;
import net.neoforged.neoforge.model.data.ModelProperty;

@NothingNullByDefault
public class DataBasedGeometry extends AbstractUnbakedModel implements UnbakedGeometry {

    private final Map<ModelProperty<Void>, Identifier> propertyBasedModels;
    private final Identifier noData;

    DataBasedGeometry(StandardModelParameters parameters, Identifier noData, Map<ModelProperty<Void>, Identifier> propertyBasedModels) {
        super(parameters);
        this.noData = noData;
        this.propertyBasedModels = propertyBasedModels;
    }

    @Override
    public UnbakedGeometry geometry() {
        return this;
    }

    @Override
    public void resolveDependencies(Resolver resolver) {
        resolver.markDependency(noData);
        propertyBasedModels.values().forEach(resolver::markDependency);
    }

    @Override
    public QuadCollection bake(TextureSlots textureSlots, ModelBaker baker, ModelState modelState, ModelDebugName name) {
        QuadCollection quads = bake(baker, modelState, noData);
        Map<ModelProperty<Void>, QuadCollection> propertyBased = new HashMap<>(propertyBasedModels.size());
        for (Map.Entry<ModelProperty<Void>, Identifier> entry : propertyBasedModels.entrySet()) {
            propertyBased.put(entry.getKey(), bake(baker, modelState, entry.getValue()));
        }
        DataBasedBakedModel.capture(quads, propertyBased);
        return quads;
    }

    private static QuadCollection bake(ModelBaker baker, ModelState modelState, Identifier modelName) {
        ResolvedModel model = baker.getModel(modelName);
        return model.bakeTopGeometry(model.getTopTextureSlots(), baker, modelState);
    }
}
