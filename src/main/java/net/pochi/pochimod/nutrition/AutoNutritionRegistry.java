package net.pochi.pochimod.nutrition;

import com.mojang.logging.LogUtils;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.pochi.pochimod.PochiMod;
import org.slf4j.Logger;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * アイテム ID のキーワードマッチングによる栄養値自動推定レジストリ。
 * ユーザー設定不要で 3rd-party MOD の食品に現実栄養科学に基づいた値を自動付与する。
 */
public class AutoNutritionRegistry {

    private static final Logger LOGGER = LogUtils.getLogger();

    // c=carbohydrate, p=protein, l=lipid, v=vitamin, m=mineral, h=hydration
    private record KeywordEntry(int c, int p, int l, int v, int m, int h) {}

    /** 各栄養タイプの上限値 */
    private static final int CAP = 70;
    /** 水分値の上限値 */
    private static final int HYDRATION_CAP = 50;

    /**
     * 複合キーワード（アンダースコア区切りで意味が変わるもの）。
     * トークン分割前に優先チェックし、マッチ部分をパスから除去することで
     * 個別トークンとの二重カウントを防ぐ。長いものを先に並べる。
     */
    private static final List<String> COMPOUND_KEYWORDS = List.of(
            "sweet_potato",   // potato(c=40,v=15) より高ビタミン
            "deep_fried",     // fried単体より高脂質
            "pork_chop"       // chopが単独でマッチしないよう
    );

    private static final Map<String, KeywordEntry> KEYWORD_MAP = buildKeywordMap();
    private static final Map<Item, FoodNutritionData> CACHE = new HashMap<>();

    // ===== キーワードマップ構築 =====

