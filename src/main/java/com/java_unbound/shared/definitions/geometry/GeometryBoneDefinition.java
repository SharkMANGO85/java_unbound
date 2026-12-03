package com.java_unbound.shared.definitions.geometry;

import com.google.gson.JsonElement;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class GeometryBoneDefinition {
    public List<Float> BindPoseRotation = new ArrayList<>();
    public List<GeometryCubeDefinition> Cubes = new ArrayList<>();
    public List<Float> Rotation = new ArrayList<>();
    public List<GeometryTextureMeshDefinition> TextureMeshes = new ArrayList<>();
    public List<Float> Pivot = new ArrayList<>();

    public HashMap<String, JsonElement> Locators = new HashMap<>();

    public GeometryPolyMeshDefinition PolyMesh = new GeometryPolyMeshDefinition();

    public String Name;
    public String Binding;
    public String Parent;

    public boolean Mirror;
    public boolean NeverRender;
    public boolean Reset;

    public Float Inflate;
    public Integer RenderGroupId;
}