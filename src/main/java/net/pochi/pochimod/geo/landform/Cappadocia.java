package net.pochi.pochimod.geo.landform;

import net.pochi.pochimod.geo.GeoSample;
import net.pochi.pochimod.geo.HeightSource;
import net.pochi.pochimod.geo.Noise;
import net.pochi.pochimod.geo.river.TerrainColumn;

/**
 * Fairy chimneys of Cappadocia (see docs/landforms/cappadocia.md).
 *
 * A sheet of soft volcanic tuff lies on the ground. Valleys and the edges of the site wear it away;
 * where it is half gone, cones of tuff stand on the valley floor, as tall as the sheet was, each with a
 * flat top where a cap of harder rock protects it. Where it is gone, the old ground shows.
 *
 * Erosion is a smooth field; a chimney is decided at its own centre on a jittered grid.
 */
public final class Cappadocia implements LandformModule {
    public static final String ID = "cappadocia";
    private static final double SHORE = 70;                          // sea level 65
    private static final double CLEARANCE = 8;                       // flat ground kept beside rivers and lakes
    private static final double COVER = 8;
    private static final double SHEET = 0.52, FIELD = 0.86;          // erosion where the sheet ends, where chimneys end

    private final CappadociaSettings set;

    public Cappadocia(CappadociaSettings settings) { this.set = settings; }

    @Override public String id() { return ID; }

    @Override public int priority() { return 8; }

    @Override public int spacing() { return 1600; }

    @Override public int maxRadius() { return (int) Math.ceil(set.radiusMax()); }

    // ------------------------------------------------------------------ where

    @Override
    public Site site(HeightSource ground, double x, double z, long seed) {
        GeoSample c = ground.sample(x, z);
        int sea = ground.settings().seaLevel();
        // high ground near volcanoes, where ash sheets lie
        if (c.arc() < 0.04 || c.uplift() > 0.4 || c.y() < sea + 20 || c.y() > sea + 240) return null;
        double r = set.radiusMin() + (set.radiusMax() - set.radiusMin()) * Noise.hash01(seed, 1, 0);
        double sum = c.y(), lo = c.y(), hi = c.y();
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI / 4;
            double y = ground.sample(x + 0.6 * r * Math.cos(a), z + 0.6 * r * Math.sin(a)).y();
            sum += y;
            lo = Math.min(lo, Math.min(y, ground.sample(x + r * Math.cos(a), z + r * Math.sin(a)).y()));
            hi = Math.max(hi, y);
        }
        if (lo < sea + 10 || hi - lo > 90) return null;              // a plain or plateau, not a mountainside
        return new Site(x, z, r, seed, sum / 9);
    }

    // ------------------------------------------------------------------ shape

    private double rise(Site s) { return set.riseMin() + (set.riseMax() - set.riseMin()) * Noise.hash01(s.seed(), 2, 0); }

    /** 0 = the sheet is whole, 1 = long gone. Grows outwards and along a net of valleys. */
    private static double erosion(Site s, double x, double z) {
        double d = s.distance(x, z) / s.radius();
        double valleys = Noise.ridged(s.seed() + 12, x / 230.0, z / 230.0, 3);
        return 0.15 + 0.8 * d + 0.35 * Noise.fbm(s.seed() + 11, x / 170.0, z / 170.0, 3)
                + 0.55 * Noise.smoothstep(0.55, 0.9, valleys);
    }

    private record Chimney(double x, double z, double height, double radius, double cap, double reach) {}

    private Chimney chimney(Site s, long i, long j, double rise) {
        double cell = set.spacing();
        long seed = Noise.hash(s.seed() + 50, i, j);
        double cx = (i + 0.15 + 0.7 * Noise.hash01(seed, 1, 0)) * cell + s.x();
        double cz = (j + 0.15 + 0.7 * Noise.hash01(seed, 2, 0)) * cell + s.z();
        if (s.distance(cx, cz) + cell + COVER > s.radius()) return null;
        double e = erosion(s, cx, cz);
        if (e < SHEET - 0.04 || e > FIELD || Noise.hash01(seed, 3, 0) > 0.75) return null;
        // the further erosion has gone, the lower what is left
        double h = rise * (1.08 - 0.55 * (e - SHEET) / (FIELD - SHEET)) * (0.8 + 0.3 * Noise.hash01(seed, 4, 0));
        double r = Math.min(Math.max(4, h * (0.3 + 0.15 * Noise.hash01(seed, 5, 0))), 0.6 * cell);
        double cap = r * (0.2 + 0.12 * Noise.hash01(seed, 6, 0));
        return new Chimney(cx, cz, h, r, cap, r + COVER);
    }

    @Override
    public LandformColumn column(Site s, double x, double z, TerrainColumn t) {
        double ground = t.terrainY();
        if (t.bank() < CLEARANCE || ground < SHORE) return null;
        double near = Noise.smoothstep(CLEARANCE, CLEARANCE + 25, t.bank()) * Noise.smoothstep(SHORE, SHORE + 6, ground);
        double rise = rise(s);
        double e = erosion(s, x, z);
        // the sheet: flat top, a steep fluted edge
        double sheet = rise * (1 - Noise.smoothstep(SHEET - 0.06, SHEET, e));
        if (sheet > 0 && sheet < rise) sheet = Math.max(0, sheet + 2.5 * Noise.fbm(s.seed() + 13, x / 5.0, z / 5.0, 2));
        double h = sheet, cover = e < SHEET + 0.06 ? rise + 3 : Double.NEGATIVE_INFINITY;    // the edge moves fast: cover it widely
        double cell = set.spacing();
        long ci = (long) Math.floor((x - s.x()) / cell), cj = (long) Math.floor((z - s.z()) / cell);
        for (long j = cj - 2; j <= cj + 2; j++)
            for (long i = ci - 2; i <= ci + 2; i++) {
                Chimney c = chimney(s, i, j, rise);
                if (c == null) continue;
                double dist = Math.hypot(x - c.x, z - c.z);
                if (dist >= c.reach) continue;
                cover = Math.max(cover, c.height);
                if (dist >= c.radius) continue;
                // a cone with a flat top under its cap
                double top = dist <= c.cap ? c.height : c.height * Math.pow((c.radius - dist) / (c.radius - c.cap), 0.85);
                h = Math.max(h, top);
            }
        h *= near;
        if (h <= 0.5 && cover == Double.NEGATIVE_INFINITY) return null;
        double exact = ground + Math.max(0, h);
        double envelope = cover > Double.NEGATIVE_INFINITY ? Math.max(exact, ground + cover * near + 6) : exact + 6;
        return new LandformColumn(envelope, exact, ID);
    }
}
