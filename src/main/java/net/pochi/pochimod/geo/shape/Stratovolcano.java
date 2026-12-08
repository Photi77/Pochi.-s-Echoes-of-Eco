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
 *
 * A share of the volcanoes are calderas: the summit is gone and a wide basin with steep walls is left.
 * Rivers and lakes are routed afterwards, so a closed basin fills as a lake by itself; some rims have a
 * gap, and then a river drains the floor instead.
 */
public final class Stratovolcano implements ShapeModule {
    public static final String ID = "stratovolcano";
    public static final String CALDERA = "caldera";       // its frequency in the settings: the share of calderas
    /** Landforms key: peaks along a caldera's rim, so that it does not look like a flat table from outside (L-08). */
    public static final String RIM_PEAKS = "caldera_rim_peaks";
    public static final int SPACING = 1400;
    public static final int MAX_RADIUS = 1300;          // 1.07 x this < SPACING, so the 3x3 squares around a point are enough
    private static final double MIN_GAP = 0.6;          // centres closer than this share of the radii sum exclude
    private static final double BLEND = 14;             // smooth max width where the cone meets the ground
    private static final int MAX_CACHED = 1 << 15;
    private static final double LAKE = 45;               // margin over the cut, so that a caldera lake stays: the gorge through
                                                         // the rim ends up about 20 deeper than breach alone

    /** One volcano. Heights are relative to level, the ground it stands on; for a caldera, height is the rim. */
    public record Cone(double x, double z, double radius, double height, double level, double crater, double craterDepth,
                       int gullies, double gullyDepth, boolean island, long seed,
                       double px, double pz, double pRadius, double pHeight, Caldera caldera) {
        public double summit() { return level + height; }
    }

    /**
     * @param radius  radius of the rim
     * @param depth   from the rim down to the floor
     * @param notch   direction of a gap in the rim (radians), or NaN for a closed rim
     * @param cx      centre of a young cone on the floor
     * @param cRadius its radius, 0 if there is none
     * @param cHeight its height above the floor
     */
    public record Caldera(double radius, double depth, double notch, double cx, double cz, double cRadius, double cHeight) {}

    private record Cell(long cx, long cz) {}

    private final HeightSource base;
    private final StratovolcanoSettings set;
    private final double chance;
    private final CalderaSettings cal;
    private final double calderaChance;
    private final boolean rimPeaks;
    private final java.util.function.DoubleUnaryOperator breach;
    private final long salt;
    private final GeoSettings gs;
    private final ConcurrentHashMap<Cell, Optional<Cone>> candidates = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<Cell, Optional<Cone>> standing = new ConcurrentHashMap<>();
    private final ThreadLocal<Near> near = ThreadLocal.withInitial(Near::new);

    /** @param base the ground before any shape module; sites are chosen from it alone */
    public Stratovolcano(HeightSource base, StratovolcanoSettings settings, double chance) {
        this(base, settings, chance, CalderaSettings.defaults(), 0, h -> 0);
    }

    /**
     * @param calderaChance share of the volcanoes that are calderas, on average
     * @param breach        how deep the river step cuts through a rim at a height above the sea
     *                      (RiverSettings.breach); a closed caldera is made deeper than that, so that it keeps its lake
     */
    public Stratovolcano(HeightSource base, StratovolcanoSettings settings, double chance, CalderaSettings caldera,
                         double calderaChance, java.util.function.DoubleUnaryOperator breach) {
        this(base, settings, chance, caldera, calderaChance, breach, false);
    }

