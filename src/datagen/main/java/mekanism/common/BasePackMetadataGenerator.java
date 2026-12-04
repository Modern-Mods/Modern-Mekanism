package mekanism.common;

import net.minecraft.server.packs.metadata.pack.PackFormat;
import mekanism.api.text.IHasTranslationKey;
import mekanism.api.text.TextComponentUtil;
import net.minecraft.DetectedVersion;
import net.minecraft.data.PackOutput;
import net.minecraft.data.metadata.PackMetadataGenerator;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.metadata.pack.PackFormat;
import net.minecraft.server.packs.metadata.pack.PackMetadataSection;
import net.minecraft.util.InclusiveRange;

public class BasePackMetadataGenerator extends PackMetadataGenerator {

    public BasePackMetadataGenerator(PackOutput output, IHasTranslationKey description) {
        super(output);
        PackFormat minVersion = null;
        PackFormat maxVersion = null;
        for (PackType packType : PackType.values()) {
            PackFormat version = DetectedVersion.BUILT_IN.packVersion(packType);
            if (maxVersion == null || version.compareTo(maxVersion) > 0) {
                maxVersion = version;
            }
            if (minVersion == null || version.compareTo(minVersion) < 0) {
                minVersion = version;
            }
        }
        add(PackMetadataSection.SERVER_TYPE, new PackMetadataSection(
              TextComponentUtil.build(description),
              new InclusiveRange<>(minVersion, maxVersion)
        ));
    }
}
