package net.pochi.pochimod.event;

import net.minecraft.core.component.DataComponents;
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
import net.pochi.pochimod.nutrition.NutritionType;

import java.util.EnumMap;
import java.util.Map;

/**
 * クラフト時に材料の栄養値を合算して結果アイテムへ書き込むハンドラ。
 *
 * 動作:
 *   1. クラフトグリッドの全スロットを走査し、食品として認識できる材料を収集する。
 *      （FOOD コンポーネント OR FoodNutritionRegistry 登録）
 *   2. 各材料の栄養値を NutritionResolver の完全フォールバックチェーンで解決する。
 *   3. 各栄養素を合算し、結果アイテムに NBT として書き込む。
 */
@EventBusSubscriber(modid = PochiMod.MOD_ID)
public class CraftingNutritionInheritanceHandler {

    @SubscribeEvent
    public static void onItemCrafted(PlayerEvent.ItemCraftedEvent event) {
        if (event.getEntity().level().isClientSide()) return;

        ItemStack result = event.getCrafting();
        if (result.isEmpty() || !result.has(DataComponents.FOOD)) return;

        Container inv = event.getInventory();
        Map<NutritionType, Integer> totals = new EnumMap<>(NutritionType.class);
        int totalHydration = 0;
        boolean anyFood = false;

        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack ing = inv.getItem(i);
            if (ing.isEmpty()) continue;

            // 食品かどうか判定（FOOD component OR レジストリ登録）
            boolean isFood = ing.has(DataComponents.FOOD)
                    || FoodNutritionRegistry.hasNutritionData(ing.getItem());
            if (!isFood) continue;

            FoodNutritionData data = NutritionResolver.resolve(ing);
            if (data == null) continue;
            anyFood = true;

            for (NutritionType t : NutritionType.values()) {
                int v = data.getNutrition(t);
                if (v > 0) totals.merge(t, v, Integer::sum);
            }
            totalHydration += data.getHydration();
        }

        if (!anyFood) return;

        FoodNutritionData.Builder builder = FoodNutritionData.builder();
        totals.forEach(builder::nutrition);
        builder.hydration(totalHydration);

        FoodNutritionHelper.setNutrition(result, builder.build());
    }
}
