package net.pochi.pochimod.nutrition;

import com.google.gson.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.loading.FMLPaths;
import net.pochi.pochimod.PochiMod;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/**
 * ユーザー定義 JSON から栄養値を読み込むレジストリ。
 * config/EchoesOfEco/nutrition_compat.json を Gson で解析し、
 * アイテム ID / タグ ID → FoodNutritionData のマッピングを保持する。
 *
 * 優先チェーン（FoodEatEventHandler / CropHarvestEventHandler）:
 *   1. アイテム NBT
 *   2. FoodNutritionRegistry（手動バニラ登録）× 品質係数
 *   3. [このクラス] JSON 互換設定（item優先 → tag順）
 *   4. TagNutritionRegistry（neoforge タグ自動対応）
 *   5. deriveFromFoodComponent（hunger/saturation フォールバック）
 */
public class JsonNutritionRegistry {

    private record TagEntry(TagKey<Item> tag, FoodNutritionData data) {}

    private static final Map<Identifier, FoodNutritionData> itemMap = new HashMap<>();
    private static final List<TagEntry> tagList = new ArrayList<>();
    private static Map<String, Map<String, Integer>> presets = new HashMap<>();

    /** FMLCommonSetupEvent 後の run() から呼ぶ */
    public static void load() {
        itemMap.clear();
        tagList.clear();

        Path configDir = FMLPaths.CONFIGDIR.get().resolve("EchoesOfEco");
        Path configFile = configDir.resolve("nutrition_compat.json");

        try {
            Files.createDirectories(configDir);
        } catch (IOException e) {
            PochiMod.LOGGER.error("[JsonNutritionRegistry] Failed to create config directory", e);
            return;
        }

        if (!Files.exists(configFile)) {
            writeDefaultConfig(configFile);
        }

        try (Reader reader = new InputStreamReader(new FileInputStream(configFile.toFile()), StandardCharsets.UTF_8)) {
            JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
            parsePresets(root);
            parseEntries(root);
            PochiMod.LOGGER.info("[JsonNutritionRegistry] Loaded {} item entries, {} tag entries",
                    itemMap.size(), tagList.size());
        } catch (Exception e) {
            PochiMod.LOGGER.error("[JsonNutritionRegistry] Failed to load nutrition_compat.json", e);
        }
    }

    // ========== 内部パース処理 ==========

    private static void parsePresets(JsonObject root) {
        presets = buildDefaultPresets();
        if (!root.has("presets")) return;
        JsonObject presetsObj = root.getAsJsonObject("presets");
        for (Map.Entry<String, JsonElement> entry : presetsObj.entrySet()) {
            String nutrient = entry.getKey();
            JsonObject levels = entry.getValue().getAsJsonObject();
            Map<String, Integer> levelMap = new HashMap<>();
            for (Map.Entry<String, JsonElement> level : levels.entrySet()) {
                levelMap.put(level.getKey(), level.getValue().getAsInt());
            }
            presets.put(nutrient, levelMap);
        }
    }

    private static Map<String, Map<String, Integer>> buildDefaultPresets() {
        Map<String, Map<String, Integer>> p = new HashMap<>();
        p.put("carbohydrate", Map.of("low", 15, "medium", 30, "high", 60));
        p.put("protein",      Map.of("low", 15, "medium", 30, "high", 60));
        p.put("lipid",        Map.of("low", 10, "medium", 25, "high", 50));
        p.put("vitamin",      Map.of("low", 15, "medium", 35, "high", 60));
        p.put("mineral",      Map.of("low", 10, "medium", 20, "high", 45));
        p.put("hydration",    Map.of("low", 10, "medium", 20, "high", 40));
        return p;
    }

