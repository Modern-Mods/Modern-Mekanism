package mekanism.client.model;

import net.minecraft.client.renderer.block.dispatch.ModelState;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.dispatch.BlockModelRotation;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.client.resources.model.sprite.TextureSlots;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.util.context.ContextMap;
import net.minecraft.util.context.ContextKeySet;
import net.neoforged.neoforge.client.event.ModelEvent.BakingCompleted;
import net.neoforged.neoforge.client.event.ModelEvent.RegisterStandalone;
import net.neoforged.neoforge.client.model.NeoForgeModelProperties;
import net.neoforged.neoforge.client.model.obj.ObjGeometry;
import net.neoforged.neoforge.client.model.obj.ObjLoader;
import net.neoforged.neoforge.client.model.standalone.SimpleUnbakedStandaloneModel;
import net.neoforged.neoforge.client.model.standalone.StandaloneModelKey;

public class BaseModelCache {

    private static final ContextKeySet VISIBILITY_KEYS = new ContextKeySet.Builder().optional(NeoForgeModelProperties.PART_VISIBILITY).build();

    private final Map<Identifier, MekanismModelData> modelMap = new Object2ObjectOpenHashMap<>();

    private final String modid;

    protected BaseModelCache(String modid) {
        this.modid = modid;
    }

    private Identifier rl(String path) {
        return Identifier.fromNamespaceAndPath(modid, path);
    }

    public void onBake(BakingCompleted evt) {
        for (MekanismModelData m : modelMap.values()) {
            m.reload(evt);
        }
    }

    public void setup(RegisterStandalone event) {
        for (MekanismModelData mekanismModelData : modelMap.values()) {
            mekanismModelData.setup(event);
        }
    }

    protected OBJModelData registerOBJ(String path) {
        return registerOBJ(rl(path));
    }

    protected OBJModelData registerOBJ(Identifier rl) {
        return register(rl, OBJModelData::new);
    }

    protected JSONModelData registerJSON(String path) {
        return registerJSON(rl(path));
    }

    protected JSONModelData registerJSON(Identifier rl) {
        return register(rl, JSONModelData::new);
    }

    protected <DATA extends MekanismModelData> DATA register(Identifier rl, Function<Identifier, DATA> creator) {
        DATA data = creator.apply(rl);
        modelMap.put(rl, data);
        return data;
    }

    public static List<BakedQuad> bake(ObjGeometry geometry, MekanismGeometryConfig config, ModelState state) {
        Map<String, Boolean> visibility = geometry.getConfigurableComponentNames().stream()
              .collect(Collectors.toMap(Function.identity(), config::isPartVisible, (a, b) -> a));
        ContextMap properties = new ContextMap.Builder()
              .withParameter(NeoForgeModelProperties.PART_VISIBILITY, visibility)
              .create(VISIBILITY_KEYS);
        return geometry.bake(TextureSlots.EMPTY, new RuntimeModelBaker(config), state, () -> "mekanism runtime obj", properties).getAll();
    }

    public static class MekanismModelData {

        protected final Identifier rl;

        protected MekanismModelData(Identifier rl) {
            this.rl = rl;
        }

        protected void reload(BakingCompleted evt) {
        }

        protected void setup(RegisterStandalone event) {
        }
    }

    public static class OBJModelData extends MekanismModelData {

        private final Map<MekanismGeometryConfig, List<BakedQuad>> bakedMap = new Object2ObjectOpenHashMap<>();
        private ObjGeometry model;

        protected OBJModelData(Identifier rl) {
            super(rl);
        }

        @Override
        protected void reload(BakingCompleted evt) {
            super.reload(evt);
            bakedMap.clear();
            //Loaded lazily, as the obj loader might not have been cleared yet
            model = null;
        }

        public ObjGeometry getModel() {
            if (model == null) {
                model = ObjLoader.INSTANCE.loadGeometry(new ObjGeometry.Settings(rl, true, useDiffuseLighting(), true, true, null));
            }
            return model;
        }

        public List<BakedQuad> bake(MekanismGeometryConfig config) {
            List<BakedQuad> quads = bakedMap.get(config);
            if (quads == null) {
                quads = BaseModelCache.bake(getModel(), config, BlockModelRotation.IDENTITY);
                bakedMap.put(config, quads);
            }
            return quads;
        }

        protected boolean useDiffuseLighting() {
            return true;
        }
    }

    public static class JSONModelData extends MekanismModelData {

        private final StandaloneModelKey<QuadCollection> key;

        private JSONModelData(Identifier rl) {
            super(rl);
            this.key = new StandaloneModelKey<>(rl::toString);
        }

        @Override
        protected void setup(RegisterStandalone event) {
            event.register(key, SimpleUnbakedStandaloneModel.quadCollection(rl));
        }

        public List<BakedQuad> getQuads() {
            QuadCollection quads = Minecraft.getInstance().getModelManager().getStandaloneModel(key);
            return quads == null ? List.of() : quads.getAll();
        }

        public List<BakedQuad> getQuads(RandomSource random) {
            return getQuads();
        }
    }
}
