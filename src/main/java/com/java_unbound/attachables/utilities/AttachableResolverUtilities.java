package com.java_unbound.attachables.utilities;

import com.java_unbound.JavaUnbound;
import com.java_unbound.attachables.resolver.AttachableResolver;
import com.java_unbound.mods.yacl.ResourcePackSettingsUtilities;
import com.java_unbound.shared.definitions.attachables.AttachableDefinition;
import com.java_unbound.shared.definitions.resourcepack.ResourcePackDefinition;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class AttachableResolverUtilities {
    public static HashMap<String, List<AttachableDefinition>> CachedAttachableItems = new HashMap<>();

    public static void ClearCache() {
        CachedAttachableItems.clear();
    }

    public static List<AttachableDefinition> GetAvailableItems(String Identifier) {
        if (CachedAttachableItems.containsKey(Identifier)) {
            return CachedAttachableItems.get(Identifier);
        }

        List<AttachableDefinition> Result = new ArrayList<>();
        List<String> AttachableIds = AttachableResolver.Items.get(Identifier);

        if (AttachableIds != null) {
            for (String AttachableId : AttachableIds) {
                AttachableDefinition Definition = AttachableResolver.LoadedAttachables.get(AttachableId);

                if (Definition != null && !Result.contains(Definition)) {
                    Result.add(Definition);
                }
            }
        }

        AttachableDefinition FallbackDefinition = AttachableResolver.LoadedAttachables.get(Identifier);

        if (FallbackDefinition != null && !Result.contains(FallbackDefinition)) {
            Result.add(FallbackDefinition);
        }

        CachedAttachableItems.put(Identifier, Result);

        return Result;
    }

    public static Path GetBaseAttachableFile(ResourcePackDefinition PackDefinition, String AttachableFileName) {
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
