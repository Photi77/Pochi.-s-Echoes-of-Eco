package net.pochi.pochimod.geo.landform;

import net.pochi.pochimod.geo.GeoSample;
import net.pochi.pochimod.geo.HeightSource;
import net.pochi.pochimod.geo.Noise;
import net.pochi.pochimod.geo.climate.ClimateField;
import net.pochi.pochimod.geo.river.TerrainColumn;

/**
 * An inselberg: a bare dome of rock standing alone on a dry plain, like Uluru, or a cluster of rounder domes,
 * like Kata Tjuta (see docs/landforms/inselberg.md).
 *
 * Each dome is an ellipse in plan. Its sides steepen to nearly upright at the foot, where they meet the plain
 * in an abrupt break of slope (the piedmont angle); its top is rounded. Rain cuts upright flutes into the sides.
 */
public final class Inselberg implements LandformModule {
    public static final String ID = "inselberg";
    private static final double SHORE = 72;                           // sea level 65
    private static final double CLEARANCE = 8;                        // flat ground kept beside rivers and lakes
    private static final double COVER = 8;                            // the envelope reaches this far beyond the rock
    private static final double MARGIN = 24;                          // site radius beyond the outermost dome

    private final InselbergSettings set;
    private ClimateField climate;

    public Inselberg(InselbergSettings settings) { this.set = settings; }

    @Override public String id() { return ID; }

    @Override public int priority() { return 7; }

    @Override public int spacing() { return 2400; }

    @Override public int maxRadius() { return (int) Math.ceil(set.lengthMax() * 0.75 + MARGIN); }

    @Override public void bindClimate(ClimateField climate) { this.climate = climate; }

    /** One dome: centre, half axes, direction of the long axis, height above the plain. */
    private record Dome(double x, double z, double a, double b, double cos, double sin, double height, long seed) {}

    // ------------------------------------------------------------------ where

