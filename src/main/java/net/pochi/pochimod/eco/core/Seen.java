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
 * @param hunting     狩りをしているか（天敵・仲間）。もとの AI で動いている相手は true とみなす
 * @param huntTarget  狩っている相手の id（仲間だけ。いなければ -1）
 * @param contested   草だけ：上位の仲間がすぐ近くで食べている
 */
public record Seen(int id, Kind kind, String species, double dist, boolean baby, double rank, double strength,
                   boolean kin, int attackedBy, boolean isolated, boolean hunting, int huntTarget, boolean contested) {

    public enum Kind {
        /** 食べられる草 */
        PLANT,
        /** 獲物 */
        PREY,
        /** 自分を食べる動物 */
        PREDATOR,
        /** 同じ種の仲間 */
        MATE,
        /** プレイヤー */
        PLAYER,
        /** 最近自分を攻撃してきた相手 */
        ATTACKER
    }

    public static Seen plant(double dist, boolean contested) {
        return new Seen(-1, Kind.PLANT, "", dist, false, 0, 0, false, -1, false, false, -1, contested);
    }
}
