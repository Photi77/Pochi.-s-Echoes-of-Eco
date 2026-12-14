package net.pochi.pochimod.eco.core;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * ダムの上流にできる池の形。Minecraft に依存しない。
 * 水面を 1 段だけ上げる。水がダムの横から下流へ回り込む所は、ダムの一番上の段を岸の上へのばして（袖）止める。
 * 建物にかかる所や、広がりすぎる所には作らない。
 *
 * @param dam   袖を足したダム
 * @param cells 水にする列（ダムに近い行から）。y はどれも {@link #y}
 */
public record PondPlan(DamPlan dam, int y, List<Col> cells) {
    /** 上流へ広がる長さ、広さ（列の数）、水につかる陸の広さの上限 */
    public static final int MAX_LENGTH = 24, MIN_LENGTH = 5, MAX_AREA = 400, MAX_LAND = 200;
    /** これより狭ければ池とみなさない */
    private static final int MIN_AREA = 20;
    /** 片側の袖の長さの上限 */
    private static final int MAX_WING = 8;
    /** 池の上流の端から水が流れる長さ（この先まで、こぼれてはいけない物が無いか見る） */
    private static final int TAIL = 7;

    public record Col(int x, int z) {}

    /** 池の水面の高さ（ダムの水面の 1 つ上）で、列がどうなっているか */
    public enum Ground {
        /** 水が止まる（地面・ダム・木） */
        WALL,
        /** 空いていて、下が川の水 */
        WATER,
        /** 空いていて、下が自然の地面 */
        LAND,
        /** もう水がある（川の 1 段上の水面） */
        HIGHER,
        /** 水を入れてはいけない（建物・段差の下など） */
        NO
    }

    public interface Terrain {
        Ground at(int x, int z);
    }

    /** 上流側を選んで池の形を決める。作れなければ null */
    public static PondPlan behind(DamPlan dam, Terrain terrain) {
        Map<Col, Ground> seen = new HashMap<>();
        Terrain cached = (x, z) -> seen.computeIfAbsent(new Col(x, z), c -> terrain.at(x, z));
        int a = slope(dam, cached, 1), b = slope(dam, cached, -1);
        // 1 段上の水面がある側が上流、落ちている側が下流。どちらも平らなら、広い池になる側
        if (a != b) {
            return grow(dam, cached, a > b ? 1 : -1);
        }
        PondPlan p = grow(dam, cached, 1), q = grow(dam, cached, -1);
        return p == null ? q : q == null || p.cells.size() >= q.cells.size() ? p : q;
    }

    /** 川の真ん中をたどって、上がっているか（1）下がっているか（-1）平らか（0） */
    private static int slope(DamPlan dam, Terrain terrain, int side) {
        int half = dam.width() / 2;
        for (int t = 1; t <= MAX_LENGTH + TAIL; t++) {
            Ground g = at(dam, terrain, half, t * side);
            if (g == Ground.HIGHER) {
                return 1;
            }
            if (g == Ground.NO) {
                return -1;
            }
            if (g != Ground.WATER) {
                return 0;
            }
        }
        return 0;
    }

    /** ダムに沿った位置 i と、ダムからの距離 t の列 */
    private static Col col(DamPlan dam, int i, int t) {
        return dam.alongX() ? new Col(dam.x() + i, dam.z() + t) : new Col(dam.x() + t, dam.z() + i);
    }

    /** 列がダムから何行目か */
    public static int row(DamPlan dam, Col c) {
        return Math.abs(dam.alongX() ? c.z - dam.z() : c.x - dam.x());
    }

    private static Ground at(DamPlan dam, Terrain terrain, int i, int t) {
        Col c = col(dam, i, t);
        return terrain.at(c.x, c.z);
    }

    private static PondPlan grow(DamPlan dam, Terrain terrain, int side) {
        for (int length = MAX_LENGTH; length >= MIN_LENGTH; length--) {
            PondPlan p = flood(dam, terrain, side, length);
            if (p != null) {
                return p;
            }
        }
        return null;
    }

    private static PondPlan flood(DamPlan dam, Terrain terrain, int side, int length) {
        List<Col> cells = new ArrayList<>();
        Set<Col> seen = new HashSet<>();
        ArrayDeque<int[]> open = new ArrayDeque<>();
        for (int i = 0; i < dam.width(); i++) {
            open.add(new int[]{i, 1});
            seen.add(new Col(i, 1));
        }
        int land = 0, before = dam.before(), after = dam.after(), w = dam.width();
        while (!open.isEmpty()) {
            int[] p = open.poll();
            int i = p[0], t = p[1];
            if (t == 0 && i >= -before && i < w + after) {
                continue; // ダムそのもの
            }
            Ground g = at(dam, terrain, i, t * side);
            if (g == Ground.NO) {
                return null;
            }
            if (g == Ground.WALL || g == Ground.HIGHER) {
                continue;
            }
            if (t == 0) {
                // ダムの横から下流へ回り込む。袖で止める
                if (g == Ground.WATER || i < -MAX_WING || i >= w + MAX_WING) {
                    return null;
                }
                before = Math.max(before, -i);
                after = Math.max(after, i - w + 1);
                continue;
            }
            if (t > length) {
                if (g == Ground.LAND && t == length + 1) {
                    return null; // 池の端が陸だと、水が岸の上へ流れ出る
                }
                if (t > length + TAIL || g == Ground.LAND) {
                    continue;
                }
            } else {
                cells.add(col(dam, i, t * side));
                if (cells.size() > MAX_AREA || g == Ground.LAND && ++land > MAX_LAND) {
                    return null;
                }
            }
            for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                // 端より先からは、池の中へ戻らない
                if (t > length && t + d[1] <= length) {
                    continue;
                }
                if (seen.add(new Col(i + d[0], t + d[1]))) {
                    open.add(new int[]{i + d[0], t + d[1]});
                }
            }
        }
        if (cells.size() < MIN_AREA) {
            return null;
        }
        cells.sort(Comparator.comparingInt(c -> row(dam, c)));
        return new PondPlan(dam.withWings(before, after), dam.surface() + 1, List.copyOf(cells));
    }
}
