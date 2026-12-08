
package com.java_unbound.shared.loader.assets.textures;

import com.java_unbound.JavaUnbound;
import com.java_unbound.shared.loader.assets.textures.screens.main_screen.PanoramaLoader;
import com.java_unbound.shared.loader.assets.textures.screens.main_screen.TitleLoader;
import com.java_unbound.shared.loader.assets.textures.terrain.TerrainLoader;
import com.java_unbound.shared.loader.assets.textures.ui.ButtonLoader;
import net.minecraft.client.Minecraft;

public class TextureLoader {
    public static void LoadTextures() {
        JavaUnbound.LOGGER.debug("[TextureUpdater] Loading main screen textures");

        try {
            PanoramaLoader.LoadPanoramaTextures();
            TitleLoader.LoadTitleTexture();
            ButtonLoader.LoadButtonTextures();
            TerrainLoader.LoadTerrainTextures();
        } catch (Exception Exception) {
            JavaUnbound.LOGGER.error("[TextureUpdater] Failed to load textures", Exception);
        }
    }

    public static void LoadTexturesAndReload() {
        Minecraft Client = Minecraft.getInstance();

        JavaUnbound.LOGGER.debug("[TextureUpdater] Queued textures load and reload");

        Client.execute(() -> {
            LoadTextures();

            JavaUnbound.LOGGER.debug("[TextureUpdater] Reloading resource packs");
            Client.reloadResourcePacks();
        });
    }
}
