package mekanism.common;

import java.nio.file.Path;
import net.minecraft.data.PackOutput;

/**
 * Location of the sources of the resources that are not (yet) built from code: the models/blockstates/item definitions that are only available as json in
 * {@code src/datagen/<module>/handwritten}. They are not part of the resources of the modules, they are emitted into the generated resources by the
 * {@link HandwrittenResourceProvider}.
 */
public final class HandwrittenResources {

    private HandwrittenResources() {
    }

    /**
     * @return The module (folder of src) that a mod id belongs to.
     */
    public static String module(String modid) {
        return modid.equals(Mekanism.MODID) ? "main" : modid.substring(Mekanism.MODID.length());
    }

    /**
     * @return The folder src/datagen of the project, found from the folder the data is generated to (src/datagen/generated/&lt;modid&gt;).
     */
    private static Path datagen(PackOutput output) {
        return output.getOutputFolder().getParent().getParent();
    }

    public static Path handwritten(PackOutput output, String modid) {
        return datagen(output).resolve(module(modid)).resolve("handwritten");
    }
}
