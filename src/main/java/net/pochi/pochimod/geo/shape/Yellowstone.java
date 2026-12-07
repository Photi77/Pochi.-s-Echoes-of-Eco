package net.pochi.pochimod.geo.shape;

import net.pochi.pochimod.geo.GeoSample;
import net.pochi.pochimod.geo.HeightSource;
import net.pochi.pochimod.geo.Noise;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * A hotspot under a continent, after Yellowstone (docs/landforms/hotspot.md).
 *
 * The plate moves over a plume that stays where it is. Over the plume the crust is swollen into a broad
 * high plateau, and the latest super-eruption has left a large elliptic caldera on it: a raised rim, a flat
 * floor lower than the plateau, a lake in its lower part, two resurgent domes, and basins of hot springs and
 * geysers. The plate has carried the older calderas away along its motion; as they cooled, the ground sank
 * into a broad flat plain floored with lava (the Snake River Plain), where the rims of the old calderas
 * still show faintly, one after the other.
 *
 * One plume in a few squares of CELL, on continental plates away from their edges, on land.
 */
public final class Yellowstone implements ShapeModule {
    public static final String ID = "yellowstone";
    private static final int CELL = 26000;
    /** Distance between the old calderas along the plain. */
    private static final double SPACING = 1100;

    /** A plume: where it is, the way the plate carries things from it (unit), and the ground there. */
    public record Plume(double x, double z, double ux, double uz, double ground, long seed) {}

    /** A hot spring or geyser: centre, radius of its pool and coloured rings, and whether it is a geyser. */
    public record Spring(double x, double z, double radius, boolean geyser) {}

    private record Cell(long cx, long cz) {}

    private final HeightSource base;
    private final YellowstoneSettings set;
    private final double chance, sea;
    private final long salt;
    private final ConcurrentHashMap<Cell, Plume> plumes = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<Plume, List<Spring>> springs = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<Plume, double[]> axes = new ConcurrentHashMap<>();
    private static final double AXIS_STEP = 400;
    private static final Plume NONE = new Plume(0, 0, 0, 0, 0, 0);

    public Yellowstone(HeightSource base, YellowstoneSettings settings, double chance) {
        this.base = base;
        this.set = settings;
        this.chance = chance;
        this.sea = base.settings().seaLevel();
        this.salt = Noise.hash(base.settings().seed(), 83, 11);
    }

    /** The plume of this square, or null. */
    public Plume plume(long cx, long cz) {
        Plume p = plumes.computeIfAbsent(new Cell(cx, cz), k -> find(cx, cz));
        return p == NONE ? null : p;
    }

    private Plume find(long cx, long cz) {
        if (Noise.hash01(salt, cx, cz) >= chance) return NONE;
        double x = (cx + 0.25 + 0.5 * Noise.hash01(salt + 1, cx, cz)) * CELL;
        double z = (cz + 0.25 + 0.5 * Noise.hash01(salt + 2, cx, cz)) * CELL;
        GeoSample at = base.sample(x, z);
        if (!at.continental() || at.edgeDist() < 1200 || at.y() < sea + 25 || at.uplift() > 0.1) return NONE;
        double v = Math.hypot(at.vx(), at.vz());
        if (v < 1e-6) return NONE;
        double ux = at.vx() / v, uz = at.vz() / v;
        // the plain behind should lie on land, at least mostly
        int land = 0;
        for (int i = 1; i <= 4; i++) {
            double d = set.track() * i / 4.5;
            GeoSample t = base.sample(x + ux * d, z + uz * d);
            if (t.continental() && t.y() > sea + 5) land++;
        }
        if (land < 3) return NONE;
        return new Plume(x, z, ux, uz, at.y(), Noise.hash(salt + 3, cx, cz));
    }

    /** Plumes whose centre lies in the area (for /geo locate). */
    public List<Plume> plumes(double minX, double minZ, double maxX, double maxZ) {
        List<Plume> out = new ArrayList<>();
        for (long cz = (long) Math.floor(minZ / CELL); cz <= (long) Math.floor(maxZ / CELL); cz++)
            for (long cx = (long) Math.floor(minX / CELL); cx <= (long) Math.floor(maxX / CELL); cx++) {
                Plume p = plume(cx, cz);
                if (p != null && p.x >= minX && p.x < maxX && p.z >= minZ && p.z < maxZ) out.add(p);
            }
        return out;
    }

    /** The centre of the young caldera over a plume: a little behind it, against the plate's motion. */
    public double[] calderaCentre(Plume p) {
        double back = 0.2 * set.calderaLong();
        return new double[]{p.x - back * p.ux, p.z - back * p.uz, set.calderaLong()};
    }

    /** Every plume whose plateau or plain may reach (x, z). */
    public List<Plume> plumesNear(double x, double z) {
        double reach = Math.max(set.swell(), set.track() + set.trackWidth() * 2);
        List<Plume> out = new ArrayList<>(1);
        for (long cz = (long) Math.floor((z - reach) / CELL); cz <= (long) Math.floor((z + reach) / CELL); cz++)
            for (long cx = (long) Math.floor((x - reach) / CELL); cx <= (long) Math.floor((x + reach) / CELL); cx++) {
                Plume p = plume(cx, cz);
                if (p != null && Math.abs(x - p.x) < reach && Math.abs(z - p.z) < reach) out.add(p);
            }
        return out;
    }

