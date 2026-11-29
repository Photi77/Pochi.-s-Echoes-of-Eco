package net.pochi.pochimod.nutrition;

import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.pochi.pochimod.PochiMod;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * アイテムタグに基づいて栄養値を自動付与するレジストリ
 *
 * 優先順位（FoodEatEventHandler）:
 *   1. アイテムNBT (FoodNutritionHelper)
 *   2. 手動レジストリ (FoodNutritionRegistry) × 品質係数
 *   3. [このクラス] タグベースフォールバック
 *
 * 複数のタグに一致するアイテムは各タグの栄養値が加算される。
 */
public class TagNutritionRegistry {

    private record TagNutritionEntry(TagKey<Item> tag, FoodNutritionData data) {}

    private static final List<TagNutritionEntry> MAPPINGS = new ArrayList<>();

    public static void init() {
        // --- neoforge 汎用食品タグ ---
        register(neoforgeTag("foods/cooked_meat"),
                FoodNutritionData.builder().protein(60).lipid(30).mineral(15).hydration(10).build());

        register(neoforgeTag("foods/raw_meat"),
                FoodNutritionData.builder().protein(30).lipid(12).mineral(5).hydration(5).build());

        register(neoforgeTag("foods/cooked_fish"),
                FoodNutritionData.builder().protein(55).lipid(25).vitamin(10).mineral(25).hydration(10).build());

        register(neoforgeTag("foods/raw_fish"),
                FoodNutritionData.builder().protein(25).lipid(12).mineral(10).hydration(10).build());

        register(neoforgeTag("foods/grain"),
                FoodNutritionData.builder().carbohydrate(60).protein(15).mineral(5).build());

        register(neoforgeTag("foods/fruit"),
                FoodNutritionData.builder().carbohydrate(30).vitamin(40).mineral(10).hydration(20).build());

        register(neoforgeTag("foods/vegetable"),
                FoodNutritionData.builder().carbohydrate(20).vitamin(35).mineral(20).hydration(15).build());

        register(neoforgeTag("foods/mushroom"),
                FoodNutritionData.builder().protein(15).lipid(5).vitamin(25).mineral(20).build());

        register(neoforgeTag("foods/soup"),
                FoodNutritionData.builder().carbohydrate(20).protein(25).vitamin(20).mineral(15).hydration(30).build());

        register(neoforgeTag("foods/dairy"),
                FoodNutritionData.builder().protein(20).lipid(25).vitamin(10).mineral(30).build());

        register(neoforgeTag("foods/sweet"),
                FoodNutritionData.builder().carbohydrate(50).lipid(15).build());

        // --- pochimod 独自栄養タグ（ユーザー拡張用） ---
        register(pochimodTag("nutrition/protein_source"),
                FoodNutritionData.builder().protein(50).build());

        register(pochimodTag("nutrition/carb_source"),
                FoodNutritionData.builder().carbohydrate(50).build());

        register(pochimodTag("nutrition/lipid_source"),
                FoodNutritionData.builder().lipid(50).build());

        register(pochimodTag("nutrition/vitamin_source"),
                FoodNutritionData.builder().vitamin(50).build());

        register(pochimodTag("nutrition/mineral_source"),
                FoodNutritionData.builder().mineral(50).build());

        register(pochimodTag("nutrition/hydrating"),
                FoodNutritionData.builder().hydration(40).build());

        PochiMod.LOGGER.info("[TagNutritionRegistry] Registered {} tag mappings", MAPPINGS.size());
    }

    private static void register(TagKey<Item> tag, FoodNutritionData data) {
        MAPPINGS.add(new TagNutritionEntry(tag, data));
    }

    /**
     * アイテムスタックに一致するタグの栄養値を加算して返す。
     * どのタグにも一致しない場合は null を返す。
     */
    public static FoodNutritionData getNutritionForItem(ItemStack stack) {
        Map<NutritionType, Integer> accumulated = new EnumMap<>(NutritionType.class);
        int accHydration = 0;
        boolean found = false;

        for (TagNutritionEntry entry : MAPPINGS) {
            if (stack.is(entry.tag())) {
                for (NutritionType type : NutritionType.values()) {
                    int val = entry.data().getNutrition(type);
                    if (val > 0) {
                        accumulated.merge(type, val, Integer::sum);
                    }
                }
                int h = entry.data().getHydration();
                if (h > 0) accHydration += h;
                found = true;
            }
        }

        if (!found) return null;

        FoodNutritionData.Builder builder = FoodNutritionData.builder();
        for (Map.Entry<NutritionType, Integer> e : accumulated.entrySet()) {
            builder.nutrition(e.getKey(), e.getValue());
        }
        builder.hydration(accHydration);
        return builder.build();
    }

    /**
     * DataComponents.FOOD の hunger/saturation 値から基本栄養値を導出する。
     * neoforge タグ未登録の 3rd party 食品向け最終フォールバック。
     *
     * hunger(満腹度回復) → 炭水化物
     * saturationModifier(満足度倍率) → タンパク質・水分
     * vitamin は最低保証として常に付与
     */
    public static FoodNutritionData deriveFromFoodComponent(ItemStack stack) {
        FoodProperties food = stack.get(DataComponents.FOOD);
        if (food == null) return null;

        int hunger = food.nutrition();
        float saturation = food.saturation();

        return FoodNutritionData.builder()
                .carbohydrate(hunger * 5)
                .protein((int) (saturation * 30))
                .vitamin(10)
                .hydration((int) (saturation * 10))
                .build();
    }

    private static TagKey<Item> neoforgeTag(String path) {
        return ItemTags.create(Identifier.fromNamespaceAndPath("neoforge", path));
    }

    private static TagKey<Item> pochimodTag(String path) {
        return ItemTags.create(Identifier.fromNamespaceAndPath(PochiMod.MOD_ID, path));
    }
}
