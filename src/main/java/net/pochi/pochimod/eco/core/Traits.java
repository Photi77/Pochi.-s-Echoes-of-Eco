package net.pochi.pochimod.eco.core;

import java.util.Set;

/**
 * 一部の種だけが持つ特別な性質。Minecraft に依存しない。
 *
 * @param youngPrey 子だけをねらう動物の id（大人は大きすぎて襲わない）
 * @param spines    針のダメージ。0 より大きい種の大人は、逃げるより背を向けて身構え、襲った相手は痛い目を見る
 * @param skin      針の痛さの受け方（1 がふつう。皮の厚い動物ほど小さい）
 * @param bathes    水浴びをしたがるか
 * @param ambushes  水に潜んで待ち伏せるか（水の中では気づかれにくく、近くに来た獲物だけを襲う）
 * @param breath   息の続く時間（秒）。0 より大きい種は、深い所まで潜る
 */
public record Traits(Set<String> youngPrey, double spines, double skin, boolean bathes, boolean ambushes, double breath) {
    public static final Traits NONE = new Traits(Set.of(), 0, 1, false, false, 0);

    public static Traits youngHunter(double skin, String... youngPrey) {
        return new Traits(Set.of(youngPrey), 0, skin, false, false, 0);
    }

    public static Traits spiny(double spines) {
        return new Traits(Set.of(), spines, 1, false, false, 0);
    }

    public static Traits bather() {
        return new Traits(Set.of(), 0, 1, true, false, 0);
    }

    public static Traits ambusher() {
        return new Traits(Set.of(), 0, 0.5, false, true, 0);
    }

    /** 水辺で暮らし、潜って魚をとる動物 */
    public static Traits diver(double breath) {
        return new Traits(Set.of(), 0, 1, true, false, breath);
    }

    public boolean dives() {
        return this.breath > 0;
    }
}
