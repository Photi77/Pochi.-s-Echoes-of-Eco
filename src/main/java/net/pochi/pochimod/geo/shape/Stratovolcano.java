package net.pochi.pochimod.geo.shape;

import net.pochi.pochimod.geo.GeoSample;
import net.pochi.pochimod.geo.GeoSettings;
import net.pochi.pochimod.geo.HeightSource;
import net.pochi.pochimod.geo.Noise;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Stratovolcanoes on volcanic arcs (stage A): concave cones with a summit crater, radial gullies and
 * sometimes a parasitic cone. Rivers are routed afterwards, so they run off the cone radially.
 *
 * Placement: one try per square of SPACING. The try takes the best of four points by the arc value
 * of GeoSample, and stands only where the arc is strong. Close cones exclude each other by rank,
 * looking at candidates only, so the result does not depend on the order of questions.
 * Cones that are not too close may overlap; they then merge like real volcano groups.
 */
public final class Stratovolcano implements ShapeModule {
    public static final String ID = "stratovolcano";
    public static final int SPACING = 1400;
    public static final int MAX_RADIUS = 1300;          // 1.07 x this < SPACING, so the 3x3 squares around a point are enough
    private static final double MIN_GAP = 0.6;          // centres closer than this share of the radii sum exclude
    private static final double BLEND = 14;             // smooth max width where the cone meets the ground
    private static final int MAX_CACHED = 1 << 15;

    /** One volcano. Heights are relative to level, the ground it stands on. */
    public record Cone(double x, double z, double radius, double height, double level, double crater, double craterDepth,
                       int gullies, double gullyDepth, boolean island, long seed,
                       double px, double pz, double pRadius, double pHeight) {
        public double summit() { return level + height; }
    }

    private record Cell(long cx, long cz) {}

    private final HeightSource base;
    private final StratovolcanoSettings set;
    private final double chance;
    private final long salt;
    private final GeoSettings gs;
    private final ConcurrentHashMap<Cell, Optional<Cone>> candidates = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<Cell, Optional<Cone>> standing = new ConcurrentHashMap<>();
    private final ThreadLocal<Near> near = ThreadLocal.withInitial(Near::new);

    /** @param base the ground before any shape module; sites are chosen from it alone */
    public Stratovolcano(HeightSource base, StratovolcanoSettings settings, double chance) {
        if (settings.radiusMax() > MAX_RADIUS) throw new IllegalArgumentException("radiusMax > " + MAX_RADIUS);
        this.base = base;
        this.set = settings;
        this.chance = chance;
        this.gs = base.settings();
        this.salt = Noise.hash(gs.seed(), ID.hashCode(), 91);
    }

    // ------------------------------------------------------------------ height

    @Override
    public double height(double x, double z, GeoSample s) {
        Cone[] around = near.get().around(this, square(x), square(z));
        double y = s.y();
        boolean hit = false;
        for (Cone c : around) {
            if (c == null) continue;
            double dx = x - c.x, dz = z - c.z;
            if (dx * dx + dz * dz >= c.radius * c.radius * 1.1449) continue;     // 1.07 r: the most the outline bulges
            double v = cone(c, x, z);
            if (v <= y - BLEND) continue;
            y = smoothMax(y, v);
            hit = true;
        }
        return hit ? y : s.y();
    }

