package com.java_unbound.shared.loader.assets.textures.terrain.types.files;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.java_unbound.JavaUnbound;
import com.java_unbound.shared.definitions.resourcepack.ResourcePackDefinition;
import com.java_unbound.shared.definitions.textures.files.blocks.BlockFileDefinition;
import com.java_unbound.shared.definitions.textures.files.terrain_texture.TerrainTextureFileDefinition;
import com.java_unbound.shared.definitions.textures.files.terrain_texture.TerrainTextureLayerDefinition;
import com.java_unbound.shared.definitions.textures.files.terrain_texture.TerrainTextureVariantDefinition;
import com.java_unbound.shared.loader.assets.AssetUtilities;
import com.java_unbound.shared.loader.assets.textures.terrain.TerrainLoader;
import com.java_unbound.shared.loader.assets.textures.terrain.types.registries.CarriedTextureRegistry;
import com.java_unbound.shared.loader.assets.textures.terrain.types.registries.TextureRegistry;
import com.java_unbound.shared.utilities.JsonUtilities;

import java.nio.file.Path;
import java.util.*;

public class BlockFileLoader {
    private static final Map<String, String> BedrockToJavaItems = Map.of("web", "cobweb", "deadbush", "dead_bush", "golden_rail", "powered_rail", "waterlily", "lily_pad", "frog_spawn", "frogspawn");
    private static final String[] CubeFaces = {"down", "up", "north", "south", "east", "west"};
    private static final HashMap<String, BlockFileDefinition> LoadedBlockFiles = new HashMap<>();

    public record TextureRecord(String TexturePath, String TextureResource, TerrainTextureVariantDefinition Variant) {}

    public static void LoadBlockFile(Path SubpackBlocksFile, Path BaseBlocksFile) {
        if (SubpackBlocksFile != null) {
            ReadBlocksFile(SubpackBlocksFile);
        }

        if (BaseBlocksFile != null) {
            ReadBlocksFile(BaseBlocksFile);
        }
    }

    public static void ResolveBlockFiles(ResourcePackDefinition ResourcePackDefinition) {
        for (Map.Entry<String, BlockFileDefinition> Entry : LoadedBlockFiles.entrySet()) {
            BlockFileDefinition Definition = Entry.getValue();

            if (Definition == null) {
                JavaUnbound.LOGGER.error("Block file loading failed for BlockFileIdentifier {}", Entry.getKey());
                continue;
            }

            ResolveCarriedTextures(ResourcePackDefinition, Definition);
            ResolveTextures(ResourcePackDefinition, Definition);
        }
    }

    private static void ResolveCarriedTextures(ResourcePackDefinition ResourcePackDefinition, BlockFileDefinition Definition) {
        if (Definition.CarriedTextures == null || Definition.CarriedTextures.isEmpty()) {
            return;
        }

        String BlockName = Definition.Identifier.replaceFirst("^minecraft:", "");
        String ItemName = BedrockToJavaItems.getOrDefault(BlockName, BlockName);

        if (ItemName.contains("leaves")) {
            return;
        }

        if (Definition.CarriedTextures.containsKey("default")) {
            List<TextureRecord> Textures = FindTexture(Definition.CarriedTextures.get("default"));
            TextureRecord Texture = Textures.isEmpty() ? null : Textures.getFirst();

            if (Texture != null) {
                CarriedTextureRegistry.CreateCarriedRegistry(ResourcePackDefinition, ItemName, Texture);
            }

            return;
        }

        Map<String, TextureRecord> Faces = new HashMap<>();

        for (String Face : CubeFaces) {
            TerrainTextureFileDefinition FaceDefinition = Definition.CarriedTextures.get(Face);

            if (FaceDefinition == null && !Face.equals("up") && !Face.equals("down")) {
                FaceDefinition = Definition.CarriedTextures.get("side");
            }

            List<TextureRecord> Textures = FindTexture(FaceDefinition);
            TextureRecord Texture = Textures.isEmpty() ? null : Textures.getFirst();

            if (Texture == null) {
                JavaUnbound.LOGGER.warn("Missing carried texture for {} face {}", BlockName, Face);
                return;
            }

            Faces.put(Face, Texture);
        }

        CarriedTextureRegistry.CreateCarriedCubeRegistry(ResourcePackDefinition, ItemName, Faces);
    }

