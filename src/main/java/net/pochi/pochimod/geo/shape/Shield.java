package net.pochi.pochimod.geo.shape;

import net.pochi.pochimod.geo.GeoSample;
import net.pochi.pochimod.geo.HeightSource;
import net.pochi.pochimod.geo.Noise;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Shield volcanoes on land (see docs/landforms/shield.md), after Mauna Loa and the shields of Iceland
 * (Skjaldbreidur): runny basalt lava spreads far before it sets, so the volcano is a broad, low dome, a few
 * degrees steep, flat on top and steepening a little down its flanks. Lava comes out along two or three rift
 * zones as well as at the summit, so ridges run down from the top, with a line of pit craters along them; the
 * summit has sunk into a caldera with steep walls.
 *
 * One at most in a square of CELL, on a continent away from mountain belts; more often in a rift (Iceland,
 * East Africa). It is built on the ground, not instead of it. Before rivers (stage A).
 */
public final class Shield implements ShapeModule {
    public static final String ID = "shield_volcano";
    private static final int CELL = 11000;

    /** One volcano: centre, radius of its foot, height, rift zones (angles), caldera radius and depth. */
    public record Volcano(double x, double z, double radius, double height, double[] rifts,
                          double caldera, double depth, long seed) {}

    private record Cell(long cx, long cz) {}

    private static final Volcano NONE = new Volcano(0, 0, 0, 0, new double[0], 0, 0, 0);

    private final HeightSource base;
    private final java.util.function.BiPredicate<Double, Double> taken;   // ground other landforms stand on
    private final double chance, sea;
    private final long salt;
    private final ConcurrentHashMap<Cell, Volcano> volcanoes = new ConcurrentHashMap<>();

    public Shield(HeightSource base, double chance) { this(base, chance, (x, z) -> false); }

    /** taken: whether a volcano centred at (x, z) would stand on another landform (a canyon's plateau). */
    public Shield(HeightSource base, double chance, java.util.function.BiPredicate<Double, Double> taken) {
        this.base = base;
        this.taken = taken;
        this.chance = chance;
        this.sea = base.settings().seaLevel();
        this.salt = Noise.hash(base.settings().seed(), 103, 19);
    }

    /** The volcano of this square, or null. */
    public Volcano volcano(long cx, long cz) {
        Volcano v = volcanoes.computeIfAbsent(new Cell(cx, cz), k -> find(cx, cz));
        return v == NONE ? null : v;
    }

    /** Volcanoes whose centre lies in the area. */
    public List<Volcano> volcanoes(double minX, double minZ, double maxX, double maxZ) {
        List<Volcano> out = new ArrayList<>();
        for (long cz = Math.floorDiv((long) minZ, CELL); cz <= Math.floorDiv((long) maxZ, CELL); cz++)
            for (long cx = Math.floorDiv((long) minX, CELL); cx <= Math.floorDiv((long) maxX, CELL); cx++) {
                Volcano v = volcano(cx, cz);
                if (v != null && v.x >= minX && v.x <= maxX && v.z >= minZ && v.z <= maxZ) out.add(v);
            }
        return out;
    }

    private Volcano find(long cx, long cz) {
        double x = (cx + 0.35 + 0.3 * Noise.hash01(salt + 1, cx, cz)) * CELL;
        double z = (cz + 0.35 + 0.3 * Noise.hash01(salt + 2, cx, cz)) * CELL;
        GeoSample at = base.sample(x, z);
        // more likely in a rift
        double p = chance * (at.riftLand() > 0.1 ? 1.0 : 0.6);
        if (Noise.hash01(salt, cx, cz) >= p) return NONE;
        if (!at.continental() || at.uplift() > 0.2 || at.y() < sea + 8 || at.y() > sea + 150 || taken.test(x, z)) return NONE;
        long seed = Noise.hash(salt + 3, cx, cz);
        double r = 1200 + 800 * Noise.hash01(seed, 1, 0);
        // all of the foot on land
        for (int k = 0; k < 8; k++) {
            double a = k * Math.PI / 4;
            if (base.sample(x + r * Math.cos(a), z + r * Math.sin(a)).y() < sea + 3) return NONE;
        }
        double h = 90 + 60 * Noise.hash01(seed, 2, 0);
        int n = 2 + (int) (2 * Noise.hash01(seed, 3, 0));
        double[] rifts = new double[n];
        double a0 = 2 * Math.PI * Noise.hash01(seed, 4, 0);
        for (int i = 0; i < n; i++) rifts[i] = a0 + 2 * Math.PI * i / n + 0.6 * (Noise.hash01(seed, 5, i) - 0.5);
        double cal = 120 + 60 * Noise.hash01(seed, 6, 0), dep = 15 + 10 * Noise.hash01(seed, 7, 0);
        return new Volcano(x, z, r, h, rifts, cal, dep, seed);
    }