    private static Map<String, KeywordEntry> buildKeywordMap() {
        Map<String, KeywordEntry> m = new HashMap<>();

        // ── 複合キーワード ──
        // c, p, l, v, mineral, h
        put(m, "sweet_potato",  45,  0,  0, 30,  0,  0);
        put(m, "deep_fried",     0,  0, 40,  0,  0,  0);
        put(m, "pork_chop",      0, 55, 40,  0, 10,  0);

        // ── 炭水化物系 ──
        put(m, "bread",         50, 10,  0,  0,  0,  0);
        put(m, "rice",          50,  0,  0,  0,  5,  0);
        put(m, "pasta",         55, 10,  0,  0,  0,  0);
        put(m, "noodle",        55, 10,  0,  0,  0,  0);
        put(m, "wheat",         40,  5,  0,  0,  0,  0);
        put(m, "flour",         40,  5,  0,  0,  0,  0);
        put(m, "corn",          40,  0,  0, 10,  0,  0);
        put(m, "maize",         40,  0,  0, 10,  0,  0);
        put(m, "potato",        40,  0,  0, 15,  0,  0);
        put(m, "oat",           45, 15,  0,  0, 10,  0);
        put(m, "cake",          60,  0, 25,  0,  0,  0);
        put(m, "pie",           60,  0, 25,  0,  0,  0);
        put(m, "cookie",        55,  0, 20,  0,  0,  0);
        put(m, "biscuit",       55,  0, 20,  0,  0,  0);
        put(m, "honey",         60,  0,  0,  0,  0,  0);
        put(m, "sugar",         55,  0,  0,  0,  0,  0);
        put(m, "banana",        45,  0,  0, 20, 15,  0);

        // ── タンパク質系 ──
        put(m, "beef",           0, 65, 30,  0, 15,  0);
        put(m, "steak",          0, 65, 30,  0, 15,  0);
        put(m, "pork",           0, 55, 40,  0, 10,  0);
        put(m, "chicken",        0, 65, 20,  0, 10,  0);
        put(m, "mutton",         0, 55, 35,  0, 10,  0);
        put(m, "lamb",           0, 55, 35,  0, 10,  0);
        put(m, "fish",           0, 55, 20,  0, 20,  0);
        put(m, "salmon",         0, 55, 40,  0, 15,  0);
        put(m, "cod",            0, 60, 10,  0, 20,  0);
        put(m, "tuna",           0, 60, 10,  0, 20,  0);
        put(m, "herring",        0, 60, 10,  0, 20,  0);
        put(m, "shrimp",         0, 55,  0,  0, 25,  0);
        put(m, "prawn",          0, 55,  0,  0, 25,  0);
        put(m, "crab",           0, 50,  0,  0, 30,  0);
        put(m, "lobster",        0, 50,  0,  0, 30,  0);
        put(m, "egg",            0, 50, 35, 10, 15,  0);
        put(m, "bean",          30, 40,  0,  0, 15,  0);
        put(m, "soy",            0, 55, 20,  0, 15,  0);
        put(m, "tofu",           0, 55, 20,  0, 15,  0);
        put(m, "tempeh",         0, 55, 20,  0, 15,  0);
        put(m, "lentil",        30, 45,  0,  0, 20,  0);
        put(m, "pea",           25, 35,  0, 20,  0,  0);
        put(m, "bacon",          0, 40, 55,  0,  0,  0);
        put(m, "sausage",        0, 45, 45,  0,  0,  0);
        put(m, "ham",            0, 45, 45,  0,  0,  0);
        put(m, "jerky",          0, 65,  0,  0, 20,  0);

        // ── 脂質系 ──
        put(m, "oil",            0,  0, 70,  0,  0,  0);
        put(m, "butter",         0,  0, 70,  0,  0,  0);
        put(m, "lard",           0,  0, 70,  0,  0,  0);
        put(m, "cream",          0, 10, 50,  0,  0,  0);
        put(m, "avocado",        0,  0, 55, 25, 10,  0);
        put(m, "olive",          0,  0, 40, 20,  0,  0);
        put(m, "coconut",       15,  0, 45,  0, 10,  0);
        put(m, "chocolate",     45,  0, 40,  0, 15,  0);
        put(m, "nut",            0, 25, 55,  0, 20,  0);
        put(m, "peanut",         0, 25, 55,  0, 20,  0);
        put(m, "almond",         0, 25, 55,  0, 25,  0);
        put(m, "walnut",         0, 20, 60,  0,  0,  0);
        put(m, "cashew",         0, 25, 45,  0, 15,  0);
        put(m, "cheese",         0, 40, 50,  0, 45,  0);

        // ── ビタミン・フルーツ・野菜系 ──
        put(m, "apple",         25,  0,  0, 30,  0, 20);
        put(m, "orange",        20,  0,  0, 50,  0, 25);
        put(m, "citrus",        20,  0,  0, 50,  0, 25);
        put(m, "lemon",          0,  0,  0, 45,  0, 15);
        put(m, "lime",           0,  0,  0, 45,  0, 15);
        put(m, "kiwi",          20,  0,  0, 55,  0, 20);
        put(m, "mango",         35,  0,  0, 50,  0, 20);
        put(m, "papaya",        25,  0,  0, 50,  0, 25);
        put(m, "cherry",        30,  0,  0, 35,  0, 20);
        put(m, "grape",         30,  0,  0, 35,  0, 20);
        put(m, "strawberry",    15,  0,  0, 50,  0, 25);
        put(m, "blueberry",     15,  0,  0, 50,  0, 25);
        put(m, "raspberry",     15,  0,  0, 50,  0, 25);
        put(m, "berry",         20,  0,  0, 40,  0, 20);
        put(m, "tomato",        10,  0,  0, 40,  0, 30);
        put(m, "carrot",        20,  0,  0, 45,  0,  0);
        put(m, "pepper",         0,  0,  0, 50,  0,  0);
        put(m, "capsicum",       0,  0,  0, 50,  0,  0);
        put(m, "spinach",        0,  0,  0, 40, 30,  0);
        put(m, "broccoli",       0,  0,  0, 45, 20,  0);
        put(m, "lettuce",        0,  0,  0, 20,  0, 30);
        put(m, "cabbage",        0,  0,  0, 30, 15,  0);
        put(m, "kale",           0,  0,  0, 50, 25,  0);
        put(m, "celery",         0,  0,  0, 15,  0, 35);
        put(m, "onion",          0,  0,  0, 25, 15,  0);
        put(m, "garlic",         0,  0,  0, 25, 20,  0);
        put(m, "herb",           0,  0,  0, 30,  0,  0);
        put(m, "mint",           0,  0,  0, 30,  0,  0);
        put(m, "basil",          0,  0,  0, 30,  0,  0);
        put(m, "parsley",        0,  0,  0, 30,  0,  0);
        put(m, "thyme",          0,  0,  0, 30,  0,  0);
        put(m, "melon",         20,  0,  0, 20,  0, 45);
        put(m, "watermelon",    20,  0,  0, 20,  0, 45);
        put(m, "pumpkin",       25,  0,  0, 35,  0,  0);
        put(m, "squash",        25,  0,  0, 35,  0,  0);
        put(m, "peach",         25,  0,  0, 30,  0, 25);
        put(m, "plum",          25,  0,  0, 30,  0, 25);
        put(m, "pineapple",     30,  0,  0, 45,  0, 25);
        put(m, "mushroom",       0, 15,  0, 25, 25,  0);
        put(m, "eggplant",      10,  0,  0, 20, 15,  0);

        // ── ミネラル系 ──
        put(m, "seaweed",        0,  0,  0, 25, 55, 10);
        put(m, "kelp",           0,  0,  0, 25, 55, 10);
        put(m, "oyster",         0, 30,  0,  0, 55,  0);
        put(m, "clam",           0, 35,  0,  0, 50,  0);
        put(m, "mussel",         0, 35,  0,  0, 50,  0);
        put(m, "sardine",        0, 55, 25,  0, 40,  0);
        put(m, "anchovy",        0, 55, 25,  0, 40,  0);
        put(m, "liver",          0, 60,  0, 40, 45,  0);
        put(m, "kidney",         0, 60,  0, 40, 45,  0);
        put(m, "milk",           0, 20, 20,  0, 40, 10);
        put(m, "yogurt",         0, 25, 15,  0, 40, 10);
        put(m, "salt",           0,  0,  0,  0,  5,  0);

        // ── 調理修飾子 ──
        put(m, "fried",          0,  0, 20,  0,  0,  0);
        put(m, "deep",           0,  0, 20,  0,  0,  0);
        put(m, "roast",          0,  5,  0,  0,  0,  0);
        put(m, "roasted",        0,  5,  0,  0,  0,  0);
        put(m, "grilled",        0,  5,  0,  0,  0,  0);
        put(m, "baked",          0,  5,  0,  0,  0,  0);
        put(m, "soup",          20, 10,  0,  0,  0, 40);
        put(m, "stew",          20, 10,  0,  0,  0, 40);
        put(m, "broth",         20, 10,  0,  0,  0, 40);
        put(m, "salad",          0,  0,  0, 30, 10, 25);
        put(m, "curry",         20,  0, 10, 15,  0,  0);
        put(m, "sandwich",      30,  0, 15,  0,  0,  0);
        put(m, "burger",        30,  0, 15,  0,  0,  0);
        put(m, "pizza",         40,  0, 25,  0,  0,  0);
        put(m, "sushi",         35,  0,  0,  0, 20,  0);
        put(m, "juice",         20,  0,  0, 20,  0, 40);
        put(m, "smoothie",      20,  0,  0, 30,  0, 35);

        return m;
    }

