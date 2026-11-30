package com.java_unbound.shared.definitions.attachables.render_controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class AttachableRenderControllerDefinition {
    public AttachableRenderControllerArraysDefinition Arrays = new AttachableRenderControllerArraysDefinition();

    public boolean FilterLighting;
    public boolean IgnoreLighting;
    public boolean RebuildAnimationMatrices;

    public AttachableColorDefinition Color = new AttachableColorDefinition();
    public AttachableColorDefinition IsHurtColor = new AttachableColorDefinition();
    public AttachableColorDefinition OnFireColor = new AttachableColorDefinition();
    public AttachableColorDefinition OverlayColor = new AttachableColorDefinition();

    public String LightColorMultiplier;
    public String Geometry;

    public HashMap<String, String> Materials = new HashMap<>();
    public HashMap<String, String> PartVisibility = new HashMap<>();

    public List<String> Textures = new ArrayList<>();

    public AttachableUvAnimationDefinition UVAnimation = new AttachableUvAnimationDefinition();
}
