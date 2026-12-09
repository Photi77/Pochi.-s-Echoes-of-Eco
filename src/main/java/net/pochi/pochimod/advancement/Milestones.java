package net.pochi.pochimod.advancement;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.pochi.pochimod.nutrition.NutritionType;

/**
 * {@code pochimod:milestone} の id と、それを起こす場所。
 * 実績の JSON（data/pochimod/advancement/guide）から文字列で参照するので、値を変えないこと。
 */
public final class Milestones {

    /** バイタルチェックで体の状態を見た（VitalCheckItem） */
    public static final String VITAL_CHECK = "vital_check";
    /** 栄養のある食べ物を食べた（FoodEatEventHandler） */
    public static final String ATE_NUTRITION = "ate_nutrition";
    /** 精錬で食べ物の栄養が増えた（SmeltingNutritionHandler） */
    public static final String SMELTED_FOOD = "smelted_food";
    /** 栄養か水分が足りなくなり、不調が出た（VitalDebuffHandler） */
    public static final String DEFICIENCY = "deficiency";
    /** 栄養をとりすぎて、不調が出た（VitalDebuffHandler） */
    public static final String EXCESS = "excess";

    private Milestones() {}

    /** その栄養素を含む食べ物を食べた（例: nutrient_protein） */
    public static String nutrient(NutritionType type) {
        return "nutrient_" + type.getName();
    }

    /** サーバー側のプレイヤーなら実績の条件を満たしたと伝える。クライアントでは何もしない */
    public static void award(Player player, String id) {
        if (player instanceof ServerPlayer serverPlayer) {
            ModCriteriaTriggers.MILESTONE.get().trigger(serverPlayer, id);
        }
    }
}