    private static void put(Map<String, KeywordEntry> m, String key,
                            int c, int p, int l, int v, int min, int h) {
        m.put(key, new KeywordEntry(c, p, l, v, min, h));
    }

    // ===== 公開 API =====

    /**
     * FMLCommonSetupEvent の enqueueWork から呼ぶ。
     * 全登録済み食品アイテムをスキャンしてキャッシュに格納する。
     */
    public static void scanAll() {
        CACHE.clear();
        int count = 0;
        for (Item item : BuiltInRegistries.ITEM) {
            Identifier id = BuiltInRegistries.ITEM.getKey(item);
            if (id == null) continue;
            // pochimod 自身はスキップ（専用レジストリで管理）
            if (id.getNamespace().equals(PochiMod.MOD_ID)) continue;
            // 食品でなければスキップ
            if (!item.components().has(DataComponents.FOOD)) continue;
            // 手動登録済みはスキップ（FoodNutritionRegistry が優先）
            if (FoodNutritionRegistry.hasNutritionData(item)) continue;

            FoodNutritionData data = deriveFromId(id.getPath());
            if (data != null) {
                CACHE.put(item, data);
                count++;
            }
        }
        LOGGER.info("[AutoNutritionRegistry] Auto-assigned {} food items", count);
    }

    /**
     * キャッシュから栄養値を取得する。
     * @return キャッシュになければ null
     */
    public static FoodNutritionData getNutrition(Item item) {
        return CACHE.get(item);
    }

    // ===== 内部ロジック =====

    /**
     * アイテム ID の path 部からキーワードマッチングで栄養値を導出する。
     * @param path アイテム ID の path 部（例: "roast_chicken", "mushroom_pasta_soup"）
     * @return 導出された FoodNutritionData、マッチがなければ null
     */
    static FoodNutritionData deriveFromId(String path) {
        int[] acc = new int[6]; // [c, p, l, v, m, h]

        // 1. 複合キーワードを優先チェック（長いものから検索してトークン二重カウントを防ぐ）
        for (String compound : COMPOUND_KEYWORDS) {
            if (path.contains(compound)) {
                KeywordEntry e = KEYWORD_MAP.get(compound);
                if (e != null) {
                    addEntry(acc, e);
                    // マッチ部分をパスから除去（個別トークンとの二重カウント防止）
                    path = path.replace(compound, "");
                }
            }
        }

        // 2. 残りのパスをアンダースコアで分割してトークンマッチング
        for (String token : path.split("_")) {
            if (token.isEmpty()) continue;
            KeywordEntry e = KEYWORD_MAP.get(token);
            if (e != null) addEntry(acc, e);
        }

        // 3. 全ゼロならマッチなし → null
        boolean hasAny = false;
        for (int v : acc) if (v > 0) { hasAny = true; break; }
        if (!hasAny) return null;

        // 4. 上限でクランプしてデータ生成
        return FoodNutritionData.builder()
                .carbohydrate(Math.min(acc[0], CAP))
                .protein(Math.min(acc[1], CAP))
                .lipid(Math.min(acc[2], CAP))
                .vitamin(Math.min(acc[3], CAP))
                .mineral(Math.min(acc[4], CAP))
                .hydration(Math.min(acc[5], HYDRATION_CAP))
                .build();
    }

    private static void addEntry(int[] acc, KeywordEntry e) {
        acc[0] += e.c();
        acc[1] += e.p();
        acc[2] += e.l();
        acc[3] += e.v();
        acc[4] += e.m();
        acc[5] += e.h();
    }
}
