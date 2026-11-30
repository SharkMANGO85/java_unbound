package com.java_unbound.shared.definitions.geometry;

import java.util.ArrayList;
import java.util.List;

public class GeometryTextureMeshDefinition {
    public List<String> LocalPivot = new ArrayList<>();
    public List<String> Position = new ArrayList<>();
    public List<String> Rotation = new ArrayList<>();
    public List<String> Scale = new ArrayList<>();

    public String Texture;
    public boolean UsePixelDepth;
}