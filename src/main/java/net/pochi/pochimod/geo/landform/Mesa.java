package net.pochi.pochimod.geo.landform;

import net.pochi.pochimod.geo.GeoSample;
import net.pochi.pochimod.geo.HeightSource;
import net.pochi.pochimod.geo.Noise;
import net.pochi.pochimod.geo.climate.ClimateField;
import net.pochi.pochimod.geo.river.TerrainColumn;

/**
 * A field of mesas, buttes and spires in a dry climate, like Monument Valley (see docs/landforms/mesa.md).
 *
 * A once continuous plateau of flat beds is worn back: a hard cap and a thick cliff-forming sandstone stand
 * as remnants with vertical walls, and the soft shale under them is left as a slope (the skirt) round their
 * foot. All tops are at the same height, the top of the old plateau. The plateau is worn back further away
 * from the middle of the site: broad mesas there, narrow buttes further out, and single spires at the edge.
 */
public final class Mesa implements LandformModule {
    public static final String ID = "mesa";
    private static final double SHORE = 72;                           // sea level 65
    private static final double CLEARANCE = 8;                        // flat ground kept beside rivers and lakes
    public static final double SKIRT = 0.42;                          // height of the skirt at the cliff, share of the rise
    private static final double SPIRE_CELL = 70;

    private final MesaSettings set;
    private ClimateField climate;

    public Mesa(MesaSettings settings) { this.set = settings; }

    @Override public String id() { return ID; }

    @Override public int priority() { return 8; }

    @Override public int spacing() { return 2200; }

    @Override public int maxRadius() { return (int) Math.ceil(set.radiusMax()); }

    @Override public void bindClimate(ClimateField climate) { this.climate = climate; }

    // ------------------------------------------------------------------ where