    /** @param rimPeaks raise peaks along caldera rims (new worlds); the lowest point of a rim stays where it was */
    public Stratovolcano(HeightSource base, StratovolcanoSettings settings, double chance, CalderaSettings caldera,
                         double calderaChance, java.util.function.DoubleUnaryOperator breach, boolean rimPeaks) {
        if (settings.radiusMax() > MAX_RADIUS) throw new IllegalArgumentException("radiusMax > " + MAX_RADIUS);
        this.base = base;
        this.set = settings;
        this.chance = chance;
        this.cal = caldera;
        this.calderaChance = calderaChance;
        this.rimPeaks = rimPeaks;
        this.breach = breach;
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
            double v = cone(c, x, z, rimPeaks);
            if (c.caldera != null && dx * dx + dz * dz < sq(c.caldera.radius * 0.97)) {
                // inside the rim the floor wins, also over higher ground that was there before
                double t = Noise.smoothstep(0.8, 0.96, Math.sqrt(dx * dx + dz * dz) / c.caldera.radius);
                y = v * (1 - t) + smoothMax(y, v) * t;
                hit = true;
                continue;
            }
            if (v <= y - BLEND) continue;
            y = smoothMax(y, v);
            hit = true;
        }
        return hit ? y : s.y();
    }

    /** Height of one cone at (x, z), or -infinity outside its foot. */
    private static double cone(Cone c, double x, double z, boolean rimPeaks) {
        double dx = x - c.x, dz = z - c.z, r = Math.sqrt(dx * dx + dz * dz);
        double th = Math.atan2(dz, dx), cs = Math.cos(th), sn = Math.sin(th);
        // the foot is not a circle: lobes of old lava and debris
        double rad = c.radius * (1 + 0.14 * Math.max(-0.5, Math.min(0.5, Noise.fbm(c.seed, 1.4 * cs, 1.4 * sn, 3))));
        double u = r / rad;
        if (u >= 1) return Double.NEGATIVE_INFINITY;
        Caldera k = c.caldera;
        double rc = k == null ? c.crater / 2
                : k.radius * (1 + 0.08 * Math.max(-0.5, Math.min(0.5, Noise.fbm(c.seed + 9, 1.7 * cs, 1.7 * sn, 2))));
        double uc = rc / rad;
        double h;
        if (k != null && r <= rc) {
            h = calderaInside(c, k, x, z, r / rc);
        } else if (r <= rc) {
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
                double g = gullies(c, a, r, u, c.gullies, 31, uc + (k == null ? 0.04 : 0.15), 0.25)
                        + 0.6 * gullies(c, a, r, u, 2 * c.gullies + 3, 37, 0.42, 0.25);
                double along = 0.7 + 0.6 * (0.5 + 0.5 * Noise.fbm(c.seed + 2, x / 160.0, z / 160.0, 2));
                h -= c.gullyDepth * g * along;
            }
            // rough flows on the lower slope
            h += 3.5 * Noise.fbm(c.seed + 3, x / 55.0, z / 55.0, 3) * Noise.smoothstep(uc, uc + 0.2, u) * (1 - u);
        }
        if (k != null && rimPeaks) h += rimPeak(c, cs, sn, r / rc);
        if (k != null && !Double.isNaN(k.notch)) h = notch(c, k, th, r, rc, h);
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

    /** Inside the rim: a flat floor, walls that steepen towards the rim, and maybe a young cone. q = r / rim. */
    private static double calderaInside(Cone c, Caldera k, double x, double z, double q) {
        double floor = c.height - k.depth;
        double wall = Noise.smoothstep(0.68, 1.0, q);
        double h = floor + k.depth * Math.pow(wall, 1.4) + 2.5 * Noise.fbm(c.seed + 10, x / 60.0, z / 60.0, 2) * (1 - wall);
        // slumps on the wall, so that it is not a perfect ring
        h -= 40 * wall * (1 - wall) * Math.max(0, Noise.fbm(c.seed + 11, x / 90.0, z / 90.0, 2));
        if (k.cRadius > 0) {
            double d = Math.hypot(x - k.cx, z - k.cz);
            if (d < k.cRadius) {
                double t = 1 - d / k.cRadius, pit = k.cRadius * 0.15;
                h = Math.max(h, floor + k.cHeight * Math.pow(t, 1.6) - (d < pit ? k.cHeight * 0.15 * (1 - d / pit) : 0));
            }
        }
        return h;
    }

    /**
     * Peaks along a caldera's rim (Crater Lake's rim varies by about 300 m), so that from outside it is not one flat
     * line. Only raises: the lowest point of the rim, and so the lake and the gap, stay. Fades into the inner wall
     * and down the outer slope. q = r / rim.
     */
    private static double rimPeak(Cone c, double cs, double sn, double q) {
        double bell = q <= 1 ? Noise.smoothstep(0.82, 1.0, q) : 1 - Noise.smoothstep(1.0, 1.4, q);
        if (bell <= 0) return 0;
        double along = Noise.smoothstep(-0.05, 0.45, Noise.fbm(c.seed + 13, 2.2 * cs, 2.2 * sn, 3));
        return 0.12 * c.height * along * bell;
    }

    /** A gap in the rim, a little above the floor, falling outwards so that water leaves the basin through it. */
    private static double notch(Cone c, Caldera k, double th, double r, double rc, double h) {
        if (r < rc * 0.6 || r > rc + 450) return h;
        double d = Math.abs(Math.IEEEremainder(th - k.notch, 2 * Math.PI)) * r;
        double cut = c.height - k.depth + 5 - 0.1 * Math.max(0, r - rc) + 0.6 * Math.max(0, d - 14);
        return Math.min(h, cut);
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
        Caldera caldera = null;
        if (calderaChance > 0 && Noise.hash01(seed, 20, 0) < calderaChance * (0.5 + r1)) {     // larger ones more often
            double rim = height * (0.7 + 0.12 * Noise.hash01(seed, 21, 0));
            double rr = Math.min(0.5 * (cal.diameterMin() + (cal.diameterMax() - cal.diameterMin()) * Noise.hash01(seed, 22, 0)), 0.5 * radius);
            double depth = Math.min(cal.depthMin() + (cal.depthMax() - cal.depthMin()) * Noise.hash01(seed, 23, 0), 0.85 * rim);
            double notch = Noise.hash01(seed, 24, 0) < 0.35 ? Noise.hash01(seed, 25, 0) * 2 * Math.PI : Double.NaN;
            if (Double.isNaN(notch)) {
                // deep enough that the river step leaves a lake at least LAKE deep; if the cone is too low, a gap instead
                double need = breach.applyAsDouble(level + rim - sea) + LAKE;
                if (level + rim - depth < sea) need = 0;                     // floor below the sea: flooded anyway
                if (need > 0.85 * rim) notch = Noise.hash01(seed, 25, 0) * 2 * Math.PI;
                else depth = Math.max(depth, need);
            }
            double ca = Noise.hash01(seed, 26, 0) * 2 * Math.PI, cd = rr * 0.3 * Noise.hash01(seed, 27, 0);
            boolean young = Noise.hash01(seed, 28, 0) < 0.45;
            caldera = new Caldera(rr, depth, notch, bx + cd * Math.cos(ca), bz + cd * Math.sin(ca),
                    young ? rr * (0.12 + 0.1 * Noise.hash01(seed, 29, 0)) : 0,
                    young ? Math.min(depth * 0.8, 25 + 40 * Noise.hash01(seed, 30, 0)) : 0);
            height = rim;
            gullyDepth = Math.min(50, 0.14 * height + 6);
        }
        return new Cone(bx, bz, radius, height, level, crater, 0.4 * crater, gullies, gullyDepth, island, seed, px, pz, pr, ph, caldera);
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
