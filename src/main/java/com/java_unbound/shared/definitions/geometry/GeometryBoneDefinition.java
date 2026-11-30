package com.java_unbound.shared.definitions.geometry;

import com.google.gson.JsonElement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class GeometryBoneDefinition {
    public List<String> BindPoseRotation = new ArrayList<>();

    public List<GeometryCubeDefinition> Cubes = new ArrayList<>();
    public List<String> CubeReferences = new ArrayList<>();

    public boolean Debug;

    public HashMap<String, JsonElement> Locators = new HashMap<>();

    public boolean Mirror;
    public String Name;
    public boolean NeverRender;
    public String Parent;

    public List<String> Pivot = new ArrayList<>();

    public GeometryPolyMeshDefinition PolyMesh = new GeometryPolyMeshDefinition();

    public Integer RenderGroupId;
    public boolean Reset;

    public List<String> Rotation = new ArrayList<>();

    public List<GeometryTextureMeshDefinition> TextureMeshes = new ArrayList<>();
    public List<String> TextureMeshReferences = new ArrayList<>();
}