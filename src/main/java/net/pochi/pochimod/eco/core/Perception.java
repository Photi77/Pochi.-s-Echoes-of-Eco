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
 */
public record Perception(int self, List<Seen> seen, boolean day, double groupDist, double healthFrac) {
    public static final double NONE = Double.POSITIVE_INFINITY;
}
