package net.pochi.pochimod.eco.core;

import java.util.Set;

/**
 * 一部の種だけが持つ特別な性質。Minecraft に依存しない。{@code Traits.NONE.eating(...).flying(...)} のように重ねて作る。
 *
 * @param youngPrey 子だけをねらう動物の id（大人は大きすぎて襲わない）
 * @param spines    針のダメージ。0 より大きい種の大人は、逃げるより背を向けて身構え、襲った相手は痛い目を見る
 * @param skin      針の痛さの受け方（1 がふつう。皮の厚い動物ほど小さい）
 * @param bathes    水浴びをしたがるか
 * @param ambushes  水に潜んで待ち伏せるか（水の中では気づかれにくく、近くに来た獲物だけを襲う）
 * @param breath    息の続く時間（秒）。0 より大きい種は、深い所まで潜る
 * @param forage    何を食べるか（{@link Species#grazer} の種だけ）
 * @param wings     飛び続けられる時間（秒）。0 なら飛ばない
 * @param airSpeed  飛ぶ速さ（ブロック / tick）。水だけで暮らす種で 0 より大きければ、泳ぐ速さ
 * @param walkRange 飛ばずに歩いて行く距離（ブロック）。0 なら、地面を歩かない
 * @param plunges   空から水に飛び込んで魚をとるか
 * @param aquatic   水の中だけで暮らすか（魚など）
 */
public record Traits(Set<String> youngPrey, double spines, double skin, boolean bathes, boolean ambushes, double breath,
                     Forage forage, double wings, double airSpeed, double walkRange, boolean plunges, boolean aquatic) {
    public static final Traits NONE = new Traits(Set.of(), 0, 1, false, false, 0, Forage.GRASS, 0, 0, 0, false, false);

    public static Traits youngHunter(double skin, String... youngPrey) {
        return new Traits(Set.of(youngPrey), 0, skin, false, false, 0, Forage.GRASS, 0, 0, 0, false, false);
    }

    public static Traits spiny(double spines) {
        return new Traits(Set.of(), spines, 1, false, false, 0, Forage.GRASS, 0, 0, 0, false, false);
    }

    public static Traits bather() {
        return new Traits(Set.of(), 0, 1, true, false, 0, Forage.GRASS, 0, 0, 0, false, false);
    }

    public static Traits ambusher(String... youngPrey) {
        return new Traits(Set.of(youngPrey), 0, 0.5, false, true, 0, Forage.GRASS, 0, 0, 0, false, false);
    }

    /** 水辺で暮らし、潜って魚をとる動物 */
    public static Traits diver(double breath) {
        return new Traits(Set.of(), 0, 1, true, false, breath, Forage.GRASS, 0, 0, 0, false, false);
    }

    /** 水の中だけで暮らす動物 */
    public static Traits fish() {
        return new Traits(Set.of(), 0, 1, false, false, 0, Forage.WATER, 0, 0, 0, false, true);
    }

    /** 元の移動では、ほとんど泳げない小さな魚。speed は 1 tick に進むブロック */
    public static Traits smallFish(double speed) {
        return new Traits(Set.of(), 0, 1, false, false, 0, Forage.WATER, 0, speed, 0, false, true);
    }

    public static Traits eats(Forage food) {
        return NONE.eating(food);
    }

    /** 飛ぶ動物。wings は飛び続けられる秒数、speed は 1 tick に進むブロック、walkRange は歩いて行く距離 */
    public static Traits flyer(double wings, double speed, double walkRange) {
        return new Traits(Set.of(), 0, 1, false, false, 0, Forage.GROUND, wings, speed, walkRange, false, false);
    }

    public Traits eating(Forage food) {
        return new Traits(this.youngPrey, this.spines, this.skin, this.bathes, this.ambushes, this.breath, food,
                this.wings, this.airSpeed, this.walkRange, this.plunges, this.aquatic);
    }

    public Traits hunting(String... youngPrey) {
        return new Traits(Set.of(youngPrey), this.spines, this.skin, this.bathes, this.ambushes, this.breath, this.forage,
                this.wings, this.airSpeed, this.walkRange, this.plunges, this.aquatic);
    }

    public Traits plunging() {
        return new Traits(this.youngPrey, this.spines, this.skin, this.bathes, this.ambushes, this.breath, this.forage,
                this.wings, this.airSpeed, this.walkRange, true, this.aquatic);
    }

    public boolean dives() {
        return this.breath > 0;
    }

    public boolean flies() {
        return this.wings > 0;
    }
}
