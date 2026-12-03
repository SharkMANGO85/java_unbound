package com.java_unbound.shared.definitions.geometry;

import java.util.ArrayList;
import java.util.List;

public class GeometryPropertiesDefinition {
    public String Identifier;
    public String FormatVersion;

    public String Cape;
    public Integer TextureHeight;
    public Integer TextureWidth;
    public Float VisibleBoundsWidth;
    public Float VisibleBoundsHeight;

    public List<GeometryBoneDefinition> Bones = new ArrayList<>();
    public List<Float> VisibleBoundsOffset = new ArrayList<>();
}