package net.pochi.pochimod.geo.shape;

import net.pochi.pochimod.geo.GeoSettings;
import net.pochi.pochimod.geo.HeightSource;
import net.pochi.pochimod.geo.Noise;

import java.util.concurrent.ConcurrentHashMap;

/**
 * Dolines (sinkholes) on karst plateaus (see docs/landforms/doline.md). Rain that soaks into limestone
 * dissolves it where it drains down, and the ground sinks in round bowls: solution dolines, on average 42 m
 * across and 9 m deep in Slovenia, up to hundreds per km2 on level ground, and hardly any on slopes steeper
 * than 12 degrees. A few are collapse dolines: the roof of a cave fell in, leaving a deep pit with upright walls.
 *
 * Where: the limestone province (the same stand-in noise as the tower karst, until there is a geology field),
 * on ground well above the sea. One doline at most per square of `spacing`, decided at its centre.
 *
 * After rivers (GeoWorld lowers dry ground by sink()): the river step would fill every closed hollow as a
 * lake, but the water of a doline drains underground, so it is dug where the rivers cannot see it and stays
 * dry. Beside rivers and lakes it fades out, so that their water does not run in.
 */
public final class Doline {
    public static final String ID = "doline";
    private static final double STEEP = Math.tan(Math.toRadians(12));  // no dolines on steeper ground
    private static final double ABOVE = 25, BELOW_TOP = 180;          // the plateau: this far above the sea
    private static final double FLOOR = 4;                            // the floor stays at least this far above the sea
    private static final int MAX_CACHED = 1 << 16;

    private final HeightSource base;
    private final DolineSettings set;
    private final double sea;
    private final long seed, rock;
    private final ConcurrentHashMap<Long, double[]> cells = new ConcurrentHashMap<>();

    public Doline(HeightSource base, DolineSettings settings) {
        GeoSettings g = base.settings();
        this.base = base;
        this.set = settings;
        this.sea = g.seaLevel();
        this.seed = Noise.hash(g.seed(), ID.hashCode(), 7);
        this.rock = Noise.hash(g.seed(), 96, 1);                      // the tower karst's limestone province
    }

    /** How much of a karst plateau (x, z) is: 0 outside the limestone province, 1 well inside it. */
    public double province(double x, double z) {
        return Noise.smoothstep(0.15, 0.25, Noise.fbm(rock, x / 4200.0, z / 4200.0, 2));
    }

    /** The doline of a cell: {x, z, radius, depth, collapse (1/0)}, or an empty array if it has none. */
    private double[] cell(long i, long j) {
        long key = i * 0x9E3779B97F4A7C15L ^ j;
        double[] d = cells.get(key);
        if (d != null) return d;
        d = make(i, j);
        if (cells.size() > MAX_CACHED) cells.clear();
        cells.put(key, d);
        return d;
    }

    private double[] make(long i, long j) {
        long h = Noise.hash(seed, i, j);
        double x = (i + 0.15 + 0.7 * Noise.hash01(h, 1, 0)) * set.spacing();
        double z = (j + 0.15 + 0.7 * Noise.hash01(h, 2, 0)) * set.spacing();
        double k = province(x, z);
        if (k <= 0 || Noise.hash01(h, 3, 0) > 0.85 * k) return new double[0];
        boolean collapse = Noise.hash01(h, 4, 0) < set.collapse();
        double r = collapse ? 15 + 20 * Noise.hash01(h, 5, 0)
                : set.radiusMin() + (set.radiusMax() - set.radiusMin()) * Math.pow(Noise.hash01(h, 5, 0), 1.4);
        double y = base.sample(x, z).y();
        if (y < sea + ABOVE || y > sea + BELOW_TOP) return new double[0];
        // level ground only
        double sx = (base.sample(x + r, z).y() - base.sample(x - r, z).y()) / (2 * r);
        double sz = (base.sample(x, z + r).y() - base.sample(x, z - r).y()) / (2 * r);
        if (Math.hypot(sx, sz) > STEEP) return new double[0];
        double depth = collapse ? 25 + 20 * Noise.hash01(h, 6, 0)
                : 2 * r * set.depth() * (0.85 + 0.3 * Noise.hash01(h, 6, 0));
        depth = Math.min(depth, y - sea - FLOOR);
        if (depth < 2) return new double[0];
        return new double[]{x, z, r, depth, collapse ? 1 : 0, h};
    }

    /** How far the dolines lower the ground at (x, z). */
    public double sink(double x, double z) {
        double cell = set.spacing();
        long ci = (long) Math.floor(x / cell), cj = (long) Math.floor(z / cell);
        double sink = 0;
        for (long j = cj - 1; j <= cj + 1; j++)
            for (long i = ci - 1; i <= ci + 1; i++) {
                double[] d = cell(i, j);
                if (d.length == 0) continue;
                double dx = x - d[0], dz = z - d[1];
                if (dx * dx + dz * dz >= d[2] * d[2] * 1.3) continue;
                // the outline is not a perfect circle
                double th = Math.atan2(dz, dx);
                double r = d[2] * (1 + 0.12 * Noise.fbm((long) d[5], 1.5 * Math.cos(th), 1.5 * Math.sin(th), 2));
                double q = Math.sqrt(dx * dx + dz * dz) / r;
                if (q >= 1) continue;
                double s = d[4] > 0 ? d[3] * (1 - Math.pow(q, 8))           // a pit with upright walls
                        : d[3] * Math.pow(1 - q * q, 1.5);                   // a bowl, steepest half way up
                sink = Math.max(sink, s);
            }
        return sink;
    }

    /** The ground at (x, z) with the dolines dug into it: never below FLOOR above the sea. */
    public double lower(double ground, double x, double z) {
        if (ground < sea + ABOVE - 10) return ground;
        double d = sink(x, z);
        return d > 0 ? Math.max(ground - d, Math.min(ground, sea + FLOOR)) : ground;
    }
}
