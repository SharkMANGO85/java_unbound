package com.java_unbound.attachables.resolver;

import com.java_unbound.JavaUnbound;
import com.java_unbound.mods.yacl.ResourcePackSettingsUtilities;
import com.java_unbound.shared.definitions.attachables.AttachableDefinition;
import com.java_unbound.shared.definitions.resource_pack.ResourcePackDefinition;
import com.java_unbound.shared.loader.resourcepacks.ResourcePackLoader;
import com.java_unbound.shared.utilities.JsonUtilities;
import org.spongepowered.asm.mixin.injection.At;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Stream;

public class AttachableResolver {
    public static HashMap<String, AttachableDefinition> LoadedAttachables = new HashMap<>();

    public static void PreloadAttachables() {
        List<ResourcePackDefinition> Packs = ResourcePackLoader.GetPacks();

        for (ResourcePackDefinition PackDefinition : Packs) {
            if (PackDefinition.Path == null || !PackDefinition.Path.toFile().exists()) {
                JavaUnbound.LOGGER.error("Path PackDefintion doesnt exist");
                continue;
            }

            try {
                PreloadFolderAttachables(PackDefinition);
            }  catch (IOException Exception) {
                JavaUnbound.LOGGER.error(Exception.getMessage());
            }
        }
    }

    private static void PreloadFolderAttachables(ResourcePackDefinition PackDefinition) throws IOException {
        Path BaseAttachableFolder = GetBaseAttachableFolder(PackDefinition);
        Path SubpackAttachableFolder = GetSubpackAttachableFolder(PackDefinition);

        if (SubpackAttachableFolder != null) {
            try (Stream<Path> Stream = Files.walk(SubpackAttachableFolder)) {
                Stream.filter(Files::isRegularFile)
                        .filter(Path -> Path.toString().endsWith(".json"))
                        .forEach(JsonFile -> {
                            PreloadAttachable(PackDefinition, JsonFile.toAbsolutePath());
                        });
            } catch (IOException Exception) {
                JavaUnbound.LOGGER.error(Exception.getMessage());
            }
        }

        if (BaseAttachableFolder != null) {
            try (Stream<Path> Stream = Files.walk(BaseAttachableFolder)) {
                Stream.filter(Files::isRegularFile)
                        .filter(Path -> Path.toString().endsWith(".json"))
                        .forEach(JsonFile -> {
                            PreloadAttachable(PackDefinition, JsonFile.toAbsolutePath());
                        });
            } catch (IOException Exception) {
                JavaUnbound.LOGGER.error(Exception.getMessage());
            }
        }
    }

    private static void PreloadAttachable(ResourcePackDefinition PackDefinition, Path AttachablePath) {
        JavaUnbound.LOGGER.error(AttachablePath.toString());

        String AttachableFileName = AttachablePath.getFileName().toString();
        String Identifier = JsonUtilities.GetString("minecraft:attachable.description.identifier", AttachablePath);
    }

    private static Path GetBaseAttachableFolder(ResourcePackDefinition PackDefinition) {
        Path BaseAttachableFolder = PackDefinition.Path.resolve("attachables");

        if (!BaseAttachableFolder.toFile().exists()) {
            return null;
        }

        return BaseAttachableFolder;
    }

    private static Path GetSubpackAttachableFolder(ResourcePackDefinition PackDefinition) {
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
