
package com.java_unbound.shared.loader.render_controllers;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.java_unbound.JavaUnbound;
import com.java_unbound.shared.definitions.resource_pack.ResourcePackDefinition;
import com.java_unbound.shared.resourcepack.ResourcePackOrder;
import com.java_unbound.shared.utilities.JsonUtilities;
import com.java_unbound.shared.utilities.RenderControllerUtilities;
import net.minecraft.server.packs.repository.PackRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

public class RenderControllerLoader {
    public static final HashMap<String, JsonElement> LoadedRenderControllers = new HashMap<>();

    public static void LoadRenderControllers() {
        JavaUnbound.LOGGER.error("=========================JAVA UNBOUNDED RENDER CONTROOLERS==============================");

        ClearCache();
        PreloadRenderControllers();

        JavaUnbound.LOGGER.error("=========================JAVA UNBOUNDED RENDER CONTROOLERS==============================");
    }

    public static JsonElement GetRenderController(String RenderControllerIdentifier) {
        return LoadedRenderControllers.get(RenderControllerIdentifier);
    }

    private static void ClearCache() {
        LoadedRenderControllers.clear();
    }

    private static void PreloadRenderControllers() {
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

            Path BaseRenderControllerFolder = RenderControllerUtilities.GetBaseRenderControllerFolder(PackDefinition);
            Path SubpackRenderControllerFolder = RenderControllerUtilities.GetSubpackRenderControllerFolder(PackDefinition);

            StreamFolder(PackDefinition, SubpackRenderControllerFolder);
            StreamFolder(PackDefinition, BaseRenderControllerFolder);
        }
    }

    private static void ResolveRenderControllerFile(ResourcePackDefinition PackDefinition, Path RenderControllerFile) {
        JsonObject RenderControllerObject = JsonUtilities.GetObject("render_controllers", RenderControllerFile);

        if (RenderControllerObject == null) {
            JavaUnbound.LOGGER.error("RenderControllerObject is null for Path {}", RenderControllerFile);
            return;
        }

        for (Map.Entry<String, JsonElement> RenderControllerEntry : RenderControllerObject.entrySet()) {
            String RenderControllerIdentifier = RenderControllerEntry.getKey();
            JsonElement RenderControllerElement = RenderControllerEntry.getValue();

            if (!RenderControllerElement.isJsonObject()) {
                JavaUnbound.LOGGER.error("Invalid render_controller definition for Identifier {}", RenderControllerIdentifier);
                continue;
            }

            JsonObject RenderControllerDefinition = RenderControllerElement.getAsJsonObject();

            if (LoadedRenderControllers.containsKey(RenderControllerIdentifier)) {
                JavaUnbound.LOGGER.error("Duplicate render_controller identifier for Identifier {}", RenderControllerIdentifier);
                continue;
            }

            LoadedRenderControllers.putIfAbsent(RenderControllerIdentifier, RenderControllerDefinition);
        }
    }

    private static void StreamFolder(ResourcePackDefinition PackDefinition, Path RenderControllerFolder) {
        if (RenderControllerFolder == null || !Files.isDirectory(RenderControllerFolder)) {return;}

        try (Stream<Path> Stream = Files.walk(RenderControllerFolder)) {
            Stream.filter(Files::isRegularFile)
                    .filter(Path -> Path.toString().endsWith(".json"))
                    .forEach(JsonFile -> ResolveRenderControllerFile(PackDefinition, JsonFile));
        } catch (IOException Exception) {
            JavaUnbound.LOGGER.error("Failed to load render_controllers from {}", RenderControllerFolder, Exception);
        }
    }
}