    private static void ResolveTextures(ResourcePackDefinition ResourcePackDefinition, BlockFileDefinition Definition) {
        if (Definition.Textures == null || Definition.Textures.isEmpty()) {
            return;
        }

        String BlockName = Definition.Identifier.replaceFirst("^minecraft:", "");
        String ItemName = BedrockToJavaItems.getOrDefault(BlockName, BlockName);

        if (ItemName.contains("leaves")) {
            return;
        }

        String SlabName = GetDoubleSlabJavaName(BlockName);

        if (SlabName != null) {
            Map<String, TextureRecord> Selected = new HashMap<>();

            if (Definition.Textures.containsKey("default")) {
                List<TextureRecord> Textures = FindTexture(Definition.Textures.get("default"));

                if (Textures.isEmpty()) {
                    return;
                }

                for (String Face : CubeFaces) {
                    Selected.put(Face, Textures.getFirst());
                }
            } else {
                for (String Face : CubeFaces) {
                    TerrainTextureFileDefinition FaceDefinition = Definition.Textures.get(Face);

                    if (FaceDefinition == null && !Face.equals("up") && !Face.equals("down")) {
                        FaceDefinition = Definition.Textures.get("side");
                    }

                    List<TextureRecord> Textures = FindTexture(FaceDefinition);

                    if (Textures.isEmpty()) {
                        JavaUnbound.LOGGER.warn("Missing texture for {} face {}", BlockName, Face);
                        return;
                    }

                    Selected.put(Face, Textures.getFirst());
                }
            }

            if (!TextureRegistry.CreateDoubleSlabRegistry(ResourcePackDefinition, SlabName, Selected)) {
                JavaUnbound.LOGGER.warn("No vanilla slab blockstate for {}, skipping double slab {}", SlabName, BlockName);
            }

            return;
        }

        Map<String, Boolean> Isotropic = Definition.Isotropic == null ? Map.of() : Definition.Isotropic;
        boolean UseVanillaModel = !TextureRegistry.HasGeneratedShape(Definition.BlockShape);

        if (Definition.Textures.containsKey("default")) {
            List<TextureRecord> Textures = FindTexture(Definition.Textures.get("default"));

            if (Textures.isEmpty()) {
                return;
            }

            if (UseVanillaModel && TextureRegistry.CreateVanillaOverrideRegistry(ResourcePackDefinition, ItemName, Map.of("default", Textures.getFirst()))) {
                return;
            }

            TextureRegistry.CreateTextureRegistry(ResourcePackDefinition, ItemName, Textures, Definition.BlockShape, Isotropic.containsValue(true));
            return;
        }

        Map<String, List<TextureRecord>> Faces = new LinkedHashMap<>();

        for (String Face : CubeFaces) {
            TerrainTextureFileDefinition FaceDefinition = Definition.Textures.get(Face);

            if (FaceDefinition == null && !Face.equals("up") && !Face.equals("down")) {
                FaceDefinition = Definition.Textures.get("side");
            }

            List<TextureRecord> Textures = FindTexture(FaceDefinition);

            if (Textures.isEmpty()) {
                JavaUnbound.LOGGER.warn("Missing texture for {} face {}", BlockName, Face);
                return;
            }

            Faces.put(Face, Textures);
        }

        if (UseVanillaModel) {
            Map<String, TextureRecord> Selected = new HashMap<>();

            for (Map.Entry<String, List<TextureRecord>> Face : Faces.entrySet()) {
                Selected.put(Face.getKey(), Face.getValue().getFirst());
            }

            if (TextureRegistry.CreateVanillaOverrideRegistry(ResourcePackDefinition, ItemName, Selected)) {
                return;
            }
        }

        TextureRegistry.CreateTextureCubeRegistry(ResourcePackDefinition, ItemName, Faces, ShouldRotateCube(Isotropic, Faces));
    }

    private static String GetDoubleSlabJavaName(String Name) {
        if (Name.equals("double_stone_slab")) {
            return "smooth_stone_slab";
        }

        if (Name.contains("double_cut_copper_slab")) {
            return Name.replace("double_cut_copper_slab", "cut_copper_slab");
        }

        if (Name.endsWith("_double_slab")) {
            return Name.substring(0, Name.length() - "_double_slab".length()) + "_slab";
        }

        return null;
    }

    private static boolean ShouldRotateCube(Map<String, Boolean> Isotropic, Map<String, List<TextureRecord>> Faces) {
        if (Boolean.TRUE.equals(Isotropic.get("default"))) {
            return true;
        }

        if (!Boolean.TRUE.equals(Isotropic.get("up")) || !Boolean.TRUE.equals(Isotropic.get("down"))) {
            return false;
        }

        String Side = Faces.get("north").getFirst().TexturePath();

        return Faces.get("south").getFirst().TexturePath().equals(Side) && Faces.get("east").getFirst().TexturePath().equals(Side) && Faces.get("west").getFirst().TexturePath().equals(Side);
    }

    private static List<TextureRecord> FindTexture(TerrainTextureFileDefinition TextureDefinition) {
        return FindTexture(TextureDefinition, 0);
    }

    private static List<TextureRecord> FindTexture(TerrainTextureFileDefinition TextureDefinition, int LayerIndex) {
        List<TextureRecord> Textures = new ArrayList<>();

        if (TextureDefinition == null || TextureDefinition.Layers == null || TextureDefinition.Layers.isEmpty()) {
            return Textures;
        }

        TerrainTextureLayerDefinition Layer = TextureDefinition.Layers.size() > LayerIndex ? TextureDefinition.Layers.get(LayerIndex) : TextureDefinition.Layers.getFirst();

        if (Layer == null || Layer.Variations == null) {
            return Textures;
        }

        for (TerrainTextureVariantDefinition Variant : Layer.Variations) {
            if (Variant == null || Variant.Path == null) {
                continue;
            }

            String Resource = AssetUtilities.GetTexturePath(null, Variant.Path + ".png");

            if (Resource != null) {
                Textures.add(new TextureRecord(Variant.Path, Resource, Variant));
            }
        }

        return Textures;
    }

