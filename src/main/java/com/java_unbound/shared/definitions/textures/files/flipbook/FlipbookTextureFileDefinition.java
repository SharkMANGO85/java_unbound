package com.java_unbound.shared.definitions.textures.files.flipbook;

import java.util.ArrayList;
import java.util.List;

public class FlipbookTextureFileDefinition {
    public String FlipbookTexture;
    public String AtlasTile;

    public Integer AtlasIndex;
    public Integer TicksPerFrame;
    public Integer AtlasTileVariant;
    public Integer Replicate;

    public boolean BlendFrames;

    public List<Integer> Frames = new ArrayList<>();
}