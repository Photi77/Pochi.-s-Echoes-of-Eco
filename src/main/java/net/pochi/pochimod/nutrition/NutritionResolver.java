package net.pochi.pochimod.nutrition;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.pochi.pochimod.item.food.FoodQualityHelper;
import org.jetbrains.annotations.Nullable;

/**
 * 全ハンドラ共通の6段階フォールバックチェーンユーティリティ。
 * 食品でないスタックや解決不能な場合は null を返す。
 */
public class NutritionResolver {

    @Nullable
    public static FoodNutritionData resolve(ItemStack stack) {
        // 1. NBT (FoodNutritionHelper)
        var nbt = FoodNutritionHelper.getNutrition(stack);
        if (nbt.isPresent()) return nbt.get();

        Item item = stack.getItem();

        // 2. 手動レジストリ × 品質係数
        FoodNutritionData reg = FoodNutritionRegistry.getNutritionData(item)
                .map(b -> b.scaled(FoodQualityHelper.getQuality(stack)))
                .orElse(null);
        if (reg != null) return reg;

        // 3. JSON
        FoodNutritionData json = JsonNutritionRegistry.getNutritionForStack(stack);
        if (json != null) return json;

        // 4. キーワード自動推定
        FoodNutritionData auto = AutoNutritionRegistry.getNutrition(item);
        if (auto != null) return auto;

        // 5. neoforge タグ
        FoodNutritionData tag = TagNutritionRegistry.getNutritionForItem(stack);
        if (tag != null) return tag;

        // 6. FoodComponent derive（最終フォールバック）
        return TagNutritionRegistry.deriveFromFoodComponent(stack);
    }
}
