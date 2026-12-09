package net.pochi.pochimod.geo.landform;

import net.pochi.pochimod.geo.GeoSample;
import net.pochi.pochimod.geo.HeightSource;
import net.pochi.pochimod.geo.Noise;
import net.pochi.pochimod.geo.river.TerrainColumn;

import java.util.concurrent.ConcurrentHashMap;

/**
 * Travertine terraces in the style of Pamukkale (see docs/landforms/pamukkale.md).
 *
 * Below a spring on a hillside, a white fan of travertine steps down the slope. Each terrace is a row
 * of shallow pools, dammed by a rim along its lower edge, with low walls between neighbouring pools and
 * along the sides of the fan. The terraces are a function of position alone, not of the ground below,
 * so every pool can be checked to be closed on all four sides.
 */
public final class Pamukkale implements LandformModule {
    public static final String ID = "pamukkale";
    /** Landforms key: the spring's mound and the curtains stand no higher above the ground than a terrace may (L-07). */
    public static final String NO_FLOAT = "pamukkale_no_float";
    private static final double CLEARANCE = 8;                       // flat ground kept beside rivers and lakes
    private static final double DRY = 3;                             // no pools this close to that, so that walls stay around them
    private static final double RIM = 2;                             // the dam along the lower edge of a terrace
    private static final double WALL = 2;                            // the wall along the sides of the fan
    private static final double FLOAT = 12;                          // no travertine where the terrace would stand higher above the ground
    private static final double POOL_FLOAT = 8;                      // no pools higher above the ground than this (dry steps between)
    private static final double MIN_FALL = 0.15;                     // least mean fall over the first 150 blocks of the fan
    private static final double CURTAIN = 0.6;                      // how far a curtain reaches out, per block of its height
    private static final double SKIRT = 1.5;                        // fall of the slope beside the fan, per block outwards
    private static final int MAX_CACHED = 256;
    private static final double SEA = 65;

    private final PamukkaleSettings set;
    private HeightSource ground;
    private final ConcurrentHashMap<Long, Fan> fans = new ConcurrentHashMap<>();

    private final boolean noFloat;

    public Pamukkale(PamukkaleSettings settings) { this(settings, false); }

    /**
     * @param noFloat new worlds: the rims are worked out from the ground before rivers, so where a river has cut
     *                deep below the spring, its mound and the curtain below a high terrace stood as walls far above
     *                the ground (up to 130 blocks); they are held to the same limit as the terraces
     */
    public Pamukkale(PamukkaleSettings settings, boolean noFloat) {
        this.set = settings;
        this.noFloat = noFloat;
    }

    @Override public String id() { return ID; }

    @Override public int priority() { return 6; }

    @Override public int spacing() { return 1600; }

    @Override public int maxRadius() { return (int) Math.ceil(set.lengthMax() + set.widthMax() + 16); }

    @Override public void bind(HeightSource ground) { this.ground = ground; }

    // ------------------------------------------------------------------ where

    /** Downhill direction and slope at a point of the ground. */
    private static double[] downhill(HeightSource g, double x, double z) {
        double gx = (g.sample(x + 24, z).y() - g.sample(x - 24, z).y()) / 48;
        double gz = (g.sample(x, z + 24).y() - g.sample(x, z - 24).y()) / 48;
        double m = Math.hypot(gx, gz);
        return new double[]{-gx / Math.max(m, 1e-9), -gz / Math.max(m, 1e-9), m};
    }

    @Override
    public Site site(HeightSource ground, double x, double z, long seed) {
        GeoSample c = ground.sample(x, z);
        int sea = ground.settings().seaLevel();
        if (c.uplift() > 0.45 || c.y() < sea + 40 || c.y() > sea + 260) return null;
        double[] d = downhill(ground, x, z);
        if (d[2] < 0.15 || d[2] > 0.9) return null;                 // a hillside, neither flat nor a cliff
        // and steep for a good way down, so that the terraces fall in high steps (the real ones hang on a scarp)
        if ((c.y() - ground.sample(x + d[0] * 150, z + d[1] * 150).y()) / 150 < MIN_FALL) return null;
        // where hot springs bring up lime (a stand-in until there is a geology field)
        long sRock = Noise.hash(ground.settings().seed(), 99, 1);
        if (Noise.fbm(sRock, x / 5000.0, z / 5000.0, 2) < 0.1) return null;
        double length = set.lengthMin() + (set.lengthMax() - set.lengthMin()) * Noise.hash01(seed, 1, 0);
        if (ground.sample(x + d[0] * length, z + d[1] * length).y() < sea + 5) return null;
        return new Site(x, z, length + set.widthMax() + 16, seed, c.y());
    }

