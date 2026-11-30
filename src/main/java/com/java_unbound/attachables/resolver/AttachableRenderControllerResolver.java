
package com.java_unbound.attachables.resolver;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonArray;
import com.java_unbound.JavaUnbound;
import com.java_unbound.shared.loader.render_controllers.RenderControllerLoader;
import com.java_unbound.shared.utilities.JsonUtilities;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class AttachableRenderControllerResolver {
    public static HashMap<String, JsonElement> GetResolvedRenderControllers(Path AttachablePath) {
        HashMap<String, JsonElement> RenderControllers = new HashMap<>();

        String RenderControllerType = JsonUtilities.GetType("minecraft:attachable.description.render_controllers", AttachablePath);

        if (RenderControllerType == null) {
            JavaUnbound.LOGGER.error("RenderControllerType is null. Path: {}", AttachablePath);
            return RenderControllers;
        }

        if (RenderControllerType.equals("OBJECT")) {
            JsonObject RenderControllerObject = JsonUtilities.GetObject("minecraft:attachable.description.render_controllers", AttachablePath);

            if (RenderControllerObject == null) {return RenderControllers;}

            for (Map.Entry<String, JsonElement> RenderControllerEntry : RenderControllerObject.entrySet()) {
                RenderControllers.put(RenderControllerEntry.getKey(), RenderControllerEntry.getValue());
            }
        } else if (RenderControllerType.equals("STRING")) {
            String RenderControllerValue = JsonUtilities.GetString("minecraft:attachable.description.render_controllers", AttachablePath);

            if (RenderControllerValue != null) {
                RenderControllers.put("default", RenderControllerLoader.GetRenderController(RenderControllerValue));
            }
        } else if (RenderControllerType.equals("ARRAY")) {
            JsonArray RenderControllerArray = JsonUtilities.GetArray("minecraft:attachable.description.render_controllers", AttachablePath);

            if (RenderControllerArray == null) {return RenderControllers;}

            int Index = 0;

            for (JsonElement RenderControllerElement : RenderControllerArray) {
                if (RenderControllerElement.isJsonPrimitive() && RenderControllerElement.getAsJsonPrimitive().isString()) {
                    String RenderControllerValue = RenderControllerElement.getAsString();

                    RenderControllers.put("default_" + Index++, RenderControllerLoader.GetRenderController(RenderControllerValue));
                } else if (RenderControllerElement.isJsonObject()) {
                    for (Map.Entry<String, JsonElement> RenderControllerEntry : RenderControllerElement.getAsJsonObject().entrySet()) {
                        RenderControllers.put(RenderControllerEntry.getKey(), RenderControllerLoader.GetRenderController(RenderControllerEntry.getKey()));
                    }
                }
            }
        }

        return RenderControllers;
    }
}