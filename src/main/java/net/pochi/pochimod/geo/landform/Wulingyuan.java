package net.pochi.pochimod.geo.landform;

import net.pochi.pochimod.geo.GeoSample;
import net.pochi.pochimod.geo.HeightSource;
import net.pochi.pochimod.geo.Noise;
import net.pochi.pochimod.geo.river.TerrainColumn;

/**
 * Sandstone pillars in the style of Wulingyuan (see docs/landforms/wulingyuan.md).
 *
 * A flat plateau is cut by two sets of upright joints. Erosion grows from the middle of the site
 * outwards and towards streams; each joint opens once erosion passes its own threshold. One set opens
 * earlier than the other, so going outwards the plateau becomes walls, then pillars, then single
 * remnants.
 *
 * All decisions about a block of rock are made in joint space (u, v) at the centre of the block, so a
 * pillar is kept, lowered or removed as a whole.
 */
public final class Wulingyuan implements LandformModule {
    private final WulingyuanSettings set;
    private final double spacingU, spacingV;                        // mean distance between joints

    public Wulingyuan(WulingyuanSettings settings) {
        this.set = settings;
        this.spacingU = settings.jointSpacing();
        this.spacingV = settings.jointSpacing() * 30 / 34;
    }
    private static final double OPENING = 26;                       // half width gained per unit of erosion
    private static final double MAX_HALF = 13;                      // widest half gap
    private static final double RIM = 64;                           // no block has its centre closer to the site edge
    private static final double COVER = 8;                          // envelope reaches this far beyond the rock
    private static final double STUB = 6;
    private static final double TALUS = 5;
    private static final double SHORE = 68;                         // no rock near the sea
    private static final double CLEARANCE = 16;                     // dry ground kept beside water

    @Override public String id() { return "wulingyuan"; }

    @Override public int priority() { return 10; }

    @Override public int spacing() { return 1600; }

    @Override public int maxRadius() { return (int) Math.ceil(set.radiusMax()); }

    // ------------------------------------------------------------------ where

