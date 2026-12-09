package net.pochi.pochimod.geo.landform;

import net.pochi.pochimod.geo.GeoSample;
import net.pochi.pochimod.geo.HeightSource;
import net.pochi.pochimod.geo.Noise;
import net.pochi.pochimod.geo.river.TerrainColumn;

/**
 * Tepui: a sandstone table mountain of the Guiana Highlands (see docs/landforms/tepui.md).
 *
 * A wide summit plateau with a ragged outline and canyons cut into it, bounded by vertical cliffs.
 * Below the cliffs a scree slope runs out onto the plain. The summit is gently tilted and rough with
 * small blocks of rock. Rivers keep their valleys: one that crosses the site cuts a gorge through it.
 */
public final class Tepui implements LandformModule {
    public static final String ID = "tepui";
    private static final double SHORE = 72;                          // no tepui near the sea (sea level 65)
    private static final double CLEARANCE = 10;                      // flat ground kept beside rivers and lakes
    private static final double COVER = 20;                          // envelope reaches this far beyond a cliff (d is not a true distance)
    private static final double BULGE = 1.3;                         // the outline reaches at most this times the mean radius
    private static final double WARP = 80;                           // how far the outline wanders, blocks

    private final TepuiSettings set;

    public Tepui(TepuiSettings settings) { this.set = settings; }

    @Override public String id() { return ID; }

    @Override public int priority() { return 11; }

    @Override public int spacing() { return 2400; }

    @Override public int maxRadius() { return (int) Math.ceil(set.radiusMax() * BULGE + WARP + set.apron() + COVER); }

    private double meanRadius(Site s) {
        return set.radiusMin() + (set.radiusMax() - set.radiusMin()) * Noise.hash01(s.seed(), 1, 0);
    }

    // ------------------------------------------------------------------ where

    @Override
    public Site site(HeightSource ground, double x, double z, long seed) {
        GeoSample c = ground.sample(x, z);
        int sea = ground.settings().seaLevel();
        // the old, quiet middle of a continent, far from plate boundaries
        if (c.uplift() > 0.08 || c.edgeDist() < 1400 || c.y() < sea + 15 || c.y() > sea + 160) return null;
        long sRock = Noise.hash(ground.settings().seed(), 97, 1);
        if (Noise.fbm(sRock, x / 5000.0, z / 5000.0, 2) < 0.05) return null;
        double r0 = set.radiusMin() + (set.radiusMax() - set.radiusMin()) * Noise.hash01(seed, 1, 0);
        double r = r0 * BULGE + WARP + set.apron() + COVER;
        double sum = c.y(), lo = c.y(), hi = c.y();
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI / 4;
            double y = ground.sample(x + 0.6 * r * Math.cos(a), z + 0.6 * r * Math.sin(a)).y();
            sum += y;
            lo = Math.min(lo, Math.min(y, ground.sample(x + r * Math.cos(a), z + r * Math.sin(a)).y()));
            hi = Math.max(hi, y);
        }
        if (lo < sea + 8 || hi - lo > 120) return null;
        return new Site(x, z, r, seed, sum / 9);
    }

    // ------------------------------------------------------------------ shape

    /** Signed distance to the cliff line: negative on the summit, positive outside (also inside a canyon). */
    private double cliff(Site s, double x, double z, double r0) {
        long seed = s.seed();
        double wx = x + WARP * Noise.fbm(seed + 1, x / 180.0, z / 180.0, 3);
        double wz = z + WARP * Noise.fbm(seed + 2, x / 180.0, z / 180.0, 3);
        double dx = wx - s.x(), dz = wz - s.z(), r = Math.hypot(dx, dz), th = Math.atan2(dz, dx);
        double edge = r0 * (1 + 0.3 * Math.max(-1, Math.min(1, Noise.fbm(seed + 3, 1.6 * Math.cos(th), 1.6 * Math.sin(th), 5))));
        double d = r - Math.min(edge, r0 * BULGE);
        // canyons cut back into the plateau, narrowing inwards
        int canyons = 3 + (int) (Noise.hash01(seed, 4, 0) * 5);
        for (int i = 0; i < canyons; i++) {
            double a = Noise.hash01(seed, 10 + i, 0) * 2 * Math.PI;
            double reach = r0 * (0.25 + 0.4 * Noise.hash01(seed, 20 + i, 0));
            double into = edge - r;                                     // how far inside the edge
            if (into >= reach) continue;
            // narrows to nothing at its head; outside the cliffs it goes on as a valley through the scree
            double width = (40 + 80 * Noise.hash01(seed, 30 + i, 0)) * (into > 0 ? 1 - into / reach : 1 - into / 150);
            double arc = Math.abs(Math.IEEEremainder(th - a, 2 * Math.PI)) * r;
            d = Math.max(d, width / 2 - arc);
        }
        return d;
    }

    @Override
    public LandformColumn column(Site s, double x, double z, TerrainColumn t) {
        double ground = t.terrainY();
        if (t.bank() < CLEARANCE - 6) return null;
        long seed = s.seed();
        double r0 = meanRadius(s);
        double d = cliff(s, x, z, r0);
        if (d >= set.apron()) return null;
        // the summit stays flat over low ground; only the scree gives way near the sea
        if (d >= COVER && ground < SHORE) return null;
        // a river cuts a gorge through the summit with straight walls; the scree thins out towards it
        double bank = t.bank() >= CLEARANCE - 6 ? 1 : 0;              // the envelope still reaches up beside the gorge
        double near = d < 0 ? (t.bank() >= CLEARANCE ? 1 : 0)
                : Noise.smoothstep(CLEARANCE, CLEARANCE + 20, t.bank()) * Noise.smoothstep(SHORE, SHORE + 6, ground);
        double rise = set.riseMin() + (set.riseMax() - set.riseMin()) * Noise.hash01(seed, 2, 0);
        double tiltA = Noise.hash01(seed, 3, 0) * 2 * Math.PI;
        double tilt = 0.12 * rise * (((x - s.x()) * Math.cos(tiltA) + (z - s.z()) * Math.sin(tiltA)) / r0);
        double top = s.level() + rise + tilt;
        double exact;
        if (d < 0) {
            // rough summit: blocks of rock with flat tops and steep sides, split by a maze of cracks
            double maze = Noise.ridged(seed + 5, x / 70.0, z / 70.0, 2);
            double lump = Noise.fbm(seed + 8, x / 45.0, z / 45.0, 2);
            double knob = maze > 0.6 && lump > 0.05 ? 3 * Math.floor(1 + 3 * Noise.smoothstep(0.05, 0.4, lump)) : 0;
            exact = top + 2.5 * Noise.fbm(seed + 6, x / 25.0, z / 25.0, 2) + knob;
        } else {
            // scree below the cliffs, about a third of the way up
            double scree = rise * (0.25 + 0.12 * Noise.fbm(seed + 7, x / 90.0, z / 90.0, 2));
            exact = ground + scree * Math.pow(1 - d / set.apron(), 1.7);
        }
        exact = ground + Math.max(0, exact - ground) * near;
        if (exact <= ground + 0.5 && d > COVER) return null;
        // next to a cliff the envelope must reach the summit, however low the scree there is
        double envelope = d < COVER ? Math.max(exact + 8, ground + (top + 18 - ground) * bank) : exact + 12;
        return new LandformColumn(Math.max(envelope, exact), Math.max(exact, ground), ID);
    }
}
