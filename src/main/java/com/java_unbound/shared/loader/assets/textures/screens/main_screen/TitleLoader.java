package com.java_unbound.shared.loader.assets.textures.screens.main_screen;

import com.java_unbound.JavaUnbound;
import com.java_unbound.shared.loader.assets.AssetUtilities;

public class TitleLoader {
    public static void LoadTitleTexture() {
        boolean Result = AssetUtilities.MapTexture("textures/gui/title/minecraft.png", "textures/ui/title.png");

        JavaUnbound.LOGGER.debug("[TitleLoader] Title texture mapped from bedrock pack: {}", Result);
    }
}