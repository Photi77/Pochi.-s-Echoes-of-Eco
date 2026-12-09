package net.pochi.pochimod.geo.climate;

import net.pochi.pochimod.geo.HeightSource;
import net.pochi.pochimod.geo.Noise;

import java.util.concurrent.ConcurrentHashMap;

/**
 * Climate of the ground (see docs/landforms/climate.md): how warm and how dry each place is, from
 * the shape of the land rather than from noise alone.
 *
 *   wind     - each region has a prevailing wind; its direction turns slowly over tens of thousands
 *              of blocks
 *   moisture - the wind carries moisture inland from the sea and drops it on the way: it falls off
 *              with the distance to the sea upwind, and behind mountains higher than the place itself
 *              (a rain shadow)
 *   belts    - broad dry and wet belts, standing in for the subtropical deserts of real latitudes
 *   warmth   - broad warm and cold belts, colder with height
 *
 * Values are computed on a coarse grid (NODE blocks) and interpolated. Every node is a pure function
 * of its position and the ground before rivers, so the result never depends on the order of requests.
 */
public final class ClimateField {
    public static final int NODE = 128;
    private static final int TILE = 32;                  // nodes per tile side
    private static final int MAX_TILES = 64;
    private static final double STEP = 160;              // walk upwind in steps of this many blocks
    private static final int STEPS = 75;                 // as far as 12000 blocks
    private static final double[] FAN = {-0.26, 0, 0.26}; // three walks, about 15 degrees apart, so the wind leaves no streaks

    private final HeightSource ground;
    private final ClimateSettings set;
    private final long seed;
    private final double sea;
    private final ConcurrentHashMap<Long, float[]> tiles = new ConcurrentHashMap<>();

    public ClimateField(HeightSource ground, ClimateSettings settings) {
        this.ground = ground;
        this.set = settings;
        this.seed = Noise.hash(ground.settings().seed(), 77, 3);
        this.sea = ground.settings().seaLevel();
    }

    public ClimateSettings settings() { return set; }

    /** Dryness, 0 (wet) .. 1 (desert). */
    public double aridity(double x, double z) { return interpolate(x, z, 0); }

    /** Warmth, about -1 (cold) .. 1 (hot), at the height of the ground before rivers. */
    public double warmth(double x, double z) { return interpolate(x, z, 1); }

    /** Direction the prevailing wind blows towards, as a unit vector. */
    public double[] wind(double x, double z) {
        double a = 2 * Math.PI * Noise.hash01(seed, 1, 1) + 2.2 * Noise.fbm(seed + 1, x / 60000.0, z / 60000.0, 2);
        return new double[]{Math.cos(a), Math.sin(a)};
    }

    // ------------------------------------------------------------------ grid

    private double interpolate(double x, double z, int k) {
        double gx = x / NODE, gz = z / NODE;
        long ix = (long) Math.floor(gx), iz = (long) Math.floor(gz);
        double fx = gx - ix, fz = gz - iz;
        double a = node(ix, iz, k), b = node(ix + 1, iz, k), c = node(ix, iz + 1, k), d = node(ix + 1, iz + 1, k);
        return (a * (1 - fx) + b * fx) * (1 - fz) + (c * (1 - fx) + d * fx) * fz;
    }

    private double node(long ix, long iz, int k) {
        long tx = Math.floorDiv(ix, TILE), tz = Math.floorDiv(iz, TILE);
        long key = (tx << 32) ^ (tz & 0xffffffffL);
        float[] t = tiles.get(key);
        if (t == null) {
            t = tile(tx, tz);
            if (tiles.size() >= MAX_TILES) tiles.clear();
            tiles.put(key, t);
        }
        int lx = (int) (ix - tx * TILE), lz = (int) (iz - tz * TILE);
        return t[2 * (lz * TILE + lx) + k];
    }

    private float[] tile(long tx, long tz) {
        float[] t = new float[2 * TILE * TILE];
        for (int lz = 0; lz < TILE; lz++)
            for (int lx = 0; lx < TILE; lx++) {
                double x = (tx * TILE + lx) * NODE, z = (tz * TILE + lz) * NODE;
                double[] v = at(x, z);
                t[2 * (lz * TILE + lx)] = (float) v[0];
                t[2 * (lz * TILE + lx) + 1] = (float) v[1];
            }
        return t;
    }

    /** Warmth at the sea surface (the broad warm and cold belts alone), for a world of this seed. */
    public static double seaWarmth(long worldSeed, double x, double z) {
        return 0.8 * Noise.fbm(Noise.hash(worldSeed, 77, 3) + 3, x / 40000.0, z / 40000.0, 2);
    }

    /**
     * Aridity and warmth at (x, z) as a node of the grid would have them, without filling the grid round it: for
     * statistics over a wide area (ClimateBiomes.of).
     */
    public double[] point(double x, double z) { return at(x, z); }

    /** Aridity and warmth at one node. */
    double[] at(double x, double z) {
        double here = ground.sample(x, z).y();
        double warmth = 0.8 * Noise.fbm(seed + 3, x / 40000.0, z / 40000.0, 2) - Math.max(0, here - sea) / 300;
        if (here < sea) return new double[]{0, warmth};
        // walk upwind until the sea: how far, and how high the mountains in between rise above this place
        double[] w = wind(x, z);
        double moisture = 0;
        for (double turn : FAN) {
            double c = Math.cos(turn), s = Math.sin(turn), wx = w[0] * c - w[1] * s, wz = w[0] * s + w[1] * c;
            double dist = STEP * STEPS, lift = 0;
            for (int i = 1; i <= STEPS; i++) {
                double y = ground.sample(x - wx * STEP * i, z - wz * STEP * i).y();
                if (y < sea) { dist = STEP * i; break; }
                lift = Math.max(lift, y - here);
            }
            moisture += Math.exp(-dist / set.reach()) * Math.exp(-lift / set.shadow()) / FAN.length;
        }
        double belt = 0.5 + 0.5 * Noise.fbm(seed + 2, x / 30000.0, z / 30000.0, 2);       // 0 wet belt .. 1 dry belt
        moisture *= 1 + set.belt() / 2 - set.belt() * belt;
        moisture += 0.08 * Noise.fbm(seed + 4, x / 3000.0, z / 3000.0, 2);
        return new double[]{Math.max(0, Math.min(1, 1 - moisture)), warmth};
    }
}
