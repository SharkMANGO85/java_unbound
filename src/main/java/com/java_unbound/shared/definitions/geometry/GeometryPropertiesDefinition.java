package com.java_unbound.shared.definitions.geometry;

import java.util.ArrayList;
import java.util.List;

public class GeometryPropertiesDefinition {
    public List<GeometryBoneDefinition> Bones = new ArrayList<>();
    public List<String> BoneReferences = new ArrayList<>();

    public String Cape;
    public boolean Debug;

    public Integer TextureHeight;
    public Integer TextureWidth;

    public List<String> VisibleBoundsOffset = new ArrayList<>();
}