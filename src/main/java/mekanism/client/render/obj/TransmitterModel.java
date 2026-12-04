package mekanism.client.render.obj;

import java.util.Arrays;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import mekanism.common.lib.transmitter.ConnectionType;
import mekanism.common.util.EnumUtils;
import net.minecraft.client.renderer.block.dispatch.ModelState;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelDebugName;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.client.resources.model.geometry.UnbakedGeometry;
import net.minecraft.client.resources.model.sprite.TextureSlots;
import net.minecraft.util.context.ContextKeySet;
import net.minecraft.util.context.ContextMap;
import net.neoforged.neoforge.client.model.AbstractUnbakedModel;
import net.neoforged.neoforge.client.model.ExtendedUnbakedGeometry;
import net.neoforged.neoforge.client.model.NeoForgeModelProperties;
import net.neoforged.neoforge.client.model.StandardModelParameters;
import net.neoforged.neoforge.client.model.obj.ObjGeometry;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class TransmitterModel extends AbstractUnbakedModel {

    private final ObjGeometry internal;
    @Nullable
    private final ObjGeometry glass;

    public TransmitterModel(StandardModelParameters parameters, ObjGeometry internalModel, @Nullable ObjGeometry glass) {
        super(parameters);
        this.internal = internalModel;
        this.glass = glass;
    }

    @Override
    public UnbakedGeometry geometry() {
        return (ExtendedUnbakedGeometry) this::bake;
    }

    private QuadCollection bake(TextureSlots textureSlots, ModelBaker baker, ModelState state, ModelDebugName debugName, ContextMap additionalProperties) {
        //We define our baked variant to be how the item is. As we should always have model data when we have a state
        List<String> visible = Arrays.stream(EnumUtils.DIRECTIONS).map(side -> side.getSerializedName() + ConnectionType.NONE.name()).toList();
        Map<String, Boolean> visibility = new HashMap<>();
        for (String name : internal.getConfigurableComponentNames()) {
            visibility.put(name, visible.contains(name));
        }
        ContextMap properties = new ContextMap.Builder()
              .withParameter(NeoForgeModelProperties.PART_VISIBILITY, visibility)
              .create(new ContextKeySet.Builder().optional(NeoForgeModelProperties.PART_VISIBILITY).build());
        QuadCollection quads = internal.bake(textureSlots, baker, state, debugName, properties);
        //Keep track of what is needed to build the in world variants of the model
        TransmitterBakedModel.capture(quads, new TransmitterBakedModel.BakeInfo(internal, glass, textureSlots, state));
        return quads;
    }
}
