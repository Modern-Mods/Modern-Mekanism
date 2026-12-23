package mekanism.client.particle;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import mekanism.common.Mekanism;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;

/**
 * Generates the particle descriptions (assets/mekanism/particles/*.json), the list of sprites each particle uses.
 */
public class MekanismParticleDescriptionProvider implements DataProvider {

    private static final List<Identifier> GENERIC_SPRITES = List.of(
          Identifier.withDefaultNamespace("generic_7"), Identifier.withDefaultNamespace("generic_6"), Identifier.withDefaultNamespace("generic_5"),
          Identifier.withDefaultNamespace("generic_4"), Identifier.withDefaultNamespace("generic_3"), Identifier.withDefaultNamespace("generic_2"),
          Identifier.withDefaultNamespace("generic_1"), Identifier.withDefaultNamespace("generic_0")
    );

    private final PackOutput.PathProvider pathProvider;

    public MekanismParticleDescriptionProvider(PackOutput output) {
        this.pathProvider = output.createPathProvider(PackOutput.Target.RESOURCE_PACK, "particles");
    }

    @NotNull
    @Override
    public CompletableFuture<?> run(@NotNull CachedOutput cache) {
        List<CompletableFuture<?>> futures = new ArrayList<>();
        futures.add(save(cache, "jetpack_flame", List.of(Identifier.withDefaultNamespace("flame"))));
        futures.add(save(cache, "jetpack_smoke", GENERIC_SPRITES));
        futures.add(save(cache, "laser", List.of(Mekanism.rl("laser"))));
        futures.add(save(cache, "radiation", GENERIC_SPRITES));
        futures.add(save(cache, "scuba_bubble", List.of(Identifier.withDefaultNamespace("bubble"))));
        return CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new));
    }

    private CompletableFuture<?> save(CachedOutput cache, String name, List<Identifier> sprites) {
        JsonArray textures = new JsonArray();
        for (Identifier sprite : sprites) {
            textures.add(sprite.toString());
        }
        JsonObject json = new JsonObject();
        json.add("textures", textures);
        return DataProvider.saveStable(cache, json, pathProvider.json(Mekanism.rl(name)));
    }

    @NotNull
    @Override
    public String getName() {
        return "Particle descriptions: " + Mekanism.MODID;
    }
}
