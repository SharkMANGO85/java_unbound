package com.java_unbound.attachables.resolver;

import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import com.java_unbound.JavaUnbound;
import com.java_unbound.attachables.utilities.AttachableResolverUtilities;
import com.java_unbound.shared.definitions.attachables.AttachableDefinition;
import com.java_unbound.shared.definitions.attachables.AttachableItemDefinition;
import com.java_unbound.shared.definitions.geometry.GeometryDefinition;
import com.java_unbound.shared.definitions.render_controller.RenderControllerDefinition;
import com.java_unbound.shared.definitions.resourcepack.ResourcePackDefinition;
import com.java_unbound.shared.resourcepack.ResourcePackOrder;
import com.java_unbound.shared.systems.cache.AttachableCacheSystem;
import com.java_unbound.shared.systems.cache.CacheStorage;
import com.java_unbound.shared.utilities.JsonUtilities;
import net.minecraft.server.packs.repository.PackRepository;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Stream;

public class AttachableResolver {
    public static HashMap<String, AttachableDefinition> LoadedAttachables = new HashMap<>();
    public static List<String> MissingDefinitons = new ArrayList<>();
    public static HashMap<String, List<String>> Items = new HashMap<>();
    private static final Type AttachableCacheType = new TypeToken<AttachableCacheSystem.AttachableCacheData>() {}.getType();

    public static void LoadAttachables() {
        JavaUnbound.LOGGER.error("=========================JAVA UNBOUNDED ATTACHABLES==============================");

        CacheStorage.RegisterCache("AttachableCache", AttachableCacheType);

        String Fingerprint = AttachableCacheSystem.GetResourcePackFingerprint();
        AttachableCacheSystem.AttachableCacheData Cache = CacheStorage.ReloadCache("AttachableCache");

        if (Fingerprint != null && Cache != null && Fingerprint.equals(Cache.Fingerprint) && Cache.Attachables != null) {
            ClearCache();

            AttachableGeometryResolver.Registry = Cache.Geometries != null ? Cache.Geometries : new HashMap<>();
            AttachableRenderControllerResolver.Registry = Cache.RenderControllers != null ? Cache.RenderControllers : new HashMap<>();

            LoadedAttachables = Cache.Attachables;

            for (AttachableDefinition Definition : LoadedAttachables.values()) {
                HydrateReferences(Definition);
                IndexAttachableItems(Definition);
                AttachableResolverUtilities.GetAvailableItems(Definition.Identifier);
            }

            JavaUnbound.LOGGER.error("Loaded {} Attachables from Cache!", LoadedAttachables.size());
            JavaUnbound.LOGGER.error("=========================JAVA UNBOUNDED ATTACHABLES==============================");
            return;
        }

        JavaUnbound.LOGGER.error("Attachable cache invalid. Rebuilding...");

        ClearCache();
        PreloadAttachables();

        if (Fingerprint != null) {
            AttachableCacheSystem.AttachableCacheData NewCache = new AttachableCacheSystem.AttachableCacheData();

            NewCache.Fingerprint = Fingerprint;
            NewCache.Attachables = LoadedAttachables;

            CacheStorage.SaveCache("AttachableCache", NewCache);
        }

        JavaUnbound.LOGGER.error("Cached {} Attachables!", LoadedAttachables.size());
        JavaUnbound.LOGGER.error("=========================JAVA UNBOUNDED ATTACHABLES==============================");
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

        Definition = GetAttachableDefinition(PackDefinition, AttachablePath);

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

    private static void HydrateReferences(AttachableDefinition Definition) {
        Definition.Geometries = new HashMap<>();
        Definition.RenderControllers = new HashMap<>();

        for (Map.Entry<String, String> Ref : Definition.GeometryRefrences.entrySet()) {
            GeometryDefinition Geometry = AttachableGeometryResolver.Registry.get(Ref.getValue());

            if (Geometry != null) {
                Definition.Geometries.put(Ref.getKey(), Geometry);
            }
        }

        for (Map.Entry<String, String> Ref : Definition.RenderControllerRefrences.entrySet()) {
            RenderControllerDefinition Controller = AttachableRenderControllerResolver.Registry.get(Ref.getValue());

            if (Controller != null) {
                Definition.RenderControllers.put(Ref.getKey(), Controller);
            }
        }
    }

    private static AttachableDefinition GetAttachableDefinition(ResourcePackDefinition PackDefinition, Path AttachablePath) {
        JsonObject AttachableFileObject = JsonUtilities.GetObject("minecraft:attachable.description", AttachablePath);

        if (AttachableFileObject == null) {
            JavaUnbound.LOGGER.error("AttachableFileObject is null for {}", AttachablePath);
            return null;
        }

        AttachableDefinition Definition = new AttachableDefinition();

        Definition.Identifier = JsonUtilities.GetString("minecraft:attachable.description.identifier", AttachablePath);
        Definition.Textures = AttachableTextureResolver.GetResolvedTextures(PackDefinition, AttachablePath);
        Definition.GeometryRefrences = AttachableGeometryResolver.GetResolvedGeometryRefrences(AttachablePath);
        Definition.RenderControllerRefrences = AttachableRenderControllerResolver.GetResolvedRenderControllerRefrences(AttachablePath);
        Definition.Items = AttachableItemResolver.GetResolvedItems(AttachablePath);
        Definition.QueryableGeometry = JsonUtilities.GetString("minecraft:attachable.description.queryable_geometry", AttachablePath);

        HydrateReferences(Definition);
        IndexAttachableItems(Definition);
        AttachableResolverUtilities.GetAvailableItems(Definition.Identifier);

        return Definition;
    }

    private static void IndexAttachableItems(AttachableDefinition Definition) {
        for (AttachableItemDefinition ItemDefinition : Definition.Items.values()) {
            Items.putIfAbsent(ItemDefinition.ItemIdentifier, new ArrayList<>());
            Items.get(ItemDefinition.ItemIdentifier).add(Definition.Identifier);
        }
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

    private static void ClearCache() {
        LoadedAttachables.clear();
        MissingDefinitons.clear();
        Items.clear();
        AttachableResolverUtilities.ClearCache();
        AttachableTextureResolver.ClearCache();
        AttachableGeometryResolver.ClearCache();
        AttachableRenderControllerResolver.ClearCache();
    }
}
