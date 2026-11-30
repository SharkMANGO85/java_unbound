package com.java_unbound.shared.definitions.attachables;

import com.google.gson.JsonElement;

import java.util.HashMap;

public class AttachableDefinition {
    public HashMap<String, AttachableTextureDefinition> Textures = new HashMap<>();
    public HashMap<String, JsonElement> Geometries = new HashMap<>();
}
