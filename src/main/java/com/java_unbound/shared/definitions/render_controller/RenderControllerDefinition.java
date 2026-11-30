package com.java_unbound.shared.definitions.render_controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class RenderControllerDefinition {
    public RenderControllerArraysDefinition Arrays = new RenderControllerArraysDefinition();

    public boolean FilterLighting;
    public boolean IgnoreLighting;
    public boolean RebuildAnimationMatrices;

    public ColorDefinition Color = new ColorDefinition();
    public ColorDefinition IsHurtColor = new ColorDefinition();
    public ColorDefinition OnFireColor = new ColorDefinition();
    public ColorDefinition OverlayColor = new ColorDefinition();

    public String LightColorMultiplier;
    public String Geometry;

    public HashMap<String, String> Materials = new HashMap<>();
    public HashMap<String, String> PartVisibility = new HashMap<>();

    public List<String> Textures = new ArrayList<>();

    public UvAnimationDefinition UVAnimation = new UvAnimationDefinition();
}
