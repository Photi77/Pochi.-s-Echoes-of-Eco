package net.pochi.pochimod.geo.landform;

import net.pochi.pochimod.geo.GeoSample;
import net.pochi.pochimod.geo.HeightSource;
import net.pochi.pochimod.geo.Noise;
import net.pochi.pochimod.geo.climate.ClimateField;
import net.pochi.pochimod.geo.river.TerrainColumn;

/**
 * Limestone tower karst in the style of Guilin and Yangshuo (see docs/landforms/tower_karst.md).
 *
 * Steep-sided towers with rounded tops stand on a flat lowland. In the middle of a site they share a
 * raised base with closed hollows between them (fengcong, peak clusters); further out they stand alone
 * on the plain (fenglin, peak forest). Rivers keep their flat valley floors.
 *
 * Towers sit on a jittered grid. Everything about a tower is decided at its own centre, so a tower is
 * the same whichever column asks.
 */
public final class TowerKarst implements LandformModule {
    public static final String ID = "tower_karst";
    private static final double SHORE = 68;                          // no towers on ground this low (sea level 65)
    private static final double CLEARANCE = 12;                      // flat ground kept beside rivers and lakes
    private static final double COVER = 8;                           // envelope reaches this far beyond a tower

    /** Landforms key: towers only in warm, wet lowlands, standing in a wetland (Guilin, Ninh Binh). New worlds. */
    public static final String WET = "tower_karst_wet";
    /** Landforms key (new worlds): paddy fields on the wet plains between the towers (geo/mc/GeoPaddyPlacer). */
    public static final String PADDIES = "tower_karst_paddies";
    private static final double WET_ARIDITY = 0.55;                   // at most this dry
    private static final double WET_WARMTH = -0.3;                    // at least this warm (about the warmer 70 % of land)
    private static final double WET_ABOVE = 45;                       // a lowland: the plain at most this far above the sea

    private final TowerKarstSettings set;
    private final boolean wet;
    private ClimateField climate;

    public TowerKarst(TowerKarstSettings settings) { this(settings, false); }

    /** @param wet towers only where it is warm and wet and low, as in Guilin; the plain between them is a wetland */
    public TowerKarst(TowerKarstSettings settings, boolean wet) {
        this.set = settings;
        this.wet = wet;
    }

    @Override public void bindClimate(ClimateField climate) { this.climate = climate; }

    @Override public String id() { return ID; }

    @Override public int priority() { return 9; }

    @Override public int spacing() { return 1600; }

    @Override public int maxRadius() { return (int) Math.ceil(set.radiusMax()); }

    // ------------------------------------------------------------------ where

