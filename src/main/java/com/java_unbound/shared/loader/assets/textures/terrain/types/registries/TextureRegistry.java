package com.java_unbound.shared.loader.assets.textures.terrain.types.registries;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.java_unbound.shared.definitions.resourcepack.ResourcePackDefinition;
import com.java_unbound.shared.loader.assets.VanillaAssets;
import com.java_unbound.shared.loader.assets.textures.terrain.types.files.BlockFileLoader;
import com.java_unbound.shared.resourcepack.PackFolders;

import java.util.*;

public class TextureRegistry {
    private static final int MaxTextureCombinations = 256;
    private static final int[] NoRotation = {0};
    private static final int[] YRotations = {0, 90, 180, 270};

    private record FaceSelection(Map<String, BlockFileLoader.TextureRecord> Faces, int Weight) {}

    public static void CreateTextureRegistry(ResourcePackDefinition Pack, String BlockName, List<BlockFileLoader.TextureRecord> Textures, String BlockShape, boolean Rotate) {
        if (Textures == null || Textures.isEmpty()) {
            return;
        }

        String Shape = BlockShape == null ? "" : BlockShape.toLowerCase(Locale.ROOT);
        String Parent;
        String TextureKey;

        switch (Shape) {
            case "cross" -> {Parent = "minecraft:block/cross"; TextureKey = "cross"; Rotate = false;}
            case "tinted_cross" -> {Parent = "minecraft:block/tinted_cross"; TextureKey = "cross"; Rotate = false;}
            case "crop" -> {Parent = "minecraft:block/crop"; TextureKey = "crop"; Rotate = false;}

            default -> { Parent = "minecraft:block/cube_all"; TextureKey = "all"; }
        }

        JsonArray Variants = new JsonArray();
        int[] Rotations = Rotate ? YRotations : NoRotation;

        for (int Index = 0; Index < Textures.size(); Index++) {
            BlockFileLoader.TextureRecord Texture = Textures.get(Index);
            String ModelName = BlockName + "_generated_" + Index;

            JsonObject ModelTextures = new JsonObject();
            String Sprite = RegisterSprite(Pack, Texture);

            ModelTextures.addProperty(TextureKey, Sprite);
            ModelTextures.addProperty("particle", Sprite);

            WriteModel(Pack, ModelName, Parent, ModelTextures);

            for (int Rotation : Rotations) {
                Variants.add(CreateVariant(ModelName, GetWeight(Texture), Rotation));
            }
        }

        WriteBlockState(Pack, BlockName, Variants);
    }

    public static void CreateTextureCubeRegistry(ResourcePackDefinition Pack, String BlockName, Map<String, List<BlockFileLoader.TextureRecord>> Faces, boolean Rotate) {
        if (Faces == null || Faces.isEmpty()) {
            return;
        }

        List<FaceSelection> Combinations = new ArrayList<>();
        Combinations.add(new FaceSelection(new LinkedHashMap<>(), 1));

        for (Map.Entry<String, List<BlockFileLoader.TextureRecord>> Face : Faces.entrySet()) {
            if (Face.getValue() == null || Face.getValue().isEmpty()) {
                return;
            }

            List<FaceSelection> NextCombinations = new ArrayList<>();

            for (FaceSelection Combination : Combinations) {
                if (NextCombinations.size() >= MaxTextureCombinations) {
                    break;
                }

                for (BlockFileLoader.TextureRecord Texture : Face.getValue()) {
                    Map<String, BlockFileLoader.TextureRecord> SelectedFaces = new LinkedHashMap<>(Combination.Faces());

                    SelectedFaces.put(Face.getKey(), Texture);
                    NextCombinations.add(new FaceSelection(SelectedFaces, MultiplyWeights(Combination.Weight(), GetWeight(Texture))));
                }
            }

            Combinations = NextCombinations;
        }

        JsonArray Variants = new JsonArray();
        int[] Rotations = Rotate ? YRotations : NoRotation;

        for (int Index = 0; Index < Combinations.size(); Index++) {
            FaceSelection Combination = Combinations.get(Index);
            String ModelName = BlockName + "_generated_" + Index;

            JsonObject ModelTextures = new JsonObject();

            for (Map.Entry<String, BlockFileLoader.TextureRecord> Face : Combination.Faces().entrySet()) {
                ModelTextures.addProperty(Face.getKey(), RegisterSprite(Pack, Face.getValue()));
            }

            ModelTextures.addProperty("particle", ModelTextures.get("north").getAsString());

            WriteModel(Pack, ModelName, "minecraft:block/cube", ModelTextures);

            for (int Rotation : Rotations) {
                Variants.add(CreateVariant(ModelName, Combination.Weight(), Rotation));
            }
        }

        WriteBlockState(Pack, BlockName, Variants);
    }

