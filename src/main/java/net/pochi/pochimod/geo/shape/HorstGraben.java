package net.pochi.pochimod.geo.shape;

import net.pochi.pochimod.geo.GeoSample;
import net.pochi.pochimod.geo.HeightSource;
import net.pochi.pochimod.geo.Noise;

/**
 * Horsts and grabens: the fault blocks of a continental rift (see docs/landforms/horst_graben.md). Where a
 * continent is pulled apart, it breaks along normal faults (dipping about 60 degrees) into long blocks parallel
 * to the rift. The middle one sinks (the rift valley, a graben, filled flat with sediment), those beside it are
 * lifted as the rift shoulders (horsts), highest at the edge of the valley and sloping gently away from it, and
 * further out the blocks are smaller. Along the rift a fault dies out after some distance and the next one takes
 * over, so the walls are higher and lower in turn (relay ramps between them).
 *
 * GeoMap says how strong a continental rift (two continental plates parting) is here, how far from its axis the column is and which way
 * is across it. Before rivers, so they run along the valley and cut through the shoulders where they must.
 * The whole rift is domed up first (uplift), so that the valley lies above the plain round it, as in East
 * Africa. Only on land, never below the sea.
 */
public final class HorstGraben implements ShapeModule {
    public static final String ID = "horst_graben";
    /** Landforms key (new worlds): basins sunk along the rift valley, which the rivers fill as long lakes. */
    public static final String LAKES = "horst_graben_lakes";
    private static final double LAKE = 45;          // how much deeper the valley sinks in a basin, at most
    private static final double BASIN = 1100;       // scale of the basins along the valley
    private static final double FLOOR = 3;          // the valley floor stays at least this far above the sea
    private static final double WOBBLE = 25;        // the fault traces are not straight
    private static final double SEGMENT = 700;      // length over which a fault's throw changes
    private static final double SHOULDER_SLOPE = 0.45; // the shoulders lose this share of their height away from the rift

    private final HorstGrabenSettings set;
    private final double sea;
    private final long seed;
    private final boolean lakes;

    public HorstGraben(HeightSource base, HorstGrabenSettings settings) { this(base, settings, false); }

    public HorstGraben(HeightSource base, HorstGrabenSettings settings, boolean lakes) {
        this.set = settings;
        this.lakes = lakes;
        this.sea = base.settings().seaLevel();
        this.seed = Noise.hash(base.settings().seed(), 97, 3);
    }

    @Override
    public double height(double x, double z, GeoSample s) {
        double w = Noise.smoothstep(0.06, 0.4, s.riftLand());
        if (w <= 0) return s.y();
        // fading out toward the coast over the crust (smooth, about 100 blocks), not over the height: the ground
        // can drop to the sea within a few blocks, and the shoulders would end there in a cliff
        double land = Noise.smoothstep(0.02, 0.15, s.crust());
        if (land <= 0) return s.y();
        double gain = w * land;
        double d = blocks(x, z, s.riftSide(), s.riftAngle(), gain);
        // where two rifts meet, both count, so that nothing jumps where the stronger one changes
        if (s.riftMix() > 0) d += s.riftMix() * (blocks(x, z, s.riftSide2(), s.riftAngle2(), gain) - d);
        double y = s.y() + gain * (set.uplift() + d);
        if (set.uplift() + d < 0) y = Math.max(y, Math.min(s.y(), sea + FLOOR));
        return y;
    }

    /** How far the fault blocks of one rift move the ground: u across it, angle the way across. */
    private double blocks(double x, double z, double u, double angle, double gain) {
        double cx = Math.cos(angle), cz = Math.sin(angle);
        double along = -x * cz + z * cx;
        int k = block(u, along);
        double lo = edge(k, along), hi = edge(k + 1, along);
        double t = (u - lo) / (hi - lo);
        double d = throwOf(k, along, t);
        // the fault scarps between this block and the ones beside it
        double dl = throwOf(k - 1, along, 1), dr = throwOf(k + 1, along, 0);
        double d0 = throwOf(k, along, 0), d1 = throwOf(k, along, 1);
        double sl = scarp(dl, d0, gain), sr = scarp(d1, dr, gain);
        if (u - lo < sl) d = dl + (d - dl) * Noise.smoothstep(-sl, sl, u - lo);
        else if (hi - u < sr) d = d + (dr - d) * (1 - Noise.smoothstep(-sr, sr, hi - u));
        if (d > 0) d *= 1 + 0.15 * Noise.fbm(seed + 5, x / 90.0, z / 90.0, 3);   // the shoulders are worn
        return d;
    }

    /**
     * 0..1: where the valley floor sinks further, in basins strung along it. Closed on every side (the valley
     * walls across it, the floor rising again along it), so the rivers fill them as long, narrow lakes, as in
     * the rift lakes of East Africa (Tanganyika, Malawi).
     */
    private double basin(double along) {
        return Noise.smoothstep(0.05, 0.4, Noise.fbm(seed + 41, along / BASIN, 0.5, 2));
    }

    /** Half the width of the scarp between two throws: steep, about 65 degrees at its middle. */
    private static double scarp(double a, double b, double gain) {
        return Math.max(3, 0.35 * Math.abs(a - b) * gain);
    }

    /** The block that u lies in, at this place along the rift. Block 0 is the valley, round the axis. */
    private int block(double u, double along) {
        int k = (int) Math.floor(u / set.width() + 0.5);
        if (u < edge(k, along)) return k - 1;
        if (u >= edge(k + 1, along)) return k + 1;
        return k;
    }

    /** The fault between blocks k - 1 and k: across the rift, at this place along it. */
    private double edge(int k, double along) {
        double jitter = 0.36 * (Noise.hash01(seed, k, 1) - 0.5);
        return set.width() * (k - 0.5 + jitter) + WOBBLE * Noise.fbm(seed + 17L * k, along / 400.0, 0.5, 2);
    }

    /**
     * How far block k is moved up or down at t (0 at its edge toward -u, 1 toward +u). Block 0 is the valley in
     * the middle, the shoulders beside it, lower blocks further out.
     */
    private double throwOf(int k, double along, double t) {
        int n = k;
        double strength = 0.55 + 0.45 * Noise.smoothstep(-0.4, 0.4, Noise.fbm(seed + 31L * k, along / SEGMENT, 0.37 * k, 2));
        int m = Math.abs(n);
        if (m == 0) return -set.depth() * strength - (lakes ? LAKE * basin(along) : 0);
        if (m % 2 == 1) {
            double near = n > 0 ? t : 1 - t;                                // 0 at the side toward the rift
            return set.height() * strength * Math.max(0, 1 - 0.25 * (m - 1)) * (1 - SHOULDER_SLOPE * near);
        }
        return -0.4 * set.depth() * strength;
    }
}