    // ------------------------------------------------------------------ shape

    /** The layout of one fan: direction, size and the terraces (start along the slope, rim height). */
    private record Fan(double ux, double uz, double length, double width, double[] start, int[] rim) {}

    private Fan fan(Site s) {
        Fan f = fans.get(s.seed());
        if (f != null) return f;
        double[] d = downhill(ground, s.x(), s.z());
        long seed = s.seed();
        double length = set.lengthMin() + (set.lengthMax() - set.lengthMin()) * Noise.hash01(seed, 1, 0);
        double width = set.widthMax() * (0.6 + 0.4 * Noise.hash01(seed, 2, 0));
        // the hill along the axis, never rising downhill: the deposit lies on it, a few blocks thick
        int k = (int) Math.ceil(length / 8) + 1;
        double[] profile = new double[k];
        for (int j = 0; j < k; j++) {
            double y = ground.sample(s.x() + d[0] * j * 8, s.z() + d[1] * j * 8).y();
            profile[j] = j == 0 ? y : Math.min(profile[j - 1], y);
        }
        java.util.List<double[]> rows = new java.util.ArrayList<>();
        double u = 0;
        int top = Integer.MAX_VALUE;
        for (int i = 0; u < length && i < 400; i++) {
            int j = Math.min(k - 1, (int) (u / 8));
            double here = profile[j] + 3;
            int step = Math.max(2, (int) Math.round(set.step() * (0.6 + 0.9 * Noise.hash01(seed, 11, i))));
            top = i == 0 ? (int) Math.floor(here) : (int) Math.min(top - step, Math.floor(here + 1));
            rows.add(new double[]{u, top});
            // a terrace is as long as the hill needs to fall by one step, so that the terraces sit on it
            double slope = (profile[Math.max(0, j - 2)] - profile[Math.min(k - 1, j + 2)]) / (8.0 * (Math.min(k - 1, j + 2) - Math.max(0, j - 2)));
            u += Math.max(5, Math.min(30, step / Math.max(slope, 0.05))) * (0.75 + 0.5 * Noise.hash01(seed, 10, i));
        }
        double[] start = new double[rows.size() + 1];
        int[] rim = new int[rows.size()];
        for (int i = 0; i < rows.size(); i++) { start[i] = rows.get(i)[0]; rim[i] = (int) rows.get(i)[1]; }
        start[rows.size()] = u;
        f = new Fan(d[0], d[1], u, width, start, rim);
        if (fans.size() > MAX_CACHED) fans.clear();
        fans.put(s.seed(), f);
        return f;
    }