    /** Height of one cone at (x, z), or -infinity outside its foot. */
    private static double cone(Cone c, double x, double z) {
        double dx = x - c.x, dz = z - c.z, r = Math.sqrt(dx * dx + dz * dz);
        double th = Math.atan2(dz, dx), cs = Math.cos(th), sn = Math.sin(th);
        // the foot is not a circle: lobes of old lava and debris
        double rad = c.radius * (1 + 0.14 * Math.max(-0.5, Math.min(0.5, Noise.fbm(c.seed, 1.4 * cs, 1.4 * sn, 3))));
        double u = r / rad;
        if (u >= 1) return Double.NEGATIVE_INFINITY;
        double rc = c.crater / 2, uc = rc / rad;
        double h;
        if (r <= rc) {
            double q = r / rc;
            h = c.height - c.craterDepth * (1 - q * q);
        } else {
            double t = (1 - u) / (1 - uc);
            h = c.height * t * t;                                     // concave: steep summit, long gentle foot
            // a slight shoulder below the rim, so the summit is not a needle
            h += c.height * 0.05 * Noise.smoothstep(uc, uc + 0.12, u) * (1 - Noise.smoothstep(uc + 0.12, uc + 0.35, u));
            // radial gullies: main ones from high up, shorter side ones lower down
            if (u > uc + 0.04 && u < 0.98) {
                double bend = 45 * Noise.fbm(c.seed + 1, x / 260.0, z / 260.0, 3) + 12 * Noise.fbm(c.seed + 4, x / 70.0, z / 70.0, 2);
                double a = th + bend / Math.max(r, 1);
                double g = gullies(c, a, r, u, c.gullies, 31, uc + 0.04, 0.25)
                        + 0.6 * gullies(c, a, r, u, 2 * c.gullies + 3, 37, 0.42, 0.25);
                double along = 0.7 + 0.6 * (0.5 + 0.5 * Noise.fbm(c.seed + 2, x / 160.0, z / 160.0, 2));
                h -= c.gullyDepth * g * along;
            }
            // rough flows on the lower slope
            h += 3.5 * Noise.fbm(c.seed + 3, x / 55.0, z / 55.0, 3) * Noise.smoothstep(uc, uc + 0.2, u) * (1 - u);
        }
        if (c.pRadius > 0) {
            double pr = Math.hypot(x - c.px, z - c.pz);
            if (pr < c.pRadius) {
                double t = 1 - pr / c.pRadius;
                double base = c.height * sq(Math.max(0, (1 - Math.hypot(c.px - c.x, c.pz - c.z) / c.radius) / (1 - uc)));
                double top = base + c.pHeight * t * t * (pr < c.pRadius * 0.18 ? 0.85 + 0.15 * pr / (c.pRadius * 0.18) : 1);
                h = smooth(h, top, 8);
            }
        }
        return c.level + h;
    }

    /**
     * Depth (0..~1.2) of the deepest of count gullies at angle a. Each gully has its own angle, depth and
     * start; it is a V whose width grows downslope.
     */
    private static double gullies(Cone c, double a, double r, double u, int count, long salt, double start, double startRange) {
        double step = 2 * Math.PI / count, pos = a / step;
        long i0 = (long) Math.floor(pos);
        double half = 9 + 0.04 * r, best = 0;
        for (long i = i0 - 1; i <= i0 + 1; i++) {
            long j = Math.floorMod(i, count);
            double centre = (i + 0.15 + 0.7 * Noise.hash01(c.seed + salt, j, 0)) * step;
            double v = 1 - Math.abs(a - centre) * r / half;
            if (v <= 0) continue;
            double from = start + startRange * Noise.hash01(c.seed + salt, j, 1);
            double w = Noise.smoothstep(from, from + 0.12, u) * (1 - Noise.smoothstep(0.75, 0.99, u));
            best = Math.max(best, v * v * w * (0.5 + 0.7 * Noise.hash01(c.seed + salt, j, 2)));
        }
        return best;
    }

    private static double smoothMax(double a, double b) { return smooth(a, b, BLEND); }

    private static double smooth(double a, double b, double k) {
        double h = Math.max(k - Math.abs(a - b), 0) / k;
        return Math.max(a, b) + h * h * k * 0.25;
    }

    private static double sq(double v) { return v * v; }

    // ------------------------------------------------------------------ sites

    /** A standing cone whose foot contains (x, z), or null. */
    public Cone coneAt(double x, double z) {
        for (Cone c : near.get().around(this, square(x), square(z)))
            if (c != null && Math.hypot(x - c.x, z - c.z) < c.radius) return c;
        return null;
    }

    /** Standing cones whose centre lies in the area. */
    public List<Cone> cones(double minX, double minZ, double maxX, double maxZ) {
        List<Cone> found = new ArrayList<>();
        for (long cz = square(minZ); cz <= square(maxZ); cz++)
            for (long cx = square(minX); cx <= square(maxX); cx++) {
                Cone c = standing(new Cell(cx, cz));
                if (c != null && c.x >= minX && c.x < maxX && c.z >= minZ && c.z < maxZ) found.add(c);
            }
        return found;
    }

    private static long square(double v) { return (long) Math.floor(v / SPACING); }

    private Cone standing(Cell k) {
        Optional<Cone> known = standing.get(k);
        if (known == null) {
            Cone c = candidate(k);
            known = Optional.ofNullable(c != null && stands(k, c) ? c : null);
            trim(standing);
            standing.put(k, known);
        }
        return known.orElse(null);
    }

