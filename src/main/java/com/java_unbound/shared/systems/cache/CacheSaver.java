
package com.java_unbound.shared.systems.cache;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.java_unbound.JavaUnbound;
import com.java_unbound.shared.resourcepack.PackFolders;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class CacheSaver {
    private static final Gson Gson = new GsonBuilder().setPrettyPrinting().create();
    public static final JsonObject Caches = new JsonObject();

    public static void LoadCache() {
        Path CacheFile = GetCacheFile();

        try {
            Files.createDirectories(CacheFile.getParent());

            if (!Files.exists(CacheFile)) {
                SaveCache();
                return;
            }

            JsonObject Loaded = Gson.fromJson(Files.readString(CacheFile), JsonObject.class);

            Caches.asMap().clear();

            if (Loaded != null && Loaded.has("caches") && Loaded.get("caches").isJsonObject()) {
                Caches.add("caches", Loaded.getAsJsonObject("caches"));
            } else {
                Caches.add("caches", new JsonObject());
            }
        } catch (Exception Exception) {
            JavaUnbound.LOGGER.error("Failed to load cache", Exception);
        }
    }

    public static void SaveCache() {
        Path CacheFile = GetCacheFile();

        try {
            Files.createDirectories(CacheFile.getParent());
            Files.writeString(CacheFile, Gson.toJson(Caches));

            JavaUnbound.LOGGER.info("Caches saved to {}", CacheFile);
        } catch (IOException Exception) {
            JavaUnbound.LOGGER.error("Failed to save caches", Exception);
        }
    }

    public static JsonObject GetCache(String CacheId) {
        JsonObject Caches = GetCaches();

        if (!Caches.has(CacheId) || !Caches.get(CacheId).isJsonObject()) {
            Caches.add(CacheId, new JsonObject());
        }

        return Caches.getAsJsonObject(CacheId);
    }

    public static void SetCache(String CacheId, JsonObject Value) {
        GetCaches().add(CacheId, Value);
        SaveCache();
    }

    public static void SetCache(String CacheId, String SettingName, boolean Value) {
        GetCache(CacheId).addProperty(SettingName, Value);
        SaveCache();
    }

    public static void RemoveCache(String CacheId) {
        GetCaches().remove(CacheId);
        SaveCache();
    }

    private static Path GetCacheFile() {
        return PackFolders.GetSavesFolder().resolve("cache.json");
    }

    private static JsonObject GetCaches() {
        if (!Caches.has("caches") || !Caches.get("caches").isJsonObject()) {
            Caches.add("caches", new JsonObject());
        }

        return Caches.getAsJsonObject("caches");
    }
}