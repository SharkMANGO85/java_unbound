package com.java_unbound.shared.definitions.geometry;

import java.util.HashMap;

public class GeometryDefinition {
    public String FormatVersion;
    public boolean Debug;

    public HashMap<String, GeometryPropertiesDefinition> Geometries = new HashMap<>();
}