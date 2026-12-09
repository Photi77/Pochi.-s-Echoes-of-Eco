package net.pochi.pochimod.geo.shape;

import net.pochi.pochimod.geo.HeightSource;
import net.pochi.pochimod.geo.Noise;

import java.util.concurrent.ConcurrentHashMap;

/**
 * Sea cliffs and sea stacks (see docs/landforms/sea_cliff.md), after the chalk of Etretat and the Seven
 * Sisters and the limestone of the Twelve Apostles: where the waves cut back into a plateau, the coast is a
 * wall standing straight out of the sea, and pieces of it left behind stand offshore as pillars.
 *
 * After rivers (GeoWorld): in a cliff-coast province, dry ground near the sea is raised to the height of the
 * plateau, so that the shore becomes a cliff; streams keep their valleys down to the sea (notches in the cliff),
 * because the ground beside rivers and lakes is not raised. In the shallow sea off such a coast a few pillars
 * stand, as high as the cliff or lower.
 */
public final class SeaCliff {
    public static final String ID = "sea_cliff";
    public static final double REACH = 260;          // how far inland the plateau is raised (blocks)
    private static final double STACK_CELL = 70;     // at most one stack in a square of this size
    private static final int MAX_CACHED = 1 << 16;

    private final HeightSource base;
    private final double sea, chance;
    private final long seed;
    private final ConcurrentHashMap<Long, double[]> stacks = new ConcurrentHashMap<>();

    /** chance: about this share of coasts are cliff coasts. */
    public SeaCliff(HeightSource base, double chance) {
        this.base = base;
        this.sea = base.settings().seaLevel();
        this.chance = chance;
        this.seed = Noise.hash(base.settings().seed(), 105, 23);
    }

    /** 0..1: how much of a cliff coast (x, z) is. */
    public double province(double x, double z) {
        double n = 0.5 + 0.5 * Noise.fbm(seed, x / 4000.0, z / 4000.0, 2);
        double bar = 1 - chance;
        return Noise.smoothstep(bar - 0.05, bar + 0.05, n);
    }

    /** Height of the cliff top above the sea here: 16 to 36, changing along the coast. */
    public double height(double x, double z) {
        return 16 + 20 * (0.5 + 0.5 * Noise.fbm(seed + 1, x / 900.0, z / 900.0, 2));
    }

    /**
     * The ground of dry land at (x, z), y before: raised to the plateau near the sea (seaDistance blocks away),
     * less beside rivers and lakes (bank blocks away).
     */
    public double raise(double y, double x, double z, double seaDistance, double bank) {
        double k = province(x, z);
        if (k <= 0 || seaDistance >= REACH) return y;
        double inland = 1 - Noise.smoothstep(REACH * 0.55, REACH, seaDistance);
        double away = Noise.smoothstep(4, 18, bank);
        double top = sea + height(x, z) * k * inland;
        // the plateau's edge is ragged; small bays where it is lower
        top += 3 * Noise.fbm(seed + 2, x / 60.0, z / 60.0, 2);
        return Math.max(y, y + (top - y) * away);
    }

    /** The top of a sea stack standing at (x, z), or NaN where there is none. */
    public double stack(double x, double z) {
        long ci = (long) Math.floor(x / STACK_CELL), cj = (long) Math.floor(z / STACK_CELL);
        double best = Double.NaN;
        for (long j = cj - 1; j <= cj + 1; j++)
            for (long i = ci - 1; i <= ci + 1; i++) {
                double[] s = cell(i, j);
                if (s.length == 0) continue;
                double dx = x - s[0], dz = z - s[1];
                double th = Math.atan2(dz, dx);
                double r = s[2] * (1 + 0.25 * Noise.fbm((long) s[4], 1.3 * Math.cos(th), 1.3 * Math.sin(th), 2));
                double q = Math.hypot(dx, dz) / r;
                if (q >= 1) continue;
                double top = s[3] * (1 - Math.pow(q, 8)) + sea * Math.pow(q, 8);
                if (Double.isNaN(best) || top > best) best = top;
            }
        return best;
    }

    /** {x, z, radius, top, seed} of the stack of a square, or empty. */
    private double[] cell(long i, long j) {
        long key = i * 0x9E3779B97F4A7C15L ^ j;
        double[] d = stacks.get(key);
        if (d != null) return d;
        d = make(i, j);
        if (stacks.size() > MAX_CACHED) stacks.clear();
        stacks.put(key, d);
        return d;
    }

    private double[] make(long i, long j) {
        long h = Noise.hash(seed + 3, i, j);
        if (Noise.hash01(h, 1, 0) > 0.35) return new double[0];
        double x = (i + 0.2 + 0.6 * Noise.hash01(h, 2, 0)) * STACK_CELL, z = (j + 0.2 + 0.6 * Noise.hash01(h, 3, 0)) * STACK_CELL;
        double k = province(x, z);
        if (k < 0.5) return new double[0];
        // in shallow sea, with the cliff coast close by
        double y = base.sample(x, z).y();
        if (y > sea - 1 || y < sea - 12) return new double[0];
        boolean land = false;
        for (int a = 0; a < 8 && !land; a++)
            for (double r = 40; r <= 150 && !land; r += 55)
                land = base.sample(x + r * Math.cos(a * Math.PI / 4), z + r * Math.sin(a * Math.PI / 4)).y() > sea + 2;
        if (!land) return new double[0];
        double radius = 6 + 8 * Noise.hash01(h, 4, 0);
        double top = sea + height(x, z) * k * (0.5 + 0.5 * Noise.hash01(h, 5, 0));
        return new double[]{x, z, radius, top, h};
    }
}
