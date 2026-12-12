
package com.java_unbound.shared.loader.assets;

import com.java_unbound.JavaUnbound;
import com.java_unbound.attachables.resolver.AttachableResolver;
import com.java_unbound.fallback.FallbackUtilities;
import com.java_unbound.mods.yacl.ResourcePackSettingsUtilities;
import com.java_unbound.shared.converters.TgaConverter;
import com.java_unbound.shared.definitions.resourcepack.ResourcePackDefinition;
import com.java_unbound.shared.loader.assets.textures.TextureLoader;
import com.java_unbound.shared.loader.geomtries.GeometryLoader;
import com.java_unbound.shared.loader.render_controllers.RenderControllerLoader;
import com.java_unbound.shared.loader.resourcepacks.ResourcePackLoader;
import com.java_unbound.shared.resourcepack.PackFolders;
import com.java_unbound.shared.resourcepack.ResourcePackOrder;
import com.java_unbound.shared.utilities.JsonUtilities;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class AssetUtilities {
    private static final Map<String, Identifier> FallbackTextures = new ConcurrentHashMap<>();
    private static final Map<String, Identifier> ResolvedTextures = new ConcurrentHashMap<>();
    private static final Set<String> MissingTextures = ConcurrentHashMap.newKeySet();

    public record TextureAssetRecord(boolean Bedrock, String AssetPath) {}

    public static void OnAssetsReloaded() {
        JavaUnbound.LOGGER.debug("[AssetUtilities] OnAssetsReloaded");

        ClearTextureCache();
        JsonUtilities.ClearCache();
        ResourcePackOrder.Update();
        AssetLoader.UpdateAssets();

        GeometryLoader.LoadGeometries();
        RenderControllerLoader.LoadRenderControllers();
        AttachableResolver.LoadAttachables();

        Minecraft.getInstance().execute(TextureLoader::LoadTextures);
    }

    public static Identifier GetTextureIdentifier(String JavaAssetPath, String BedrockAssetPath) {
        String CacheKey = JavaAssetPath + "|" + BedrockAssetPath;

        Identifier Cached = ResolvedTextures.get(CacheKey);

        if (Cached != null) {
            return Cached;
        }

        if (MissingTextures.contains(CacheKey)) {
            return null;
        }

        if (!GraphicsReady()) {
            JavaUnbound.LOGGER.debug("[AssetUtilities] Graphics device not ready, skipping lookup for {}", CacheKey);
            return null;
        }

        TextureAssetRecord Record = ResolveTextureAsset(JavaAssetPath, BedrockAssetPath);

        if (Record == null) {
            Identifier Fallback = GetFallbackTexture(BedrockAssetPath);

            if (Fallback == null) {
                MissingTextures.add(CacheKey);
                JavaUnbound.LOGGER.debug("[AssetUtilities] No texture found for {}", CacheKey);
                return null;
            }

            ResolvedTextures.put(CacheKey, Fallback);
            return Fallback;
        }

        Identifier Result = Record.Bedrock() ? RegisterFileTexture(Path.of(Record.AssetPath())) : Identifier.parse(Record.AssetPath());

        if (Result == null) {
            JavaUnbound.LOGGER.error("[AssetUtilities] Failed to register texture for {} ({})", CacheKey, Record);
        } else {
            JavaUnbound.LOGGER.debug("[AssetUtilities] Resolved {} -> {}", CacheKey, Result);
            ResolvedTextures.put(CacheKey, Result);
        }

        return Result;
    }

    private static boolean GraphicsReady() {
        try {
            RenderSystem.getDevice();
        } catch (IllegalStateException Exception) {
            return false;
        }

        Minecraft Client = Minecraft.getInstance();

        return Client != null && Client.getTextureManager() != null;
    }

    public static void ClearTextureCache() {
        JavaUnbound.LOGGER.debug("[AssetUtilities] Clearing texture cache: {} resolved, {} missing, {} fallback", ResolvedTextures.size(), MissingTextures.size(), FallbackTextures.size());

        ReleaseFallbackTextures();
        ResolvedTextures.clear();
        MissingTextures.clear();
    }

    public static boolean MapTexture(String MinecraftPath, String BedrockAssetPath) {
        List<ResourcePackOrder.PackEntry> Packs = ResourcePackOrder.GetResourcepacks();
        int BedrockCount = 0;

        for (ResourcePackOrder.PackEntry PackEntry : Packs) {
            if (PackEntry.IsBedrock()) {
                PackEntry.Definition().Mapper.RemoveIdentifier(MinecraftPath);
                BedrockCount++;
            }
        }

        for (ResourcePackOrder.PackEntry PackEntry : Packs) {
            if (!PackEntry.IsBedrock()) {
                continue;
            }

            Path AssetPath = ResolveBedrockAsset(PackEntry.Id(), BedrockAssetPath);

            if (AssetPath == null) {
                continue;
            }

            int LastSlash = MinecraftPath.lastIndexOf('/');
            int LastDot = MinecraftPath.lastIndexOf('.');

            String TextureName = LastSlash >= 0 && LastDot > LastSlash ? MinecraftPath.substring(LastSlash + 1, LastDot) : MinecraftPath;

            PackFolders.SetIdentifier(PackEntry.Definition(), MinecraftPath, AssetPath.toString());
            JavaUnbound.LOGGER.debug("[AssetUtilities] Mapped {} -> {} from pack {} (definition {})", MinecraftPath, AssetPath, PackEntry.Id(), System.identityHashCode(PackEntry.Definition()));
            return true;
        }

        JavaUnbound.LOGGER.debug("[AssetUtilities] No bedrock pack provides {} ({} bedrock packs checked), vanilla is used", BedrockAssetPath, BedrockCount);
        return false;
    }

    public static TextureAssetRecord ResolveTextureAsset(String JavaAssetPath, String BedrockAssetPath) {
        for (ResourcePackOrder.PackEntry PackEntry : ResourcePackOrder.GetResourcepacks()) {
            if (PackEntry.IsBedrock()) {
                if (BedrockAssetPath != null) {
                    Path AssetPath = ResolveBedrockAsset(PackEntry.Id(), BedrockAssetPath);

                    if (AssetPath != null) {
                        return new TextureAssetRecord(true, AssetPath.toString());
                    }
                }
            } else if (JavaAssetPath != null) {
                Identifier AssetIdentifier = Identifier.withDefaultNamespace(JavaAssetPath);

                if (Minecraft.getInstance().getResourceManager().getResource(AssetIdentifier).isPresent()) {
                    return new TextureAssetRecord(false, AssetIdentifier.toString());
                }
            }
        }

        return null;
    }

    public static Identifier GetFallbackTexture(String BedrockAssetPath) {
        if (BedrockAssetPath == null || !GraphicsReady()) {
            return null;
        }

        return RegisterFallbackTexture(BedrockAssetPath);
    }

    public static Path GetSubpackFolder(ResourcePackDefinition Definition, String FolderPath) {
        String SelectedSubpack = ResourcePackSettingsUtilities.GetSubpackSetting(Definition.Manifest.Header.UUID);

        if (SelectedSubpack == null || SelectedSubpack.isEmpty()) {
            return null;
        }

        Path SubpacksFolder = Definition.Path.resolve("subpacks").normalize();
        Path SubpackFolder = SubpacksFolder.resolve(SelectedSubpack).normalize();

        if (!SubpackFolder.startsWith(SubpacksFolder) || !Files.isDirectory(SubpackFolder)) {
            JavaUnbound.LOGGER.error("Invalid subpack folder: {}", SelectedSubpack);
            return null;
        }

        if (FolderPath == null) {
            return SubpackFolder;
        }

        Path ResolvedPath = SubpackFolder.resolve(FolderPath).normalize();

        if (!ResolvedPath.startsWith(SubpackFolder) || !Files.exists(ResolvedPath)) {
            return null;
        }

        return ResolvedPath;
    }

    public static Path GetBaseFolder(ResourcePackDefinition Definition, String FolderPath) {
        Path BaseFolder = Definition.Path.normalize();

        if (FolderPath == null) {
            return BaseFolder;
        }

        Path ResolvedPath = BaseFolder.resolve(FolderPath).normalize();

        if (!ResolvedPath.startsWith(BaseFolder) || !Files.exists(ResolvedPath)) {
            return null;
        }

        return ResolvedPath;
    }

    private static boolean IsFallback(Identifier Id) {
        return Id.getNamespace().equals(JavaUnbound.MOD_ID) && Id.getPath().startsWith("fallback/");
    }

    private static Identifier RegisterFallbackTexture(String BedrockAssetPath) {
        String Key = BedrockAssetPath.replace('\\', '/').toLowerCase();

        Identifier Existing = FallbackTextures.get(Key);

        if (Existing != null) {
            return Existing;
        }

        BufferedImage Image = FallbackUtilities.GetFallbackImage(Key);

        if (Image == null) {
            return null;
        }

        try {
            Identifier Id = Identifier.fromNamespaceAndPath(JavaUnbound.MOD_ID, "fallback/" + SanitizePath(Key));

            RegisterImage(Id, Image);
            FallbackTextures.put(Key, Id);
            return Id;
        } catch (Exception Exception) {
            JavaUnbound.LOGGER.error("[AssetUtilities] Failed to register fallback texture: " + Key, Exception);
            return null;
        }
    }

    private static Identifier RegisterFileTexture(Path File) {
        String Key = "file/" + File.toString().replace('\\', '/').toLowerCase();

        Identifier Existing = FallbackTextures.get(Key);

        if (Existing != null) {
            return Existing;
        }

        try {
            BufferedImage Image = ImageIO.read(File.toFile());

            if (Image == null) {
                Image = TgaConverter.DecodeTga(Files.readAllBytes(File));
            }

            if (Image == null) {
                return null;
            }

            Identifier Id = Identifier.fromNamespaceAndPath(JavaUnbound.MOD_ID, "pack/" + Integer.toHexString(Key.hashCode()) + "_" + SanitizePath(File.getFileName().toString()));

            RegisterImage(Id, Image);
            FallbackTextures.put(Key, Id);
            return Id;
        } catch (Exception Exception) {
            JavaUnbound.LOGGER.error("[AssetUtilities] Failed to register pack texture: " + File, Exception);
            return null;
        }
    }

    private static void RegisterImage(Identifier Id, BufferedImage Image) throws Exception {
        ByteArrayOutputStream Bytes = new ByteArrayOutputStream();

        ImageIO.write(Image, "png", Bytes);

        NativeImage Native = NativeImage.read(new ByteArrayInputStream(Bytes.toByteArray()));

        Minecraft.getInstance().getTextureManager().register(Id, new DynamicTexture(() -> "JavaUnbound texture " + Id, Native));
    }

    public static String GetTexturePath(String JavaAssetPath, String BedrockAssetPath) {
        TextureAssetRecord Record = ResolveTextureAsset(JavaAssetPath, BedrockAssetPath);

        if (Record == null || !Record.Bedrock()) {
            return null;
        }

        return Path.of(Record.AssetPath()).toAbsolutePath().toString();
    }

    private static void ReleaseFallbackTextures() {
        if (FallbackTextures.isEmpty()) {
            return;
        }

        if (!GraphicsReady()) {
            JavaUnbound.LOGGER.warn("[AssetUtilities] Cannot release textures before graphics initialization");
            return;
        }

        TextureManager TextureManager = Minecraft.getInstance().getTextureManager();

        for (Identifier Id : FallbackTextures.values()) {
            TextureManager.release(Id);
        }

        FallbackTextures.clear();
    }

    private static String SanitizePath(String Value) {
        return Value.toLowerCase().replaceAll("[^a-z0-9/._-]", "_");
    }

    private static Path ResolveBedrockAsset(String PackId, String BedrockAssetPath) {
        ResourcePackDefinition PackDefinition = ResourcePackLoader.GetPack(PackId);

        if (PackDefinition == null) {
            JavaUnbound.LOGGER.error("[AssetUtilities] No pack found for: " + PackId);
            return null;
        }

        Path ResourcePacksDirectory = PackFolders.GetResourcePacksFolder();

        if (ResourcePacksDirectory == null || !ResourcePacksDirectory.toFile().exists()) {
            JavaUnbound.LOGGER.error("[AssetUtilities] Resource packs folder does not exist");
            return null;
        }

        Path BedrockPackDirectory = ResourcePacksDirectory.resolve(PackDefinition.FolderName).normalize();

        if (!BedrockPackDirectory.toFile().exists()) {
            JavaUnbound.LOGGER.error("[AssetUtilities] Bedrock asset pack does not exist: " + BedrockPackDirectory);
            return null;
        }

        return ResolveBedrockAssetPath(PackId, BedrockPackDirectory, BedrockAssetPath);
    }

    private static Path ResolveBedrockAssetPath(String PackId, Path BedrockPackDirectory, String BedrockAssetPath) {
        String SelectedSubpack = ResourcePackSettingsUtilities.GetSubpackSetting(PackId);

        if (SelectedSubpack != null && !SelectedSubpack.isEmpty()) {
            Path SubpackDirectory = BedrockPackDirectory.resolve("subpacks").resolve(SelectedSubpack);
            Path SubpackAsset = ResolveInside(SubpackDirectory, BedrockAssetPath);

            if (SubpackAsset != null) {
                return SubpackAsset;
            }
        }

        Path RootAsset = ResolveInside(BedrockPackDirectory, BedrockAssetPath);

        if (RootAsset != null) {
            return RootAsset;
        }

        JavaUnbound.LOGGER.debug("Bedrock asset not found in pack " + PackId + ": " + BedrockAssetPath);
        return null;
    }

    private static Path ResolveInside(Path Directory, String RelativePath) {
        Path Base = Directory.normalize();
        Path Resolved = Base.resolve(RelativePath).normalize();

        if (!Resolved.startsWith(Base) || !Resolved.toFile().exists()) {
            return null;
        }

        return Resolved;
    }
}