    private boolean stands(Cell k, Cone c) {
        for (long dz = -2; dz <= 2; dz++) for (long dx = -2; dx <= 2; dx++) {
            if (dx == 0 && dz == 0) continue;
            Cone o = candidate(new Cell(k.cx + dx, k.cz + dz));
            if (o == null) continue;
            if (Math.hypot(o.x - c.x, o.z - c.z) < MIN_GAP * (o.radius + c.radius) && o.seed > c.seed) return false;
        }
        return true;
    }

    private Cone candidate(Cell k) {
        Optional<Cone> known = candidates.get(k);
        if (known == null) {
            known = Optional.ofNullable(find(k.cx, k.cz));
            trim(candidates);
            candidates.put(k, known);
        }
        return known.orElse(null);
    }

    private Cone find(long cx, long cz) {
        if (Noise.hash01(salt, cx, cz) >= chance) return null;
        double bx = 0, bz = 0, arc = -1;
        GeoSample at = null;
        for (int i = 0; i < 4; i++) {
            double x = (cx + 0.08 + 0.84 * Noise.hash01(salt + 10 + i, cx, cz)) * SPACING;
            double z = (cz + 0.08 + 0.84 * Noise.hash01(salt + 20 + i, cx, cz)) * SPACING;
            GeoSample s = base.sample(x, z);
            if (s.arc() > arc) { arc = s.arc(); bx = x; bz = z; at = s; }
        }
        if (Noise.hash01(salt + 1, cx, cz) >= Noise.smoothstep(0.3, 0.7, arc)) return null;
        long seed = Noise.hash(salt + 2, cx, cz);
        double r1 = Noise.hash01(seed, 1, 0), r2 = Noise.hash01(seed, 2, 0), r3 = Noise.hash01(seed, 3, 0);
        int sea = gs.seaLevel();
        boolean island = at.y() < sea + 2;
        double radius = set.radiusMin() + (set.radiusMax() - set.radiusMin()) * r1;
        if (island) radius *= 0.55;

        double level = at.y();
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI / 4;
            level += base.sample(bx + 0.5 * radius * Math.cos(a), bz + 0.5 * radius * Math.sin(a)).y();
        }
        level /= 9;

        double height;
        if (island) {
            height = sea + 60 + 110 * r2 - level;              // an island, not a seamount
            if (height < 80) return null;
            height = Math.min(height, 420);
        } else {
            height = set.heightMin() + (set.heightMax() - set.heightMin()) * r2;
        }
        height = Math.min(height, gs.maxY() - 40 - level);    // keeps the summit below the top of the world
        if (height < 0.5 * set.heightMin()) return null;

        double crater = (set.craterMin() + (set.craterMax() - set.craterMin()) * r3) * (island ? 0.8 : 1);
        int gullies = 9 + (int) (Noise.hash01(seed, 4, 0) * 7);
        double gullyDepth = Math.min(50, 0.14 * height + 6);

        double px = 0, pz = 0, pr = 0, ph = 0;
        if (Noise.hash01(seed, 5, 0) < 0.6) {
            double a = Noise.hash01(seed, 6, 0) * Math.PI * 2, d = radius * (0.35 + 0.3 * Noise.hash01(seed, 7, 0));
            px = bx + d * Math.cos(a);
            pz = bz + d * Math.sin(a);
            pr = 60 + 70 * Noise.hash01(seed, 8, 0);
            ph = 25 + 30 * Noise.hash01(seed, 9, 0);
        }
        return new Cone(bx, bz, radius, height, level, crater, 0.4 * crater, gullies, gullyDepth, island, seed, px, pz, pr, ph);
    }

    private static void trim(ConcurrentHashMap<?, ?> m) { if (m.size() > MAX_CACHED) m.clear(); }

    /** The standing cones of the 3x3 squares around the last square asked for, per thread. */
    private static final class Near {
        private long cx = Long.MIN_VALUE, cz;
        private Stratovolcano owner;
        private final Cone[] cones = new Cone[9];

        Cone[] around(Stratovolcano v, long x, long z) {
            if (x != cx || z != cz || v != owner) {
                for (int i = 0; i < 9; i++) cones[i] = v.standing(new Cell(x + i % 3 - 1, z + i / 3 - 1));
                cx = x;
                cz = z;
                owner = v;
            }
            return cones;
        }
    }
}
