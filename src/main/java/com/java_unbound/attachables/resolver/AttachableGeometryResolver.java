package com.java_unbound.attachables.resolver;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.java_unbound.JavaUnbound;
import com.java_unbound.shared.loader.geomtries.GeometryLoader;
import com.java_unbound.shared.utilities.JsonUtilities;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class AttachableGeometryResolver {
    public static HashMap<String, JsonElement> GetResolvedGeometries(Path AttachablePath) {
        HashMap<String, JsonElement> Geometries = new HashMap<>();

        String GeometryType = JsonUtilities.GetType("minecraft:attachable.description.geometry", AttachablePath);

        if (GeometryType == null) {
            JavaUnbound.LOGGER.error("GeometryType is null. Path: {}", AttachablePath);
            return Geometries;
        }

        if (GeometryType.equals("OBJECT")) {
            JsonObject GeometryObject = JsonUtilities.GetObject("minecraft:attachable.description.geometry", AttachablePath);

            if (GeometryObject == null) {
                return Geometries;
            }

            for (Map.Entry<String, JsonElement> GeometryEntry : GeometryObject.entrySet()) {
                Geometries.put(GeometryEntry.getKey(), GeometryLoader.GetGeometry(GeometryEntry.getValue().getAsString()));
            }
        } else if (GeometryType.equals("STRING")) {
            String GeometryValue = JsonUtilities.GetString("minecraft:attachable.description.geometry", AttachablePath);

            Geometries.put("default", GeometryLoader.GetGeometry(GeometryValue));
        }

        return Geometries;
    }
}
