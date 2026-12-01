package net.pochi.pochimod.config;

import net.neoforged.neoforge.common.ModConfigSpec;
import net.pochi.pochimod.nutrition.NutritionType;

import java.util.EnumMap;
import java.util.Map;

/**
 * 1つの行動で減る栄養の設定。「every 回（または tick）ごとに costs を減らす」。
 * 設定のキーは、行動名＋栄養素名＋Cost（例：sprintCarbohydrateCost）。
 * 栄養素は enum に足すだけで、ここにもキーができる（既定は 0）。
 */
public final class ActionCost {

    private final ModConfigSpec.IntValue every;      // null = 毎回
    private final Map<NutritionType, ModConfigSpec.IntValue> costs = new EnumMap<>(NutritionType.class);

    private ActionCost(ModConfigSpec.IntValue every) { this.every = every; }

    /** 何回（何 tick）ごとに減らすか */
    public int every() { return every == null ? 1 : every.get(); }

    /** 1回に減る量（0 の栄養素は含まない） */
    public Map<NutritionType, Integer> costs() {
        Map<NutritionType, Integer> result = new EnumMap<>(NutritionType.class);
        costs.forEach((type, value) -> {
            if (value.get() > 0) result.put(type, value.get());
        });
        return result;
    }

    /**
     * 設定に1つの行動を加える。
     * @param name     行動名（キーの先頭）
     * @param every    間隔のキーと既定値と上限。毎回なら null
     * @param defaults 栄養素ごとの既定値（書かないものは 0）
     */
    static ActionCost define(ModConfigSpec.Builder builder, String name, Every every, Map<NutritionType, Integer> defaults) {
        ActionCost cost = new ActionCost(every == null ? null
                : builder.comment(every.comment).defineInRange(name + every.key, every.value, 1, every.max));
        for (NutritionType type : NutritionType.values()) {
            String key = type.getName();
            cost.costs.put(type, builder
                    .comment(Character.toUpperCase(key.charAt(0)) + key.substring(1) + " cost each time")
                    .defineInRange(name + Character.toUpperCase(key.charAt(0)) + key.substring(1) + "Cost",
                            defaults.getOrDefault(type, 0), 0, 100));
        }
        return cost;
    }

    record Every(String key, int value, int max, String comment) {
        /** tick 単位の間隔 */
        static Every ticks(int value) {
            return new Every("NutritionInterval", value, 1200, "How often to consume nutrition (ticks, 20 = 1 second)");
        }

        /** 回数 */
        static Every times(int value, int max) {
            return new Every("CounterThreshold", value, max, "Consume nutrition every N times");
        }
    }
}
