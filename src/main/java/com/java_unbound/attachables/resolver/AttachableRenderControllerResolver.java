
package com.java_unbound.attachables.resolver;

import com.azure.json.models.JsonBoolean;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonArray;
import com.google.gson.JsonPrimitive;
import com.java_unbound.JavaUnbound;
import com.java_unbound.fallback.FallbackLoader;
import com.java_unbound.fallback.FallbackUtilities;
import com.java_unbound.shared.definitions.attachables.render_controller.AttachableColorDefinition;
import com.java_unbound.shared.definitions.attachables.render_controller.AttachableRenderControllerArraysDefinition;
import com.java_unbound.shared.definitions.attachables.render_controller.AttachableRenderControllerDefinition;
import com.java_unbound.shared.definitions.attachables.render_controller.AttachableUvAnimationDefinition;
import com.java_unbound.shared.loader.render_controllers.RenderControllerLoader;
import com.java_unbound.shared.utilities.JsonUtilities;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AttachableRenderControllerResolver {
    public static HashMap<String, AttachableRenderControllerDefinition> GetResolvedRenderControllers(Path AttachablePath) {
        HashMap<String, AttachableRenderControllerDefinition> RenderControllers = new HashMap<>();

        String RenderControllerType = JsonUtilities.GetType("minecraft:attachable.description.render_controllers", AttachablePath);

        if (RenderControllerType == null) {
            JavaUnbound.LOGGER.error("RenderControllerType is null. Path: {}", AttachablePath);
            return RenderControllers;
        }

        if (RenderControllerType.equals("OBJECT")) {
            JsonObject RenderControllerObject = JsonUtilities.GetObject("minecraft:attachable.description.render_controllers", AttachablePath);

            if (RenderControllerObject == null) {
                return RenderControllers;
            }

            for (Map.Entry<String, JsonElement> RenderControllerEntry : RenderControllerObject.entrySet()) {
                RenderControllers.put(RenderControllerEntry.getKey(), GetRenderControllerDefinition(RenderControllerEntry.getKey(), RenderControllerEntry.getValue()));
            }
        } else if (RenderControllerType.equals("STRING")) {
            String RenderControllerValue = JsonUtilities.GetString("minecraft:attachable.description.render_controllers", AttachablePath);

            if (RenderControllerValue != null) {
                RenderControllers.put("default", GetRenderControllerDefinition(RenderControllerValue, RenderControllerLoader.GetRenderController(RenderControllerValue)));
            }
        } else if (RenderControllerType.equals("ARRAY")) {
            JsonArray RenderControllerArray = JsonUtilities.GetArray("minecraft:attachable.description.render_controllers", AttachablePath);

            if (RenderControllerArray == null) {return RenderControllers;}

            int Index = 0;

            for (JsonElement RenderControllerElement : RenderControllerArray) {
                if (RenderControllerElement.isJsonPrimitive() && RenderControllerElement.getAsJsonPrimitive().isString()) {
                    String RenderControllerValue = RenderControllerElement.getAsString();

                    RenderControllers.put("default_" + Index++, GetRenderControllerDefinition(RenderControllerValue, RenderControllerLoader.GetRenderController(RenderControllerValue)));
                } else if (RenderControllerElement.isJsonObject()) {
                    for (Map.Entry<String, JsonElement> RenderControllerEntry : RenderControllerElement.getAsJsonObject().entrySet()) {
                        RenderControllers.put(RenderControllerEntry.getKey(), GetRenderControllerDefinition(RenderControllerEntry.getKey(), RenderControllerLoader.GetRenderController(RenderControllerEntry.getKey())));
                    }
                }
            }
        }

        return RenderControllers;
    }

    private static JsonElement GetFallbackRenderController(String RenderControllerIdentifier) {
        JsonElement FallbackRenderController = FallbackLoader.GetFallbackRenderController(RenderControllerIdentifier);

        if (FallbackRenderController == null) {
            JavaUnbound.LOGGER.error("FallbackRenderController is null");
            return null;
        }

        return FallbackRenderController;
    }

    private static AttachableRenderControllerDefinition GetRenderControllerDefinition(String RenderControllerIdentifier, JsonElement RenderControllerElement) {
        if (RenderControllerElement == null) {
            RenderControllerElement = GetFallbackRenderController(RenderControllerIdentifier);

            if (RenderControllerElement == null) {
                JavaUnbound.LOGGER.error("RenderControllerElement is null. Identifier: {}", RenderControllerIdentifier);
                return null;
            }
        }

        AttachableRenderControllerDefinition Definition = new AttachableRenderControllerDefinition();

        Definition.Arrays = GetArrays(RenderControllerIdentifier, RenderControllerElement);
        Definition.FilterLighting = GetBoolean(RenderControllerIdentifier, RenderControllerElement, "filter_lighting");
        Definition.IgnoreLighting = GetBoolean(RenderControllerIdentifier, RenderControllerElement, "filter_lighting");
        Definition.RebuildAnimationMatrices = GetBoolean(RenderControllerIdentifier, RenderControllerElement, "filter_lighting");
        Definition.Color = GetColor(RenderControllerIdentifier, RenderControllerElement, "color");
        Definition.IsHurtColor = GetColor(RenderControllerIdentifier, RenderControllerElement, "is_hurt_color");
        Definition.OnFireColor = GetColor(RenderControllerIdentifier, RenderControllerElement, "on_fire_color");
        Definition.OverlayColor = GetColor(RenderControllerIdentifier, RenderControllerElement, "overlay_color");
        Definition.LightColorMultiplier = GetString(RenderControllerIdentifier, RenderControllerElement, "light_color_multiplier");
        Definition.Geometry = GetString(RenderControllerIdentifier, RenderControllerElement, "geometry");
        Definition.PartVisibility = GetPartProperties(RenderControllerIdentifier, RenderControllerElement, "part_visibility");
        Definition.Materials = GetPartProperties(RenderControllerIdentifier, RenderControllerElement, "materials");
        Definition.Textures = GetStorageList(RenderControllerIdentifier, RenderControllerElement, "textures");
        Definition.UVAnimation = GetUVAnimation(RenderControllerIdentifier, RenderControllerElement);

        return Definition;
    }

    private static AttachableRenderControllerArraysDefinition GetArrays(String RenderControllerIdentifier, JsonElement RenderControllerElement) {
        JsonObject RenderControllerObject = RenderControllerElement.getAsJsonObject();

        if (RenderControllerObject == null) {
            JavaUnbound.LOGGER.error("RenderControllerObject is null. Identifier: {}", RenderControllerIdentifier);
            return null;
        }

        if (RenderControllerObject.get("array") == null) {
            JavaUnbound.LOGGER.debug("RenderControllerObject array is null. Identifier: {}", RenderControllerIdentifier);
            return null;
        }

        JsonObject ArrayObject = RenderControllerObject.get("array").getAsJsonObject();

        if (ArrayObject == null) {
            JavaUnbound.LOGGER.debug("ArrayObject is null. Identifier: {}", RenderControllerIdentifier);
            return null;
        }

        AttachableRenderControllerArraysDefinition Definition = new AttachableRenderControllerArraysDefinition();

        Definition.Geometries = GetTypeArrays(ArrayObject, "geometries");
        Definition.Textures = GetTypeArrays(ArrayObject, "textures");
        Definition.Materials = GetTypeArrays(ArrayObject, "materials");

        return Definition;
    }

    private static HashMap<String, List<String>> GetTypeArrays(JsonObject ArrayObject, String Type) {
        HashMap<String, List<String>> TypeArrays = new HashMap<>();
        JsonObject TypeObject = ArrayObject.getAsJsonObject(Type);

        if (TypeObject == null) {
            JavaUnbound.LOGGER.debug("Type is null Type: {}", Type);
            return TypeArrays;
        }

        for (Map.Entry<String, JsonElement> TypeEntry : TypeObject.entrySet()) {
            String ArrayIdentifier = TypeEntry.getKey();
            JsonArray Array = TypeEntry.getValue().getAsJsonArray();
            List<String> Arrays = new ArrayList<>();

            TypeArrays.putIfAbsent(ArrayIdentifier, new ArrayList<>());

            for (JsonElement ArrayElement : Array) {
                Arrays.add(ArrayElement.getAsString());
            }

            TypeArrays.put(ArrayIdentifier, Arrays);
        }

        return TypeArrays;
    }

    private static boolean GetBoolean(String RenderControllerIdentifier, JsonElement RenderControllerElement, String BooleanType) {
        JsonObject RenderControllerObject = RenderControllerElement.getAsJsonObject();

        if (RenderControllerObject == null) {
            JavaUnbound.LOGGER.error("RenderControllerObject is null. Identifier: {}", RenderControllerIdentifier);
            return false;
        }

        JsonElement BooleanObject = RenderControllerObject.get(BooleanType);

        if (BooleanObject == null) {
            JavaUnbound.LOGGER.debug("RenderControllerObject boolean is null. Identifier: {}", RenderControllerIdentifier);
            return false;
        }

        return BooleanObject.getAsBoolean();
    }

    private static String GetString(String RenderControllerIdentifier, JsonElement RenderControllerElement, String StringType) {
        JsonObject RenderControllerObject = RenderControllerElement.getAsJsonObject();

        if (RenderControllerObject == null) {
            JavaUnbound.LOGGER.error("RenderControllerObject is null. Identifier: {}", RenderControllerIdentifier);
            return null;
        }

        JsonElement StringObject = RenderControllerObject.get(StringType);

        if (StringObject == null) {
            JavaUnbound.LOGGER.debug("RenderControllerObject string is null. Identifier: {}", RenderControllerIdentifier);
            return null;
        }

        return StringObject.getAsString();
    }

    private static AttachableColorDefinition GetColor(String RenderControllerIdentifier, JsonElement RenderControllerElement, String ColorType) {
        JsonObject RenderControllerObject = RenderControllerElement.getAsJsonObject();

        if (RenderControllerObject == null) {
            JavaUnbound.LOGGER.error("RenderControllerObject is null. Identifier: {}", RenderControllerIdentifier);
            return null;
        }

        JsonElement ColorElement = RenderControllerObject.get(ColorType);

        if (ColorElement == null) {
            JavaUnbound.LOGGER.error("ColorObject is null. Identifier: {}", RenderControllerIdentifier);
            return null;
        }

        JsonObject ColorObject = ColorElement.getAsJsonObject();

        if (ColorObject == null) {
            JavaUnbound.LOGGER.debug("RenderControllerObject colorType is null. Identifier: {}", RenderControllerIdentifier);
            return null;
        }

        JsonPrimitive RedValue = ColorObject.get("r").getAsJsonPrimitive();
        JsonPrimitive GreenValue = ColorObject.get("g").getAsJsonPrimitive();
        JsonPrimitive BlueValue = ColorObject.get("b").getAsJsonPrimitive();
        JsonPrimitive AlphaValue = ColorObject.get("a").getAsJsonPrimitive();

        if (RedValue == null) {RedValue = new JsonPrimitive(0);}
        if (GreenValue == null) {GreenValue = new JsonPrimitive(0);}
        if (BlueValue == null) {BlueValue = new JsonPrimitive(0);}
        if (AlphaValue == null) {AlphaValue = new JsonPrimitive(0);}

        AttachableColorDefinition Definition = new AttachableColorDefinition();

        Definition.Red = RedValue.getAsString();
        Definition.Green = GreenValue.getAsString();
        Definition.Blue = BlueValue.getAsString();
        Definition.Alpha = AlphaValue.getAsString();

        return Definition;
    }

    private static HashMap<String, String> GetPartProperties(String RenderControllerIdentifier, JsonElement RenderControllerElement, String PartPropertiesType) {
        HashMap<String, String> PartProperty = new HashMap<>();

        JsonObject RenderControllerObject = RenderControllerElement.getAsJsonObject();

        if (RenderControllerObject == null) {
            JavaUnbound.LOGGER.error("RenderControllerObject is null. Identifier: {}", RenderControllerIdentifier);
            return PartProperty;
        }

        if (RenderControllerObject.get(PartPropertiesType) == null) {
            JavaUnbound.LOGGER.debug("RenderControllerObject {} is null. Identifier: {}", PartPropertiesType, RenderControllerIdentifier);
            return PartProperty;
        }

        JsonArray PartPropertyArray = RenderControllerObject.get(PartPropertiesType).getAsJsonArray();

        if (PartPropertyArray == null) {
            JavaUnbound.LOGGER.debug("PartPropertyArray is null. Identifier: {}", RenderControllerIdentifier);
            return PartProperty;
        }

        for (JsonElement PartPropertyElement : PartPropertyArray) {
            JsonObject PartPropertyObject = PartPropertyElement.getAsJsonObject();

            for (Map.Entry<String, JsonElement> Entry : PartPropertyObject.entrySet()) {
                String Key = Entry.getKey();
                JsonElement Value = Entry.getValue();

                PartProperty.putIfAbsent(Key, Value.getAsString());
            }
        }

        return PartProperty;
    }

    private static List<String> GetStorageList(String RenderControllerIdentifier, JsonElement RenderControllerElement, String StorageListType) {
        List<String> StorageList = new ArrayList<>();

        JsonObject RenderControllerObject = RenderControllerElement.getAsJsonObject();

        if (RenderControllerObject == null) {
            JavaUnbound.LOGGER.error("RenderControllerObject is null. Identifier: {}", RenderControllerIdentifier);
            return StorageList;
        }

        if (RenderControllerObject.get(StorageListType) == null) {
            JavaUnbound.LOGGER.debug("RenderControllerObject {} is null. Identifier: {}", StorageListType, RenderControllerIdentifier);
            return StorageList;
        }

        JsonArray StorageListArray = RenderControllerObject.get(StorageListType).getAsJsonArray();

        if (StorageListArray == null) {
            JavaUnbound.LOGGER.debug("StorageListArray is null. Identifier: {}", RenderControllerIdentifier);
            return StorageList;
        }

        for (JsonElement StorageListElement : StorageListArray) {
            StorageList.add(StorageListElement.getAsString());
        }

        return StorageList;
    }

    private static AttachableUvAnimationDefinition GetUVAnimation(String RenderControllerIdentifier, JsonElement RenderControllerElement) {
        AttachableUvAnimationDefinition UVAnimation = new AttachableUvAnimationDefinition();

        JsonObject RenderControllerObject = RenderControllerElement.getAsJsonObject();

        if (RenderControllerObject == null) {
            JavaUnbound.LOGGER.error("RenderControllerObject is null. Identifier: {}", RenderControllerIdentifier);
            return UVAnimation;
        }

        JsonElement UVAnimationElement = RenderControllerObject.get("uv_anim");

        if (UVAnimationElement == null || !UVAnimationElement.isJsonObject()) {
            JavaUnbound.LOGGER.debug("UVAnimation is null. Identifier: {}", RenderControllerIdentifier);
            return UVAnimation;
        }

        JsonObject UVAnimationObject = UVAnimationElement.getAsJsonObject();

        for (Map.Entry<String, JsonElement> Entry : UVAnimationObject.entrySet()) {
            String Key = Entry.getKey();
            JsonElement Value = Entry.getValue();

            if (!Value.isJsonArray()) {continue;}

            List<String> Values = new ArrayList<>();

            for (JsonElement ValueElement : Value.getAsJsonArray()) {
                Values.add(ValueElement.getAsString());
            }

            switch (Key) {
                case "offset": UVAnimation.Offset = Values; break;
                case "scale": UVAnimation.Scale = Values; break;
            }
        }

        return UVAnimation;
    }
}