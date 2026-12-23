package mekanism.common;

import com.google.common.hash.Hashing;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;
import net.minecraft.util.Util;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import org.jetbrains.annotations.NotNull;

/**
 * Emits the resources of a source folder (models, blockstates, item definitions that are only available as json) into the generated resources, so
 * that the resources of the modules do not contain any file that is not generated. Authoring files that are not part of the pack (blender and blockbench) are skipped.
 */
public class HandwrittenResourceProvider implements DataProvider {

    private final PackOutput output;
    private final String name;
    private final Path source;
    private final String targetFolder;

    /**
     * @param targetFolder Folder of the generated resources that the files of the source are emitted into, empty to keep their relative path.
     */
    public HandwrittenResourceProvider(PackOutput output, String name, Path source, String targetFolder) {
        this.output = output;
        this.name = name;
        this.source = source;
        this.targetFolder = targetFolder;
    }

    @NotNull
    @Override
    public CompletableFuture<?> run(@NotNull CachedOutput cache) {
        if (!Files.isDirectory(source)) {
            return CompletableFuture.completedFuture(null);
        }
        return CompletableFuture.runAsync(() -> {
            List<Path> files;
            try (Stream<Path> walk = Files.walk(source)) {
                files = walk.filter(Files::isRegularFile).filter(HandwrittenResourceProvider::isPackFile).sorted().toList();
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
            Path target = output.getOutputFolder().resolve(targetFolder);
            for (Path file : files) {
                try {
                    byte[] bytes = Files.readAllBytes(file);
                    cache.writeIfNeeded(target.resolve(source.relativize(file).toString()), bytes, Hashing.sha1().hashBytes(bytes));
                } catch (IOException e) {
                    throw new UncheckedIOException(e);
                }
            }
        }, Util.backgroundExecutor());
    }

    private static boolean isPackFile(Path file) {
        String fileName = file.getFileName().toString();
        return !fileName.endsWith(".blend") && !fileName.endsWith(".blend1") && !fileName.endsWith(".bbmodel");
    }

    @NotNull
    @Override
    public String getName() {
        return "Handwritten resources: " + name;
    }
}
