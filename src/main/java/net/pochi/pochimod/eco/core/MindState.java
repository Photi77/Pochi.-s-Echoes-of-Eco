package net.pochi.pochimod.eco.core;

import java.util.random.RandomGenerator;

/**
 * 保存する頭の中身（性格・順位・たまる欲求）。Minecraft に依存しない。
 * 怖さ・今の行動・息切れなどは、そのときの周りで決まるので保存しない。
 */
public record MindState(Personality personality, double rank,
                        double hunger, double energy, double social, double curiosity, double status,
                        double mating) {

    /** 生まれたばかりの子。性格は両親から受け継ぎ、順位は一番下から */
    public static MindState newborn(Mind a, Mind b, RandomGenerator random) {
        return new MindState(Personality.inherit(a.personality(), b.personality(), random), 0.05 * random.nextDouble(),
                0.2, 0, 0, 0, 0, 0);
    }
}