    public static boolean HasGeneratedShape(String BlockShape) {
        if (BlockShape == null) {
            return false;
        }

        return switch (BlockShape.toLowerCase(Locale.ROOT)) {
            case "cross", "tinted_cross", "crop" -> true;

            default -> false;
        };
    }

    public static boolean CreateDoubleSlabRegistry(ResourcePackDefinition Pack, String SlabName, Map<String, BlockFileLoader.TextureRecord> Faces) {
        JsonObject BlockState = VanillaAssets.ReadJson("blockstates/" + SlabName + ".json");

        if (BlockState == null || !BlockState.has("variants") || !BlockState.get("variants").isJsonObject()) {
            return false;
        }

        JsonObject Variants = BlockState.getAsJsonObject("variants");

        if (!Variants.has("type=double")) {
            return false;
        }

        String ModelName = SlabName + "_double_generated";
        JsonObject ModelTextures = new JsonObject();

        for (Map.Entry<String, BlockFileLoader.TextureRecord> Face : Faces.entrySet()) {
            ModelTextures.addProperty(Face.getKey(), RegisterSprite(Pack, Face.getValue()));
        }

        ModelTextures.addProperty("particle", ModelTextures.get("north").getAsString());

        WriteModel(Pack, ModelName, "minecraft:block/cube", ModelTextures);

        JsonObject Double = new JsonObject();
        Double.addProperty("model", "minecraft:block/" + ModelName);
        Variants.add("type=double", Double);

        Pack.Virtual.Set("blockstates/" + SlabName + ".json", BlockState.toString());

        return true;
    }

    public static boolean CreateVanillaOverrideRegistry(ResourcePackDefinition Pack, String BlockName, Map<String, BlockFileLoader.TextureRecord> Faces) {
        if (Faces == null || Faces.isEmpty()) {
            return false;
        }

        JsonObject BlockState = VanillaAssets.ReadJson("blockstates/" + BlockName + ".json");

        if (BlockState == null) {
            return false;
        }

        Set<String> ModelIds = new LinkedHashSet<>();

        if (BlockState.has("variants") && BlockState.get("variants").isJsonObject()) {
            for (Map.Entry<String, JsonElement> Entry : BlockState.getAsJsonObject("variants").entrySet()) {
                CollectModels(Entry.getValue(), ModelIds);
            }
        }

        if (BlockState.has("multipart") && BlockState.get("multipart").isJsonArray()) {
            for (JsonElement Part : BlockState.getAsJsonArray("multipart")) {
                if (Part.isJsonObject() && Part.getAsJsonObject().has("apply")) {
                    CollectModels(Part.getAsJsonObject().get("apply"), ModelIds);
                }
            }
        }

        for (String ModelId : ModelIds) {
            JsonObject Model = VanillaAssets.ReadJson("models/" + ModelId + ".json");

            if (Model == null || !Model.has("textures") || !Model.get("textures").isJsonObject()) {
                continue;
            }

            JsonObject Textures = Model.getAsJsonObject("textures");
            boolean Changed = false;

            for (String Key : new ArrayList<>(Textures.keySet())) {
                JsonElement Value = Textures.get(Key);

                if (!Value.isJsonPrimitive() || Value.getAsString().startsWith("#")) {
                    continue;
                }

                BlockFileLoader.TextureRecord Texture = FindFaceTexture(Key, ModelId, Faces);

                if (Texture == null) {
                    continue;
                }

                Textures.addProperty(Key, RegisterSprite(Pack, Texture));
                Changed = true;
            }

            if (Changed) {
                Pack.Virtual.Set("models/" + ModelId + ".json", Model.toString());
            }
        }

        return !ModelIds.isEmpty();
    }

