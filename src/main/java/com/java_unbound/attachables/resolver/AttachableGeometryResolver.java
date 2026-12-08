package com.java_unbound.attachables.resolver;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.java_unbound.JavaUnbound;
import com.java_unbound.fallback.FallbackLoader;
import com.java_unbound.shared.loader.geomtries.GeometryLoader;
import com.java_unbound.shared.utilities.JsonUtilities;
import com.java_unbound.shared.definitions.geometry.*;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AttachableGeometryResolver {
    public static HashMap<String, GeometryDefinition> Registry = new HashMap<>();

    public static void ClearCache() {
        Registry = new HashMap<>();
    }

    public static HashMap<String, String> GetResolvedGeometryRefrences(Path AttachablePath) {
        HashMap<String, String> Refrences = new HashMap<>();
        String GeometryType = JsonUtilities.GetType("minecraft:attachable.description.geometry", AttachablePath);

        if (GeometryType == null) {
            JavaUnbound.LOGGER.error("GeometryType is null. Path: {}", AttachablePath);
            return Refrences;
        }

        if (GeometryType.equals("OBJECT")) {
            JsonObject GeometryObject = JsonUtilities.GetObject("minecraft:attachable.description.geometry", AttachablePath);

            if (GeometryObject == null) {
                return Refrences;
            }

            for (Map.Entry<String, JsonElement> GeometryEntry : GeometryObject.entrySet()) {
                JsonElement Value = GeometryEntry.getValue();

                if (Value == null || !Value.isJsonPrimitive()) {
                    continue;
                }

                String GeometryIdentifier = Value.getAsString();

                if (RegisterGeometry(GeometryIdentifier)) {
                    Refrences.put(GeometryEntry.getKey(), GeometryIdentifier);
                }
            }
        } else if (GeometryType.equals("STRING")) {
            String GeometryValue = JsonUtilities.GetString("minecraft:attachable.description.geometry", AttachablePath);

            if (GeometryValue != null && RegisterGeometry(GeometryValue)) {
                Refrences.put("default", GeometryValue);
            }
        }

        return Refrences;
    }

    private static boolean RegisterGeometry(String GeometryIdentifier) {
        if (Registry.containsKey(GeometryIdentifier)) {
            return true;
        }

        GeometryDefinition Definition = GetGeometryDefinition(GeometryIdentifier, GeometryLoader.GetGeometry(GeometryIdentifier));

        if (Definition == null) {
            return false;
        }

        Registry.put(GeometryIdentifier, Definition);
        return true;
    }


    private static JsonElement GetFallbackGeometry(String GeometryIdentifier) {
        JsonElement FallbackGeometry = FallbackLoader.GetFallbackGeometry(GeometryIdentifier);

        if (FallbackGeometry == null) {
            JavaUnbound.LOGGER.error("FallbackGeometry is null");
            return null;
        }

        return FallbackGeometry;
    }

    private static GeometryDefinition GetGeometryDefinition(String GeometryIdentifier, JsonElement GeometryElement) {
        if (GeometryElement == null || !GeometryElement.isJsonObject()) {
            GeometryElement = GetFallbackGeometry(GeometryIdentifier);

            if (GeometryElement == null || !GeometryElement.isJsonObject()) {
                JavaUnbound.LOGGER.error("GeometryElement is invalid. Identifier: {}", GeometryIdentifier);
                return null;
            }
        }

        JsonObject RootObject = GeometryElement.getAsJsonObject();
        GeometryDefinition Definition = new GeometryDefinition();

        Definition.FormatVersion = GetString(RootObject, "format_version");
        Definition.Debug = GetBoolean(RootObject, "debug");

        JsonElement GeometryArrayElement = RootObject.get("minecraft:geometry");

        if (GeometryArrayElement != null && GeometryArrayElement.isJsonArray()) {
            for (JsonElement GeometryEntry : GeometryArrayElement.getAsJsonArray()) {
                if (GeometryEntry.isJsonObject()) {
                    AddGeometryEntry(Definition, GeometryIdentifier, GeometryEntry.getAsJsonObject());
                }
            }
        } else {
            AddGeometryEntry(Definition, GeometryIdentifier, RootObject);
        }

        return Definition;
    }

    private static void AddGeometryEntry(GeometryDefinition Definition, String FallbackIdentifier, JsonObject Entry) {
        JsonObject Description = GetObject(Entry, "description");
        String Identifier = Description != null ? GetString(Description, "identifier") : null;

        if (Identifier == null || Identifier.isEmpty()) {
            Identifier = FallbackIdentifier;
        }

        Definition.Geometries.put(Identifier, GetGeometryProperties(Identifier, Entry));
    }

    private static GeometryPropertiesDefinition GetGeometryProperties(String GeometryIdentifier, JsonElement GeometryElement) {
        GeometryPropertiesDefinition Definition = new GeometryPropertiesDefinition();

        if (GeometryElement == null || !GeometryElement.isJsonObject()) {
            JavaUnbound.LOGGER.error("GeometryElement is null. Identifier: {}", GeometryIdentifier);
            return Definition;
        }

        JsonObject GeometryObject = GeometryElement.getAsJsonObject();
        JsonObject Description = GetObject(GeometryObject, "description");

        if (Description == null) {
            Description = new JsonObject();
        }

        Definition.Bones = GetBones(GeometryIdentifier, GeometryObject.get("bones"));
        Definition.Cape = GetString(GeometryObject, "cape");
        Definition.TextureHeight = GetInteger(Description, "texture_height");
        Definition.TextureWidth = GetInteger(Description, "texture_width");
        Definition.VisibleBoundsWidth = GetFloat(Description, "visible_bounds_width");
        Definition.VisibleBoundsHeight = GetFloat(Description, "visible_bounds_height");
        Definition.VisibleBoundsOffset = GetFloatList(Description.get("visible_bounds_offset"));

        return Definition;
    }

    private static List<GeometryBoneDefinition> GetBones(String GeometryIdentifier, JsonElement BonesElement) {
        List<GeometryBoneDefinition> Bones = new ArrayList<>();

        if (BonesElement == null || !BonesElement.isJsonArray()) {
            return Bones;
        }

        for (JsonElement BoneElement : BonesElement.getAsJsonArray()) {
            if (!BoneElement.isJsonObject()) {
                continue;
            }

            JsonObject BoneObject = BoneElement.getAsJsonObject();
            GeometryBoneDefinition Bone = new GeometryBoneDefinition();

            Bone.BindPoseRotation = GetFloatList(BoneObject.get("bind_pose_rotation"));
            Bone.Binding = GetString(BoneObject, "binding");
            Bone.Cubes = GetCubes(BoneObject.get("cubes"));
            Bone.Inflate = GetFloat(BoneObject, "inflate");
            Bone.Locators = GetObjectMap(BoneObject.get("locators"));
            Bone.Mirror = GetBoolean(BoneObject, "mirror");
            Bone.Name = GetString(BoneObject, "name");
            Bone.NeverRender = GetBoolean(BoneObject, "neverRender");
            Bone.Parent = GetString(BoneObject, "parent");
            Bone.Pivot = GetFloatList(BoneObject.get("pivot"));
            Bone.PolyMesh = GetPolyMesh(BoneObject.get("poly_mesh"));
            Bone.RenderGroupId = GetInteger(BoneObject, "render_group_id");
            Bone.Reset = GetBoolean(BoneObject, "reset");
            Bone.Rotation = GetFloatList(BoneObject.get("rotation"));
            Bone.TextureMeshes = GetTextureMeshes(BoneObject.get("texture_meshes"));

            Bones.add(Bone);
        }

        return Bones;
    }

    private static List<GeometryCubeDefinition> GetCubes(JsonElement CubesElement) {
        List<GeometryCubeDefinition> Cubes = new ArrayList<>();

        if (CubesElement == null || !CubesElement.isJsonArray()) {
            return Cubes;
        }

        for (JsonElement CubeElement : CubesElement.getAsJsonArray()) {
            if (!CubeElement.isJsonObject()) {
                continue;
            }

            JsonObject CubeObject = CubeElement.getAsJsonObject();
            GeometryCubeDefinition Cube = new GeometryCubeDefinition();

            Cube.Mirror = GetNullableBoolean(CubeObject, "mirror");
            Cube.Origin = GetFloatList(CubeObject.get("origin"));
            Cube.Size = GetFloatList(CubeObject.get("size"));
            Cube.Inflate = GetFloat(CubeObject, "inflate");
            Cube.Pivot = GetFloatList(CubeObject.get("pivot"));
            Cube.Rotation = GetFloatList(CubeObject.get("rotation"));

            JsonElement UVElement = CubeObject.get("uv");

            if (UVElement != null && UVElement.isJsonArray()) {
                Cube.BoxUV = GetFloatList(UVElement);
            } else if (UVElement != null && UVElement.isJsonObject()) {
                for (Map.Entry<String, JsonElement> Face : UVElement.getAsJsonObject().entrySet()) {
                    if (!Face.getValue().isJsonObject()) {
                        continue;
                    }

                    JsonObject FaceObject = Face.getValue().getAsJsonObject();
                    GeometryFaceUVDefinition FaceUV = new GeometryFaceUVDefinition();

                    FaceUV.UV = GetFloatList(FaceObject.get("uv"));
                    FaceUV.UVSize = GetFloatList(FaceObject.get("uv_size"));
                    FaceUV.MaterialInstance = GetString(FaceObject, "material_instance");
                    FaceUV.UVRotation = GetInteger(FaceObject, "uv_rotation");

                    Cube.FaceUV.put(Face.getKey(), FaceUV);
                }
            }

            Cubes.add(Cube);
        }

        return Cubes;
    }

    private static GeometryPolyMeshDefinition GetPolyMesh(JsonElement PolyMeshElement) {
        GeometryPolyMeshDefinition Definition = new GeometryPolyMeshDefinition();

        if (PolyMeshElement == null || !PolyMeshElement.isJsonObject()) {
            return Definition;
        }

        JsonObject PolyMeshObject = PolyMeshElement.getAsJsonObject();

        Definition.NormalizedUVs = GetBoolean(PolyMeshObject, "normalized_uvs");
        Definition.Normals = PolyMeshObject.get("normals");
        Definition.Polys = PolyMeshObject.get("polys");
        Definition.Positions = PolyMeshObject.get("positions");
        Definition.UVs = PolyMeshObject.get("uvs");

        return Definition;
    }

    private static List<GeometryTextureMeshDefinition> GetTextureMeshes(JsonElement TextureMeshesElement) {
        List<GeometryTextureMeshDefinition> TextureMeshes = new ArrayList<>();

        if (TextureMeshesElement == null || !TextureMeshesElement.isJsonArray()) {
            return TextureMeshes;
        }

        for (JsonElement TextureMeshElement : TextureMeshesElement.getAsJsonArray()) {
            if (!TextureMeshElement.isJsonObject()) {
                continue;
            }

            JsonObject TextureMeshObject = TextureMeshElement.getAsJsonObject();
            GeometryTextureMeshDefinition TextureMesh = new GeometryTextureMeshDefinition();

            TextureMesh.LocalPivot = GetFloatList(TextureMeshObject.get("local_pivot"));
            TextureMesh.Position = GetFloatList(TextureMeshObject.get("position"));
            TextureMesh.Rotation = GetFloatList(TextureMeshObject.get("rotation"));
            TextureMesh.Scale = GetFloatList(TextureMeshObject.get("scale"));
            TextureMesh.Texture = GetString(TextureMeshObject, "texture");
            TextureMesh.UsePixelDepth = GetBoolean(TextureMeshObject, "use_pixel_depth");

            TextureMeshes.add(TextureMesh);
        }

        return TextureMeshes;
    }

    private static HashMap<String, JsonElement> GetObjectMap(JsonElement ObjectElement) {
        HashMap<String, JsonElement> ObjectMap = new HashMap<>();

        if (ObjectElement == null || !ObjectElement.isJsonObject()) {
            return ObjectMap;
        }

        for (Map.Entry<String, JsonElement> Entry : ObjectElement.getAsJsonObject().entrySet()) {
            ObjectMap.putIfAbsent(Entry.getKey(), Entry.getValue());
        }

        return ObjectMap;
    }

    private static JsonObject GetObject(JsonObject Object, String Key) {
        JsonElement Element = Object.get(Key);

        if (Element == null || !Element.isJsonObject()) {
            return null;
        }

        return Element.getAsJsonObject();
    }

    private static List<Float> GetFloatList(JsonElement ArrayElement) {
        List<Float> Values = new ArrayList<>();

        if (ArrayElement == null || !ArrayElement.isJsonArray()) {
            return Values;
        }

        for (JsonElement Element : ArrayElement.getAsJsonArray()) {
            try {
                Values.add(Element.getAsFloat());
            } catch (Exception Exception) {
                Values.add(0f);
            }
        }

        return Values;
    }

    private static String GetString(JsonObject Object, String Key) {
        JsonElement Element = Object.get(Key);

        if (Element == null || Element.isJsonNull() || !Element.isJsonPrimitive()) {
            return null;
        }

        return Element.getAsString();
    }

    private static boolean GetBoolean(JsonObject Object, String Key) {
        JsonElement Element = Object.get(Key);

        if (Element == null || Element.isJsonNull() || !Element.isJsonPrimitive()) {
            return false;
        }

        return Element.getAsBoolean();
    }

    private static Boolean GetNullableBoolean(JsonObject Object, String Key) {
        JsonElement Element = Object.get(Key);

        if (Element == null || Element.isJsonNull() || !Element.isJsonPrimitive()) {
            return null;
        }

        return Element.getAsBoolean();
    }

    private static Integer GetInteger(JsonObject Object, String Key) {
        JsonElement Element = Object.get(Key);

        if (Element == null || Element.isJsonNull() || !Element.isJsonPrimitive()) {
            return null;
        }

        try {
            return Element.getAsInt();
        } catch (Exception Exception) {
            return null;
        }
    }

    private static Float GetFloat(JsonObject Object, String Key) {
        JsonElement Element = Object.get(Key);

        if (Element == null || Element.isJsonNull() || !Element.isJsonPrimitive()) {
            return null;
        }

        try {
            return Element.getAsFloat();
        } catch (Exception Exception) {
            return null;
        }
    }
}