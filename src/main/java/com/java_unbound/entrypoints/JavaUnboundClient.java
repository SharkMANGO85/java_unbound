package com.java_unbound.entrypoints;

import com.java_unbound.JavaUnbound;
import com.java_unbound.mods.yacl.ResourcePackSettingsManager;
import com.java_unbound.shared.converters.TgaConverter;
import com.java_unbound.shared.loader.geomtries.GeometryLoader;
import com.java_unbound.shared.loader.render_controllers.RenderControllerLoader;
import com.java_unbound.shared.loader.resourcepacks.ResourcePackLoader;
import com.java_unbound.shared.resourcepack.PackFolders;
import com.java_unbound.shared.loader.assets.AssetLoader;
import com.java_unbound.shared.loader.assets.AssetUtilities;
import com.java_unbound.shared.loader.assets.textures.TextureLoader;
import com.java_unbound.shared.systems.cache.CacheSaver;
import com.java_unbound.shared.systems.molang.MolangParser;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;

public class JavaUnboundClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        JavaUnbound.LOGGER.error("=========================JAVA UNBOUNDED CLIENT==============================");

        PackFolders.DeleteDebugFolder();

        AssetUtilities.ClearTextureCache();
        AssetLoader.UpdateAssets();

        TgaConverter.ConvertAll(PackFolders.GetResourcePacksFolder());
        ResourcePackLoader.Refresh();
        ResourcePackSettingsManager.LoadSettings();

        GeometryLoader.LoadGeometries();
        RenderControllerLoader.LoadRenderControllers();

        CacheSaver.LoadCache();

        ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloadListener(Identifier.fromNamespaceAndPath("java_unbound", "pack_order"), (ResourceManagerReloadListener) Manager -> {
            AssetUtilities.OnAssetsReloaded();
        });

        String Expression1 = "v.d = 1";
        String Expression2 = "v==1";
        String Expression3 = "Array.ncyhyp[Math.min(q.variant,30)]";
        String Expression4 = "dwwdwdwdwdwdw";

        JavaUnbound.LOGGER.error("MOLANG: {}, -> Type: {}", Expression1, MolangParser.ClassifyExpression(Expression1).GetType());
        JavaUnbound.LOGGER.error("MOLANG: {}, -> Type: {}", Expression2, MolangParser.ClassifyExpression(Expression2).GetType());
        JavaUnbound.LOGGER.error("MOLANG: {}, -> Type: {}", Expression3, MolangParser.ClassifyExpression(Expression3).GetType());
        JavaUnbound.LOGGER.error("MOLANG: {}, -> Type: {}", Expression4, MolangParser.ClassifyExpression(Expression4).GetType());

        JavaUnbound.LOGGER.error("=========================JAVA UNBOUNDED CLIENT==============================");
    }
}