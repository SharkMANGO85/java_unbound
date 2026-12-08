package com.java_unbound.shared.loader.assets.textures.ui;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.java_unbound.JavaUnbound;
import com.java_unbound.mods.yacl.ResourcePackSettingsUtilities;
import com.java_unbound.shared.converters.TgaConverter;
import com.java_unbound.shared.definitions.resourcepack.ResourcePackDefinition;
import com.java_unbound.shared.resourcepack.ResourcePackOrder;
import com.java_unbound.shared.loader.assets.AssetUtilities;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;

public class ButtonLoader {
    private static final String BedrockPath = "textures/ui/";
    private static final String JavaPath = "textures/gui/sprites/widget/";

    private static final String[][] Textures = {{"background_panel", "button"}, {"button_borderless_lighthover", "button_highlighted"}, {"button_borderless_lightpressed", "button_pressed"}, {"button_borderless_dark", "button_dark"}, {"button_borderless_darkhover", "button_dark_highlighted"}, {"button_borderless_darkpressed", "button_dark_pressed"}};

    public static void LoadButtonTextures() {
        int Mapped = 0;

        for (String[] Texture : Textures) {
            String Source = BedrockPath + Texture[0] + ".png";
            String Destination = JavaPath + Texture[1] + ".png";

            if (!AssetUtilities.MapTexture(Destination, Source)) {
                continue;
            }

            boolean Registered = LoadNineSliceMetadata(Destination, Texture[0]);

            if (!Registered && "background_panel".equals(Texture[0])) {
                AutoNineSlice(Destination, Source);
            }

            Mapped++;
        }

        JavaUnbound.LOGGER.debug("[ButtonTextureLoader] Mapped {} textures", Mapped);
    }

    private static void AutoNineSlice(String JavaTexturePath, String BedrockSource) {
        String FilePath = AssetUtilities.GetTexturePath(null, BedrockSource);

        if (FilePath == null) {
            JavaUnbound.LOGGER.warn("[ButtonTextureLoader] No file found to auto-detect nine-slice for {}", BedrockSource);
            return;
        }

        try {
            Path File = Path.of(FilePath);
            BufferedImage Image = ImageIO.read(File.toFile());

            if (Image == null) {
                Image = TgaConverter.DecodeTga(Files.readAllBytes(File));
            }

            if (Image == null) {
                JavaUnbound.LOGGER.warn("[ButtonTextureLoader] Could not decode {}", File);
                return;
            }

            int Width = Image.getWidth();
            int Height = Image.getHeight();
            int[] Borders = DetectBorders(Image);

            RegisterNineSlice(JavaTexturePath, Width, Height, Borders[0], Borders[1], Borders[2], Borders[3]);

            JavaUnbound.LOGGER.debug("[ButtonTextureLoader] Auto nine-slice for {}: {}x{}, borders L{} T{} R{} B{}", BedrockSource, Width, Height, Borders[0], Borders[1], Borders[2], Borders[3]);
        } catch (Exception Exception) {
            JavaUnbound.LOGGER.warn("[ButtonTextureLoader] Auto nine-slice failed for {}", BedrockSource, Exception);
        }
    }

    private static int[] DetectBorders(BufferedImage Image) {
        int Width = Image.getWidth();
        int Height = Image.getHeight();
        int MidX = Width / 2;
        int MidY = Height / 2;
        int Fill = Image.getRGB(MidX, MidY);
        int MaxX = Math.max(1, (Width - 1) / 2);
        int MaxY = Math.max(1, (Height - 1) / 2);
        int Left = ScanBorder(Image, 0, MidY, 1, 0, Fill, MaxX);
        int Right = ScanBorder(Image, Width - 1, MidY, -1, 0, Fill, MaxX);
        int Top = ScanBorder(Image, MidX, 0, 0, 1, Fill, MaxY);
        int Bottom = ScanBorder(Image, MidX, Height - 1, 0, -1, Fill, MaxY);

        return new int[]{Left, Top, Right, Bottom};
    }

    private static int ScanBorder(BufferedImage Image, int StartX, int StartY, int StepX, int StepY, int Fill, int Max) {
        int Border = 0;

        while (Border < Max && Image.getRGB(StartX + StepX * Border, StartY + StepY * Border) != Fill) {
            Border++;
        }

        return Math.max(1, Border);
    }

    private static void RegisterNineSlice(String TexturePath, int Width, int Height, int Border) {
        RegisterNineSlice(TexturePath, Width, Height, Border, Border, Border, Border);
    }