    @Override
    public LandformColumn column(Site s, double x, double z, TerrainColumn t) {
        Fan f = fan(s);
        double dx = x - s.x(), dz = z - s.z();
        double u = dx * f.ux + dz * f.uz, v = -dx * f.uz + dz * f.ux;
        if (u < -14 || u >= f.length + 8) return null;
        double w = f.width * (0.35 + 0.65 * Noise.smoothstep(0, 0.35 * f.length, u))
                * (1 + 0.3 * Noise.fbm(s.seed() + 3, u / 45.0, 0.5, 3));
        if (Math.abs(v) > w + 8) return null;
        double ground = t.terrainY();
        if (u < -6 || u >= f.length || Math.abs(v) > w) {
            // just outside the fan: no travertine, but the envelope must stand up beside its walls
            int near = f.rim[Math.max(0, Math.min(f.rim.length - 1, (int) (f.rim.length * Math.max(0, u) / f.length)))];
            double env = Math.max(ground, f.rim[0] + 1 + (u < 0 ? 0 : near - f.rim[0])) + 8;
            // beside the fan the travertine runs down to the ground as a slope instead of a wall
            if (t.bank() >= CLEARANCE && ground >= SEA + 3) {
                int j = 0;
                while (j + 1 < f.rim.length && f.start[j + 1] <= u) j++;
                double base = u < 0 ? f.rim[0] + 1 : f.rim[j];                   // the mound around the spring stands one higher
                double out = Math.hypot(Math.max(0, Math.abs(v) - w), Math.max(0, u - f.length) + Math.max(0, -6 - u));
                double top = Math.floor(base - SKIRT * out);
                if (top > ground && base - ground <= FLOAT) return new LandformColumn(Math.max(env, top + 6), top, ID, Double.NaN);
            }
            return new LandformColumn(env, ground, ID, Double.NaN);
        }
        if (u < 0) return mound(f, ground);                            // a low mound around the spring
        // the terrace edges wander across the slope instead of running straight; the end of the fan does not,
        // so no pools near it (its last dam may lie beyond it)
        boolean toe = u > f.length - 10;
        u -= 5 * Noise.fbm(s.seed() + 6, v / 45.0, u / 90.0, 2);
        if (u < 0) return mound(f, ground);
        int i = 0;
        while (i + 1 < f.rim.length && f.start[i + 1] <= u) i++;
        int rim = f.rim[i];
        // no travertine beside rivers, nor bridging a valley across the fan: envelope only
        if (t.bank() < CLEARANCE || ground < SEA + 3) return new LandformColumn(Math.max(rim, ground) + 8, ground, ID, Double.NaN);
        if (rim - ground > FLOAT) {
            // where the terrace would stand too high, it slopes down to the ground instead of ending in a cliff
            // (level for the first two blocks, so that no pool nearby is left lower than its water)
            double top = Math.floor(rim - 3 * Math.max(0, rim - ground - FLOAT - 2));
            return new LandformColumn(Math.max(rim, ground) + 8, Math.max(ground, top), ID, Double.NaN);
        }
        if (Math.abs(v) > w - WALL) return wall(rim, ground);
        // lanes down the slope, laneMin to laneMax wide, with wandering walls; each lane is a column of small pools
        double vv = v + 1.5 * Noise.fbm(s.seed() + 9, u / 10.0, v / 25.0, 2);
        double lo = -f.width - 20 - 20 * Noise.hash01(s.seed() + 10, 0, 0), hi = lo;
        int lane = 0;
        for (; lane < 1000; lane++) {
            hi = lo + set.laneMin() + (set.laneMax() - set.laneMin()) * Noise.hash01(s.seed() + 11, lane, 0);
            if (vv < hi) break;
            lo = hi;
        }
        double pw = hi - lo, q = 2 * (vv - lo) / pw - 1;
        LandformColumn c = pools(s, f, i, lane, pw, q, u, v, ground, t, toe);
        // below the dam of the terrace above, the travertine hangs over as a rounded curtain: flat at its lip,
        // nearly upright at its foot, and reaching furthest out in the middle of each lane
        if (i > 0) {
            double hu = f.rim[i - 1] - (rows(f, s.seed(), i - 1, lane) - 1), h = hu - f.rim[i];
            double qn = Math.min(1, Math.abs(q));
            double reach = h * CURTAIN * (0.45 + 0.8 * (1 - qn * qn)) * (0.8 + 0.4 * Noise.hash01(s.seed() + 16, i, lane));
            double d = u - f.start[i];
            if (h > 0 && d < reach) {
                double top = Math.floor(f.rim[i] + h * Math.sqrt(1 - (d / reach) * (d / reach)));
                boolean floats = noFloat && top - ground > FLOAT;
                if (!floats && (top > c.exact() || !Double.isNaN(c.water()))) return wall(Math.max(top, f.rim[i]), ground);
            }
        }
        return c;
    }

    /** How many rows of pools, each one block lower, terrace {@code i} has in a lane. */
    private static int rows(Fan f, long seed, int i, int lane) {
        int step = i + 1 < f.rim.length ? f.rim[i] - f.rim[i + 1] : 2;
        return Math.max(1, Math.min(step - 1, 1 + (int) (4 * Noise.hash01(seed + 7, i, lane))));
    }

