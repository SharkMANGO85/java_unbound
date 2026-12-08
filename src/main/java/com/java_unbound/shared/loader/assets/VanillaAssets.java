package com.java_unbound.shared.loader.assets;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class VanillaAssets {
    public static JsonObject ReadJson(String Path) {
        ClassLoader Loader = VanillaAssets.class.getClassLoader();

        try (InputStream Stream = Loader.getResourceAsStream("assets/minecraft/" + Path)) {
            if (Stream == null) {
                return null;
            }

            return JsonParser.parseReader(new InputStreamReader(Stream, StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (Exception Exception) {
            return null;
        }
    }
}