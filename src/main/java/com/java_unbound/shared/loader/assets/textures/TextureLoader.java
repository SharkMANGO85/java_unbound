
package com.java_unbound.shared.loader.assets.textures;

import com.java_unbound.JavaUnbound;
import com.java_unbound.attachables.resolver.AttachableResolver;
import com.java_unbound.shared.loader.assets.textures.screens.main_screen.PanoramaLoader;
import com.java_unbound.shared.loader.assets.textures.screens.main_screen.TitleLoader;
import com.java_unbound.shared.loader.assets.textures.ui.ButtonLoader;
import com.java_unbound.shared.loader.geomtries.GeometryLoader;
import com.java_unbound.shared.resourcepack.ResourcePackOrder;
import net.minecraft.client.Minecraft;

public class TextureLoader {
    private static boolean LoadingTextures = false;

    public static void LoadTextures() {
        Minecraft Client = Minecraft.getInstance();

        if (Client == null || LoadingTextures) {
            return;
        }

        LoadingTextures = true;

        JavaUnbound.LOGGER.debug("[TextureLoader] Loading textures");

        try {
            PanoramaLoader.LoadPanoramaTextures();
            TitleLoader.LoadTitleTexture();
            ButtonLoader.LoadButtonTextures();

            JavaUnbound.LOGGER.debug("[TextureLoader] Texture loading completed");
        } catch (Exception Exception) {
            JavaUnbound.LOGGER.error("[TextureLoader] Failed to load textures", Exception);
        } finally {
            LoadingTextures = false;
        }
    }

    public static void LoadTexturesAndReload() {
        Minecraft Client = Minecraft.getInstance();

        JavaUnbound.LOGGER.debug("[TextureLoader] Queuing resource pack reload");

        Client.execute(() -> Client.reloadResourcePacks().thenRun(() -> Client.execute(TextureLoader::LoadTextures)));
    }
}
