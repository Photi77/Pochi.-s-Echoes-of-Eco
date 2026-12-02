package pochimod.geo.landform;

import pochimod.geo.GeoSample;
import pochimod.geo.HeightSource;
import pochimod.geo.Noise;
import pochimod.geo.river.TerrainColumn;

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
    private static final double CLEARANCE = 8;                       // flat ground kept beside rivers and lakes
    private static final double DRY = 3;                             // no pools this close to that, so that walls stay around them
    private static final double RIM = 2;                             // the dam along the lower edge of a terrace
    private static final double WALL = 2;                            // the wall along the sides of the fan
    private static final int MAX_CACHED = 256;
    private static final double SEA = 65;

    private final PamukkaleSettings set;
    private HeightSource ground;
    private final ConcurrentHashMap<Long, Fan> fans = new ConcurrentHashMap<>();

    public Pamukkale(PamukkaleSettings settings) { this.set = settings; }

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
        if (d[2] < 0.1 || d[2] > 0.7) return null;                  // a hillside, neither flat nor a cliff
        // where hot springs bring up lime (a stand-in until there is a geology field)
        long sRock = Noise.hash(ground.settings().seed(), 99, 1);
        if (Noise.fbm(sRock, x / 5000.0, z / 5000.0, 2) < 0.22) return null;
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
            double here = profile[j] + 4;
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
            return new LandformColumn(Math.max(ground, f.rim[0] + 1 + (u < 0 ? 0 : near - f.rim[0])) + 8, ground, ID, Double.NaN);
        }
        if (u < 0) return wall(f.rim[0] + 1, ground);                  // a low mound around the spring
        // the terrace edges wander across the slope instead of running straight
        u -= 5 * Noise.fbm(s.seed() + 6, v / 45.0, u / 90.0, 2);
        if (u < 0) return wall(f.rim[0] + 1, ground);
        int i = 0;
        while (i + 1 < f.rim.length && f.start[i + 1] <= u) i++;
        int rim = f.rim[i];
        // no travertine beside rivers, nor bridging a valley across the fan: envelope only
        if (t.bank() < CLEARANCE || rim - ground > 20 || ground < SEA + 3) return new LandformColumn(Math.max(rim, ground) + 8, ground, ID, Double.NaN);
        if (Math.abs(v) > w - WALL) return wall(rim, ground);
        // lanes down the slope, 8 to 25 wide, with wandering walls; each lane is a column of pools
        double vv = v + 3 * Noise.fbm(s.seed() + 9, u / 10.0, v / 25.0, 2);
        double lo = -f.width - 20 - 20 * Noise.hash01(s.seed() + 10, 0, 0), hi = lo;
        int lane = 0;
        for (; lane < 400; lane++) {
            hi = lo + 8 + 17 * Noise.hash01(s.seed() + 11, lane, 0);
            if (vv < hi) break;
            lo = hi;
        }
        double pw = hi - lo, q = 2 * (vv - lo) / pw - 1;
        // a terrace falls in 1 to 4 small steps of one block: rows of pools, each spilling into the next;
        // where the rows begin differs from lane to lane, so the pools do not line up across the fan
        int step = i + 1 < f.rim.length ? rim - f.rim[i + 1] : 2;
        int rows = Math.max(1, Math.min(step - 1, 1 + (int) (4 * Noise.hash01(s.seed() + 7, i, lane))));
        double len = (f.start[i + 1] - f.start[i]) / rows;
        double uw = u - 1.5 * Noise.fbm(s.seed() + 8, v / 12.0, i * 7.3, 2)
                - len * (Noise.hash01(s.seed() + 13, i, lane) - 0.5);
        int m = Math.max(0, Math.min(rows - 1, (int) Math.floor((uw - f.start[i]) / len)));
        int level = rim - m;
        if (Math.abs(q) > 1 - 3.2 / pw) return wall(level, ground);             // the wall between two lanes (thick enough when bent)
        // the dam along the lower edge bulges into its pool by its own amount: half-moon pools of all shapes
        double end = f.start[i] + (m + 1) * len;                                  // in the lane's own, shifted measure
        double bulge = pw * (0.12 + 0.4 * Noise.hash01(s.seed() + 12, i * 4L + m, lane));
        if (uw >= end - RIM - bulge * (1 - q * q) || u >= f.start[i + 1] - RIM) return wall(level, ground);
        rim = level;
        // a pool where the ground lies well below it and nothing open is near; otherwise a dry terrace at rim height
        boolean water = t.bank() >= CLEARANCE + DRY && ground < rim - 1 && rim - ground <= 8 && ground >= SEA + 6;
        return water ? new LandformColumn(rim + 6, rim - 1, ID, rim) : wall(rim, ground);
    }

    private static LandformColumn wall(double top, double ground) {
        return new LandformColumn(Math.max(top, ground) + 6, Math.max(top, ground), ID, Double.NaN);
    }
}
