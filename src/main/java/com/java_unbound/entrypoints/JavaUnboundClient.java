package com.java_unbound.entrypoints;

import com.java_unbound.attachables.resolver.AttachableResolver;
import com.java_unbound.mods.yacl.ResourcePackSettingsManager;
import com.java_unbound.shared.converters.TgaConverter;
import com.java_unbound.shared.loader.resourcepacks.ResourcePackLoader;
import com.java_unbound.shared.resourcepack.PackFolders;
import com.java_unbound.shared.resources.ResourceUpdater;
import com.java_unbound.shared.resources.ResourceUtilities;
import com.java_unbound.shared.resources.textures.TextureUpdater;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;

public class JavaUnboundClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ResourceUtilities.ClearTextureCache();
        ResourceUpdater.UpdateResources();
        TextureUpdater.LoadTextures();

        TgaConverter.ConvertAll(PackFolders.GetResourcePacksFolder());
        ResourcePackLoader.Refresh();
        ResourcePackSettingsManager.LoadSettings();
        AttachableResolver.PreloadAttachables();

        ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloadListener(Identifier.fromNamespaceAndPath("java_unbound", "pack_order"), (ResourceManagerReloadListener) Manager -> ResourceUtilities.OnResourcesReloaded());
    }
}