    // ------------------------------------------------------------------ height

    @Override
    public double height(double x, double z, GeoSample s) {
        double y = s.y();
        if (y < sea) return y;
        for (Plume p : plumesNear(x, z)) y = shape(p, x, z, y);
        return y;
    }

    private double shape(Plume p, double x, double z, double y) {
        double dx = x - p.x, dz = z - p.z;
        double along = dx * p.ux + dz * p.uz, across = -dx * p.uz + dz * p.ux;   // along the plate's motion
        double r = Math.hypot(dx, dz);
        double wob = Noise.fbm(p.seed + 1, x / 900.0, z / 900.0, 3);

        // the plain behind: lowered and flattened towards the level of the ground along its axis
        if (along > 0 && along < set.track() + set.trackWidth()) {
            double half = set.trackWidth() * (1 + 0.25 * wob) * (1 - 0.3 * Noise.smoothstep(0.7, 1.0, along / set.track()));
            double w = (1 - Noise.smoothstep(half * 0.75, half * 1.35, Math.abs(across)))
                    * Noise.smoothstep(set.swell() * 0.2, set.swell() * 0.6, along)                   // not on the plateau
                    * (1 - Noise.smoothstep(set.track() * 0.9, set.track() + set.trackWidth(), along));
            if (w > 0) {
                double level = axisLevel(p, along);
                double plain = level + 2 * Noise.fbm(p.seed + 2, x / 160.0, z / 160.0, 3);
                // the rims of the old calderas, faint
                double k = Math.round(along / SPACING);
                if (k >= 1) {
                    double cxA = k * SPACING, ex = (along - cxA) / (set.calderaLong() * 0.9), ez = across / (set.calderaShort() * 1.1);
                    double e = Math.sqrt(ex * ex + ez * ez) + 0.06 * Noise.fbm(p.seed + 3 + (long) k, x / 200.0, z / 200.0, 2);
                    plain += 5 * Math.exp(-sq((e - 1) / 0.07)) * (1 - 0.6 * Noise.smoothstep(0, set.track(), along)) - 2 * (e < 1 ? 1 : 0);
                }
                y = y + (Math.min(y, plain) - y) * w * 0.95 + (plain - y) * w * 0.05;
            }
        }

        // the swell over the plume
        double swell = set.plateau() * Math.exp(-sq(r / (set.swell() * (1 + 0.12 * wob))) * 2.2);
        y += swell;

        // the young caldera
        double cx = dx * p.ux + dz * p.uz + set.calderaLong() * 0.2, cz = -dx * p.uz + dz * p.ux;
        double e = Math.hypot(cx / set.calderaLong(), cz / set.calderaShort()) + 0.08 * Noise.fbm(p.seed + 4, x / 260.0, z / 260.0, 3);
        if (e < 1.45) {
            double top = p.ground + set.plateau();                         // the plateau round it
            double floor = top - 24 + 3 * Noise.fbm(p.seed + 5, x / 120.0, z / 120.0, 2);
            // a lower part on one side, where the lake is
            floor -= 34 * Noise.smoothstep(-0.15, 0.6, -cx / set.calderaLong() * 0.8 + cz / set.calderaShort() * 0.4
                + 0.3 * Noise.fbm(p.seed + 7, (p.x + cx) / 220.0, (p.z + cz) / 220.0, 3));
            // two resurgent domes
            for (int d = 0; d < 2; d++) {
                double rx = (d == 0 ? 0.35 : -0.05) * set.calderaLong(), rz = (d == 0 ? -0.2 : 0.35) * set.calderaShort();
                double rd = Math.hypot(cx - rx, cz - rz) / (set.calderaShort() * 0.4);
                floor += 18 * Math.exp(-2.5 * rd * rd);
            }
            // flat basins round the springs
            for (Spring sp : springs(p)) {
                double sd = Math.hypot(x - sp.x, z - sp.z);
                if (sd < sp.radius * 4) floor = floor + (floorAt(p, sp) - floor) * (1 - Noise.smoothstep(sp.radius * 2, sp.radius * 4, sd));
            }
            double rim = top + 14 * (0.6 + 0.4 * Noise.fbm(p.seed + 6, x / 300.0, z / 300.0, 2));
            double v;
            if (e < 0.88) v = floor;
            else if (e < 1.0) v = floor + (rim - floor) * Noise.smoothstep(0.88, 1.0, e);
            else v = rim + (y - rim) * Noise.smoothstep(1.0, 1.45, e);
            // an outlet through the rim on the lake's side, so that only the low part holds a lake
            double nx = -0.8 * set.calderaShort(), nz = 0.4 * set.calderaLong(), nl = Math.hypot(nx, nz);
            double ang = Math.abs(Math.atan2(cz / set.calderaShort(), cx / set.calderaLong()) - Math.atan2(nz / nl, nx / nl));
            ang = Math.min(ang, 2 * Math.PI - ang);
            double side = ang * Math.hypot(cx, cz);                  // blocks away from the outlet's line
            // (above the lake: the river through it cuts it down some, the basin is deeper than that)
            if (e > 0.8 && side < 60) v = Math.min(v, p.ground + set.plateau() - 30 + 40 * Math.max(0, e - 0.95) + 0.5 * Math.max(0, side - 12));
            y = v;
        }
        return y;
    }

