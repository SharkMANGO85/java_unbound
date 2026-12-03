
package com.java_unbound.attachables.resolver;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.java_unbound.JavaUnbound;
import com.java_unbound.shared.definitions.attachables.AttachableTextureDefinition;
import com.java_unbound.shared.definitions.resourcepack.ResourcePackDefinition;
import com.java_unbound.shared.loader.assets.AssetUtilities;
import com.java_unbound.shared.resourcepack.PackFolders;
import com.java_unbound.shared.utilities.JsonUtilities;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class AttachableTextureResolver {
    public static final HashMap<String, String> ResolvedTextures = new HashMap<>();

    public static void ClearCache() {
        ResolvedTextures.clear();
    }

    public static HashMap<String, AttachableTextureDefinition> GetResolvedTextures(ResourcePackDefinition Definition, Path AttachablePath) {
        HashMap<String, AttachableTextureDefinition> Textures = new HashMap<>();

        String TextureType = JsonUtilities.GetType("minecraft:attachable.description.textures", AttachablePath);

        if (TextureType == null) {
            JavaUnbound.LOGGER.error("TextureType is null");
            return Textures;
        }

        if (TextureType.equals("OBJECT")) {
            JsonObject TextureObject = JsonUtilities.GetObject("minecraft:attachable.description.textures", AttachablePath);

            if (TextureObject == null) {
                return Textures;
            }

            for (Map.Entry<String, JsonElement> TextureEntry : TextureObject.entrySet()) {
                Textures.put(TextureEntry.getKey(), CreateTextureDefinition(Definition, TextureEntry.getValue().getAsString()));
            }
        } else if (TextureType.equals("STRING")) {
            String TextureValue = JsonUtilities.GetString("minecraft:attachable.description.textures", AttachablePath);

            Textures.put("default", CreateTextureDefinition(Definition, TextureValue));
        }

        return Textures;
    }

    private static String ResolveTexture(String TextureValue) {
        return ResolvedTextures.computeIfAbsent(TextureValue, Key -> AssetUtilities.GetTexturePath(null, Key + ".png"));
    }

    private static AttachableTextureDefinition CreateTextureDefinition(ResourcePackDefinition Definition, String TextureValue) {
        AttachableTextureDefinition TextureDefinition = new AttachableTextureDefinition();

        TextureDefinition.TexturePath = ResolveTexture(TextureValue);

        if (TextureDefinition.TexturePath == null) {
            JavaUnbound.LOGGER.debug("TexturePath is null");
            return TextureDefinition;
        }

        PackFolders.SetAbsolutePathIdentifier(Definition, "attachables/" + TextureValue + ".png", String.valueOf(TextureDefinition.TexturePath));

        return TextureDefinition;
    }
}