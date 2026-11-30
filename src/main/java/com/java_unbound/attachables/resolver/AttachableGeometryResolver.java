package com.java_unbound.attachables.resolver;

import com.google.gson.JsonArray;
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
    public static HashMap<String, GeometryDefinition> GetResolvedGeometries(Path AttachablePath) {
        HashMap<String, GeometryDefinition> Geometries = new HashMap<>();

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
                String GeometryIdentifier = GeometryEntry.getValue().getAsString();

                Geometries.put(GeometryEntry.getKey(), GetGeometryDefinition(GeometryIdentifier, GeometryLoader.GetGeometry(GeometryIdentifier)));
            }
        } else if (GeometryType.equals("STRING")) {
            String GeometryValue = JsonUtilities.GetString("minecraft:attachable.description.geometry", AttachablePath);

            if (GeometryValue != null) {
                Geometries.put("default", GetGeometryDefinition(GeometryValue, GeometryLoader.GetGeometry(GeometryValue)));
            }
        }

        return Geometries;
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

            if (GeometryElement == null) {
                JavaUnbound.LOGGER.error("GeometryElement is invalid. Identifier: {}", GeometryIdentifier);
                return null;
            }
        }

        JsonObject RootObject = GeometryElement.getAsJsonObject();

        GeometryDefinition Definition = new GeometryDefinition();

        Definition.FormatVersion = GetString(RootObject, "format_version");
        Definition.Debug = GetBoolean(RootObject, "debug");

        JsonElement GeometryObjectElement = RootObject.get("minecraft:geometry");

        if (GeometryObjectElement == null || !GeometryObjectElement.isJsonArray()) {
            JavaUnbound.LOGGER.debug("GeometryObject is invalid. Identifier: {}", GeometryIdentifier);
            return Definition;
        }

        JsonArray GeometryArray = GeometryObjectElement.getAsJsonArray();

        for (JsonElement GeometryEntry : GeometryArray) {
            if (!GeometryEntry.isJsonObject()) {
                continue;
            }

            JsonObject GeometryObject = GeometryEntry.getAsJsonObject();
            JsonObject DescriptionObject = GeometryObject.has("description") && GeometryObject.get("description").isJsonObject() ? GeometryObject.getAsJsonObject("description") : null;

            if (DescriptionObject == null) {
                continue;
            }

            String Identifier = GetString(DescriptionObject, "identifier");

            if (Identifier == null || Identifier.isEmpty()) {
                continue;
            }

            Definition.Geometries.put(Identifier, GetGeometryProperties(Identifier, GeometryEntry));
        }

        return Definition;
    }

    private static GeometryPropertiesDefinition GetGeometryProperties(String GeometryIdentifier, JsonElement GeometryElement) {
        GeometryPropertiesDefinition Definition = new GeometryPropertiesDefinition();

        if (GeometryElement == null || !GeometryElement.isJsonObject()) {
            JavaUnbound.LOGGER.error("GeometryElement is null. Identifier: {}", GeometryIdentifier);
            return Definition;
        }

        JsonObject GeometryObject = GeometryElement.getAsJsonObject();

        Definition.Bones = GetBones(GeometryIdentifier, GeometryObject.get("bones"));
        Definition.BoneReferences = GetStringList(GeometryObject.get("bones"));
        Definition.Cape = GetString(GeometryObject, "cape");
        Definition.Debug = GetBoolean(GeometryObject, "debug");
        Definition.TextureHeight = GetInteger(GeometryObject, "textureheight");
        Definition.TextureWidth = GetInteger(GeometryObject, "texturewidth");
        Definition.VisibleBoundsOffset = GetStringList(GeometryObject.get("visible_bounds_offset"));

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

            Bone.BindPoseRotation = GetStringList(BoneObject.get("bind_pose_rotation"));
            Bone.Cubes = GetCubes(BoneObject.get("cubes"));
            Bone.CubeReferences = GetStringList(BoneObject.get("cubes"));
            Bone.Debug = GetBoolean(BoneObject, "debug");
            Bone.Locators = GetObjectMap(BoneObject.get("locators"));
            Bone.Mirror = GetBoolean(BoneObject, "mirror");
            Bone.Name = GetString(BoneObject, "name");
            Bone.NeverRender = GetBoolean(BoneObject, "neverRender");
            Bone.Parent = GetString(BoneObject, "parent");
            Bone.Pivot = GetStringList(BoneObject.get("pivot"));
            Bone.PolyMesh = GetPolyMesh(BoneObject.get("poly_mesh"));
            Bone.RenderGroupId = GetInteger(BoneObject, "render_group_id");
            Bone.Reset = GetBoolean(BoneObject, "reset");
            Bone.Rotation = GetStringList(BoneObject.get("rotation"));
            Bone.TextureMeshes = GetTextureMeshes(BoneObject.get("texture_meshes"));
            Bone.TextureMeshReferences = GetStringList(BoneObject.get("texture_meshes"));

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

            Cube.Mirror = GetBoolean(CubeObject, "mirror");
            Cube.Origin = GetStringList(CubeObject.get("origin"));
            Cube.Size = GetStringList(CubeObject.get("size"));
            Cube.UV = GetStringList(CubeObject.get("uv"));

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
        Definition.Normals = GetStringList(PolyMeshObject.get("normals"));
        Definition.Polys = GetStringList(PolyMeshObject.get("polys"));
        Definition.Positions = GetStringList(PolyMeshObject.get("positions"));
        Definition.UVs = GetStringList(PolyMeshObject.get("uvs"));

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

            TextureMesh.LocalPivot = GetStringList(TextureMeshObject.get("local_pivot"));
            TextureMesh.Position = GetStringList(TextureMeshObject.get("position"));
            TextureMesh.Rotation = GetStringList(TextureMeshObject.get("rotation"));
            TextureMesh.Scale = GetStringList(TextureMeshObject.get("scale"));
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

    private static List<String> GetStringList(JsonElement ArrayElement) {
        List<String> Values = new ArrayList<>();

        if (ArrayElement == null || !ArrayElement.isJsonArray()) {
            return Values;
        }

        for (JsonElement Element : ArrayElement.getAsJsonArray()) {
            Values.add(Element.getAsString());
        }

        return Values;
    }

    private static String GetString(JsonObject Object, String Key) {
        JsonElement Element = Object.get(Key);

        if (Element == null || Element.isJsonNull()) {
            return null;
        }

        return Element.getAsString();
    }

    private static boolean GetBoolean(JsonObject Object, String Key) {
        JsonElement Element = Object.get(Key);

        if (Element == null || Element.isJsonNull()) {
            return false;
        }

        return Element.getAsBoolean();
    }

    private static Integer GetInteger(JsonObject Object, String Key) {
        JsonElement Element = Object.get(Key);

        if (Element == null || Element.isJsonNull()) {
            return null;
        }

        return Element.getAsInt();
    }
}
