package net.pochi.pochimod.config;

import net.minecraft.world.Difficulty;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.pochi.pochimod.config.ActionCost.Every;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import static net.pochi.pochimod.nutrition.NutritionType.*;

/**
 * バイタルシステムの設定。一覧は docs/nutrition_numbers.md
 */
public class VitalConfig {

    public static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    public static final ModConfigSpec SPEC;

    // ========== 時間経過での自然減少 ==========
    public static final ModConfigSpec.IntValue HYDRATION_DEPLETION_RATE;
    public static final ModConfigSpec.IntValue NUTRITION_DEPLETION_RATE;
    public static final ModConfigSpec.IntValue DEPLETION_INTERVAL;

    // ========== アクション消費の有効/無効 ==========
    public static final ModConfigSpec.BooleanValue ENABLE_ACTION_CONSUMPTION;

    // ========== 行動ごとの消費 ==========
    public static final ActionCost SPRINT;
    public static final ModConfigSpec.IntValue SPRINT_HYDRATION_INTERVAL;
    public static final ModConfigSpec.IntValue SPRINT_HYDRATION_COST;
    public static final ActionCost SWIM;
    public static final ModConfigSpec.IntValue SWIM_HYDRATION_INTERVAL;
    public static final ModConfigSpec.IntValue SWIM_HYDRATION_COST;
    public static final ActionCost JUMP;
    public static final ActionCost BLOCK_BREAK;
    public static final ActionCost ATTACK;
    public static final ActionCost DAMAGE;
    public static final ActionCost CLIMB;

    // ========== 難易度スケーリング ==========
    public static final ModConfigSpec.BooleanValue SCALE_WITH_DIFFICULTY;
    public static final Map<Difficulty, ModConfigSpec.DoubleValue> DIFFICULTY_MULTIPLIERS = new EnumMap<>(Difficulty.class);

    // ========== デバフ効果 ==========
    public static final ModConfigSpec.BooleanValue ENABLE_DEFICIENCY_EFFECTS;
    public static final ModConfigSpec.BooleanValue ENABLE_HYDRATION_DEBUFFS;
    public static final ModConfigSpec.BooleanValue ENABLE_NUTRITION_DEBUFFS;
    public static final ModConfigSpec.BooleanValue ENABLE_EXCESS_EFFECTS;
    public static final ModConfigSpec.IntValue EFFECT_CHECK_INTERVAL;
    public static final ModConfigSpec.IntValue EFFECT_DURATION;
    public static final ModConfigSpec.IntValue DEFICIENCY_MILD;
    public static final ModConfigSpec.IntValue DEFICIENCY_MODERATE;
    public static final ModConfigSpec.IntValue DEFICIENCY_SEVERE;
    public static final ModConfigSpec.IntValue EXCESS_MILD;
    public static final ModConfigSpec.IntValue EXCESS_MODERATE;
    public static final ModConfigSpec.IntValue EXCESS_SEVERE;
    public static final ModConfigSpec.IntValue RESPAWN_MINIMUM;

    // ========== 加工 ==========
    public static final ModConfigSpec.DoubleValue SMELTING_MULTIPLIER;

    // ========== 尻尾ベルト ==========
    public static final ModConfigSpec.DoubleValue TAIL_MAX_NUTRITION;
    public static final ModConfigSpec.DoubleValue TAIL_RESTORE_PER_TICK;
    public static final ModConfigSpec.IntValue TAIL_REGENERATION_TICKS;
    public static final ModConfigSpec.IntValue TAIL_AUTOTOMY_DURABILITY;
    public static final ModConfigSpec.DoubleValue TAIL_AUTOTOMY_HEALTH;
    public static final ModConfigSpec.IntValue TAIL_MANUAL_TICKS;
    public static final ModConfigSpec.IntValue TAIL_INVULNERABLE_TICKS;
    public static final ModConfigSpec.IntValue TAIL_SPEED_TICKS;
    public static final ModConfigSpec.IntValue TAIL_SPEED_AMPLIFIER;
    /** 蓄えた栄養の量ごとの速度ボーナス（多い順） */
    public static final List<TailSpeed> TAIL_SPEEDS;
    public static final ModConfigSpec.DoubleValue TAIL_REGENERATION_SPEED;

    public record TailSpeed(ModConfigSpec.DoubleValue nutrition, ModConfigSpec.DoubleValue bonus) {}