    @Override
    public Site site(HeightSource ground, double x, double z, long seed) {
        GeoSample c = ground.sample(x, z);
        int sea = ground.settings().seaLevel();
        if (c.uplift() > 0.15 || c.y() < sea + 4 || c.y() > sea + (wet ? WET_ABOVE : 70)) return null;
        if (wet && (climate == null || climate.aridity(x, z) > WET_ARIDITY || climate.warmth(x, z) < WET_WARMTH)) return null;
        // stands in for the limestone province until there is a geology field
        long sRock = Noise.hash(ground.settings().seed(), 96, 1);
        if (Noise.fbm(sRock, x / 4200.0, z / 4200.0, 2) < 0.15) return null;
        double r = set.radiusMin() + (set.radiusMax() - set.radiusMin()) * Noise.hash01(seed, 1, 0);
        double sum = c.y(), lo = c.y(), hi = c.y();
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI / 4;
            double y = ground.sample(x + 0.6 * r * Math.cos(a), z + 0.6 * r * Math.sin(a)).y();
            sum += y;
            lo = Math.min(lo, Math.min(y, ground.sample(x + r * Math.cos(a), z + r * Math.sin(a)).y()));
            hi = Math.max(hi, y);
        }
        if (lo < sea + 3 || hi - lo > 50) return null;              // a lowland plain, not the coast
        return new Site(x, z, r, seed, sum / 9);
    }

    // ------------------------------------------------------------------ shape

    /** One tower: centre, height above the plain, radius at the foot, height of the shared base around it. */
    private record Tower(double x, double z, double height, double radius, double base, double reach, long seed) {}

    private Tower tower(Site s, long i, long j) {
        double cell = set.spacing();
        long seed = Noise.hash(s.seed() + 40, i, j);
        double tx = (i + 0.15 + 0.7 * Noise.hash01(seed, 1, 0)) * cell + s.x();
        double tz = (j + 0.15 + 0.7 * Noise.hash01(seed, 2, 0)) * cell + s.z();
        double d = s.distance(tx, tz) / s.radius();
        if (s.distance(tx, tz) + 0.75 * cell + 0.65 * cell + COVER + 4 > s.radius()) return null;
        double cluster = cluster(s, tx, tz, d);
        if (Noise.hash01(seed, 3, 0) > 0.5 + 0.45 * cluster) return null;            // gaps in the forest
        double edge = 1 - Noise.smoothstep(0.6, 0.93, d);
        double h = (set.heightMin() + (set.heightMax() - set.heightMin()) * Noise.hash01(seed, 4, 0)) * (0.55 + 0.45 * edge);
        double r = Math.min(Math.max(10, h * (0.35 + 0.25 * Noise.hash01(seed, 5, 0))), 0.75 * cell);
        double base = 0.4 * set.heightMax() * cluster;
        return new Tower(tx, tz, h + base, r, base, r + 0.65 * cell, seed);
    }

    /** 1 in the middle of the site, where the towers share a base; 0 on the open plain. */
    private static double cluster(Site s, double x, double z, double d) {
        return 1 - Noise.smoothstep(0.2, 0.55, d + 0.25 * Noise.fbm(s.seed() + 41, x / 300.0, z / 300.0, 2));
    }

    @Override
    public LandformColumn column(Site s, double x, double z, TerrainColumn t) {
        double ground = t.terrainY();
        if (t.bank() < CLEARANCE || ground < SHORE) return null;
        double near = Noise.smoothstep(CLEARANCE, CLEARANCE + 30, t.bank()) * Noise.smoothstep(SHORE, SHORE + 6, ground);
        double cell = set.spacing();
        long ci = (long) Math.floor((x - s.x()) / cell), cj = (long) Math.floor((z - s.z()) / cell);
        double h = 0, cover = Double.NEGATIVE_INFINITY;
        for (long j = cj - 2; j <= cj + 2; j++)
            for (long i = ci - 2; i <= ci + 2; i++) {
                Tower w = tower(s, i, j);
                if (w == null) continue;
                double dist = Math.hypot(x - w.x, z - w.z);
                if (dist >= w.reach) continue;
                // shared base: low ridges between neighbours, closed hollows where none reaches
                if (w.base > 0) h = Math.max(h, w.base * Math.pow(1 - dist / w.reach, 1.6));
                double th = Math.atan2(z - w.z, x - w.x);
                double r = w.radius * (1 + 0.22 * Noise.fbm(w.seed + 6, 1.6 * Math.cos(th), 1.6 * Math.sin(th), 4)
                        + 0.06 * Noise.fbm(w.seed + 8, x / 7.0, z / 7.0, 2));
                if (dist < r + COVER) cover = Math.max(cover, w.height);
                double q = dist / r;
                if (q >= 1) continue;
                double top = w.height * Math.pow(1 - Math.pow(q, 2.2), 0.3)
                        * (1 + 0.12 * Noise.fbm(w.seed + 7, x / 14.0, z / 14.0, 3))           // knobbly tops
                        - 4 * Math.max(0, Noise.fbm(w.seed + 9, th * 3, w.height / 10, 1)) * q;   // runnels down the walls
                h = Math.max(h, top);
            }
        h *= near;
        double exact = ground + h;
        if (h <= 0.5 && cover == Double.NEGATIVE_INFINITY) return null;     // beside a tower the envelope must still reach up
        double envelope = cover > Double.NEGATIVE_INFINITY ? Math.max(exact, ground + cover * near * 1.15 + 5) : exact + 6;    // the noise step falls a few blocks short of a low envelope on a slope
        return new LandformColumn(envelope, exact, ID);
    }
}
