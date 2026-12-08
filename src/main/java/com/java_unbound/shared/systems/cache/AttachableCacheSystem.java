package com.java_unbound.shared.systems.cache;

import com.java_unbound.JavaUnbound;
import com.java_unbound.attachables.utilities.AttachableResolverUtilities;
import com.java_unbound.shared.definitions.attachables.AttachableDefinition;
import com.java_unbound.shared.definitions.geometry.GeometryDefinition;
import com.java_unbound.shared.definitions.render_controller.RenderControllerDefinition;
import com.java_unbound.shared.definitions.resourcepack.ResourcePackDefinition;
import com.java_unbound.shared.resourcepack.ResourcePackOrder;
import net.minecraft.server.packs.repository.PackRepository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.List;
import java.util.stream.Stream;

public class AttachableCacheSystem {
    public static class AttachableCacheData {
        public String Fingerprint;

        public HashMap<String, GeometryDefinition> Geometries = new HashMap<>();
        public HashMap<String, RenderControllerDefinition> RenderControllers = new HashMap<>();
        public HashMap<String, AttachableDefinition> Attachables = new HashMap<>();
    }

    private static final int CACHE_VERSION = 3;

    public static String GetResourcePackFingerprint() {
        try {
            MessageDigest Digest = MessageDigest.getInstance("SHA-256");

            Digest.update(("v" + CACHE_VERSION).getBytes(StandardCharsets.UTF_8));

            PackRepository Repository = ResourcePackOrder.GetPackRepository();

            if (Repository == null) {
                throw new IllegalStateException("PackRepository is null");
            }

            List<ResourcePackDefinition> Packs = ResourcePackOrder.GetLoadedOrder(Repository);

            for (int Index = 0; Index < Packs.size(); Index++) {
                ResourcePackDefinition Pack = Packs.get(Index);

                if (Pack.Path == null || !Files.exists(Pack.Path)) {
                    continue;
                }

                Digest.update((Index + ":" + Pack.Path.toAbsolutePath().normalize()).getBytes(StandardCharsets.UTF_8));

                UpdateFolderFingerprint(Digest, AttachableResolverUtilities.GetBaseAttachableFolder(Pack), ".json", true);
                UpdateFolderFingerprint(Digest, AttachableResolverUtilities.GetSubpackAttachableFolder(Pack), ".json", true);

                UpdateFolderFingerprint(Digest, Pack.Path.resolve("render_controllers"), ".json", true);
                UpdateFolderFingerprint(Digest, Pack.Path.resolve("models"), ".json", true);
                UpdateFolderFingerprint(Digest, Pack.Path.resolve("subpacks"), ".json", true);

                UpdateFolderFingerprint(Digest, Pack.Path.resolve("textures"), ".png", false);
                UpdateFolderFingerprint(Digest, Pack.Path.resolve("textures"), ".tga", false);
            }

            return HexFormat.of().formatHex(Digest.digest());
        } catch (Exception Exception) {
            JavaUnbound.LOGGER.error("Failed to generate attachable fingerprint", Exception);
            return null;
        }
    }

    private static void UpdateFolderFingerprint(MessageDigest Digest, Path Folder, String Extension, boolean IncludeMetadata) throws IOException {
        if (Folder == null || !Files.isDirectory(Folder)) {
            return;
        }

        try (Stream<Path> FilesStream = Files.walk(Folder)) {
            FilesStream.filter(Files::isRegularFile)
                    .filter(File -> File.toString().toLowerCase().endsWith(Extension))
                    .sorted()
                    .forEach(File -> {
                        try {
                            Digest.update(Folder.relativize(File).toString().getBytes(StandardCharsets.UTF_8));

                            if (IncludeMetadata) {
                                Digest.update(Long.toString(Files.size(File)).getBytes(StandardCharsets.UTF_8));
                                Digest.update(Long.toString(Files.getLastModifiedTime(File).toMillis()).getBytes(StandardCharsets.UTF_8));
                            }
                        } catch (IOException Exception) {
                            throw new RuntimeException(Exception);
                        }
                    });
        }
    }
}