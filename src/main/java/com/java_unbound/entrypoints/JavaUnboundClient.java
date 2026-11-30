package com.java_unbound.entrypoints;

import com.java_unbound.JavaUnbound;
import com.java_unbound.attachables.resolver.AttachableResolver;
import com.java_unbound.mods.yacl.ResourcePackSettingsManager;
import com.java_unbound.shared.converters.TgaConverter;
import com.java_unbound.shared.loader.geomtries.GeometryLoader;
import com.java_unbound.shared.loader.render_controllers.RenderControllerLoader;
import com.java_unbound.shared.loader.resourcepacks.ResourcePackLoader;
import com.java_unbound.shared.resourcepack.PackFolders;
import com.java_unbound.shared.resources.ResourceUpdater;
import com.java_unbound.shared.resources.ResourceUtilities;
import com.java_unbound.shared.resources.textures.TextureUpdater;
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

        ResourceUtilities.ClearTextureCache();
        ResourceUpdater.UpdateResources();
        TextureUpdater.LoadTextures();

        TgaConverter.ConvertAll(PackFolders.GetResourcePacksFolder());
        ResourcePackLoader.Refresh();
        ResourcePackSettingsManager.LoadSettings();

        ClientLifecycleEvents.CLIENT_STARTED.register(Client -> {
            GeometryLoader.LoadGeometries();
            RenderControllerLoader.LoadRenderControllers();

            AttachableResolver.LoadAttachables();
        });

        ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloadListener(Identifier.fromNamespaceAndPath("java_unbound", "pack_order"), (ResourceManagerReloadListener) Manager -> ResourceUtilities.OnResourcesReloaded());

        JavaUnbound.LOGGER.error("=========================JAVA UNBOUNDED CLIENT==============================");
    }
}