    private static void parseEntries(JsonObject root) {
        if (!root.has("food_compat")) return;
        JsonArray array = root.getAsJsonArray("food_compat");
        for (JsonElement element : array) {
            try {
                JsonObject obj = element.getAsJsonObject();
                String type = obj.get("type").getAsString();
                String id   = obj.get("id").getAsString();
                FoodNutritionData data = parseNutrition(obj.getAsJsonObject("nutrition"));

                if ("item".equals(type)) {
                    itemMap.put(Identifier.parse(id), data);
                } else if ("tag".equals(type)) {
                    tagList.add(new TagEntry(ItemTags.create(Identifier.parse(id)), data));
                } else {
                    PochiMod.LOGGER.warn("[JsonNutritionRegistry] Unknown type '{}' in entry: {}", type, id);
                }
            } catch (Exception e) {
                PochiMod.LOGGER.warn("[JsonNutritionRegistry] Failed to parse entry: {}", element, e);
            }
        }
    }

    private static FoodNutritionData parseNutrition(JsonObject obj) {
        FoodNutritionData.Builder builder = FoodNutritionData.builder();
        for (Map.Entry<String, JsonElement> entry : obj.entrySet()) {
            String nutrient = entry.getKey();
            int amount = resolveValue(nutrient, entry.getValue());
            switch (nutrient) {
                case "carbohydrate" -> builder.carbohydrate(amount);
                case "protein"      -> builder.protein(amount);
                case "lipid"        -> builder.lipid(amount);
                case "vitamin"      -> builder.vitamin(amount);
                case "mineral"      -> builder.mineral(amount);
                case "hydration"    -> builder.hydration(amount);
                default -> PochiMod.LOGGER.warn("[JsonNutritionRegistry] Unknown nutrient key '{}'", nutrient);
            }
        }
        return builder.build();
    }

    private static int resolveValue(String nutrient, JsonElement val) {
        if (!val.isJsonPrimitive()) return 0;
        JsonPrimitive prim = val.getAsJsonPrimitive();
        if (prim.isString()) {
            String level = prim.getAsString();
            return presets.getOrDefault(nutrient, Map.of()).getOrDefault(level, 0);
        }
        return prim.getAsInt();
    }

    // ========== 公開 API ==========

    /**
     * アイテムスタックに対応する栄養値を返す。
     * item 完全一致 → tag 順検索 → null
     */
    public static FoodNutritionData getNutritionForStack(ItemStack stack) {
        Identifier itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
        FoodNutritionData fromItem = itemMap.get(itemId);
        if (fromItem != null) return fromItem;

        for (TagEntry entry : tagList) {
            if (stack.is(entry.tag())) return entry.data();
        }
        return null;
    }

    // ========== デフォルト設定ファイル生成 ==========

    private static void writeDefaultConfig(Path configFile) {
        String json = "{\n"
                + "  \"_comment\": \"EchoesOfEco 栄養素互換設定ファイル\",\n"
                + "  \"_doc\": \"type: 'item' or 'tag'. nutrition values: 'low'/'medium'/'high' or integer.\",\n"
                + "  \"presets\": {\n"
                + "    \"carbohydrate\": { \"low\": 15, \"medium\": 30, \"high\": 60 },\n"
                + "    \"protein\":      { \"low\": 15, \"medium\": 30, \"high\": 60 },\n"
                + "    \"lipid\":        { \"low\": 10, \"medium\": 25, \"high\": 50 },\n"
                + "    \"vitamin\":      { \"low\": 15, \"medium\": 35, \"high\": 60 },\n"
                + "    \"mineral\":      { \"low\": 10, \"medium\": 20, \"high\": 45 },\n"
                + "    \"hydration\":    { \"low\": 10, \"medium\": 20, \"high\": 40 }\n"
                + "  },\n"
                + "  \"food_compat\": []\n"
                + "}\n";
        try (Writer w = new OutputStreamWriter(new FileOutputStream(configFile.toFile()), StandardCharsets.UTF_8)) {
            w.write(json);
            PochiMod.LOGGER.info("[JsonNutritionRegistry] Created default nutrition_compat.json at {}", configFile);
        } catch (IOException e) {
            PochiMod.LOGGER.error("[JsonNutritionRegistry] Failed to write default config", e);
        }
    }
}
