package net.pochi.pochimod.event;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.pochi.pochimod.attachment.ModAttachments;
import net.pochi.pochimod.config.VitalConfig;
import net.pochi.pochimod.nutrition.PlayerVitalData;

/**
 * 栄養素平均値をバニラ満腹度に同期するハンドラ。
 *
 * ロジック（NUTRITION_HUNGER_SYNC_INTERVAL ticks ごと、サーバーサイドのみ）:
 *   avg / fullAvg = ratio → targetFood = ratio × 20
 *   currentFood < targetFood → FoodData.eat() で hunger 補充
 *   currentFood > targetFood → FoodData.setFoodLevel() で hunger 強制カット
 */
public class NutritionHungerSyncHandler {

    @SubscribeEvent
    public void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        if (!VitalConfig.ENABLE_NUTRITION_HUNGER_SYNC.get()) return;

        int interval = VitalConfig.NUTRITION_HUNGER_SYNC_INTERVAL.get();
        if (player.tickCount % interval != 0) return;

        PlayerVitalData vitalData = player.getData(ModAttachments.PLAYER_VITAL);
        float avg     = (float) vitalData.getAverageNutrition();
        float fullAvg = VitalConfig.NUTRITION_FULL_AVERAGE.get().floatValue();
        float ratio   = Math.min(1.0f, Math.max(0.0f, avg / fullAvg));

        int targetFood  = (int) (ratio * 20);
        int currentFood = player.getFoodData().getFoodLevel();

        if (currentFood < targetFood) {
            player.getFoodData().eat(targetFood - currentFood, ratio * 0.8f);
        } else if (currentFood > targetFood) {
            player.getFoodData().setFoodLevel(targetFood);
        }
    }
}
