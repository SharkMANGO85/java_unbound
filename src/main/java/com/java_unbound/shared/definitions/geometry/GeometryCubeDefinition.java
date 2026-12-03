package com.java_unbound.shared.definitions.geometry;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GeometryCubeDefinition {
    public List<Float> Origin = new ArrayList<>();
    public List<Float> Size = new ArrayList<>();
    public List<Float> Pivot = new ArrayList<>();
    public List<Float> Rotation = new ArrayList<>();
    public List<Float> BoxUV = new ArrayList<>();

    public Map<String, GeometryFaceUVDefinition> FaceUV = new HashMap<>();

    public Boolean Mirror;
    public Float Inflate;
}