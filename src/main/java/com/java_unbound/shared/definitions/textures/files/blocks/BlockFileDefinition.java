package com.java_unbound.shared.definitions.textures.files.blocks;

import com.java_unbound.shared.definitions.textures.files.terrain_texture.TerrainTextureFileDefinition;

import java.util.HashMap;

public class BlockFileDefinition {
    public String Identifier;

    public HashMap<String, TerrainTextureFileDefinition> CarriedTextures;
    public HashMap<String, TerrainTextureFileDefinition> Textures;

    public HashMap<String, Boolean> Isotropic;
    public String BlockShape;
}
