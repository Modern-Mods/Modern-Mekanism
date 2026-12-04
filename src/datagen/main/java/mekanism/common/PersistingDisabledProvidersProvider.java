package mekanism.common;

import com.google.common.hash.Hashing;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;
import mekanism.common.integration.projecte.MekanismCustomConversions;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.util.Util;
import net.neoforged.neoforge.data.event.GatherDataEvent;

/**
 * Used for helping to persist specific integrations we have that aren't updated yet. Any previously generated file belonging to a disabled integration is "written" again
 * with its current contents, so that the hash cache does not purge it as stale.
 */
public class PersistingDisabledProvidersProvider implements DataProvider {

    public static void addDisableableProviders(GatherDataEvent event, Set<String> disabledCompats) {
        List<String> pathsToSkip = new ArrayList<>();
        //TODO(port26): EMI and CraftTweaker have no 26.1.2 version, their providers are excluded from compilation and their output is persisted
        pathsToSkip.add("/emi/aliases/");
        pathsToSkip.add("/emi/recipe/defaults/");
        pathsToSkip.add("/scripts/");
        if (Mekanism.hooks.projecte.isLoaded()) {
            event.createProvider(MekanismCustomConversions::new);
        } else {
            pathsToSkip.add("/pe_custom_conversions/");
        }
        for (String compat : disabledCompats) {
            pathsToSkip.add("/recipe/compat/" + compat + "/");
            pathsToSkip.add("/advancement/recipes/compat/" + compat + "/");
        }
        //Data generator to help with persisting data when porting across MC versions when optional deps aren't updated yet
        // DO NOT ADD OTHERS AFTER THIS ONE
        event.addProvider(new PersistingDisabledProvidersProvider(event.getGenerator().getPackOutput(), Mekanism.MODID, pathsToSkip));
    }

    public static void addDisabledEmiProvider(GatherDataEvent event, String modid) {
        //TODO(port26): EMI has no 26.1.2 version, persist the previously generated aliases and default recipes
        //Data generator to help with persisting data when porting across MC versions when optional deps aren't updated yet
        // DO NOT ADD OTHERS AFTER THIS ONE
        event.addProvider(new PersistingDisabledProvidersProvider(event.getGenerator().getPackOutput(), modid,
              List.of("/emi/aliases/", "/emi/recipe/defaults/")));
    }

    private final Path baseOutputPath;
    private final List<String> pathsToPersist;
    private final String modid;

    private PersistingDisabledProvidersProvider(PackOutput output, String modid, List<String> pathsToPersist) {
        this.baseOutputPath = output.getOutputFolder();
        this.modid = modid;
        this.pathsToPersist = pathsToPersist;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        return CompletableFuture.runAsync(() -> persist(cache), Util.backgroundExecutor());
    }

    @SuppressWarnings({"UnstableApiUsage", "deprecation"})
    private void persist(CachedOutput cache) {
        if (!Files.isDirectory(baseOutputPath)) {
            return;
        }
        try (Stream<Path> files = Files.walk(baseOutputPath)) {
            for (Path path : files.filter(this::shouldPersist).toList()) {
                byte[] bytes = Files.readAllBytes(path);
                cache.writeIfNeeded(path, bytes, Hashing.sha1().hashBytes(bytes));
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private boolean shouldPersist(Path path) {
        if (!Files.isRegularFile(path)) {
            return false;
        }
        //Get the string representation of the path and sanitize it
        String stringPath = "/" + baseOutputPath.relativize(path).toString().replace(File.separatorChar, '/');
        return pathsToPersist.stream().anyMatch(stringPath::contains);
    }

    @Override
    public String getName() {
        return "Persisting disabled provider: " + modid;
    }
}
