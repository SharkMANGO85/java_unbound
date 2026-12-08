package com.java_unbound.shared.loader.assets.textures.terrain.types.files;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.java_unbound.JavaUnbound;
import com.java_unbound.shared.definitions.textures.files.terrain_texture.TerrainTextureFileDefinition;
import com.java_unbound.shared.definitions.textures.files.terrain_texture.TerrainTextureLayerDefinition;
import com.java_unbound.shared.definitions.textures.files.terrain_texture.TerrainTextureVariantDefinition;
import com.java_unbound.shared.loader.assets.textures.terrain.TerrainLoader;
import com.java_unbound.shared.utilities.JsonUtilities;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class TerrainTextureFileLoader {
    public static void LoadTerrainTextureFile(Path SubpackTerrainTextureFile, Path BaseTerrainTextureFile) {
        if (SubpackTerrainTextureFile != null) {
            ReadTerrainTextureFile(SubpackTerrainTextureFile);
        }

        if (BaseTerrainTextureFile != null) {
            ReadTerrainTextureFile(BaseTerrainTextureFile);
        }
    }

    private static void ReadTerrainTextureFile(Path TerrainTextureFile) {
        JsonObject TerrainTextureObject = JsonUtilities.GetObject("texture_data", TerrainTextureFile);

        for (String TextureDataKey : TerrainTextureObject.keySet()) {
            JsonObject TextureDataObject = JsonUtilities.GetObject("texture_data." + TextureDataKey, TerrainTextureFile);
            TerrainTextureFileDefinition Definition = new TerrainTextureFileDefinition();

            Definition.Identifier = TextureDataKey;
            Definition.Layers = GetTerrainTextureLayerDefinitions(TextureDataObject);

            TerrainLoader.LoadedTerrainTextureDefinitions.putIfAbsent(Definition.Identifier, Definition);
        }
    }

    private static List<TerrainTextureLayerDefinition> GetTerrainTextureLayerDefinitions(JsonObject TextureDataObject) {
        List<TerrainTextureLayerDefinition> LayerDefinitions = new ArrayList<>();

        JsonElement TexturesElement = TextureDataObject.get("textures");

        if (TexturesElement == null || TexturesElement.isJsonNull()) {
            return LayerDefinitions;
        }

        if (TexturesElement.isJsonPrimitive()) {
            TerrainTextureLayerDefinition Definition = new TerrainTextureLayerDefinition();
            TerrainTextureVariantDefinition VariantDefinition = new TerrainTextureVariantDefinition();

            VariantDefinition.Path = TexturesElement.getAsString();
            VariantDefinition.Weight = 1;

            Definition.Variations.add(VariantDefinition);
            LayerDefinitions.add(Definition);
        } else if (TexturesElement.isJsonArray()) {
            for (JsonElement TextureElement : TexturesElement.getAsJsonArray()) {
                TerrainTextureLayerDefinition Definition = new TerrainTextureLayerDefinition();

                if (TextureElement.isJsonPrimitive()) {
                    TerrainTextureVariantDefinition VariantDefinition = new TerrainTextureVariantDefinition();

                    VariantDefinition.Path = TextureElement.getAsString();
                    VariantDefinition.Weight = 1;

                    Definition.Variations.add(VariantDefinition);
                } else if (TextureElement.isJsonObject()) {
                    JsonObject TextureObject = TextureElement.getAsJsonObject();

                    if (TextureObject.has("variations") && TextureObject.get("variations").isJsonArray()) {
                        for (JsonElement Variation : TextureObject.getAsJsonArray("variations")) {
                            if (!Variation.isJsonObject()) {
                                continue;
                            }

                            JsonObject VariationObject = Variation.getAsJsonObject();

                            if (!VariationObject.has("path") || VariationObject.get("path").isJsonNull()) {
                                continue;
                            }

                            TerrainTextureVariantDefinition VariantDefinition = new TerrainTextureVariantDefinition();

                            VariantDefinition.Path = VariationObject.get("path").getAsString();
                            VariantDefinition.OverlayColor = VariationObject.has("overlay_color") && !VariationObject.get("overlay_color").isJsonNull() ? VariationObject.get("overlay_color").getAsString() : null;
                            VariantDefinition.Weight = VariationObject.has("weight") && !VariationObject.get("weight").isJsonNull() ? VariationObject.get("weight").getAsInt() : 1;

                            Definition.Variations.add(VariantDefinition);
                        }
                    } else if (TextureObject.has("path") && !TextureObject.get("path").isJsonNull()) {
                        TerrainTextureVariantDefinition VariantDefinition = new TerrainTextureVariantDefinition();

                        VariantDefinition.Path = TextureObject.get("path").getAsString();
                        VariantDefinition.OverlayColor = TextureObject.has("overlay_color") && !TextureObject.get("overlay_color").isJsonNull() ? TextureObject.get("overlay_color").getAsString() : null;
                        VariantDefinition.Weight = TextureObject.has("weight") && !TextureObject.get("weight").isJsonNull() ? TextureObject.get("weight").getAsInt() : 1;

                        Definition.Variations.add(VariantDefinition);
                    }
                }

                if (!Definition.Variations.isEmpty()) {
                    LayerDefinitions.add(Definition);
                }
            }
        }

        return LayerDefinitions;
    }
}
