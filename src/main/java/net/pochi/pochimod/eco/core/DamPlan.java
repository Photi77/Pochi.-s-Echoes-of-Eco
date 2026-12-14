package net.pochi.pochimod.eco.core;

import java.util.ArrayList;
import java.util.List;

/**
 * ビーバーのダムの場所と形。Minecraft に依存しない。
 * 川を岸から岸まで、まっすぐな 1 列でふさぐ。水面と、その 1 つ上の段は原木、水の中は泥（3 つに 1 つは原木）。
 *
 * @param x       一番小さい座標の列
 * @param z       同じ
 * @param alongX  ダムが x の向きに並ぶか（false なら z）
 * @param surface 水面のブロックの y
 * @param depths  列ごとの水の深さ（1 = 水面だけ）
 * @param before  一番上の段を、岸の上へのばす列の数（座標の小さい側。池の水が回り込まないようにする袖）
 * @param after   同じ（大きい側）
 */
public record DamPlan(int x, int z, boolean alongX, int surface, List<Integer> depths, int before, int after) {
    public static final int MIN_WIDTH = 3, MAX_WIDTH = 20, MAX_DEPTH = 5;
    /** ダムの前後に、最低これだけ水が続いていること（池の隅や、ただの水たまりには作らない） */
    private static final int CHANNEL = 3;

    /** 周りの水を調べる方法。Minecraft の層が用意する */
    public interface Water {
        /** その列の水の深さ。自然の岸なら {@link #BANK}、作ってはいけない所なら {@link #NO} */
        int depth(int x, int z);

        int BANK = 0, NO = -1;
    }

    public record Cell(int x, int y, int z, boolean log) {}

    public DamPlan withWings(int before, int after) {
        return new DamPlan(this.x, this.z, this.alongX, this.surface, this.depths, before, after);
    }

    public int width() {
        return this.depths.size();
    }

    /** 置くブロックの数（袖は、岸が高い所では要らないので多めの数） */
    public int size() {
        return this.depths.stream().mapToInt(d -> d + 1).sum() + this.before + this.after;
    }

    /** (x, z) を通るダムを 1 つ考える。作れなければ null */
    public static DamPlan through(Water water, int x, int z, int surface, boolean alongX) {
        int dx = alongX ? 1 : 0, dz = 1 - dx;
        int lo = reach(water, x, z, -dx, -dz), hi = reach(water, x, z, dx, dz);
        if (lo < 0 || hi < 0) {
            return null;
        }
        int width = lo + hi + 1;
        if (width < MIN_WIDTH || width > MAX_WIDTH) {
            return null;
        }
        int x0 = x - dx * lo, z0 = z - dz * lo;
        List<Integer> depths = new ArrayList<>();
        for (int i = 0; i < width; i++) {
            depths.add(water.depth(x0 + dx * i, z0 + dz * i));
        }
        // 真ん中の列の前後に、川が続いているか
        int mx = x0 + dx * (width / 2), mz = z0 + dz * (width / 2);
        for (int s = -1; s <= 1; s += 2) {
            for (int i = 1; i <= CHANNEL; i++) {
                if (water.depth(mx + dz * i * s, mz + dx * i * s) <= 0) {
                    return null;
                }
            }
        }
        return new DamPlan(x0, z0, alongX, surface, List.copyOf(depths), 0, 0);
    }

    /** 岸までの水の列の数。岸が無い・深すぎる・作れない所なら -1 */
    private static int reach(Water water, int x, int z, int dx, int dz) {
        for (int i = 0; i <= MAX_WIDTH; i++) {
            int d = water.depth(x + dx * i, z + dz * i);
            if (d == Water.BANK) {
                return i - 1;
            }
            if (d < 0 || d > MAX_DEPTH) {
                return -1;
            }
        }
        return -1;
    }

    /** 置く順番（下の段から、段ごとに両岸から真ん中へ） */
    public List<Cell> cells() {
        List<Cell> out = new ArrayList<>();
        int w = this.width();
        for (int up = 1 - MAX_DEPTH; up <= 1; up++) {
            for (int k = 0; k < w; k++) {
                int i = k % 2 == 0 ? k / 2 : w - 1 - k / 2;
                if (-up < this.depths.get(i)) {
                    out.add(new Cell(this.x + (this.alongX ? i : 0), this.surface + up, this.z + (this.alongX ? 0 : i),
                            up >= 0 || (i + up + 3 * MAX_DEPTH) % 3 == 0));
                }
            }
        }
        for (int i = 1; i <= Math.max(this.before, this.after); i++) {
            if (i <= this.before) {
                out.add(this.wing(-i));
            }
            if (i <= this.after) {
                out.add(this.wing(w - 1 + i));
            }
        }
        return out;
    }

    private Cell wing(int i) {
        return new Cell(this.x + (this.alongX ? i : 0), this.surface + 1, this.z + (this.alongX ? 0 : i), true);
    }
}
