package net.pochi.pochimod.geo.climate;

import net.pochi.pochimod.geo.HeightSource;
import net.pochi.pochimod.geo.Noise;

import java.util.Arrays;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.IntStream;

/**
 * How strongly the ice of the last ice age lay on each place (see docs/landforms/glacial.md), 0 (never) .. 1 (under
 * a thick sheet). Fjords and glacial valleys are cut where it is strong.
 *
 * It comes from the broad warm and cold belts of the climate field (ClimateField.seaWarmth) and from the height of
 * the ice's source: ice gathers on high ground and flows down from it, so a place counts as high as the highest
 * ground round it (within SOURCE blocks, a little discounted). Which warmth is "cold" is measured for each world, as
 * the climate biomes do (the belts differ a lot from seed to seed): at the coldest 5 % of the land's sea warmth the
 * ice reaches the sea; at the median it does not, unless the ground rises HEIGHT blocks or so.
 *
 * Values are computed on a coarse grid (NODE blocks) and interpolated; every node is a pure function of its
 * position and the ground before rivers, so the result never depends on the order of requests.
 */
public final class GlacialField {
    public static final int NODE = 128;
    private static final int TILE = 32;
    private static final int MAX_TILES = 64;
    private static final double SOURCE = 1500;       // ice comes down from ground this far away
    private static final double SOURCE_SHARE = 0.8;  // ... counted at this share of its height
    private static final double HEIGHT = 250;        // this much height makes up for warmth from p5 to the median
    private static final double EDGE = 0.3;          // the ice fades in over t = EDGE .. -EDGE (t 0: p5 at sea level)
    private static final double HALF = 24000, STEP = 800;

    private final HeightSource ground;
    private final long worldSeed;
    private final double sea, cold, median;
    private final ConcurrentHashMap<Long, float[]> tiles = new ConcurrentHashMap<>();

    public GlacialField(HeightSource ground) {
        this.ground = ground;
        this.worldSeed = ground.settings().seed();
        this.sea = ground.settings().seaLevel();
        // this world's sea warmth on land, measured round the origin
        int n = (int) (2 * HALF / STEP) + 1;
        double[] v = new double[n * n];
        boolean[] land = new boolean[n * n];
        IntStream.range(0, n * n).parallel().forEach(p -> {
            double x = -HALF + (p % n) * STEP, z = -HALF + (p / n) * STEP;
            if (ground.sample(x, z).y() > sea) { land[p] = true; v[p] = ClimateField.seaWarmth(worldSeed, x, z); }
        });
        double[] w = new double[n * n];
        int k = 0;
        for (int p = 0; p < n * n; p++) if (land[p]) w[k++] = v[p];
        if (k < 100) { cold = -0.3; median = 0; }    // hardly any land: about the spread of other seeds
        else {
            w = Arrays.copyOf(w, k);
            Arrays.sort(w);
            cold = w[(int) (0.05 * k)];
            median = Math.max(w[k / 2], cold + 0.05);
        }
    }

    /** Strength of the past ice at (x, z), 0 .. 1. */
    public double strength(double x, double z) {
        double gx = x / NODE, gz = z / NODE;
        long ix = (long) Math.floor(gx), iz = (long) Math.floor(gz);
        double fx = gx - ix, fz = gz - iz;
        double a = node(ix, iz), b = node(ix + 1, iz), c = node(ix, iz + 1), d = node(ix + 1, iz + 1);
        return (a * (1 - fx) + b * fx) * (1 - fz) + (c * (1 - fx) + d * fx) * fz;
    }

    /** The strength at (x, z) as a node of the grid would have it, without filling the grid round it. */
    public double point(double x, double z) { return at(x, z); }

    /** {p5, median} of this world's sea warmth on land: the thresholds, for /geo info and the tests. */
    public double[] thresholds() { return new double[]{cold, median}; }

    private double node(long ix, long iz) {
        long tx = Math.floorDiv(ix, TILE), tz = Math.floorDiv(iz, TILE);
        long key = (tx << 32) ^ (tz & 0xffffffffL);
        float[] t = tiles.get(key);
        if (t == null) {
            t = tile(tx, tz);
            if (tiles.size() >= MAX_TILES) tiles.clear();
            tiles.put(key, t);
        }
        return t[(int) (iz - tz * TILE) * TILE + (int) (ix - tx * TILE)];
    }

    private float[] tile(long tx, long tz) {
        float[] t = new float[TILE * TILE];
        for (int lz = 0; lz < TILE; lz++)
            for (int lx = 0; lx < TILE; lx++)
                t[lz * TILE + lx] = (float) at((tx * TILE + lx) * NODE, (tz * TILE + lz) * NODE);
        return t;
    }

    private double at(double x, double z) {
        double high = ground.sample(x, z).y() - sea;
        // the source of the ice: the highest ground round about, on two rings
        for (double r : new double[]{SOURCE / 2, SOURCE})
            for (int k = 0; k < 12; k++) {
                double a = k * Math.PI / 6 + (r == SOURCE ? Math.PI / 12 : 0);
                high = Math.max(high, SOURCE_SHARE * (ground.sample(x + r * Math.cos(a), z + r * Math.sin(a)).y() - sea));
            }
        double t = (ClimateField.seaWarmth(worldSeed, x, z) - cold) / (median - cold) - Math.max(0, high) / HEIGHT;
        return Noise.smoothstep(EDGE, -EDGE, t);
    }
}
