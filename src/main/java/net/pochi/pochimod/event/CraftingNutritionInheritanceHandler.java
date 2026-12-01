package net.pochi.pochimod.event;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.pochi.pochimod.PochiMod;
import net.pochi.pochimod.nutrition.FoodNutritionData;
import net.pochi.pochimod.nutrition.FoodNutritionHelper;
import net.pochi.pochimod.nutrition.FoodNutritionRegistry;
import net.pochi.pochimod.nutrition.NutritionResolver;

/**
 * クラフト時に材料の栄養値を合算して結果アイテムへ書き込むハンドラ。
 *
 * 動作:
 *   0. この MOD の料理（値を登録してあるもの）は、登録した値のままにする。
 *   1. クラフトグリッドの全スロットを走査し、食品として認識できる材料を収集する。
 *      （FOOD コンポーネント OR FoodNutritionRegistry 登録）
 *   2. 各材料の栄養値を NutritionResolver の完全フォールバックチェーンで解決する。
 *   3. 各栄養素を合算し、完成品の個数で割って、結果アイテムに NBT として書き込む。
 */
@EventBusSubscriber(modid = PochiMod.MOD_ID)
public class CraftingNutritionInheritanceHandler {

    @SubscribeEvent
    public static void onItemCrafted(PlayerEvent.ItemCraftedEvent event) {
        if (event.getEntity().level().isClientSide()) return;
        // 作業台とインベントリでは、取り出す前に書き込んである（CraftingMenuMixin）。ここはほかの作業台のため
        if (!FoodNutritionHelper.hasNutrition(event.getCrafting())) inherit(event.getInventory(), event.getCrafting());
    }

    /** 材料の栄養の合計を、完成品の個数で分けて書き込む */
    public static void inherit(Container ingredients, ItemStack result) {
        if (result.isEmpty() || !result.has(DataComponents.FOOD)) return;
        // この MOD の料理は、登録した値（ModItems）を使う。品質付きレシピは QualityShapelessRecipe が書き込む
        if (FoodNutritionRegistry.hasNutritionData(result.getItem())
                && BuiltInRegistries.ITEM.getKey(result.getItem()).getNamespace().equals(PochiMod.MOD_ID)) return;

        FoodNutritionData.Builder total = FoodNutritionData.builder();
        boolean anyFood = false;

        for (int i = 0; i < ingredients.getContainerSize(); i++) {
            ItemStack ing = ingredients.getItem(i);
            if (ing.isEmpty()) continue;

            // 食品かどうか判定（FOOD component OR レジストリ登録）
            boolean isFood = ing.has(DataComponents.FOOD)
                    || FoodNutritionRegistry.hasNutritionData(ing.getItem());
            if (!isFood) continue;

            FoodNutritionData data = NutritionResolver.resolve(ing);
            if (data == null) continue;
            anyFood = true;

            total.plus(data);
        }

        if (anyFood) FoodNutritionHelper.setNutrition(result, total.dividedBy(result.getCount()).build());
    }
}
