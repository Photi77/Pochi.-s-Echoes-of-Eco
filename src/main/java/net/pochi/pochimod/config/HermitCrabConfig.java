package net.pochi.pochimod.config;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * ヤドカリチャレンジシステムの設定
 */
public class HermitCrabConfig {

    public static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    public static final ModConfigSpec SPEC;

    // ========== general ==========
    public static final ModConfigSpec.BooleanValue ENABLE_HERMIT_CRAB_SYSTEM;
    public static final ModConfigSpec.BooleanValue ENABLE_RANDOM_SPAWN_BLOCK;

    // ========== production ==========
    public static final ModConfigSpec.BooleanValue ENABLE_BURST_PRODUCTION;
    public static final ModConfigSpec.DoubleValue BURST_CHANCE;
    public static final ModConfigSpec.IntValue BURST_DURATION_MIN;
    public static final ModConfigSpec.IntValue BURST_DURATION_MAX;
    public static final ModConfigSpec.IntValue BURST_INTERVAL;

    // ========== taming ==========
    public static final ModConfigSpec.BooleanValue ENABLE_TAMING;
    public static final ModConfigSpec.DoubleValue TAME_HP_THRESHOLD;

    // ========== block_attacks ==========
    public static final ModConfigSpec.BooleanValue ENABLE_BLOCK_ATTACKS;
    public static final ModConfigSpec.BooleanValue ENABLE_TNT_ATTACK;
    public static final ModConfigSpec.BooleanValue ENABLE_MAGMA_ATTACK;
    public static final ModConfigSpec.BooleanValue ENABLE_GRAVITY_ATTACK;
    public static final ModConfigSpec.BooleanValue ENABLE_FIRE_ATTACK;
    public static final ModConfigSpec.BooleanValue ENABLE_SAND_ATTACK;
    public static final ModConfigSpec.BooleanValue ENABLE_CACTUS_ATTACK;
    public static final ModConfigSpec.BooleanValue ENABLE_OBSIDIAN_ATTACK;

    static {
        BUILDER.push("general");

        ENABLE_HERMIT_CRAB_SYSTEM = BUILDER
                .comment("Enable the hermit crab challenge system entirely")
                .define("enable_hermit_crab_system", true);

        ENABLE_RANDOM_SPAWN_BLOCK = BUILDER
                .comment("Assign a random block to each hermit crab on spawn")
                .define("enable_random_spawn_block", true);

        BUILDER.pop();
        BUILDER.push("production");

        ENABLE_BURST_PRODUCTION = BUILDER
                .comment("Enable burst production mode (rapid item drops)")
                .define("enable_burst_production", true);

        BURST_CHANCE = BUILDER
                .comment("Probability of triggering burst mode after each normal drop (0.0-1.0)")
                .defineInRange("burst_chance", 0.1, 0.0, 1.0);

        BURST_DURATION_MIN = BUILDER
                .comment("Minimum burst duration in ticks")
                .defineInRange("burst_duration_min", 100, 60, 600);

        BURST_DURATION_MAX = BUILDER
                .comment("Maximum burst duration in ticks")
                .defineInRange("burst_duration_max", 200, 60, 600);

        BURST_INTERVAL = BUILDER
                .comment("Interval between drops during burst mode (ticks)")
                .defineInRange("burst_interval", 20, 5, 60);

        BUILDER.pop();
        BUILDER.push("taming");

        ENABLE_TAMING = BUILDER
                .comment("Enable taming hermit crabs with salmon when HP is low")
                .define("enable_taming", true);

        TAME_HP_THRESHOLD = BUILDER
                .comment("HP ratio threshold below which the crab becomes tamable (0.05-0.5)")
                .defineInRange("tame_hp_threshold", 0.2, 0.05, 0.5);

        BUILDER.pop();
        BUILDER.push("block_attacks");

        ENABLE_BLOCK_ATTACKS = BUILDER
                .comment("Enable block-based special attacks")
                .define("enable_block_attacks", true);

        ENABLE_TNT_ATTACK = BUILDER
                .comment("Enable TNT throwing attack")
                .define("enable_tnt_attack", true);

        ENABLE_MAGMA_ATTACK = BUILDER
                .comment("Enable magma block ground conversion attack")
                .define("enable_magma_attack", true);

        ENABLE_GRAVITY_ATTACK = BUILDER
                .comment("Enable anvil drop / obsidian debuff attack")
                .define("enable_gravity_attack", true);

        ENABLE_FIRE_ATTACK = BUILDER
                .comment("Enable fire placement ground attack")
                .define("enable_fire_attack", true);

        ENABLE_SAND_ATTACK = BUILDER
                .comment("Enable falling sand/gravel attack")
                .define("enable_sand_attack", true);

        ENABLE_CACTUS_ATTACK = BUILDER
                .comment("Enable cactus proximity damage attack")
                .define("enable_cactus_attack", true);

        ENABLE_OBSIDIAN_ATTACK = BUILDER
                .comment("Enable obsidian debuff attack (resistance + knockback resistance)")
                .define("enable_obsidian_attack", true);

        BUILDER.pop();
        SPEC = BUILDER.build();
    }
}