    private static void CollectModels(JsonElement Element, Set<String> ModelIds) {
        if (Element == null) {
            return;
        }

        if (Element.isJsonArray()) {
            for (JsonElement Child : Element.getAsJsonArray()) {
                CollectModels(Child, ModelIds);
            }
        } else if (Element.isJsonObject() && Element.getAsJsonObject().has("model")) {
            ModelIds.add(Element.getAsJsonObject().get("model").getAsString().replaceFirst("^minecraft:", ""));
        }
    }

    private static BlockFileLoader.TextureRecord FindFaceTexture(String Key, String ModelId, Map<String, BlockFileLoader.TextureRecord> Faces) {
        BlockFileLoader.TextureRecord Texture;

        switch (Key.toLowerCase(Locale.ROOT)) {
            case "down", "bottom" -> Texture = Faces.get("down");
            case "up", "top", "end" -> Texture = Faces.get("up");
            case "north", "front" -> Texture = Faces.get("north");
            case "south", "back" -> Texture = Faces.get("south");
            case "east" -> Texture = Faces.get("east");
            case "west" -> Texture = Faces.get("west");
            case "side" -> Texture = Faces.get("north");
            case "all", "particle", "texture", "cross", "plant", "crop", "layer0", "main" -> {
                Texture = Faces.get("default");

                if (Texture == null) {
                    Texture = Faces.get("north");
                }

                if (Texture == null) {
                    Texture = Faces.get("up");
                }
            }

            case "rail" -> {
                boolean Curved = ModelId.contains("corner") || ModelId.contains("curved");
                boolean Powered = ModelId.contains("_on");

                Texture = Curved || Powered ? Faces.get("up") : Faces.get("down");

                if (Texture == null) {
                    Texture = Faces.get("default");
                }
            }

            case "bars" -> {
                Texture = Faces.get("north");

                if (Texture == null) {
                    Texture = Faces.get("default");
                }
            }

            case "edge" -> Texture = Faces.get("east");

            default -> Texture = null;
        }

        return Texture;
    }

    private static String RegisterSprite(ResourcePackDefinition Pack, BlockFileLoader.TextureRecord Texture) {
        String NormalizedPath = Texture.TexturePath().replace('\\', '/');
        String FileName = NormalizedPath.substring(NormalizedPath.lastIndexOf('/') + 1).replaceFirst("\\.png$", "").toLowerCase(Locale.ROOT);
        String Sprite = "block/java_unbound/" + FileName;

        PackFolders.SetIdentifier(Pack, "textures/" + Sprite + ".png", Texture.TextureResource());

        return "minecraft:" + Sprite;
    }

    private static void WriteModel(ResourcePackDefinition Pack, String ModelName, String Parent, JsonObject Textures) {
        JsonObject Model = new JsonObject();

        Model.addProperty("parent", Parent);
        Model.add("textures", Textures);

        Pack.Virtual.Set("models/block/" + ModelName + ".json", Model.toString());
    }

    private static JsonObject CreateVariant(String ModelName, int Weight, int RotationY) {
        JsonObject Variant = new JsonObject();

        Variant.addProperty("model", "minecraft:block/" + ModelName);

        if (RotationY != 0) {
            Variant.addProperty("y", RotationY);
        }

        if (Weight != 1) {
            Variant.addProperty("weight", Weight);
        }

        return Variant;
    }

    private static void WriteBlockState(ResourcePackDefinition Pack, String BlockName, JsonArray Variants) {
        JsonObject VariantObject = new JsonObject();
        VariantObject.add("", Variants);

        JsonObject BlockState = new JsonObject();
        BlockState.add("variants", VariantObject);

        Pack.Virtual.Set("blockstates/" + BlockName + ".json", BlockState.toString());
    }

    private static int GetWeight(BlockFileLoader.TextureRecord Texture) {
        Integer Weight = Texture.Variant().Weight;

        return Weight == null || Weight <= 0 ? 1 : Weight;
    }

    private static int MultiplyWeights(int First, int Second) {
        return (int) Math.min((long) First * Second, Integer.MAX_VALUE);
    }
}