    /** The pools of one lane of a terrace: half-moon pools whose rims bow downhill, in rows that fall by one block. */
    private LandformColumn pools(Site s, Fan f, int i, int lane, double pw, double q, double u, double v, double ground, TerrainColumn t, boolean toe) {
        int rim = f.rim[i];
        double inner = 1 - 2.6 / pw;
        boolean side = Math.abs(q) > inner;                                   // the wall between two lanes (thick enough when bent)
        // every rim in the lane bows downhill by the same amount, a little to one side, so the pools between
        // two rims are crescents; lanes differ, so neighbouring pools fit into each other like scales
        double qa = Math.max(-1, Math.min(1, q / inner)) - 0.5 * (Noise.hash01(s.seed() + 15, i, lane) - 0.5);
        double b = pw * (0.25 + 0.2 * Noise.hash01(s.seed() + 12, i, lane));
        double grad = Math.sqrt(1 + Math.pow(4 * b * qa / (pw - 2.6), 2));    // how steeply a rim crosses the lane
        // a terrace falls in 1 to 4 small steps of one block: rows of pools, each spilling into the next;
        // where the rows begin differs from lane to lane, so the pools do not line up across the fan
        int rows = rows(f, s.seed(), i, lane);
        double len = (f.start[i + 1] - f.start[i]) / rows;
        double uc = u - 1.5 * Noise.fbm(s.seed() + 8, v / 12.0, i * 7.3, 2)
                - len * (Noise.hash01(s.seed() + 13, i, lane) - 0.5) + b * qa * qa;
        if (side) {
            // as high as the highest pool that may lie beside it
            int m = Math.max(0, Math.min(rows - 1, (int) Math.floor((uc - 2 * grad - 1 - f.start[i]) / len)));
            return wall(rim - m, ground);
        }
        int m = Math.max(0, Math.min(rows - 1, (int) Math.floor((uc - f.start[i]) / len)));
        int level = rim - m;
        // a row holds several pools of poolMin to poolMax along the slope, all at its level, each behind its own dam
        double rowStart = f.start[i] + m * len;
        int subs = Math.max(1, (int) Math.round(len / (set.poolMin() + (set.poolMax() - set.poolMin()) * Noise.hash01(s.seed() + 14, i * 4L + m, lane))));
        double subLen = len / subs;
        int p = Math.max(0, Math.min(subs - 1, (int) Math.floor((uc - rowStart) / subLen)));
        double end = rowStart + (p + 1) * subLen;
        // between pools of one row the water stands as high on both sides, so one block is enough;
        // measured across the slope the dam keeps its thickness where the rim runs steeply
        double dam = (p == subs - 1 ? RIM : 1) * grad;
        if (uc >= end - dam || u >= f.start[i + 1] - RIM) return wall(level, ground);
        // a pool where the ground lies well below it and nothing open is near; otherwise a dry terrace at rim height
        // and where the terrace above is kept too, so that the pool is not open towards a cut-off one
        double above = i > 0 ? f.rim[i - 1] : f.rim[0] + 1;
        boolean water = !toe && t.bank() >= CLEARANCE + DRY && ground < level - 1 && level - ground <= POOL_FLOAT
                && above - ground <= FLOAT - 2 && ground >= SEA + 6;
        return water ? new LandformColumn(level + 6, level - 1, ID, level) : wall(level, ground);
    }

    /** The mound round the spring; in new worlds it slopes down to the ground where it would float, as a terrace does. */
    private LandformColumn mound(Fan f, double ground) {
        double rim = f.rim[0] + 1;
        if (!noFloat || rim - ground <= FLOAT) return wall(rim, ground);
        double top = Math.floor(rim - 3 * Math.max(0, rim - ground - FLOAT - 2));
        return new LandformColumn(rim + 8, Math.max(ground, top), ID, Double.NaN);
    }

    private static LandformColumn wall(double top, double ground) {
        return new LandformColumn(Math.max(top, ground) + 6, Math.max(top, ground), ID, Double.NaN);
    }
}
