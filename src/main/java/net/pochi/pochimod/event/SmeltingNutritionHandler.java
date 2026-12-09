package net.pochi.pochimod.event;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.pochi.pochimod.PochiMod;
import net.pochi.pochimod.advancement.Milestones;
import net.pochi.pochimod.config.VitalConfig;
import net.pochi.pochimod.nutrition.FoodNutritionData;
import net.pochi.pochimod.nutrition.FoodNutritionHelper;
import net.pochi.pochimod.nutrition.FoodNutritionRegistry;
import net.pochi.pochimod.nutrition.NutritionResolver;
import org.jetbrains.annotations.Nullable;

/**
 * かまど・スモーカー・溶鉱炉の完成時に投入素材の栄養値 × 倍率（VitalConfig、既定 1.5）を結果 NBT に書き込む（FoodNutritionRegistry に登録のないもの）。
 */
@EventBusSubscriber(modid = PochiMod.MOD_ID)
public class SmeltingNutritionHandler {

    @SubscribeEvent
    public static void onItemSmelted(PlayerEvent.ItemSmeltedEvent event) {
        if (event.getEntity().level().isClientSide()) return;
        inherit((ServerLevel) event.getEntity().level(), event.getSmelting());
        // ガイドの実績：加熱した食べ物を取り出した
        if (event.getSmelting().has(DataComponents.FOOD)) {
            Milestones.award(event.getEntity(), Milestones.SMELTED_FOOD);
        }
    }

    /** 精錬品に栄養を書き込む。書き込んだら true */
    public static boolean inherit(ServerLevel level, ItemStack result) {
        if (result.isEmpty() || !result.has(DataComponents.FOOD)) return false;
        // 登録のある食べ物は、その値を使う
        if (FoodNutritionRegistry.hasNutritionData(result.getItem())) return false;
        // 既に NBT が付いている場合はスキップ（多重付与防止）
        if (FoodNutritionHelper.hasNutrition(result)) return false;

        Ingredient ingredient = findCookingIngredient(level.recipeAccess(), result.getItem(), level.registryAccess());
        if (ingredient == null) return false;

        ItemStack repItem = net.minecraft.core.registries.BuiltInRegistries.ITEM.stream()
                .map(item -> new ItemStack(item))
                .filter(ingredient::test)
                .findFirst()
                .orElse(ItemStack.EMPTY);
        if (repItem.isEmpty()) return false;
        FoodNutritionData base = NutritionResolver.resolve(repItem);
        if (base == null) return false;

        FoodNutritionHelper.setNutrition(result, base.scaled(VitalConfig.SMELTING_MULTIPLIER.get().floatValue()));
        return true;
    }

    /**
     * SMELTING / SMOKING / BLASTING から output == target のレシピを探し
     * 投入素材の Ingredient を返す。
     */
    @Nullable
    private static Ingredient findCookingIngredient(
            RecipeManager rm, Item target, HolderLookup.Provider registries) {
        for (RecipeHolder<?> holder : rm.getRecipes()) {
            if (holder.value() instanceof AbstractCookingRecipe recipe) {
                ItemStack out = recipe.assemble(new SingleRecipeInput(ItemStack.EMPTY), registries);
                if (out.getItem() == target) {
                    return recipe.input();
                }
            }
        }
        return null;
    }
}
