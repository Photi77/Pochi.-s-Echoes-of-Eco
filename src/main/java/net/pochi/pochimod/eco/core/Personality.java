package net.pochi.pochimod.eco.core;

import java.util.random.RandomGenerator;

/**
 * 個体の性格。どれも 0〜1。Minecraft に依存しない。
 * 種の表では「その種の真ん中の値」として使い、個体はその前後でばらつく（{@link #vary}）。
 *
 * @param boldness    大胆さ。高いと天敵を怖がりにくく、子を守るために立ち向かい、反撃する
 * @param sociability 社交性。高いと仲間の近くにいたがり、ついて行く・一緒に過ごす
 * @param parental    親の愛情。子が襲われたときに守りたい強さ
 * @param aggression  攻撃性。順位を上げたがり、満腹でも狩りをすることがある
 */
public record Personality(double boldness, double sociability, double parental, double aggression) {

    public static Personality of(double boldness, double sociability, double parental, double aggression) {
        return new Personality(boldness, sociability, parental, aggression);
    }

    /** 種の真ん中の値から、個体の性格を作る（それぞれ ±0.25 の範囲でばらつく） */
    public Personality vary(RandomGenerator random) {
        return new Personality(jitter(this.boldness, random), jitter(this.sociability, random),
                jitter(this.parental, random), jitter(this.aggression, random));
    }

    /** 両親から受け継ぐ。性質ごとに父寄り・母寄りが決まり、そこから少し（±0.1）ずれる */
    public static Personality inherit(Personality a, Personality b, RandomGenerator random) {
        return new Personality(mix(a.boldness, b.boldness, random), mix(a.sociability, b.sociability, random),
                mix(a.parental, b.parental, random), mix(a.aggression, b.aggression, random));
    }

    private static double mix(double a, double b, RandomGenerator random) {
        double t = random.nextDouble();
        double v = a * t + b * (1 - t) + (random.nextDouble() + random.nextDouble() - 1.0) * 0.1;
        return v < 0 ? 0 : (v > 1 ? 1 : v);
    }

    private static double jitter(double base, RandomGenerator random) {
        double v = base + (random.nextDouble() + random.nextDouble() - 1.0) * 0.25;
        return v < 0 ? 0 : (v > 1 ? 1 : v);
    }
}
