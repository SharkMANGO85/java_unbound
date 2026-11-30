package com.java_unbound.shared.definitions.attachables;

import com.java_unbound.shared.definitions.geometry.GeometryDefinition;
import com.java_unbound.shared.definitions.render_controller.RenderControllerDefinition;

import java.util.HashMap;

public class AttachableDefinition {
    public HashMap<String, AttachableTextureDefinition> Textures = new HashMap<>();
    public HashMap<String, GeometryDefinition> Geometries = new HashMap<>();
    public HashMap<String, RenderControllerDefinition> RenderControllers = new HashMap<>();
}
