package com.java_unbound.shared.loader.geomtries;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.java_unbound.JavaUnbound;
import com.java_unbound.shared.definitions.resourcepack.ResourcePackDefinition;
import com.java_unbound.shared.resourcepack.ResourcePackOrder;
import com.java_unbound.shared.utilities.GeometryUtilities;
import com.java_unbound.shared.utilities.JsonUtilities;
import net.minecraft.server.packs.repository.PackRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Stream;

public class GeometryLoader {
    public static final HashMap<String, JsonElement> LoadedGeometries = new HashMap<>();

    public static void LoadGeometries() {
        JavaUnbound.LOGGER.error("=========================JAVA UNBOUNDED GEOMETRIES==============================");

        ClearCache();
        PreloadGeometries();

        JavaUnbound.LOGGER.error("=========================JAVA UNBOUNDED GEOMETRIES==============================");
    }

    public static JsonElement GetGeometry(String GeometryIdentifier) {
        return LoadedGeometries.get(GeometryIdentifier);
    }

    private static void ClearCache() {
        LoadedGeometries.clear();
    }

    private static void PreloadGeometries() {
        PackRepository Repository = ResourcePackOrder.GetPackRepository();

        if (Repository == null) {
            JavaUnbound.LOGGER.error("PackRepository is null");
            return;
        }

        List<ResourcePackDefinition> Packs = ResourcePackOrder.GetLoadedOrder(Repository);

        for (ResourcePackDefinition PackDefinition : Packs) {
            if (PackDefinition.Path == null || !Files.exists(PackDefinition.Path)) {
                JavaUnbound.LOGGER.error("Path PackDefinition doesn't exist");
                continue;
            }

            Path BaseGeometryFolder = GeometryUtilities.GetBaseGeometryFolder(PackDefinition);
            Path SubpackGeometryFolder = GeometryUtilities.GetSubpackGeometryFolder(PackDefinition);

            StreamFolder(PackDefinition, SubpackGeometryFolder);
            StreamFolder(PackDefinition, BaseGeometryFolder);
        }
    }

    private static void ResolveGeometryFile(ResourcePackDefinition PackDefinition, Path GeometryFile) {
        JsonArray GeometryArray = JsonUtilities.GetArray("minecraft:geometry", GeometryFile);

        if (GeometryArray == null) {
            JavaUnbound.LOGGER.error("GeometryArray is null for Path {}", GeometryFile);
            return;
        }

        String FormatVersion = JsonUtilities.GetString("format_version", GeometryFile);

        for (JsonElement GeometryElement : GeometryArray) {
            if (!GeometryElement.isJsonObject()) {
                JavaUnbound.LOGGER.error("GeometryElement is null for Path {}", GeometryFile);
                continue;
            }

            JsonObject GeometryObject = GeometryElement.getAsJsonObject();
            JsonElement DescriptionElement = GeometryObject.get("description");

            if (DescriptionElement == null || !DescriptionElement.isJsonObject()) {
                JavaUnbound.LOGGER.error("Description Element is null for Path {}", GeometryFile);
                continue;
            }

            JsonElement IdentifierElement = DescriptionElement.getAsJsonObject().get("identifier");

            if (IdentifierElement == null || IdentifierElement.isJsonNull() || !IdentifierElement.isJsonPrimitive() || !IdentifierElement.getAsJsonPrimitive().isString()) {
                JavaUnbound.LOGGER.error("Invalid geometry identifier for Path {}", GeometryFile);
                continue;
            }

            String GeometryIdentifier = IdentifierElement.getAsString();

            if (LoadedGeometries.containsKey(GeometryIdentifier)) {
                JavaUnbound.LOGGER.debug("Duplicate geometry identifier for Identifier {}", GeometryIdentifier);
                continue;
            }

            if (FormatVersion != null && !GeometryObject.has("format_version")) {
                GeometryObject.addProperty("format_version", FormatVersion);
            }

            LoadedGeometries.put(GeometryIdentifier, GeometryObject);
        }
    }

    private static void StreamFolder(ResourcePackDefinition PackDefinition, Path GeometryFolder) {
        if (GeometryFolder == null || !Files.isDirectory(GeometryFolder)) {return;}

        try (Stream<Path> Stream = Files.walk(GeometryFolder)) {
            Stream.filter(Files::isRegularFile)
                    .filter(Path -> Path.toString().endsWith(".json"))
                    .filter(JsonFile -> !JsonFile.getFileName().toString().equals("mobs.json"))
                    .forEach(JsonFile -> ResolveGeometryFile(PackDefinition, JsonFile));
        } catch (IOException Exception) {
            JavaUnbound.LOGGER.error("Failed to load geometries from {}", GeometryFolder, Exception);
        }
    }
}