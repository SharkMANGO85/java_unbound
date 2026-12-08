package com.java_unbound.shared.loader.assets.textures.terrain.types.registries;

import com.google.gson.JsonObject;
import com.java_unbound.shared.definitions.resourcepack.ResourcePackDefinition;
import com.java_unbound.shared.loader.assets.textures.terrain.types.files.BlockFileLoader;
import com.java_unbound.shared.resourcepack.PackFolders;

import java.util.Locale;
import java.util.Map;

public class CarriedTextureRegistry {
    public static void CreateCarriedRegistry(ResourcePackDefinition Pack, String ItemName, BlockFileLoader.TextureRecord Texture) {
        JsonObject Textures = new JsonObject();

        Textures.addProperty("layer0", RegisterSprite(Pack, "item", Texture));

        WriteItem(Pack, ItemName, "minecraft:item/generated", Textures);
    }

    public static void CreateCarriedCubeRegistry(ResourcePackDefinition Pack, String ItemName, Map<String, BlockFileLoader.TextureRecord> Faces) {
        JsonObject Textures = new JsonObject();

        for (Map.Entry<String, BlockFileLoader.TextureRecord> Face : Faces.entrySet()) {
            Textures.addProperty(Face.getKey(), RegisterSprite(Pack, "block", Face.getValue()));
        }

        Textures.addProperty("particle", Textures.get("north").getAsString());

        WriteItem(Pack, ItemName, "minecraft:block/cube", Textures);
    }

    private static String RegisterSprite(ResourcePackDefinition Pack, String Folder, BlockFileLoader.TextureRecord Texture) {
        String NormalizedPath = Texture.TexturePath().replace('\\', '/');
        String FileName = NormalizedPath.substring(NormalizedPath.lastIndexOf('/') + 1).replaceFirst("\\.png$", "").toLowerCase(Locale.ROOT);
        String Sprite = Folder + "/java_unbound_carried/" + FileName;

        PackFolders.SetIdentifier(Pack, "textures/" + Sprite + ".png", Texture.TextureResource());

        return "minecraft:" + Sprite;
    }

    private static void WriteItem(ResourcePackDefinition Pack, String ItemName, String Parent, JsonObject Textures) {
        JsonObject Model = new JsonObject();
        Model.addProperty("parent", Parent);
        Model.add("textures", Textures);

        String ItemDefinitionJson = """
            {
              "model": {
                "type": "minecraft:model",
                "model": "minecraft:item/%s_carried"
              }
            }
            """.formatted(ItemName);

        Pack.Virtual.Set("models/item/" + ItemName + "_carried.json", Model.toString());
        Pack.Virtual.Set("items/" + ItemName + ".json", ItemDefinitionJson);
    }
}