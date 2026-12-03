package net.pochi.pochimod.geo.landform;

import net.pochi.pochimod.geo.GeoSample;
import net.pochi.pochimod.geo.HeightSource;
import net.pochi.pochimod.geo.Noise;
import net.pochi.pochimod.geo.climate.ClimateField;
import net.pochi.pochimod.geo.river.TerrainColumn;

/**
 * The Rainbow Forest of Petrified Forest National Park (see docs/landforms/rainbow_crystal.md).
 *
 * In a dry climate, soft banded clay (the Chinle Formation) is worn into badlands: low rounded hills
 * cut by a dense net of gullies, with a few small mesas where a sandstone cap is left. The trunks of an
 * old log jam weather out of the clay and lie on the low ground between the hills, broken into rounds.
 *
 * Logs are part of the column (a log lies on the ground, so it is a bump one or two blocks high); the
 * game tells them from the clay with log(), which is a pure function of the site like everything else.
 */
public final class RainbowForest implements LandformModule {
    public static final String ID = "rainbow_forest";
    private static final double SHORE = 72;                           // sea level 65
    private static final double CLEARANCE = 8;                        // flat ground kept beside rivers and lakes

    private final RainbowForestSettings set;
    private ClimateField climate;

    public RainbowForest(RainbowForestSettings settings) { this.set = settings; }

    @Override public String id() { return ID; }

    @Override public int priority() { return 7; }

    @Override public int spacing() { return 1600; }

    @Override public int maxRadius() { return (int) Math.ceil(set.radiusMax()); }

    @Override public void bindClimate(ClimateField climate) { this.climate = climate; }

    // ------------------------------------------------------------------ where

    @Override
    public Site site(HeightSource ground, double x, double z, long seed) {
        if (climate == null || climate.aridity(x, z) < set.aridity()) return null;
        GeoSample c = ground.sample(x, z);
        int sea = ground.settings().seaLevel();
        if (c.uplift() > 0.3 || c.y() < sea + 15 || c.y() > sea + 220) return null;
        double r = set.radiusMin() + (set.radiusMax() - set.radiusMin()) * Noise.hash01(seed, 1, 0);
        double lo = c.y(), hi = c.y(), sum = c.y();
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI / 4;
            double y = ground.sample(x + 0.8 * r * Math.cos(a), z + 0.8 * r * Math.sin(a)).y();
            lo = Math.min(lo, y);
            hi = Math.max(hi, y);
            sum += y;
        }
        if (lo < sea + 8 || hi - lo > 60) return null;                  // a plain, not a mountainside
        return new Site(x, z, r, seed, sum / 9);
    }

    // ------------------------------------------------------------------ shape

    /** Height of the badlands above the ground, before the edge of the site and rivers fade it. */
    private double hills(Site s, double x, double z) {
        double mounds = 0.5 + 0.5 * Noise.fbm(s.seed() + 1, x / 110.0, z / 110.0, 3);          // where the clay is thick
        double gullies = Noise.smoothstep(0.55, 0.95, Noise.ridged(s.seed() + 2, x / 34.0, z / 34.0, 3));
        double rills = Noise.smoothstep(0.7, 1.0, Noise.ridged(s.seed() + 3, x / 9.0, z / 9.0, 2));
        double t = Noise.smoothstep(0.35, 0.85, mounds) * (1 - 0.85 * gullies) * (1 - 0.25 * rills);
        double h = set.rise() * Math.pow(Math.max(0, t), 1.3);
        // a sandstone cap keeps a few hilltops flat
        double cap = set.rise() * 0.7;
        if (h > cap && Noise.fbm(s.seed() + 4, x / 140.0, z / 140.0, 2) > 0.15) h = cap + 0.15 * (h - cap);
        return h;
    }

    /** A petrified log: centre, direction, half length, radius. */
    private record Log(double x, double z, double ux, double uz, double half, double radius, long seed) {}

    private Log log(Site s, long i, long j) {
        double cell = set.logs();
        long seed = Noise.hash(s.seed() + 20, i, j);
        if (Noise.hash01(seed, 0, 0) > 0.7) return null;
        double x = s.x() + (i + 0.2 + 0.6 * Noise.hash01(seed, 1, 0)) * cell;
        double z = s.z() + (j + 0.2 + 0.6 * Noise.hash01(seed, 2, 0)) * cell;
        // only on the low ground between the hills, where the clay has washed away from them
        if (hills(s, x, z) > 2.5 || s.distance(x, z) > 0.85 * s.radius()) return null;
        double a = Math.PI * Noise.hash01(seed, 3, 0);
        double half = 3 + 7 * Noise.hash01(seed, 4, 0);
        double radius = Noise.hash01(seed, 5, 0) < 0.35 ? 1.2 : 0.6;    // two blocks thick, or one
        return new Log(x, z, Math.cos(a), Math.sin(a), half, radius, seed);
    }

    /**
     * Axis of the petrified log at (x, z) - 'x' or 'z', after the way it lies - and its height in blocks;
     * 0 if there is none. Logs are broken into rounds 2 to 4 long with a block between them.
     */
    public int[] log(Site s, double x, double z) {
        double cell = set.logs();
        long ci = (long) Math.floor((x - s.x()) / cell), cj = (long) Math.floor((z - s.z()) / cell);
        for (long j = cj - 1; j <= cj + 1; j++)
            for (long i = ci - 1; i <= ci + 1; i++) {
                Log l = log(s, i, j);
                if (l == null) continue;
                double dx = x - l.x, dz = z - l.z;
                double along = dx * l.ux + dz * l.uz, across = -dx * l.uz + dz * l.ux;
                if (Math.abs(along) > l.half || Math.abs(across) > l.radius) continue;
                // rounds: the gaps between them are where the trunk broke
                double u = along + l.half, pos = 0;
                for (int k = 0; k < 12; k++) {
                    double len = 2 + 2 * Noise.hash01(l.seed, 10 + k, 0);
                    if (u < pos + len) {
                        int high = l.radius > 1 ? (Math.abs(across) < 0.7 ? 2 : 1) : 1;
                        return new int[]{Math.abs(l.ux) >= Math.abs(l.uz) ? 'x' : 'z', high};
                    }
                    if (u < pos + len + 1) break;
                    pos += len + 1;
                }
            }
        return new int[]{0, 0};
    }

    @Override
    public LandformColumn column(Site s, double x, double z, TerrainColumn t) {
        double ground = t.terrainY();
        if (t.bank() < CLEARANCE || ground < SHORE) return null;
        double edge = 1 - Noise.smoothstep(0.75, 1.0, s.distance(x, z) / s.radius());
        double fade = edge * Noise.smoothstep(CLEARANCE, CLEARANCE + 30, t.bank()) * Noise.smoothstep(SHORE, SHORE + 6, ground);
        double h = hills(s, x, z) * fade;
        double top = Math.floor(ground + h);
        if (fade > 0.5) top += log(s, x, z)[1];
        if (fade <= 0) return null;
        // the envelope covers the highest hill and log anywhere near, not only this column: the gullies
        // are narrower than the 4 blocks the noise step interpolates over
        return new LandformColumn(Math.max(top, ground + (set.rise() + 2) * fade) + 6, Math.max(ground, top), ID);
    }
}
