package net.pochi.pochimod.geo.tree;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.SplittableRandom;

/**
 * The shape of a Huangshan pine (黄山松) for the tops of the Wulingyuan pillars (L-16): a short trunk that leans
 * and bends, long arms that reach out to one side more than the other, and flat pads of needles at their ends
 * and on the top. Only the shape: the blocks are chosen by the caller (spruce log and leaves).
 * <p>
 * Positions are relative to the base of the trunk (0, 0, 0 = the first log). Leaves are kept within 5 blocks
 * of a log, so they do not decay.
 */
public final class HuangshanPine {
    public enum Part { LOG_Y, LOG_X, LOG_Z, LEAVES }

    /** One block: x, y, z relative to the base. */
    public record Pos(int x, int y, int z) {}

    private HuangshanPine() {}

    /** The blocks of one tree; logs win over leaves where both fall. */
    public static Map<Pos, Part> grow(long seed) {
        SplittableRandom r = new SplittableRandom(seed);
        Map<Pos, Part> out = new LinkedHashMap<>();
        int height = 6 + r.nextInt(6);                       // 6..11
        double lean = r.nextDouble() * Math.PI * 2;          // the way the trunk leans
        double side = lean + (r.nextDouble() - 0.5) * 1.2;   // the way most arms reach (near the lean)
        double lx = Math.cos(lean), lz = Math.sin(lean);
        double leanRate = 0.12 + 0.18 * r.nextDouble();      // blocks across per block up

        // trunk: straight at the foot, then leaning; a kink now and then
        double fx = 0, fz = 0;
        int x = 0, z = 0;
        int[] tx = new int[height], tz = new int[height];
        for (int y = 0; y < height; y++) {
            if (y >= 2) { fx += lx * leanRate; fz += lz * leanRate; }
            int nx = (int) Math.round(fx), nz = (int) Math.round(fz);
            if (nx != x || nz != z) {
                // a step to the side: keep the trunk joined by a log beside the last one
                if (nx != x && nz != z) put(out, new Pos(nx, y - 1, z), Part.LOG_X);
                put(out, new Pos(nx, y - 1, nz), nx != x ? Part.LOG_X : Part.LOG_Z);
                x = nx; z = nz;
            }
            put(out, new Pos(x, y, z), Part.LOG_Y);
            tx[y] = x; tz[y] = z;
        }
        int topX = x, topZ = z, topY = height - 1;

        // arms: 2..4 tiers in the upper half, longer below, mostly toward "side"
        int lowest = Math.max(2, height / 2 - 1);
        int tiers = Math.max(1, Math.min(2 + r.nextInt(3), (topY - 2 - lowest) / 2 + 1));   // at least 2 apart
        for (int t = 0; t < tiers; t++) {
            int y = lowest + (int) Math.round((topY - 2 - lowest) * (tiers == 1 ? 0 : t / (double) (tiers - 1)));
            int arms = r.nextDouble() < 0.4 ? 2 : 1;
            for (int a = 0; a < arms; a++) {
                double dir = a == 0 ? side + (r.nextDouble() - 0.5) * 1.4
                        : side + Math.PI + (r.nextDouble() - 0.5) * 1.6;           // a short arm the other way
                int len = a == 0 ? 3 + r.nextInt(3) + (tiers - 1 - t) : 2 + r.nextInt(2);   // 3..7, the lowest longest
                arm(out, r, tx[y], y, tz[y], dir, len);
            }
        }

        // the top: a flat crown, a little wider toward "side"
        int cx = topX + (int) Math.round(Math.cos(side)), cz = topZ + (int) Math.round(Math.sin(side));
        pad(out, r, cx, topY + 1, cz, 3 + (r.nextDouble() < 0.4 ? 1 : 0));
        prune(out);
        return out;
    }

    /** A near-flat arm from (x, y, z), rising one block every few, ending in a pad of needles. */
    private static void arm(Map<Pos, Part> out, SplittableRandom r, int x0, int y0, int z0, double dir, int len) {
        double dx = Math.cos(dir), dz = Math.sin(dir);
        boolean alongX = Math.abs(dx) >= Math.abs(dz);
        int y = y0, lx = x0, lz = z0;
        for (int i = 1; i <= len; i++) {
            int x = x0 + (int) Math.round(dx * i), z = z0 + (int) Math.round(dz * i);
            if (i > 1 && r.nextDouble() < 0.25) y++;
            if (x != lx && z != lz) put(out, new Pos(x, y, lz), Part.LOG_X);   // keep the logs touching
            put(out, new Pos(x, y, z), alongX ? Part.LOG_X : Part.LOG_Z);
            // a small tuft on the way
            if (i >= 2 && i < len && r.nextDouble() < 0.35) leaf(out, x, y + 1, z);
            lx = x; lz = z;
        }
        pad(out, r, lx, y + 1, lz, 2 + (len >= 5 ? 1 : 0));
    }

    /** Leaves the game would let decay (not reached through leaves within 5 steps of a log) are dropped. */
    private static void prune(Map<Pos, Part> out) {
        Map<Pos, Integer> d = steps(out, 5);
        out.keySet().removeIf(p -> !d.containsKey(p));
    }

    /**
     * Each block's steps through leaves from the nearest log (0 for a log), as the game counts a leaf's
     * distance; blocks farther than max are left out.
     */
    public static Map<Pos, Integer> steps(Map<Pos, Part> tree, int max) {
        Map<Pos, Integer> d = new java.util.HashMap<>();
        java.util.ArrayDeque<Pos> q = new java.util.ArrayDeque<>();
        tree.forEach((p, part) -> { if (part != Part.LEAVES) { d.put(p, 0); q.add(p); } });
        int[][] nb = {{1,0,0},{-1,0,0},{0,1,0},{0,-1,0},{0,0,1},{0,0,-1}};
        while (!q.isEmpty()) {
            Pos p = q.poll();
            int k = d.get(p);
            if (k >= max) continue;
            for (int[] o : nb) {
                Pos n = new Pos(p.x() + o[0], p.y() + o[1], p.z() + o[2]);
                if (tree.get(n) == Part.LEAVES && !d.containsKey(n)) { d.put(n, k + 1); q.add(n); }
            }
        }
        return d;
    }

    /** A flat pad: a disc of radius rad at y, a smaller one above, a ragged edge. */
    private static void pad(Map<Pos, Part> out, SplittableRandom r, int cx, int y, int cz, int rad) {
        for (int dx = -rad; dx <= rad; dx++)
            for (int dz = -rad; dz <= rad; dz++) {
                double d = Math.sqrt(dx * dx + dz * dz);
                if (d <= rad + 0.3 && !(d > rad - 0.7 && r.nextDouble() < 0.35)) leaf(out, cx + dx, y, cz + dz);
                if (d <= rad - 1.6) leaf(out, cx + dx, y + 1, cz + dz);
            }
        // under the pad, right below its middle, so the pad does not float off the arm
        leaf(out, cx, y - 1, cz);
    }

    private static void leaf(Map<Pos, Part> out, int x, int y, int z) {
        out.putIfAbsent(new Pos(x, y, z), Part.LEAVES);
    }

    private static void put(Map<Pos, Part> out, Pos p, Part part) {
        out.put(p, part);
    }
}
