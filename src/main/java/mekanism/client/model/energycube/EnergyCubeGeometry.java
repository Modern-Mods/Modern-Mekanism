package mekanism.client.model.energycube;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import mekanism.api.RelativeSide;
import net.minecraft.client.renderer.block.dispatch.ModelState;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelDebugName;
import net.minecraft.client.resources.model.cuboid.CuboidModelElement;
import net.minecraft.client.resources.model.cuboid.UnbakedCuboidGeometry;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.client.resources.model.geometry.UnbakedGeometry;
import net.minecraft.client.resources.model.sprite.TextureSlots;

public class EnergyCubeGeometry implements UnbakedGeometry {

    private final List<CuboidModelElement> frame;
    private final Map<RelativeSide, List<CuboidModelElement>> leds;
    private final Map<RelativeSide, List<CuboidModelElement>> ports;

    EnergyCubeGeometry(List<CuboidModelElement> frame, Map<RelativeSide, List<CuboidModelElement>> leds, Map<RelativeSide, List<CuboidModelElement>> ports) {
        this.frame = frame;
        this.leds = leds;
        this.ports = ports;
    }

    @Override
    public QuadCollection bake(TextureSlots textureSlots, ModelBaker baker, ModelState modelState, ModelDebugName name) {
        QuadCollection frameQuads = UnbakedCuboidGeometry.bake(frame, textureSlots, baker, modelState, name);
        EnergyCubeBakedModel.capture(frameQuads, new EnergyCubeBakedModel.FaceData(frameQuads,
              bakeElements(textureSlots, baker, modelState, name, leds), bakeElements(textureSlots, baker, modelState, name, ports)));
        return frameQuads;
    }

    private Map<RelativeSide, QuadCollection> bakeElements(TextureSlots textureSlots, ModelBaker baker, ModelState modelState, ModelDebugName name,
          Map<RelativeSide, List<CuboidModelElement>> sideBasedElements) {
        Map<RelativeSide, QuadCollection> sideBasedFaceData = new EnumMap<>(RelativeSide.class);
        for (Map.Entry<RelativeSide, List<CuboidModelElement>> entry : sideBasedElements.entrySet()) {
            sideBasedFaceData.put(entry.getKey(), UnbakedCuboidGeometry.bake(entry.getValue(), textureSlots, baker, modelState, name));
        }
        return sideBasedFaceData;
    }
}