    @Override
    public Site site(HeightSource ground, double x, double z, long seed) {
        if (climate == null || climate.aridity(x, z) < set.aridity()) return null;
        GeoSample c = ground.sample(x, z);
        int sea = ground.settings().seaLevel();
        if (c.uplift() > 0.35 || c.y() < sea + 12 || c.y() > sea + 200) return null;
        double r = set.radiusMin() + (set.radiusMax() - set.radiusMin()) * Noise.hash01(seed, 1, 0);
        double lo = c.y(), hi = c.y(), sum = c.y();
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI / 4;
            double y = ground.sample(x + 0.8 * r * Math.cos(a), z + 0.8 * r * Math.sin(a)).y();
            lo = Math.min(lo, y);
            hi = Math.max(hi, y);
            sum += y;
        }
        if (lo < sea + 6 || hi - lo > 50) return null;                  // a plain, not a mountainside
        return new Site(x, z, r, seed, sum / 9);
    }

    // ------------------------------------------------------------------ shape

    /** Height of the flat tops above the mean ground of the site. */
    public double rise(Site s) { return set.riseMin() + (set.riseMax() - set.riseMin()) * Noise.hash01(s.seed(), 2, 0); }

    /** How far the plateau is worn back here: 0 broad mesas .. 1 nothing but spires. */
    private double stage(Site s, double x, double z) {
        double d = s.distance(x, z) / s.radius();
        return Math.max(0, Math.min(1, 0.15 + 0.75 * d + 0.25 * Noise.fbm(s.seed() + 5, x / 500.0, z / 500.0, 2)));
    }

    /** Positive inside a remnant of the plateau: the plateau, less what is worn away (without the small bays of the wall). */
    private double remnant(Site s, double x, double z) {
        double edge = Noise.smoothstep(0.75, 0.9, s.distance(x, z) / s.radius());        // nothing stands at the rim
        return Noise.fbm(s.seed() + 1, x / 230.0, z / 230.0, 3) - (-0.1 + 0.6 * stage(s, x, z)) - 2 * edge;
    }

    /**
     * About the distance outside the nearest cliff (negative inside a remnant). The distance comes from the smooth
     * field; small bays and spurs of the wall are added on top, so they do not make skirts far from any wall.
     */
    public double cliff(Site s, double x, double z) {
        if (s.distance(x, z) > 0.9 * s.radius()) return 1e9;
        double g = remnant(s, x, z);
        double gx = (remnant(s, x + 3, z) - remnant(s, x - 3, z)) / 6, gz = (remnant(s, x, z + 3) - remnant(s, x, z - 3)) / 6;
        double d = -g / Math.max(0.0012, Math.hypot(gx, gz));
        if (Math.abs(d) < 40) d += 9 * Noise.fbm(s.seed() + 3, x / 24.0, z / 24.0, 2) * (1 - Noise.smoothstep(20, 40, Math.abs(d)));
        return d;
    }

    /** A spire: centre, radius at the foot, height above the mean ground; null if the cell has none. */
    private double[] spire(Site s, long i, long j) {
        long seed = Noise.hash(s.seed() + 30, i, j);
        double x = s.x() + (i + 0.2 + 0.6 * Noise.hash01(seed, 1, 0)) * SPIRE_CELL;
        double z = s.z() + (j + 0.2 + 0.6 * Noise.hash01(seed, 2, 0)) * SPIRE_CELL;
        if (s.distance(x, z) > 0.85 * s.radius()) return null;
        double st = stage(s, x, z);
        if (st < 0.45 || Noise.hash01(seed, 3, 0) > 0.35 * (st - 0.3)) return null;
        if (cliff(s, x, z) < 25) return null;                            // not on or beside a remnant
        double r = 3.5 + 6 * Noise.hash01(seed, 4, 0);
        double h = rise(s) * (0.7 + 0.3 * Noise.hash01(seed, 5, 0));
        return new double[]{x, z, r, h, seed};
    }

    /**
     * Spires near (x, z): {height of their skirts above the ground, height of the spire standing here (0 if
     * none), height of the tallest spire whose wall is within 8 blocks (0 if none)}.
     */
    private double[] spires(Site s, double x, double z) {
        long ci = (long) Math.floor((x - s.x()) / SPIRE_CELL), cj = (long) Math.floor((z - s.z()) / SPIRE_CELL);
        double skirt = 0, rock = 0, near = 0;
        for (long j = cj - 1; j <= cj + 1; j++)
            for (long i = ci - 1; i <= ci + 1; i++) {
                double[] p = spire(s, i, j);
                if (p == null) continue;
                double d = Math.hypot(x - p[0], z - p[1]);
                double a = Math.atan2(z - p[1], x - p[0]);
                double r = p[2] * (1 + 0.25 * Math.sin(3 * a + p[4] % 7) + 0.15 * Math.sin(5 * a + p[4] % 11));
                if (d < r) rock = Math.max(rock, p[3]);
                if (d < r + 8) near = Math.max(near, p[3]);
                double w = 12 + 3 * p[2];
                if (d < r + w) skirt = Math.max(skirt, SKIRT * p[3] * Math.pow(Math.max(0, 1 - (d - r) / w), 1.6));
            }
        return new double[]{skirt, rock, near};
    }

    @Override
    public LandformColumn column(Site s, double x, double z, TerrainColumn t) {
        double ground = t.terrainY();
        double rise = rise(s), topY = s.level() + rise;
        // a river cuts a canyon with straight walls through a remnant, and keeps a strip of flat ground on both
        // sides. Over that strip the envelope still reaches the top, or the interpolation would cut off the wall
        if (t.bank() < CLEARANCE - 6) return null;
        if (t.bank() < CLEARANCE) return cliff(s, x, z) < 8 || spires(s, x, z)[2] > 0 ? new LandformColumn(topY + 4, ground, ID) : null;
        double edge = 1 - Noise.smoothstep(0.7, 0.9, s.distance(x, z) / s.radius());
        double skirtFade = edge * Noise.smoothstep(CLEARANCE, CLEARANCE + 25, t.bank()) * Noise.smoothstep(SHORE, SHORE + 6, ground);
        double d = cliff(s, x, z);
        if (d >= 8 && ground < SHORE) return null;                     // the remnants stand even near the sea; the skirts do not
        double exact = ground;
        if (d <= 0) exact = topY;                                        // the remnant: a flat top, a vertical wall
        else {
            // the skirt: soft shale reaching a share of the way up the wall, down to the ground further out. It
            // follows the smooth field itself, which has no jumps (the distance estimate has, far from a wall)
            double f = 1 + remnant(s, x, z) / 0.22;
            if (f > 0) exact = ground + Math.max(0, s.level() + SKIRT * rise - ground) * Math.pow(Math.min(1, f), 1.6) * skirtFade;
        }
        double[] sp = spires(s, x, z);
        if (sp[1] > 0) exact = Math.max(exact, s.level() + sp[1]);
        else if (sp[0] > 0) exact = Math.max(exact, ground + sp[0] * skirtFade);
        if (exact <= ground + 0.01 && d > 8 && sp[0] <= 0 && sp[2] <= 0 && remnant(s, x, z) < -0.25) return null;
        exact = Math.floor(Math.max(ground, exact));
        // the envelope covers the walls: every column within a grid step of a wall reaches its top
        double envelope = exact + 6;
        if (d < 8) envelope = Math.max(envelope, topY + 4);
        if (sp[2] > 0) envelope = Math.max(envelope, s.level() + sp[2] + 4);
        return new LandformColumn(envelope, Math.max(ground, exact), ID);
    }
}