    private static void ReadBlocksFile(Path BlocksFile) {
        JsonObject BlocksObject = JsonUtilities.GetObject(null, BlocksFile);

        if (BlocksObject == null) {
            JavaUnbound.LOGGER.error("BlocksObject is null for {}", BlocksFile);
            return;
        }

        for (Map.Entry<String, JsonElement> Entry : BlocksObject.entrySet()) {
            String BlockKey = Entry.getKey();
            JsonElement BlockElement = Entry.getValue();

            if (BlockKey.equals("format_version")) {
                continue;
            }

            if (!BlockElement.isJsonObject()) {
                JavaUnbound.LOGGER.error("BlockObject is not a JSON object for {}", BlockKey);
                continue;
            }

            JsonObject BlockObject = BlockElement.getAsJsonObject();
            BlockFileDefinition Definition = new BlockFileDefinition();

            Definition.Identifier = BlockKey;
            Definition.CarriedTextures = GetBlockFileDefinitionTextures(BlockObject, BlockKey, "carried_textures");
            Definition.Textures = GetBlockFileDefinitionTextures(BlockObject, BlockKey, "textures");
            Definition.Isotropic = GetBlockFileDefinitionIsotropic(BlockObject);
            Definition.BlockShape = GetBlockFileDefinitionBlockShape(BlockObject);

            LoadedBlockFiles.putIfAbsent(BlockKey, Definition);
        }
    }

    private static HashMap<String, TerrainTextureFileDefinition> GetBlockFileDefinitionTextures(JsonObject BlockObject, String BlockKey, String Property) {
        HashMap<String, TerrainTextureFileDefinition> Textures = new HashMap<>();
        JsonElement Element = BlockObject.get(Property);

        if (Element == null || Element.isJsonNull()) {
            return Textures;
        }

        if (Element.isJsonObject()) {
            for (Map.Entry<String, JsonElement> Entry : Element.getAsJsonObject().entrySet()) {
                String Face = Entry.getKey();

                Textures.put(Face, ResolveTerrainTexture(Entry.getValue(), BlockKey, Property, Face));
            }
        } else if (Element.isJsonPrimitive() && Element.getAsJsonPrimitive().isString()) {
            Textures.put("default", ResolveTerrainTexture(Element, BlockKey, Property, "default"));
        }

        return Textures;
    }

    private static TerrainTextureFileDefinition ResolveTerrainTexture(JsonElement Element, String BlockKey, String Property, String Face) {
        if (Element == null || !Element.isJsonPrimitive() || !Element.getAsJsonPrimitive().isString()) {
            return null;
        }

        String Identifier = Element.getAsString();
        TerrainTextureFileDefinition Definition = TerrainLoader.LoadedTerrainTextureDefinitions.get(Identifier);

        if (Definition == null) {
            TerrainTextureVariantDefinition VariantDefinition = new TerrainTextureVariantDefinition();

            VariantDefinition.Path = "textures/blocks/" + Identifier;

            TerrainTextureLayerDefinition LayerDefinition = new TerrainTextureLayerDefinition();

            LayerDefinition.Variations.add(VariantDefinition);

            Definition = new TerrainTextureFileDefinition();

            Definition.Identifier = Identifier;
            Definition.Layers = new ArrayList<>();
            Definition.Layers.add(LayerDefinition);
        }

        return Definition;
    }

    private static HashMap<String, Boolean> GetBlockFileDefinitionIsotropic(JsonObject BlockObject) {
        HashMap<String, Boolean> Isotropics = new HashMap<>();
        JsonElement Element = BlockObject.get("isotropic");

        if (Element == null || Element.isJsonNull()) {
            return Isotropics;
        }

        if (Element.isJsonObject()) {
            for (Map.Entry<String, JsonElement> Entry : Element.getAsJsonObject().entrySet()) {
                if (Entry.getValue().isJsonPrimitive() && Entry.getValue().getAsJsonPrimitive().isBoolean()) {
                    Isotropics.put(Entry.getKey(), Entry.getValue().getAsBoolean());
                }
            }
        } else if (Element.isJsonPrimitive() && Element.getAsJsonPrimitive().isBoolean()) {
            Isotropics.put("default", Element.getAsBoolean());
        }

        return Isotropics;
    }

    private static String GetBlockFileDefinitionBlockShape(JsonObject BlockObject) {
        JsonElement Element = BlockObject.get("block_shape");

        if (Element == null || Element.isJsonNull() || !Element.isJsonPrimitive()) {
            return null;
        }

        return Element.getAsString();
    }
}