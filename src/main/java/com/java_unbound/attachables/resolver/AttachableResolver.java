package com.java_unbound.attachables.resolver;

import com.google.gson.JsonObject;
import com.java_unbound.JavaUnbound;
import com.java_unbound.attachables.utilities.AttachableResolverUtilities;
import com.java_unbound.shared.definitions.attachables.AttachableDefinition;
import com.java_unbound.shared.definitions.resourcepack.ResourcePackDefinition;
import com.java_unbound.shared.resourcepack.ResourcePackOrder;
import com.java_unbound.shared.utilities.JsonUtilities;
import net.minecraft.server.packs.repository.PackRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Stream;

public class AttachableResolver {
    public static HashMap<String, AttachableDefinition> LoadedAttachables = new HashMap<>();
    public static List<String> MissingDefinitons = new ArrayList<>();

    public static void LoadAttachables() {
        JavaUnbound.LOGGER.error("=========================JAVA UNBOUNDED ATTACHABLES==============================");

        ClearCache();
        PreloadAttachables();

        JavaUnbound.LOGGER.error("=========================JAVA UNBOUNDED ATTACHABLES==============================");
    }

    public static void ClearCache() {
        LoadedAttachables.clear();
        MissingDefinitons.clear();
        AttachableTextureResolver.ClearCache();
    }

    public static void PreloadAttachables() {
        PackRepository Repository = ResourcePackOrder.GetPackRepository();

        if (Repository == null) {
            JavaUnbound.LOGGER.error("PackRepository is null");
            return;
        }

        List<ResourcePackDefinition> Packs = ResourcePackOrder.GetLoadedOrder(Repository);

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
        Path BaseAttachableFolder = AttachableResolverUtilities.GetBaseAttachableFolder(PackDefinition);
        Path SubpackAttachableFolder = AttachableResolverUtilities.GetSubpackAttachableFolder(PackDefinition);

        StreamFolder(PackDefinition, SubpackAttachableFolder, true);
        StreamFolder(PackDefinition, BaseAttachableFolder, false);
    }

    private static void PreloadAttachable(ResourcePackDefinition PackDefinition, Path AttachablePath, boolean IsSubpackFolder) {
        String AttachableIdentifier = JsonUtilities.GetString("minecraft:attachable.description.identifier", AttachablePath);
        AttachableDefinition Definition = null;

        if (AttachableIdentifier == null) {
            JavaUnbound.LOGGER.error("AttachableIdentifier is null");
            return;
        }

        if (LoadedAttachables.containsKey(AttachableIdentifier)) {
            JavaUnbound.LOGGER.debug("AttachableIdentifier is already in use for {} at Path {}", AttachableIdentifier, AttachablePath);
            return;
        }

        if (AttachableIdentifier.startsWith("minecraft:")) {
            Definition = GetMinecraftAttachableDefinition(PackDefinition, AttachablePath);
        } else {

        }

        if (Definition == null) {
            if (MissingDefinitons.contains(AttachableIdentifier)) {
                return;
            }

            MissingDefinitons.add(AttachableIdentifier);
            JavaUnbound.LOGGER.error("No AttachableDefinition found for {}", AttachableIdentifier);

            return;
        }

        LoadedAttachables.put(AttachableIdentifier, Definition);
    }

    private static AttachableDefinition GetMinecraftAttachableDefinition(ResourcePackDefinition PackDefinition, Path AttachablePath) {
        JsonObject AttachableFileObject = JsonUtilities.GetObject("minecraft:attachable.description", AttachablePath);

        if (AttachableFileObject == null) {
            JavaUnbound.LOGGER.error("AttachableFileObject is null for {}", AttachablePath);
            return null;
        }

        AttachableDefinition Definition = new AttachableDefinition();

        Definition.Textures = AttachableTextureResolver.GetResolvedTextures(AttachablePath);
        Definition.Geometries = AttachableGeometryResolver.GetResolvedGeometries(AttachablePath);
        Definition.RenderControllers = AttachableRenderControllerResolver.GetResolvedRenderControllers(AttachablePath);

        return Definition;
    }



    private static void StreamFolder(ResourcePackDefinition PackDefinition, Path AttachableFolder, boolean IsSubpackFolder) {
        if (AttachableFolder == null) {return;}

        try (Stream<Path> Stream = Files.walk(AttachableFolder)) {
            Stream.filter(Files::isRegularFile)
                    .filter(Path -> Path.toString().endsWith(".json"))
                    .forEach(JsonFile -> {
                        PreloadAttachable(PackDefinition, JsonFile.toAbsolutePath(), IsSubpackFolder);
                    });
        } catch (IOException Exception) {
            JavaUnbound.LOGGER.error(Exception.getMessage());
        }
    }
}
