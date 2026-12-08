package com.java_unbound.shared.loader.geomtries;

import com.java_unbound.JavaUnbound;
import com.java_unbound.mods.yacl.ResourcePackSettingsUtilities;
import com.java_unbound.shared.definitions.resourcepack.ResourcePackDefinition;

import java.nio.file.Path;

public class GeometryUtilities {
    public static Path GetBaseGeometryFolder(ResourcePackDefinition PackDefinition) {
        Path BaseAttachableFolder = PackDefinition.Path.resolve("models");

        if (!BaseAttachableFolder.toFile().exists()) {
            return null;
        }

        return BaseAttachableFolder;
    }

    public static Path GetSubpackGeometryFolder(ResourcePackDefinition PackDefinition) {
        String SelectedSubpack = ResourcePackSettingsUtilities.GetSubpackSetting(PackDefinition.Manifest.Header.UUID);

        if (SelectedSubpack == null || SelectedSubpack.isEmpty()) {
            return null;
        }

        Path SubpackFolder = PackDefinition.Path.resolve("subpacks").resolve(SelectedSubpack);

        if (!SubpackFolder.toFile().exists()) {
            JavaUnbound.LOGGER.error("PackDefinition.Path does not exist for {}", SelectedSubpack);
            return null;
        }

        SubpackFolder = SubpackFolder.resolve("models");

        if (!SubpackFolder.toFile().exists()) {
            return null;
        }

        return SubpackFolder;
    }
}