    @Override
    public double height(double x, double z, GeoSample s) {
        long cx = Math.floorDiv((long) Math.floor(x), CELL), cz = Math.floorDiv((long) Math.floor(z), CELL);
        double y = s.y();
        for (long j = cz - 1; j <= cz + 1; j++)
            for (long i = cx - 1; i <= cx + 1; i++) {
                Volcano v = volcano(i, j);
                if (v == null || Math.abs(x - v.x) > v.radius * 1.5 || Math.abs(z - v.z) > v.radius * 1.5) continue;   // the foot reaches 1.4 radius at most
                y += rise(v, x, z);
            }
        return y;
    }

    /** Whether (x, z) lies on a volcano (within its foot). */
    public boolean covers(double x, double z) {
        long cx = Math.floorDiv((long) Math.floor(x), CELL), cz = Math.floorDiv((long) Math.floor(z), CELL);
        for (long j = cz - 1; j <= cz + 1; j++)
            for (long i = cx - 1; i <= cx + 1; i++) {
                Volcano v = volcano(i, j);
                if (v != null && Math.hypot(x - v.x, z - v.z) < v.radius * 1.4 && rise(v, x, z) > 0) return true;
            }
        return false;
    }

    /** How far the volcano raises the ground at (x, z). */
    private double rise(Volcano v, double x, double z) {
        double dx = x - v.x, dz = z - v.z, r = Math.hypot(dx, dz), th = Math.atan2(dz, dx);
        double ridge = 0;
        for (double a : v.rifts) {
            double d = Math.atan2(Math.sin(th - a), Math.cos(th - a));
            ridge = Math.max(ridge, Math.exp(-(d / 0.2) * (d / 0.2)));
        }
        // the foot is lobed (lava flows reach further in some directions), further out along the rift zones
        double rad = v.radius * (1 + 0.18 * Noise.fbm(v.seed, 1.8 * Math.cos(th), 1.3 * Math.sin(th), 3)) * (1 + 0.15 * ridge);
        double t = r / rad;
        if (t >= 1) return 0;
        double h = v.height * Math.pow(1 - t, 1.5) * (1 + 1.5 * t);          // flat on top, steepening down the flanks
        h += v.height * 0.06 * ridge * Math.sin(Math.PI * Math.min(1, t * 1.2));
        h += 3 * Noise.fbm(v.seed + 1, x / 70.0, z / 70.0, 3) * 4 * t * (1 - t);   // lava flows
        // pit craters along the rift zones: every 180 blocks out from the summit, about half of them
        for (int j = 0; j < v.rifts.length; j++) {
            long k = Math.round(r / 180);
            if (k < 2 || Noise.hash01(v.seed + 2, j, k) >= 0.5) continue;
            double px = v.x + k * 180 * Math.cos(v.rifts[j]), pz = v.z + k * 180 * Math.sin(v.rifts[j]);
            double pr = 18 + 14 * Noise.hash01(v.seed + 3, j, k);
            double pd = Math.hypot(x - px, z - pz);
            if (pd < pr) h -= 8 * (1 - Math.pow(pd / pr, 4));
        }
        // the summit caldera: steep walls, a flat floor
        double cr = v.caldera * (1 + 0.15 * Noise.fbm(v.seed + 4, Math.cos(th), Math.sin(th), 2));
        if (r < cr * 1.15) h -= v.depth * (1 - Noise.smoothstep(0.85, 1.15, r / cr));
        return h;
    }
}