    @Override
    public Site site(HeightSource ground, double x, double z, long seed) {
        if (climate == null || climate.aridity(x, z) < set.aridity()) return null;
        GeoSample c = ground.sample(x, z);
        int sea = ground.settings().seaLevel();
        if (c.uplift() > 0.3 || c.y() < sea + 12 || c.y() > sea + 160) return null;
        double r = 0.5 * set.lengthMax() + MARGIN;
        double lo = c.y(), hi = c.y(), sum = c.y();
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI / 4;
            double y = ground.sample(x + r * Math.cos(a), z + r * Math.sin(a)).y();
            lo = Math.min(lo, y);
            hi = Math.max(hi, y);
            sum += y;
        }
        if (lo < sea + 6 || hi - lo > 24) return null;                  // a plain, it rises from the flat
        Dome[] d = domes(x, z, seed);
        double reach = 0;
        for (Dome o : d) reach = Math.max(reach, Math.hypot(o.x - x, o.z - z) + o.a);
        return new Site(x, z, Math.min(maxRadius(), reach + MARGIN), seed, sum / 9);
    }

    // ------------------------------------------------------------------ shape

    /** The domes of a site: one long rock (Uluru), or a cluster of 3 to 7 rounder ones (Kata Tjuta). */
    private Dome[] domes(double x, double z, long seed) {
        double length = set.lengthMin() + (set.lengthMax() - set.lengthMin()) * Noise.hash01(seed, 1, 0);
        double height = set.heightMin() + (set.heightMax() - set.heightMin()) * Noise.hash01(seed, 2, 0);
        double angle = Math.PI * Noise.hash01(seed, 3, 0);
        if (Noise.hash01(seed, 4, 0) >= 0.35) {
            double a = 0.5 * length, b = a * (0.45 + 0.15 * Noise.hash01(seed, 5, 0));
            return new Dome[]{new Dome(x, z, a, b, Math.cos(angle), Math.sin(angle), height, seed)};
        }
        int n = 3 + (int) (5 * Noise.hash01(seed, 6, 0));
        Dome[] out = new Dome[n];
        double spread = 0.5 * length;
        for (int i = 0; i < n; i++) {
            long s = Noise.hash(seed, 40, i);
            double r = i == 0 ? 0 : spread * (0.45 + 0.55 * Noise.hash01(s, 1, 0));
            double t = 2 * Math.PI * (i / (double) n + 0.3 * Noise.hash01(s, 2, 0));
            double a = 0.5 * length * (0.2 + 0.12 * Noise.hash01(s, 3, 0)) * (i == 0 ? 1.25 : 1);
            double an = Math.PI * Noise.hash01(s, 4, 0);
            // the domes of a cluster are rounder and, for their size, higher
            out[i] = new Dome(x + r * Math.cos(t), z + r * Math.sin(t), a, a * (0.65 + 0.3 * Noise.hash01(s, 5, 0)),
                    Math.cos(an), Math.sin(an), height * (i == 0 ? 1.05 : 0.6 + 0.35 * Noise.hash01(s, 6, 0)), s);
        }
        return out;
    }

    private final java.util.concurrent.ConcurrentHashMap<Long, Dome[]> cache = new java.util.concurrent.ConcurrentHashMap<>();

    private Dome[] domes(Site s) {
        Dome[] d = cache.get(s.seed());
        if (d == null) {
            if (cache.size() > 4096) cache.clear();
            d = domes(s.x(), s.z(), s.seed());
            cache.put(s.seed(), d);
        }
        return d;
    }

    /** Elliptic distance from the dome's centre: 1 on its outline, which wanders a little. */
    private static double q(Dome d, double x, double z, double inset) {
        double dx = x - d.x, dz = z - d.z;
        double u = dx * d.cos + dz * d.sin, v = -dx * d.sin + dz * d.cos;
        double th = Math.atan2(v / d.b, u / d.a);
        double wobble = 1 + 0.07 * Noise.fbm(d.seed + 7, 1.6 * Math.cos(th), 1.6 * Math.sin(th), 3);
        return Math.hypot(u / (d.a * wobble - inset), v / (d.b * wobble - inset));
    }

    /** Height of a dome above the plain at elliptic distance q (0 at the top, 1 at the foot). */
    private static double profile(Dome d, double q) {
        if (q >= 1) return 0;
        return d.height * Math.pow(1 - Math.pow(q, 4), 0.35);
    }

    /** Upright flutes on the sides, cut by the rain that runs off the bare rock. */
    private static double flutes(Dome d, double x, double z, double q) {
        if (q < 0.55) return 0;
        double dx = x - d.x, dz = z - d.z;
        double th = Math.atan2(dz, dx);
        double perimeter = Math.PI * (d.a + d.b);
        int count = Math.max(8, (int) (perimeter / 26));
        double pos = th / (2 * Math.PI) * count + 0.6 * Noise.fbm(d.seed + 8, 3 * Math.cos(th), 3 * Math.sin(th), 2);
        double groove = Math.max(0, Math.cos(2 * Math.PI * pos)) ;
        groove = Math.pow(groove, 6) * (0.5 + Noise.hash01(d.seed + 9, Math.floorMod((long) Math.floor(pos + 0.5), count), 0));
        return 0.1 * d.height * groove * Noise.smoothstep(0.55, 0.9, q) * (1 - Noise.smoothstep(0.97, 1.0, q));
    }

    @Override
    public LandformColumn column(Site s, double x, double z, TerrainColumn t) {
        double ground = t.terrainY();
        // a river cuts a gorge through the rock (rivers are routed before it stands) and keeps a strip of flat
        // ground on both sides; over that strip the envelope still reaches the rock, or its walls would be cut off
        if (t.bank() < CLEARANCE - 6) return null;                         // right beside the water: nothing, so it stays in
        boolean keepClear = t.bank() < CLEARANCE || ground < SHORE;
        double top = Double.NEGATIVE_INFINITY, cover = Double.NEGATIVE_INFINITY;
        for (Dome d : domes(s)) {
            double q = q(d, x, z, 0);
            if (q < 1) {
                double h = profile(d, q) - flutes(d, x, z, q) + 1.2 * Noise.fbm(d.seed + 10, x / 30.0, z / 30.0, 2) * (1 - q);
                top = Math.max(top, s.level() + h);
            }
            // the envelope: as high as the rock COVER blocks further in, so the interpolation keeps the steep foot
            double qi = q(d, x, z, -COVER);
            if (qi < 1) cover = Math.max(cover, s.level() + profile(d, qi));
        }
        if (top == Double.NEGATIVE_INFINITY && cover == Double.NEGATIVE_INFINITY) return null;
        if (keepClear) return cover == Double.NEGATIVE_INFINITY ? null : new LandformColumn(Math.max(ground, cover) + 6, ground, ID);
        double exact = Math.floor(Math.max(ground, top));
        double envelope = Math.max(exact, cover) + 6;
        return new LandformColumn(envelope, exact, ID);
    }
}
