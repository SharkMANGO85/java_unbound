package com.java_unbound.attachables.utilities;

import com.java_unbound.JavaUnbound;
import com.java_unbound.mods.yacl.ResourcePackSettingsUtilities;
import com.java_unbound.shared.definitions.resourcepack.ResourcePackDefinition;

import java.nio.file.Path;

public class AttachableResolverUtilities {
    public static Path GetBaseAttachableFile(ResourcePackDefinition PackDefinition, String AttachableFileName, String AttachableIdentifier) {
        Path BaseAttachableFolder = GetBaseAttachableFolder(PackDefinition);

        if (BaseAttachableFolder == null) {
            JavaUnbound.LOGGER.error("Base Attachable folder is null");
            return null;
        }

        Path BaseAttachableFile = BaseAttachableFolder.resolve(AttachableFileName);

        if (!BaseAttachableFile.toFile().exists()) {
            JavaUnbound.LOGGER.error("Base Attachable folder does not exist");
            return null;
        }

        return BaseAttachableFile;
    }

    public static Path GetBaseAttachableFolder(ResourcePackDefinition PackDefinition) {
        Path BaseAttachableFolder = PackDefinition.Path.resolve("attachables");

        if (!BaseAttachableFolder.toFile().exists()) {
            return null;
        }

        return BaseAttachableFolder;
    }

    public static Path GetSubpackAttachableFolder(ResourcePackDefinition PackDefinition) {
        String SelectedSubpack = ResourcePackSettingsUtilities.GetSubpackSetting(PackDefinition.Manifest.Header.UUID);

        if (SelectedSubpack == null || SelectedSubpack.isEmpty()) {
            return null;
        }

        Path SubpackFolder = PackDefinition.Path.resolve("subpacks").resolve(SelectedSubpack);

        if (!SubpackFolder.toFile().exists()) {
            JavaUnbound.LOGGER.error("PackDefinition.Path does not exist for {}", SelectedSubpack);
            return null;
        }

        SubpackFolder = SubpackFolder.resolve("attachables");

        if (!SubpackFolder.toFile().exists()) {
            return null;
        }

        return SubpackFolder;
    }
}