    @Override
    public Site site(HeightSource ground, double x, double z, long seed) {
        GeoSample c = ground.sample(x, z);
        if (c.uplift() < 0.12 || c.uplift() > 0.6 || c.y() < 95 || c.y() > 350) return null;
        // stands in for the sandstone province until there is a geology field
        long sRock = Noise.hash(ground.settings().seed(), 95, 1);
        if (Noise.fbm(sRock, x / 4200.0, z / 4200.0, 2) < -0.08) return null;
        double r = set.radiusMin() + (set.radiusMax() - set.radiusMin()) * Noise.hash01(seed, 1, 0);
        double sum = c.y(), lo = c.y(), hi = c.y();
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI / 4;
            double y = ground.sample(x + 0.6 * r * Math.cos(a), z + 0.6 * r * Math.sin(a)).y();
            sum += y;
            lo = Math.min(lo, Math.min(y, ground.sample(x + r * Math.cos(a), z + r * Math.sin(a)).y()));
            hi = Math.max(hi, y);
        }
        if (lo < 85 || hi - lo > 150) return null;
        return new Site(x, z, r, seed, sum / 9);
    }

    // ------------------------------------------------------------------ shape

    /** Joint lines of one set around a coordinate. */
    private static final class Joints {
        long cell;              // block between joint `cell` and joint `cell + 1`
        double lo, hi;          // where these two joints are

        static double line(long seed, long i, double spacing) {
            return (i + 0.62 * (Noise.hash01(seed, i, 0) - 0.5)) * spacing;
        }

        Joints(long seed, double v, double spacing) {
            cell = (long) Math.floor(v / spacing);
            if (line(seed, cell, spacing) > v) cell--;
            else if (line(seed, cell + 1, spacing) <= v) cell++;
            lo = line(seed, cell, spacing);
            hi = line(seed, cell + 1, spacing);
        }
    }

    /** 0 = untouched plateau, 1 = everything gone; a function of joint space only. */
    private static double erosion(Site s, double u, double v) {
        double d = Math.hypot(u, v) / (s.radius() - RIM);
        return 0.05 + 0.88 * d + 0.75 * Noise.fbm(s.seed() + 11, u / 210.0, v / 210.0, 3);
    }

    /** Half width of joint i at a place along it; negative while it is still closed. */
    private static double half(long seed, long i, double along, double e, double first, double range) {
        double at = first + range * Noise.hash01(seed, i, 1);
        double w = OPENING * (e - at);
        if (w > -6) w += 2.2 * Noise.perlin(seed + 5, along / 23.0, i * 7.7);
        return Math.min(MAX_HALF, w);
    }

    @Override
    public LandformColumn column(Site s, double x, double z, TerrainColumn t) {
        LandformColumn c = shape(s, x, z, t);
        double tall = c == null ? 0 : c.exact() - t.terrainY();
        if (tall < STUB) return c;
        // Blades and needles are left where gaps meet. A column may stand only a little above the
        // highest 3x3 piece of rock it belongs to.
        double[] known = new double[25];                            // heights around, 0 = not asked yet
        known[12] = c.exact();
        double piece = t.terrainY();
        for (int dz : CENTRES) for (int dx : CENTRES) {
            piece = Math.max(piece, lowest3(s, x, z, dx, dz, t, known));
            if (piece >= c.exact() - STUB) return c;
        }
        double stub = STUB * Noise.hash01(s.seed(), (long) Math.floor(x), (long) Math.floor(z));
        return new LandformColumn(c.envelope(), piece + stub, id());
    }

    private static final int[] CENTRES = {0, -1, 1};

    private double lowest3(Site s, double x, double z, int cx, int cz, TerrainColumn t, double[] known) {
        double low = Double.MAX_VALUE;
        for (int dz = cz - 1; dz <= cz + 1; dz++) for (int dx = cx - 1; dx <= cx + 1; dx++) {
            int k = (dz + 2) * 5 + dx + 2;
            if (known[k] == 0) {
                LandformColumn o = shape(s, x + dx, z + dz, t);
                known[k] = o == null ? t.terrainY() : o.exact();
            }
            low = Math.min(low, known[k]);
            if (low <= t.terrainY()) return low;
        }
        return low;
    }

    private LandformColumn shape(Site s, double x, double z, TerrainColumn t) {
        long seed = s.seed();
        double ground = t.terrainY();
        double rise = set.riseMin() + (set.riseMax() - set.riseMin()) * Noise.hash01(seed, 2, 0);          // plateau above the mean ground
        double level = s.level() + rise;
        if (ground >= level + 6 || t.bank() < CLEARANCE / 3 || ground < SHORE + CLEARANCE / 3) return null;

        // into joint space: bend, rotate, and make the two sets not quite perpendicular
        double dx = x - s.x(), dz = z - s.z();
        double bx = dx + 16 * Noise.fbm(seed + 21, x / 85.0, z / 85.0, 2) + 48 * Noise.perlin(seed + 23, x / 300.0, z / 300.0);
        double bz = dz + 16 * Noise.fbm(seed + 22, x / 85.0, z / 85.0, 2) + 48 * Noise.perlin(seed + 24, x / 300.0, z / 300.0);
        double angle = Math.PI * Noise.hash01(seed, 3, 0), ca = Math.cos(angle), sa = Math.sin(angle);
        double skew = 0.35 * (Noise.hash01(seed, 4, 0) - 0.5);
        double u = bx * ca + bz * sa, v = -bx * sa + bz * ca + skew * u;

        double e = erosion(s, u, v);
        if (e > 1.6) return null;
        double carved = t.baseY() - ground;
        e += 0.35 * Noise.smoothstep(3, 22, carved) + 0.5 * (1 - Noise.smoothstep(8, 46, t.bank()));

        // cross joints end at the main joints: every strip between two main joints has its own
        long su = seed + 31;
        Joints ju = new Joints(su, u, spacingU);
        long sv = Noise.hash(seed + 32, ju.cell, 0);
        Joints jv = new Joints(sv, v, spacingV);
        double[] d = {u - ju.lo, ju.hi - u, v - jv.lo, jv.hi - v};
        double[] w = {half(su, ju.cell, v, e, 0.10, 0.42), half(su, ju.cell + 1, v, e, 0.10, 0.42),
                half(sv, jv.cell, u, e, 0.34, 0.42), half(sv, jv.cell + 1, u, e, 0.34, 0.42)};

        // the block as a whole
        long block = Noise.hash(seed + 41, ju.cell, jv.cell);
        double cu = 0.5 * (ju.lo + ju.hi), cv = 0.5 * (jv.lo + jv.hi);
        double ec = erosion(s, cu, cv);
        double radius = blockRadius(su, sv, ju, jv, cu, cv, ec);
        boolean gone = Math.hypot(cu, cv) > s.radius() - RIM - 25
                || radius < 4
                || Noise.hash01(block, 1, 0) < 0.7 * Noise.smoothstep(0.6, 1.15, ec);
        double age = Noise.smoothstep(0.35, 1.0, ec);
        double top = level + 6 * Noise.fbm(seed + 12, u / 110.0, v / 110.0, 2)
                - age * (8 + 75 * Math.pow(Noise.hash01(block, 2, 0), 1.6));
        if (ec > 0.45) top = Math.min(top, s.level() + 25 + 12 * radius);     // thin pillars are not tall

        // distance into the rock; < 0 in a gap
        double old = Noise.smoothstep(0.4, 0.55, e);          // gullies are filled at their heads only
        double in = Double.MAX_VALUE, near = Double.MAX_VALUE, gapDepth = 0;
        for (int k = 0; k < 4; k++) {
            double to = d[k] - w[k];
            in = Math.min(in, to);
            near = Math.min(near, d[k] + Math.max(0, w[k]));
            if (to < 0) gapDepth = Math.max(gapDepth, Math.max(Noise.smoothstep(0.3, 5, w[k]), old));
        }
        // cut corners, so that pillars are not square
        for (int a = 0; a < 2; a++) for (int b = 2; b < 4; b++) {
            if (w[a] < 0 || w[b] < 0) continue;
            double cut = radius * (0.35 + 0.55 * Noise.hash01(block, a, b));
            in = Math.min(in, 0.71 * (d[a] - w[a] + d[b] - w[b] - cut));
        }
        // rough walls; no rock may appear inside a gap, it would stand alone
        if (in > 0) in += 1.5 * Noise.fbm(seed + 13, x / 9.0, z / 9.0, 2) + 0.35 * Noise.perlin(seed + 14, x / 3.3, z / 3.3) - 0.3;
        // what is left between two wide gaps crumbles instead of standing as a thin blade
        double thin = 0.5 * Math.min(d[0] - w[0] + d[1] - w[1], d[2] - w[2] + d[3] - w[3]);
        if (thin < 5) top = Math.min(top, ground + (top - ground) * Noise.smoothstep(2.2, 5, thin));
        double rock = in;
        in = Math.min(in, Math.min(t.bank() - CLEARANCE, ground - SHORE - CLEARANCE));

        double exact;
        if (in <= 0 && gapDepth > 0 && gapDepth < 1 && !gone) {
            exact = top - (top - ground) * gapDepth;                // head of a gully
        } else if (gone) {
            exact = ground;
        } else if (in <= 0) {
            exact = ground + talus(in, top - ground, seed, x, z);
        } else {
            exact = wall(in, radius, ground, top, block, seed, x, z);
        }
        if (in < -TALUS) exact = ground;
        exact = Math.max(ground, exact);
        boolean cover = near < COVER + 3 || !gone && rock > -COVER || exact > ground;
        if (!cover || Math.hypot(u, v) > s.radius() - RIM + 25) return null;
        return new LandformColumn(Math.max(exact, level + 9), exact, id());
    }

    /** Distance from the centre of a block to its nearest wall. */
    private static double blockRadius(long su, long sv, Joints ju, Joints jv, double cu, double cv, double e) {
        double a = 0.5 * (ju.hi - ju.lo), b = 0.5 * (jv.hi - jv.lo);
        double wu = Math.max(half(su, ju.cell, cv, e, 0.10, 0.42), half(su, ju.cell + 1, cv, e, 0.10, 0.42));
        double wv = Math.max(half(sv, jv.cell, cu, e, 0.34, 0.42), half(sv, jv.cell + 1, cu, e, 0.34, 0.42));
        return Math.min(a - wu, b - wv);
    }

    /** Steep wall with a few ledges; the uppermost beds stand back and are worn round. */
    private static double wall(double in, double radius, double ground, double top, long block, long seed, double x, double z) {
        double h = top - ground;
        if (h <= 0) return ground;
        in /= Math.min(1, Math.max(0.3, radius / 11));              // thin pillars have narrow ledges
        double f = in >= 4 ? 1 : in >= 2.6 ? 0.97
                : in >= 1.3 ? 0.84 + 0.10 * Noise.hash01(block, 5, 0)
                : 0.58 + 0.22 * Noise.hash01(block, 6, 0);
        double y = ground + h * f;
        if (in >= 2.6) y -= Math.max(0, 6 - in) * 0.8 - 1.8 * Noise.fbm(seed + 15, x / 11.0, z / 11.0, 2);
        return y;
    }

    private static double talus(double in, double h, long seed, double x, double z) {
        if (in < -TALUS || h <= 0) return 0;
        double n = 0.55 + 0.6 * Noise.fbm(seed + 16, x / 14.0, z / 14.0, 2);
        return Math.min(h * 0.3, Math.max(0, (TALUS + in) * 1.9 * n));
    }
}
