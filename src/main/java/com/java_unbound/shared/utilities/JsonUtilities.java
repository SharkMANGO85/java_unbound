
package com.java_unbound.shared.utilities;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.java_unbound.JavaUnbound;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.ConcurrentHashMap;

public class JsonUtilities {
    private static final ConcurrentHashMap<Path, JsonElement> JsonCache = new ConcurrentHashMap<>();

    public static void ClearCache() {
        JsonCache.clear();
    }

    public static void RemoveCached(Path JsonFile) {
        if (JsonFile != null) {
            JsonCache.remove(JsonFile.toAbsolutePath().normalize());
        }
    }

    public static int GetCachedFileCount() {
        return JsonCache.size();
    }

    private static JsonObject ReadObject(JsonElement Element) {
        return Element != null && Element.isJsonObject() ? Element.getAsJsonObject() : null;
    }

    private static String ReadString(JsonElement Element) {
        if (Element == null || !Element.isJsonPrimitive() || !Element.getAsJsonPrimitive().isString()) {
            return null;
        }

        String Value = Element.getAsString().trim();

        return Value.isEmpty() ? null : Value;
    }

    private static JsonArray ReadArray(JsonElement Element) {
        return Element != null && Element.isJsonArray() ? Element.getAsJsonArray() : null;
    }

    private static JsonElement ReadJsonElement(Path JsonFile) {
        Path NormalizedPath = JsonFile.toAbsolutePath().normalize();

        JsonElement CachedElement = JsonCache.get(NormalizedPath);

        if (CachedElement != null) {return CachedElement;}

        try {
            JsonElement Element = JsonParser.parseString(Files.readString(NormalizedPath));

            JsonElement ExistingElement = JsonCache.putIfAbsent(NormalizedPath, Element);

            return ExistingElement != null ? ExistingElement : Element;
        } catch (Exception Exception) {
            JavaUnbound.LOGGER.error("Failed to read JSON file: {}", NormalizedPath, Exception);
            return null;
        }
    }

    private static JsonObject ReadJson(Path JsonFile) {
        JsonElement Element = ReadJsonElement(JsonFile);

        if (Element == null || !Element.isJsonObject()) {return null;}

        return Element.getAsJsonObject();
    }

    public static JsonElement GetRootElement(Path JsonFile) {
        if (JsonFile == null) {
            JavaUnbound.LOGGER.error("Cannot load JSON element: JSON file path is null.");
            return null;
        }

        Path NormalizedPath = JsonFile.toAbsolutePath().normalize();

        if (!Files.isRegularFile(NormalizedPath)) {
            JavaUnbound.LOGGER.error("JSON file does not exist: {}", NormalizedPath);
            return null;
        }

        return ReadJsonElement(NormalizedPath);
    }

    private static JsonElement ReadPath(JsonObject Parent, String JsonPath) {
        if (Parent == null) {
            return null;
        }

        if (JsonPath == null || JsonPath.isBlank()) {
            return Parent;
        }

        JsonElement Current = Parent;

        for (String Key : JsonPath.split("\\.")) {
            if (!Current.isJsonObject()) {
                return null;
            }

            Current = Current.getAsJsonObject().get(Key);

            if (Current == null) {
                return null;
            }
        }

        return Current;
    }

    public static JsonElement GetElement(String Type, Path JsonPath) {
        if (JsonPath == null) {
            JavaUnbound.LOGGER.error("Cannot load JSON element: JSON file path is null.");
            return null;
        }

        Path NormalizedPath = JsonPath.toAbsolutePath().normalize();

        if (!Files.isRegularFile(NormalizedPath)) {
            JavaUnbound.LOGGER.error("JSON file does not exist: {}", NormalizedPath);
            return null;
        }

        JsonObject ElementObject = ReadJson(NormalizedPath);

        if (ElementObject == null) {
            return null;
        }

        JsonElement Value = ReadPath(ElementObject, Type);

        if (Value == null) {
            JavaUnbound.LOGGER.debug("Missing element '{}' in: {}", Type, NormalizedPath);
        }

        return Value;
    }

    public static JsonObject GetObject(String Type, Path JsonPath) {
        if (JsonPath == null) {
            JavaUnbound.LOGGER.error("Cannot load JSON object: JSON file path is null.");
            return null;
        }

        JsonObject Object = ReadJson(JsonPath);

        if (Object == null) {
            return null;
        }

        JsonObject Value = ReadObject(ReadPath(Object, Type));

        if (Value == null) {
            JavaUnbound.LOGGER.debug("Invalid or missing object '{}' in: {}", Type, JsonPath);
        }

        return Value;
    }

    public static JsonArray GetArray(String Type, Path JsonPath) {
        JsonObject Object = JsonPath == null ? null : ReadJson(JsonPath);

        if (JsonPath == null) {
            JavaUnbound.LOGGER.error("Cannot load JSON array: JSON file path is null.");
            return null;
        }

        if (Object == null) {
            return null;
        }

        JsonArray Value = ReadArray(ReadPath(Object, Type));

        if (Value == null) {
            JavaUnbound.LOGGER.debug("Invalid or missing array '{}' in: {}", Type, JsonPath);
        }

        return Value;
    }

    public static String GetString(String Type, Path JsonPath) {
        JsonObject Object = JsonPath == null ? null : ReadJson(JsonPath);

        if (JsonPath == null) {
            JavaUnbound.LOGGER.error("Cannot load JSON string: JSON file path is null.");
            return null;
        }

        if (Object == null) {
            return null;
        }

        String Value = ReadString(ReadPath(Object, Type));

        if (Value == null) {
            JavaUnbound.LOGGER.debug("Invalid or missing string '{}' in: {}", Type, JsonPath);
        }

        return Value;
    }

    public static String GetType(String Type, Path JsonPath) {
        JsonElement Element = GetElement(Type, JsonPath);

        if (Element == null) {
            return null;
        }

        if (Element.isJsonObject()) {return "OBJECT";}
        if (Element.isJsonArray()) {return "ARRAY";}
        if (Element.isJsonNull()) {return "NULL";}

        if (Element.isJsonPrimitive()) {
            if (Element.getAsJsonPrimitive().isString()) {return "STRING";}
            if (Element.getAsJsonPrimitive().isNumber()) {return "NUMBER";}
            if (Element.getAsJsonPrimitive().isBoolean()) {return "BOOLEAN";}
        }

        return null;
    }
}