    // ========== 栄養→空腹度同期 ==========
    public static final ModConfigSpec.BooleanValue ENABLE_NUTRITION_HUNGER_SYNC;
    public static final ModConfigSpec.IntValue NUTRITION_HUNGER_SYNC_INTERVAL;
    public static final ModConfigSpec.DoubleValue NUTRITION_FULL_AVERAGE;

    // ========== 開発用 ==========
    public static final ModConfigSpec.BooleanValue DEBUG_NUTRITION_LOG;

    //モード
    //public static final ModConfigSpec.ConfigValue<HungerSystemMode> HUNGER_SYSTEM_MODE;

    static {
        BUILDER.push("Vital System Configuration");

        // ===== 時間経過での自然減少 =====
        BUILDER.comment("Natural Depletion Over Time");

        HYDRATION_DEPLETION_RATE = BUILDER
                .comment("How much hydration depletes per interval (default: 1)")
                .defineInRange("hydrationDepletionRate", 1, 0, 100);

        NUTRITION_DEPLETION_RATE = BUILDER
                .comment("How much nutrition depletes per interval (default: 1)")
                .comment("Applied to all nutrients equally including lipid")
                .defineInRange("nutritionDepletionRate", 1, 0, 100);

        DEPLETION_INTERVAL = BUILDER
                .comment("Interval between depletions in ticks (20 ticks = 1 second)")
                .comment("Default: 1200 ticks = 60 seconds (20 times a day)")
                .defineInRange("depletionInterval", 1200, 20, 24000);

        // ===== アクション消費 =====
        BUILDER.comment(" ");
        BUILDER.comment("Action-Based Consumption");

        ENABLE_ACTION_CONSUMPTION = BUILDER
                .comment("Enable additional consumption during actions")
                .define("enableActionConsumption", true);

        // ===== ダッシュ =====
        BUILDER.comment(" ");
        BUILDER.comment("Sprint Settings (continuous running)");
        BUILDER.comment("Vanilla: Can sprint for ~13 minutes continuously");
        SPRINT = ActionCost.define(BUILDER, "sprint", Every.ticks(400), Map.of(CARBOHYDRATE, 1, LIPID, 1));
        SPRINT_HYDRATION_INTERVAL = BUILDER
                .comment("How often to consume hydration while sprinting (ticks)")
                .comment("Default: 160 = 8 seconds (vanilla equivalent)")
                .defineInRange("sprintHydrationInterval", 160, 20, 1200);
        SPRINT_HYDRATION_COST = BUILDER
                .comment("Hydration cost per sprint interval")
                .defineInRange("sprintHydrationCost", 1, 0, 100);

        // ===== 水泳 =====
        BUILDER.comment(" ");
        BUILDER.comment("Swim Settings");
        BUILDER.comment("Vanilla: Very slow consumption while swimming");
        SWIM = ActionCost.define(BUILDER, "swim", Every.ticks(200), Map.of(LIPID, 1, MINERAL, 1));
        SWIM_HYDRATION_INTERVAL = BUILDER
                .comment("How often to consume hydration while swimming (ticks)")
                .comment("Default: 800 = 40 seconds (vanilla equivalent)")
                .defineInRange("swimHydrationInterval", 800, 20, 2400);
        SWIM_HYDRATION_COST = BUILDER
                .comment("Hydration cost per swim interval")
                .defineInRange("swimHydrationCost", 1, 0, 100);

        // ===== ジャンプ =====
        BUILDER.comment(" ");
        BUILDER.comment("Jump Settings");
        BUILDER.comment("Vanilla: ~800 jumps to deplete food bar");
        JUMP = ActionCost.define(BUILDER, "jump", Every.times(40, 100), Map.of(CARBOHYDRATE, 1));

        // ===== ブロック破壊 =====
        BUILDER.comment(" ");
        BUILDER.comment("Block Break Settings");
        BUILDER.comment("Vanilla: ~8000 block (without tools) to deplete food bar");
        BLOCK_BREAK = ActionCost.define(BUILDER, "blockBreak", Every.times(60, 1000),
                Map.of(CARBOHYDRATE, 1, MINERAL, 1));

        // ===== 攻撃 =====
        BUILDER.comment(" ");
        BUILDER.comment("Attack Settings");
        BUILDER.comment("Vanilla: ~400 attacks to deplete food bar");
        ATTACK = ActionCost.define(BUILDER, "attack", Every.times(10, 100),
                Map.of(CARBOHYDRATE, 1, PROTEIN, 1));

        // ===== ダメージ =====
        BUILDER.comment(" ");
        BUILDER.comment("Damage Received Settings");
        DAMAGE = ActionCost.define(BUILDER, "damage", null, Map.of(PROTEIN, 1, VITAMIN, 1));

        // ===== クライミング =====
        BUILDER.comment(" ");
        BUILDER.comment("Climbing Settings (ladders, vines)");
        CLIMB = ActionCost.define(BUILDER, "climb", Every.ticks(100), Map.of(PROTEIN, 1));

        // ===== 難易度スケーリング =====
        BUILDER.comment(" ");
        BUILDER.comment("Difficulty Scaling");

        SCALE_WITH_DIFFICULTY = BUILDER
                .comment("Scale depletion rates with game difficulty")
                .comment("Peaceful=0.5x, Easy=1x, Normal=1.5x, Hard=2x. Fractions are carried over")
                .define("scaleWithDifficulty", true);
        difficulty(Difficulty.PEACEFUL, 0.5);
        difficulty(Difficulty.EASY, 1.0);
        difficulty(Difficulty.NORMAL, 1.5);
        difficulty(Difficulty.HARD, 2.0);

        // ===== デバフ効果 =====
        BUILDER.comment(" ");
        BUILDER.comment("Deficiency Effects (debuffs when stats are low)");

        ENABLE_DEFICIENCY_EFFECTS = BUILDER
                .comment("Enable debuff effects when vital stats are low")
                .define("enableDeficiencyEffects", true);

        ENABLE_HYDRATION_DEBUFFS = BUILDER
                .comment("Enable debuffs from low hydration")
                .define("enableHydrationDebuffs", true);

        ENABLE_NUTRITION_DEBUFFS = BUILDER
                .comment("Enable debuffs from low nutrition")
                .define("enableNutritionDebuffs", true);

        ENABLE_EXCESS_EFFECTS = BUILDER
                .comment("Enable debuffs from excess nutrition (over 120/150)")
                .comment("Lipid excess causes movement slowdown (obesity), carb excess causes hunger, etc.")
                .define("enableExcessEffects", true);
        EFFECT_CHECK_INTERVAL = BUILDER
                .comment("How often the effects are checked (ticks)")
                .defineInRange("effectCheckInterval", 100, 1, 24000);
        EFFECT_DURATION = BUILDER
                .comment("How long an effect lasts (ticks). Keep it longer than effectCheckInterval")
                .defineInRange("effectDuration", 120, 1, 24000);
        DEFICIENCY_MILD = BUILDER
                .comment("Deficiency levels: a value at or below these is mild / moderate / severe (nutrition 0-150, hydration 0-100)")
                .defineInRange("deficiencyMild", 30, 0, 150);
        DEFICIENCY_MODERATE = BUILDER.defineInRange("deficiencyModerate", 15, 0, 150);
        DEFICIENCY_SEVERE = BUILDER.defineInRange("deficiencySevere", 5, 0, 150);
        EXCESS_MILD = BUILDER
                .comment("Excess levels: a value above these is mild / moderate / severe (nutrition only)")
                .defineInRange("excessMild", 120, 0, 150);
        EXCESS_MODERATE = BUILDER.defineInRange("excessModerate", 135, 0, 150);
        EXCESS_SEVERE = BUILDER.defineInRange("excessSevere", 145, 0, 150);
        RESPAWN_MINIMUM = BUILDER
                .comment("After death, nutrition and hydration below this are raised to this (0 = keep them as they were)")
                .defineInRange("respawnMinimum", 40, 0, 100);

        // ===== 加工 =====
        BUILDER.comment(" ");
        BUILDER.comment("Processing");
        SMELTING_MULTIPLIER = BUILDER
                .comment("Nutrition of smelted food = nutrition of the ingredient x this")
                .defineInRange("smeltingMultiplier", 1.5, 0.0, 10.0);

        // ===== 尻尾ベルト =====
        BUILDER.comment(" ");
        BUILDER.comment("Leopard Gecko Tail Belt (its durability is fixed in code)");
        TAIL_MAX_NUTRITION = BUILDER.comment("Nutrition the tail can store").defineInRange("tailMaxNutrition", 20.0, 0.1, 1000.0);
        TAIL_RESTORE_PER_TICK = BUILDER
                .comment("Stored nutrition used per tick to restore one hunger point")
                .defineInRange("tailRestorePerTick", 0.05, 0.0, 1000.0);
        TAIL_REGENERATION_TICKS = BUILDER.comment("Regeneration after dropping the tail (ticks)")
                .defineInRange("tailRegenerationTicks", 1200, 1, 72000);
        TAIL_AUTOTOMY_DURABILITY = BUILDER.comment("Durability used to drop the tail")
                .defineInRange("tailAutotomyDurability", 50, 0, 10000);
        TAIL_AUTOTOMY_HEALTH = BUILDER.comment("The tail is dropped automatically at this share of max health")
                .defineInRange("tailAutotomyHealth", 0.3, 0.0, 1.0);
        TAIL_MANUAL_TICKS = BUILDER.comment("How long to hold sneak to drop the tail (ticks)")
                .defineInRange("tailManualTicks", 40, 1, 1200);
        TAIL_INVULNERABLE_TICKS = BUILDER.comment("Invulnerability after dropping the tail (ticks)")
                .defineInRange("tailInvulnerableTicks", 60, 0, 1200);
        TAIL_SPEED_TICKS = BUILDER.comment("Speed effect after dropping the tail (ticks, amplifier)")
                .defineInRange("tailSpeedTicks", 100, 0, 1200);
        TAIL_SPEED_AMPLIFIER = BUILDER.defineInRange("tailSpeedAmplifier", 2, 0, 255);
        TAIL_SPEEDS = List.of(tailSpeed(3, 15.0, 0.20), tailSpeed(2, 10.0, 0.10), tailSpeed(1, 5.0, 0.05));
        TAIL_REGENERATION_SPEED = BUILDER.comment("Speed bonus (negative: penalty) while the tail regenerates")
                .defineInRange("tailRegenerationSpeed", -0.20, -1.0, 1.0);

        // ===== 栄養→空腹度同期 =====
        BUILDER.comment(" ");
        BUILDER.comment("Nutrition to Hunger Sync");

        ENABLE_NUTRITION_HUNGER_SYNC = BUILDER
                .comment("Sync nutrition average to vanilla hunger bar")
                .define("enableNutritionHungerSync", false);

        NUTRITION_HUNGER_SYNC_INTERVAL = BUILDER
                .comment("Interval in ticks for nutrition-hunger sync")
                .defineInRange("nutritionHungerSyncInterval", 100, 1, 24000);

        NUTRITION_FULL_AVERAGE = BUILDER
                .comment("Nutrition average value considered 'full' (maps to hunger=20)")
                .defineInRange("nutritionFullAverage", 100.0, 1.0, 1000.0);

        // ===== 開発用 =====
        BUILDER.comment(" ");
        BUILDER.comment("Development / Debug");

        DEBUG_NUTRITION_LOG = BUILDER
                .comment("[DEV] Log nutrition data flow (sync, eating, Vital Check GUI). Keep false in normal play.")
                .define("debugNutritionLog", false);

        ////モード
        //BUILDER.comment(" ");
        //BUILDER.comment("Hunger System Integration");
        //BUILDER.comment("How to handle vanilla hunger system:");
        //BUILDER.comment("  vanilla: Vanilla hunger works normally (not recommended with this mod)");
        //BUILDER.comment("  coexist: Both hunger and nutrition work (best for mod compatibility)");
        //BUILDER.comment("  nutrition_only: Disable hunger, use nutrition only (single-player recommended)");
//
        //HUNGER_SYSTEM_MODE = BUILDER
        //        .comment("Hunger system mode")
        //        .defineEnum("hungerSystemMode", HungerSystemMode.COEXIST);


        BUILDER.pop();
        SPEC = BUILDER.build();
    }

    private static void difficulty(Difficulty difficulty, double value) {
        String key = difficulty.getKey();
        DIFFICULTY_MULTIPLIERS.put(difficulty, BUILDER
                .defineInRange("difficulty" + Character.toUpperCase(key.charAt(0)) + key.substring(1), value, 0.0, 100.0));
    }

    private static TailSpeed tailSpeed(int tier, double nutrition, double bonus) {
        return new TailSpeed(
                BUILDER.comment("Speed tier " + tier + ": from this much stored nutrition, with this bonus")
                        .defineInRange("tailSpeedTier" + tier + "Nutrition", nutrition, 0.0, 1000.0),
                BUILDER.defineInRange("tailSpeedTier" + tier + "Bonus", bonus, -1.0, 10.0));
    }
}