    /** The level of the lake in the young caldera: the outlet's floor. */
    private double lakeLevel(Plume p) { return Math.floor(p.ground + set.plateau() - 38) + 0.5; }   // about, after the river's cut

    /** The ground along the plain's axis at that distance from the plume, smoothed: the level it sinks to. */
    private double axisLevel(Plume p, double along) {
        double[] ax = axes.computeIfAbsent(p, q -> {
            int n = (int) Math.ceil((set.track() + set.trackWidth() * 2) / AXIS_STEP) + 2;
            double[] h = new double[n];
            for (int i = 0; i < n; i++) h[i] = axisAt(q, i * AXIS_STEP);
            return h;
        });
        double g = Math.max(0, along / AXIS_STEP);
        int i = Math.min(ax.length - 2, (int) g);
        double f = Math.min(1, g - i);
        return ax[i] + (ax[i + 1] - ax[i]) * f;
    }

    private double axisAt(Plume p, double along) {
        double sum = 0;
        for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++)
            sum += base.sample(p.x + p.ux * (along + 300 * i) - p.uz * 300 * j, p.z + p.uz * (along + 300 * i) + p.ux * 300 * j).y();
        // below the ground round it, and no higher than the ground at the plume, falling away from it: a low
        // plain through whatever mountains it crosses
        double fall = p.ground - 14 - 22 * Math.min(1, along / set.track());
        return Math.max(sea + 6, Math.min(sum / 9 - 12, fall));
    }

    /** The springs and geysers in the young caldera of the plume, in a few basins. */
    public List<Spring> springs(Plume p) {
        return springs.computeIfAbsent(p, q -> {
            List<Spring> out = new ArrayList<>();
            int basins = 3;
            for (int b = 0; b < basins; b++) {
                double bx = (Noise.hash01(q.seed, 50, b) - 0.3) * set.calderaLong() * 0.9;
                double bz = (Noise.hash01(q.seed, 51, b) - 0.5) * set.calderaShort() * 1.2;
                int n = 4 + (int) (5 * Noise.hash01(q.seed, 52, b));
                for (int i = 0; i < n; i++) {
                    double ox = bx + (Noise.hash01(q.seed, 53 + b, i) - 0.5) * 120, oz = bz + (Noise.hash01(q.seed, 63 + b, i) - 0.5) * 120;
                    double cx = ox - set.calderaLong() * 0.2;
                    double wx = q.x + cx * q.ux - oz * q.uz, wz = q.z + cx * q.uz + oz * q.ux;
                    boolean geyser = Noise.hash01(q.seed, 70 + b, i) < 0.35;
                    double rad = geyser ? 3 : 4 + 9 * Noise.hash01(q.seed, 80 + b, i);
                    Spring sp = new Spring(wx, wz, rad, geyser);
                    if (floorAt(q, sp) > lakeLevel(q) + 3) out.add(sp);          // not in the lake
                }
            }
            return List.copyOf(out);
        });
    }

    /** The level of the flat ground round a spring: the caldera floor at its centre, without the springs. */
    private double floorAt(Plume p, Spring sp) {
        double dx = sp.x - p.x, dz = sp.z - p.z;
        double cx = dx * p.ux + dz * p.uz + set.calderaLong() * 0.2, cz = -dx * p.uz + dz * p.ux;
        double top = p.ground + set.plateau();
        double floor = top - 24;
        floor -= 34 * Noise.smoothstep(-0.15, 0.6, -cx / set.calderaLong() * 0.8 + cz / set.calderaShort() * 0.4
                + 0.3 * Noise.fbm(p.seed + 7, (p.x + cx) / 220.0, (p.z + cz) / 220.0, 3));
        for (int d = 0; d < 2; d++) {
            double rx = (d == 0 ? 0.35 : -0.05) * set.calderaLong(), rz = (d == 0 ? -0.2 : 0.35) * set.calderaShort();
            double rd = Math.hypot(cx - rx, cz - rz) / (set.calderaShort() * 0.4);
            floor += 18 * Math.exp(-2.5 * rd * rd);
        }
        return Math.floor(floor) + 0.5;
    }

    /** The spring whose rings reach (x, z), or null. */
    public Spring springAt(double x, double z) {
        for (Plume p : plumesNear(x, z))
            if (Math.abs(x - p.x) < set.calderaLong() * 2 && Math.abs(z - p.z) < set.calderaLong() * 2)
                for (Spring sp : springs(p)) if (Math.hypot(x - sp.x, z - sp.z) < sp.radius * 2.2) return sp;
        return null;
    }

    private static double sq(double v) { return v * v; }
}
