package net.pochi.pochimod.eco.core;

import java.util.Map;
import java.util.TreeMap;
import java.util.random.RandomGenerator;

/**
 * 保存する頭の中身（性格・順位・たまる欲求・痛い目を見た相手の記憶）。Minecraft に依存しない。
 * 怖さ・今の行動・息切れなどは、そのときの周りで決まるので保存しない。
 */
public record MindState(Personality personality, double rank,
                        double hunger, double energy, double social, double curiosity, double status,
                        double mating, Map<String, Double> dread) {

    /** 生まれたばかりの子。性格は両親から受け継ぎ、順位は一番下から */
    public static MindState newborn(Mind a, Mind b, RandomGenerator random) {
        // 痛い目を見た相手のことは、親から半分だけ教わる
        Map<String, Double> taught = new TreeMap<>();
        for (Mind m : new Mind[]{a, b}) {
            m.save().dread().forEach((id, v) -> taught.merge(id, v * 0.5, Math::max));
        }
        return new MindState(Personality.inherit(a.personality(), b.personality(), random), 0.05 * random.nextDouble(),
                0.2, 0, 0, 0, 0, 0, taught);
    }
}
