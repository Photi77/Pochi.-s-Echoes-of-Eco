package net.pochi.pochimod.eco.core;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.TreeMap;

/**
 * 土地 1 つ分（128×128 ブロック）の「豊かさ」。Minecraft に依存しない。
 *
 * <p>動物はプレイヤーの近くでしか動かないので、見えていない周りの土地にどれだけその種がいるかを、
 * 種ごとに 0〜1 の数で持つ。目の前の動物が食べられたり狩られたりすると減り、時間がたつと戻る。
 * 目の前にその種が少なくなると、豊かさに応じて外から数匹やって来る。
 * <ul>
 *   <li>草食は 1 に向かって増え、天敵が豊かなほど増えにくい</li>
 *   <li>肉食は、獲物の豊かさに向かって増減する（獲物が減った土地からは、天敵もいなくなる）</li>
 *   <li>0 になっても、遠くから少しずつ戻る</li>
 * </ul>
 * ここに入るのは、その土地で新しい AI の動物がいたことのある種だけ。
 */
public final class Habitat {
    /** はじめて記録する種の豊かさ */
    private static final double START = 0.6;
    /** 1 日あたりの増え方：草食、肉食、遠くから戻る分 */
    private static final double GRAZER_GROWTH = 0.8, HUNTER_GROWTH = 0.5, TRICKLE = 0.03;
    /** 天敵の豊かさが 1 のとき、1 日に減る割合 */
    private static final double PREDATION = 0.4;
    /** この AI で動かない獲物（魚）の豊かさ */
    private static final double UNTRACKED_PREY = 0.7;
    /** 離れていた間の計算は、この日数まで */
    private static final double MAX_DAYS = 60;

    private final Map<String, Double> richness = new TreeMap<>();

    public Map<String, Double> richness() {
        return Collections.unmodifiableMap(this.richness);
    }

    public Collection<String> species() {
        return this.richness.keySet();
    }

    public double get(String id) {
        return this.richness.getOrDefault(id, 0.0);
    }

    public void set(String id, double v) {
        this.richness.put(id, Needs.clamp(v));
    }

    /** この種がこの土地にいる。はじめてなら true */
    public boolean note(String id) {
        return this.richness.putIfAbsent(id, START) == null;
    }

    /** days 日分進める（離れていた間もまとめて進む） */
    public void advance(double days) {
        double left = Math.min(days, MAX_DAYS);
        while (left > 0) {
            double dt = Math.min(left, 0.25);
            left -= dt;
            Map<String, Double> before = new TreeMap<>(this.richness);
            for (Map.Entry<String, Double> e : before.entrySet()) {
                Species s = EcoSpecies.get(e.getKey());
                if (s == null) {
                    continue;
                }
                double a = e.getValue(), d;
                if (!s.isHunter()) {
                    d = GRAZER_GROWTH * a * (1 - a);
                } else {
                    double food = s.grazer() ? UNTRACKED_PREY : 0; // 獲物がいなくても、ほかの物を食べて暮らせる
                    for (String p : s.prey()) {
                        // 魚など、この AI で動かない獲物は記録が無いので、いつもほどほどにいるとみなす
                        food = Math.max(food, EcoSpecies.get(p) == null ? UNTRACKED_PREY : before.getOrDefault(p, 0.0));
                    }
                    for (String p : s.traits().youngPrey()) {
                        food = Math.max(food, 0.5 * before.getOrDefault(p, 0.0)); // 子だけなので半分
                    }
                    d = HUNTER_GROWTH * a * (food - a);
                }
                for (Map.Entry<String, Double> o : before.entrySet()) {
                    Species hunter = EcoSpecies.get(o.getKey());
                    if (hunter != null && hunter.huntsAny(e.getKey())) {
                        d -= PREDATION * (hunter.eats(e.getKey(), false) ? 1 : 0.5) * o.getValue() * a;
                    }
                }
                this.set(e.getKey(), a + (d + TRICKLE * (1 - a)) * dt);
            }
        }
    }

    /** 1 匹分の重さ。上限の数が少ない種ほど、1 匹の増減が大きい */
    private static double one(String id) {
        Species s = EcoSpecies.get(id);
        return s != null ? 1.0 / (2.5 * s.crowd()) : 0;
    }

    private void change(String id, double n) {
        if (this.richness.containsKey(id)) {
            this.set(id, this.get(id) + n * one(id));
        }
    }

    /** 食べられた・狩られた */
    public void died(String id) { this.change(id, -1); }
    /** 子が生まれた */
    public void born(String id) { this.change(id, 0.5); }
    /** この土地の外へ旅立った（周りの土地に加わる） */
    public void left(String id) { this.change(id, 1); }
    /** 外から来て、目の前の動物になった */
    public void arrived(String id, int n) { this.change(id, -0.5 * n); }

    /**
     * 外から来るなら、その数。来なければ 0。1 分に 1 回、種ごとに呼ぶ。
     * @param here  近くにいる同じ種の数
     * @param prey  近くにいる獲物の数（草食なら使わない）
     * @param roll  0〜1 の乱数
     */
    public int arrivals(String id, int here, int prey, double roll) {
        Species s = EcoSpecies.get(id);
        double a = this.get(id);
        if (s == null || here >= s.crowd() * a * 0.35 || roll >= 0.15 * a) {
            return 0;
        }
        int n = s.group() == Species.GroupStyle.SOLITARY && s.isHunter() ? 1 : (s.group() == Species.GroupStyle.SOLITARY ? 2 : 3);
        n = Math.min(n, s.crowd() - here);
        if (s.isHunter() && prey < s.preyNeed() * (here + n)) {
            return 0; // 獲物が足りない土地には来ない
        }
        return n;
    }
}
