package mekanism.common;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import org.jetbrains.annotations.NotNull;

/**
 * Emits the json assets that are maintained as data sources outside of the packaged resources:
 * <ul>
 *     <li>{@code src/datagen/source/<modid>/assets/<modid>/**}: models and blockstates that no builder based provider covers (custom loaders, large element lists).</li>
 * </ul>
 * Nothing in here ends up in {@code src/<module>/resources}, everything that gets packaged comes out of {@code src/datagen/generated}.
 */
public class SourceAssetsProvider implements DataProvider {

    private final PackOutput output;
    private final String modid;

    public SourceAssetsProvider(PackOutput output, String modid) {
        this.output = output;
        this.modid = modid;
    }

    @NotNull
    @Override
    public String getName() {
        return "Source assets: " + modid;
    }

    private Path sourceRoot() {
        Path current = output.getOutputFolder().toAbsolutePath();
        while (current != null && !"generated".equals(current.getFileName().toString())) {
            current = current.getParent();
        }
        if (current == null || current.getParent() == null || current.getParent().getParent() == null) {
            throw new IllegalStateException("Unable to find the src folder from the datagen output " + output.getOutputFolder());
        }
        //src/datagen/generated -> src
        return current.getParent().getParent();
    }

    @NotNull
    @Override
    public CompletableFuture<?> run(@NotNull CachedOutput cache) {
        Path src = sourceRoot();
        List<CompletableFuture<?>> futures = new ArrayList<>();
        Path assets = src.resolve("datagen").resolve("source").resolve(modid);
        if (Files.isDirectory(assets)) {
            try (Stream<Path> walk = Files.walk(assets)) {
                walk.filter(p -> Files.isRegularFile(p) && p.getFileName().toString().endsWith(".json")).sorted().forEach(p -> {
                    String relative = assets.relativize(p).toString().replace('\\', '/');
                    futures.add(emit(cache, p, output.getOutputFolder().resolve(relative)));
                });
            } catch (IOException e) {
                throw new IllegalStateException("Failed to read " + assets, e);
            }
        }
        return CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new));
    }

    private CompletableFuture<?> emit(CachedOutput cache, Path source, Path target) {
        JsonElement json;
        try (Reader reader = Files.newBufferedReader(source, StandardCharsets.UTF_8)) {
            json = JsonParser.parseReader(reader);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read " + source, e);
        }
        return DataProvider.saveStable(cache, json, target);
    }
}
