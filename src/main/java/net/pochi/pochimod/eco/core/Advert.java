package net.pochi.pochimod.eco.core;

/**
 * 「この行動をすると、これだけ良い」という広告。周りのもの（草・獲物・天敵・仲間・子）や自分自身が出し、
 * {@link Mind} が点の高いものから選ぶ。
 *
 * @param action 行動
 * @param target 相手の id（{@link Seen#id()}）。相手がいない行動は -1、群れの真ん中へ向かうときは {@link #CENTER}
 * @param score  点
 */
public record Advert(Action action, int target, double score) {
    public static final int CENTER = -2;

    public boolean sameAs(Advert other) {
        return other != null && other.action == this.action && other.target == this.target;
    }
}
