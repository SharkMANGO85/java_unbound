package com.java_unbound.shared.definitions.geometry;

import java.util.ArrayList;
import java.util.List;

public class GeometryTextureMeshDefinition {
    public List<Float> LocalPivot = new ArrayList<>();
    public List<Float> Position = new ArrayList<>();
    public List<Float> Rotation = new ArrayList<>();
    public List<Float> Scale = new ArrayList<>();

    public String Texture;
    public boolean UsePixelDepth;
}