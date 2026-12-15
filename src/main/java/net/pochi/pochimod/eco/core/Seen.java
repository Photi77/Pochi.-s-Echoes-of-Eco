package net.pochi.pochimod.eco.core;

/**
 * 周りに見えたもの 1 つ。Minecraft の層が作って {@link Mind} に渡す。見えたものが「広告」を出す元になる。
 *
 * @param id          相手を見分ける番号（Minecraft の層が行動の相手を見つけるのに使う）。草は -1
 * @param kind        何として見えたか
 * @param species     相手の種（草とプレイヤーは ""）
 * @param dist        距離（ブロック）
 * @param baby        子か
 * @param rank        相手の順位（仲間だけ。0〜1、高いほど上）
 * @param strength    相手の今の強さ（体力と大人・子で変わる）
 * @param kin         親子か（自分の子、または自分の親）
 * @param attackedBy  この子を襲っている天敵の id（いなければ -1。仲間の子だけ）
 * @param isolated    群れから離れているか（獲物だけ）
 * @param doing       相手が今している行動。もとの AI で動いていてわからなければ null
 * @param doingTarget 相手の行動の相手の id（いなければ -1）
 * @param fear        相手の怖さ（仲間だけ。おびえは仲間にうつる）
 * @param contested   草だけ：上位の仲間がすぐ近くで食べている
 * @param ready       子を作れる状態か（仲間だけ）
 * @param hidden      水に潜んでいるか（天敵だけ。近くに来るまで気づかれにくい）
 */
public record Seen(int id, Kind kind, String species, double dist, boolean baby, double rank, double strength,
                   boolean kin, int attackedBy, boolean isolated, Action doing, int doingTarget, double fear, boolean contested, boolean ready, boolean hidden) {

    public Seen(int id, Kind kind, String species, double dist, boolean baby, double rank, double strength,
                boolean kin, int attackedBy, boolean isolated, Action doing, int doingTarget, double fear, boolean contested, boolean ready) {
        this(id, kind, species, dist, baby, rank, strength, kin, attackedBy, isolated, doing, doingTarget, fear, contested, ready, false);
    }

    /** 仲間ではないもの（ready は要らない） */
    public Seen(int id, Kind kind, String species, double dist, boolean baby, double rank, double strength,
                boolean kin, int attackedBy, boolean isolated, Action doing, int doingTarget, double fear, boolean contested) {
        this(id, kind, species, dist, baby, rank, strength, kin, attackedBy, isolated, doing, doingTarget, fear, contested, false);
    }

    public enum Kind {
        /** 食べられる草 */
        PLANT,
        /** 入れる水 */
        WATER,
        /** 獲物 */
        PREY,
        /** 自分を食べる動物 */
        PREDATOR,
        /** 同じ種の仲間 */
        MATE,
        /** プレイヤー */
        PLAYER,
        /** 食べないが、襲う相手（ヤマアラシにとってのクリーパーなど。元の標的選びが決める） */
        FOE,
        /** 今すぐできる特技 */
        SKILL,
        /** 今すぐできる、食事でもある特技 */
        MEAL_SKILL,
        /** 最近自分を攻撃してきた相手 */
        ATTACKER,
        /** 好物を手に持っているプレイヤー（怖がらず、ついて行く） */
        TEMPTER
    }

    public static Seen plant(double dist, boolean contested) {
        return new Seen(-1, Kind.PLANT, "", dist, false, 0, 0, false, -1, false, null, -1, 0, contested);
    }

    public static Seen water(double dist) {
        return new Seen(-1, Kind.WATER, "", dist, false, 0, 0, false, -1, false, null, -1, 0, false);
    }

    public static Seen tempter(int id, double dist) {
        return new Seen(id, Kind.TEMPTER, "", dist, false, 0, 0, false, -1, false, null, -1, 0, false);
    }

    public static Seen skill(boolean meal) {
        return new Seen(-1, meal ? Kind.MEAL_SKILL : Kind.SKILL, "", 0, false, 0, 0, false, -1, false, null, -1, 0, false);
    }

    /** 狩りをしているか。わからない相手は、しているとみなす */
    public boolean hunting() {
        return this.doing == null || this.doing == Action.HUNT;
    }
}
