package net.pochi.pochimod.nutrition;

import net.pochi.pochimod.PochiMod;
import net.pochi.pochimod.config.VitalConfig;

/**
 * 【開発用】栄養データの流れを追うためのログ。
 * vital.toml の debugNutritionLog=true のときだけ出力する（既定は OFF）。
 */
public final class NutritionDebug {

    private NutritionDebug() {}

    public static boolean enabled() {
        // 設定の読み込み前（起動直後など）に呼ばれても落ちないようにする
        return VitalConfig.SPEC.isLoaded() && VitalConfig.DEBUG_NUTRITION_LOG.get();
    }

    public static void log(String message, Object... args) {
        if (enabled()) {
            PochiMod.LOGGER.info("[NutritionDebug] " + message, args);
        }
    }
}
