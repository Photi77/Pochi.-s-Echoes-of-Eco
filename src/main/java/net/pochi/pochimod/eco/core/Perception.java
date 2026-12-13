package net.pochi.pochimod.eco.core;

import java.util.List;

/**
 * そのときの周りの様子。Minecraft の層が作って {@link Mind} に渡す。
 *
 * @param self        自分の id（天敵のねらいが自分かどうかを見分ける）
 * @param seen        見えたもの
 * @param day         昼か
 * @param groupDist   仲間の真ん中までの距離（仲間がいなければ {@link #NONE}）
 * @param healthFrac  自分の体力の割合（0〜1）
 * @param preyAround   見える範囲より広い土地（半径 32）にいる獲物の数
 * @param rivalsAround 同じ広さにいる、同じ種の大人の数（自分も入れる）
 */
public record Perception(int self, List<Seen> seen, boolean day, double groupDist, double healthFrac, int preyAround, int rivalsAround) {
    public static final double NONE = Double.POSITIVE_INFINITY;
}
