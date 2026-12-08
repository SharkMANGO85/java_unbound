package com.java_unbound.shared.loader.assets.textures.terrain;

import com.java_unbound.JavaUnbound;
import com.java_unbound.shared.definitions.resourcepack.ResourcePackDefinition;
import com.java_unbound.shared.definitions.textures.files.blocks.BlockFileDefinition;
import com.java_unbound.shared.definitions.textures.files.terrain_texture.TerrainTextureFileDefinition;
import com.java_unbound.shared.loader.assets.AssetUtilities;
import com.java_unbound.shared.loader.assets.textures.terrain.types.files.BlockFileLoader;
import com.java_unbound.shared.loader.assets.textures.terrain.types.files.TerrainTextureFileLoader;
import com.java_unbound.shared.resourcepack.ResourcePackOrder;
import net.minecraft.server.packs.repository.PackRepository;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class TerrainLoader {
    public static HashMap<String, TerrainTextureFileDefinition> LoadedTerrainTextureDefinitions = new HashMap<>();
    public static HashMap<String, BlockFileDefinition> LoadedBlockDefinitions = new HashMap<>();

    public static void LoadTerrainTextures() {
        ClearCache();

        LoadTerrainFiles();
    }

    private static void LoadTerrainFiles() {
        List<ResourcePackOrder.PackEntry> BedrockResourcePacks = ResourcePackOrder.GetBedrockResourcepacks();

        for (ResourcePackOrder.PackEntry BedrockResourcePackEntry : BedrockResourcePacks) {
            ResourcePackDefinition Definition = BedrockResourcePackEntry.Definition();

            if (Definition == null) {
                JavaUnbound.LOGGER.error("Resource Pack Definition is null");
                continue;
            }

            Path SubpackBlocksFile = AssetUtilities.GetSubpackFolder(Definition, "blocks.json");
            Path BaseBlocksFile = AssetUtilities.GetBaseFolder(Definition, "blocks.json");

            Path SubpackTerrainTextureFile = AssetUtilities.GetSubpackFolder(Definition, "textures/terrain_texture.json");
            Path BaseTerrainTextureFile = AssetUtilities.GetBaseFolder(Definition, "textures/terrain_texture.json");

            TerrainTextureFileLoader.LoadTerrainTextureFile(SubpackTerrainTextureFile, BaseTerrainTextureFile);
            BlockFileLoader.LoadBlockFile(SubpackBlocksFile, BaseBlocksFile);

            BlockFileLoader.ResolveBlockFiles(Definition);
        }
    }

    private static void ClearCache() {
        LoadedTerrainTextureDefinitions.clear();
        LoadedBlockDefinitions.clear();
    }
}