    private static void RegisterNineSlice(String TexturePath, int Width, int Height, int Left, int Top, int Right, int Bottom) {
        if (Width <= 0 || Height <= 0 || Left <= 0 || Top <= 0 || Right <= 0 || Bottom <= 0 || Left + Right > Width || Top + Bottom > Height) {
            JavaUnbound.LOGGER.warn("[ButtonTextureLoader] Invalid nine-slice dimensions for {}", TexturePath);
            return;
        }

        JsonObject Scaling = new JsonObject();
        Scaling.addProperty("type", "nine_slice");
        Scaling.addProperty("width", Width);
        Scaling.addProperty("height", Height);

        if (Left == Top && Top == Right && Right == Bottom) {
            Scaling.addProperty("border", Left);
        } else {
            JsonObject Border = new JsonObject();

            Border.addProperty("left", Left);
            Border.addProperty("top", Top);
            Border.addProperty("right", Right);
            Border.addProperty("bottom", Bottom);
            Scaling.add("border", Border);
        }

        JsonObject Gui = new JsonObject();
        Gui.add("scaling", Scaling);

        JsonObject Metadata = new JsonObject();
        Metadata.add("gui", Gui);

        for (ResourcePackOrder.PackEntry PackEntry : ResourcePackOrder.GetResourcepacks()) {
            ResourcePackDefinition Definition = PackEntry.Definition();

            if (Definition == null || !Definition.Mapper.HasIdentifier(TexturePath)) {
                continue;
            }

            Definition.Virtual.Set(TexturePath + ".mcmeta", Metadata.toString());

            JavaUnbound.LOGGER.debug("[ButtonTextureLoader] Registered nine-slice metadata for {}", TexturePath);
            return;
        }
    }

    private static boolean LoadNineSliceMetadata(String JavaTexturePath, String TextureName) {
        for (ResourcePackOrder.PackEntry PackEntry : ResourcePackOrder.GetResourcepacks()) {
            ResourcePackDefinition Definition = PackEntry.Definition();

            if (Definition == null || !Definition.Mapper.HasIdentifier(JavaTexturePath)) {
                continue;
            }

            Path JsonPath = ResolveJson(Definition.Path, PackEntry.Id(), TextureName);

            if (JsonPath == null) {
                return false;
            }

            try {
                JsonObject Json = JsonParser.parseString(Files.readString(JsonPath)).getAsJsonObject();

                if (!Json.has("nineslice_size") || !Json.has("base_size")) {
                    return false;
                }

                int Border = Json.get("nineslice_size").getAsInt();
                JsonArray BaseSize = Json.getAsJsonArray("base_size");

                if (BaseSize == null || BaseSize.size() < 2) {
                    return false;
                }

                int Width = BaseSize.get(0).getAsInt();
                int Height = BaseSize.get(1).getAsInt();

                if (Width <= 0 || Height <= 0 || Border <= 0 || Border * 2 > Width || Border * 2 > Height) {
                    JavaUnbound.LOGGER.warn("[ButtonTextureLoader] Invalid nine-slice dimensions for {}", TextureName);
                    return false;
                }

                RegisterNineSlice(JavaTexturePath, Width, Height, Border);

                JavaUnbound.LOGGER.debug("[ButtonTextureLoader] Registered nine-slice metadata for {} from pack {}", TextureName, PackEntry.Id());
                return true;
            } catch (Exception Exception) {
                JavaUnbound.LOGGER.warn("[ButtonTextureLoader] Failed to parse nine-slice metadata for {}", TextureName, Exception);
                return false;
            }
        }

        return false;
    }

    private static Path ResolveJson(Path PackDirectory, String PackId, String TextureName) {
        String JsonResource = BedrockPath + TextureName + ".json";
        String SelectedSubpack = ResourcePackSettingsUtilities.GetSubpackSetting(PackId);

        if (SelectedSubpack != null && !SelectedSubpack.isEmpty()) {
            Path Subpack = PackDirectory.resolve("subpacks").resolve(SelectedSubpack).normalize();
            Path Json = ResolveInside(Subpack, JsonResource);

            if (Json != null) {
                return Json;
            }
        }

        return ResolveInside(PackDirectory, JsonResource);
    }

    private static Path ResolveInside(Path Directory, String RelativePath) {
        Path Base = Directory.normalize();
        Path Resolved = Base.resolve(RelativePath).normalize();

        return Resolved.startsWith(Base) && Files.isRegularFile(Resolved) ? Resolved : null;
    }
}