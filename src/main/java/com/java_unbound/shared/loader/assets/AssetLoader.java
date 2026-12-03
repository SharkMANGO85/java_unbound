package com.java_unbound.shared.loader.assets;

import com.java_unbound.shared.loader.assets.types.UIAssetUpdater;

public class AssetLoader {
    public static void UpdateAssets() {
        AssetUtilities.ClearTextureCache();

        UIAssetUpdater.UpdateUIResources();
    }
}
