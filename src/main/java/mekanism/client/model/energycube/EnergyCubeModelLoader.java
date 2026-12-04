package mekanism.client.model.energycube;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import mekanism.api.RelativeSide;
import mekanism.common.util.EnumUtils;
import net.minecraft.client.resources.model.cuboid.CuboidModelElement;
import net.minecraft.client.resources.model.geometry.UnbakedGeometry;
import net.minecraft.util.GsonHelper;
import net.neoforged.neoforge.client.model.AbstractUnbakedModel;
import net.neoforged.neoforge.client.model.StandardModelParameters;
import net.neoforged.neoforge.client.model.UnbakedModelLoader;
import org.jetbrains.annotations.NotNull;

public class EnergyCubeModelLoader implements UnbakedModelLoader<EnergyCubeModelLoader.EnergyCubeModel> {

    public static final EnergyCubeModelLoader INSTANCE = new EnergyCubeModelLoader();

    private EnergyCubeModelLoader() {
    }

    @NotNull
    @Override
    public EnergyCubeModel read(@NotNull JsonObject jsonObject, @NotNull JsonDeserializationContext ctx) {
        List<CuboidModelElement> frame = readElements(jsonObject, ctx, "frame");
        Map<RelativeSide, List<CuboidModelElement>> leds = new EnumMap<>(RelativeSide.class);
        Map<RelativeSide, List<CuboidModelElement>> ports = new EnumMap<>(RelativeSide.class);
        for (RelativeSide side : EnumUtils.SIDES) {
            String name = side.name().toLowerCase(Locale.ROOT);
            leds.put(side, readElements(jsonObject, ctx, name + "LEDs"));
            ports.put(side, readElements(jsonObject, ctx, name + "Port"));
        }
        return new EnergyCubeModel(StandardModelParameters.parse(jsonObject, ctx), new EnergyCubeGeometry(frame, leds, ports));
    }

    private List<CuboidModelElement> readElements(JsonObject jsonObject, JsonDeserializationContext ctx, String key) {
        List<CuboidModelElement> elements = new ArrayList<>();
        for (JsonElement element : GsonHelper.getAsJsonArray(jsonObject, key)) {
            elements.add(ctx.deserialize(element, CuboidModelElement.class));
        }
        if (elements.isEmpty()) {
            throw new JsonParseException("Energy cube models requires a \"" + key + "\" element with at least one element.");
        }
        return elements;
    }

    public static class EnergyCubeModel extends AbstractUnbakedModel {

        private final EnergyCubeGeometry geometry;

        private EnergyCubeModel(StandardModelParameters parameters, EnergyCubeGeometry geometry) {
            super(parameters);
            this.geometry = geometry;
        }

        @Override
        public UnbakedGeometry geometry() {
            return geometry;
        }
    }
}
