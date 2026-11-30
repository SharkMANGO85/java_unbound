package com.java_unbound.shared.definitions.geometry;

import java.util.ArrayList;
import java.util.List;

public class GeometryPolyMeshDefinition {
    public boolean NormalizedUVs;

    public List<String> Normals = new ArrayList<>();
    public List<String> Polys = new ArrayList<>();
    public List<String> Positions = new ArrayList<>();
    public List<String> UVs = new ArrayList<>();
}