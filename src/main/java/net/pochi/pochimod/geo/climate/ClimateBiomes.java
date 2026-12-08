package net.pochi.pochimod.geo.climate;

import net.pochi.pochimod.geo.HeightSource;

import java.util.Arrays;
import java.util.stream.IntStream;

/**
 * The climate field as the biome climate (docs/landforms/climate.md 9, option C): the multi-noise temperature
 * and vegetation become a mix of our warmth and dryness and the vanilla noise.
 *
 *   T = RHO * q(warmth) + sqrt(1 - RHO^2) * vanilla T + DRY * (ss(0.6, 0.82, aridity) - 0.5 * ss(0.3, 0.05, aridity))
 *   H = RHO * q(aridity) + sqrt(1 - RHO^2) * vanilla H
 *
 * q maps our values onto the spread of the vanilla noise on land, quantile to quantile, so the share of each
 * temperature and humidity band stays near vanilla. The vanilla part keeps biomes changing within a few hundred
 * blocks; our warmth alone changes over tens of thousands. The dry term is there because vanilla puts deserts and
 * badlands only in the hottest band: dry places are made hotter, wet ones a little cooler.
 *
 * Which quantiles: the first worlds use those of seed 777 (SEED_777). The climate differs a lot from seed to seed
 * (the median warmth on land is -0.04 for 12345 and -0.30 for 19980907), so with those a dry seed got deserts
 * and badlands on a third of its land. New worlds (landforms "climate_own_quantiles") measure their own (of()),
 * and the vanilla side is the mean of three seeds (it hardly changes from seed to seed).
 */
public final class ClimateBiomes {
    public static final double RHO = 0.8, DRY = 0.3;
    private static final double REST = Math.sqrt(1 - RHO * RHO);

    // land quantiles p0 p5 p25 p50 p75 p95 p100: our warmth -> vanilla T, our aridity -> vanilla H (inverted)
    /** Seed 777's, for the worlds made before climate_own_quantiles. Do not change. */
    public static final ClimateBiomes SEED_777 = new ClimateBiomes(
            new double[]{-2.0, -0.620, -0.309, -0.207, -0.005, 0.202, 1.0},
            new double[]{-1.0, -0.607, -0.252, 0.008, 0.251, 0.643, 1.0},
            new double[]{0.0, 0.009, 0.314, 0.539, 0.695, 0.804, 1.0},
            new double[]{0.6, 0.399, 0.169, 0.002, -0.163, -0.405, -0.7});
    // vanilla T and H on land, mean of seeds 777, 12345 and 19980907
    private static final double[] TQ3 = {-1.0, -0.583, -0.242, 0.003, 0.242, 0.591, 1.0};
    private static final double[] HQ3 = {0.6, 0.405, 0.170, 0.001, -0.166, -0.399, -0.7};
    private static final double[] P = {0.05, 0.25, 0.5, 0.75, 0.95};
    private static final double HALF = 24000, STEP = 800;  // the area measured: 48000 blocks square, 3721 points

    private final double[] wq, tq, aq, hq;

    private ClimateBiomes(double[] wq, double[] tq, double[] aq, double[] hq) {
        this.wq = wq; this.tq = tq; this.aq = aq; this.hq = hq;
    }

    /**
     * The quantiles of this world's own climate on land (ground above the sea in the plate map), measured round
     * the origin. The same for the same world every time.
     */
    public static ClimateBiomes of(ClimateField c, HeightSource ground, double sea) {
        int n = (int) (2 * HALF / STEP) + 1;
        // each point on its own (the grid of the climate field would be filled over the whole area), in parallel
        double[][] v = new double[n * n][];
        IntStream.range(0, n * n).parallel().forEach(p -> {
            double x = -HALF + (p % n) * STEP, z = -HALF + (p / n) * STEP;
            if (ground.sample(x, z).y() > sea) v[p] = c.point(x, z);
        });
        double[] w = new double[n * n], a = new double[n * n];
        int k = 0;
        for (double[] q : v)
            if (q != null) {
                a[k] = q[0];
                w[k] = q[1];
                k++;
            }
        if (k < 100) return SEED_777;                           // hardly any land: nothing to measure
        return new ClimateBiomes(quantiles(Arrays.copyOf(w, k), -2.0, 1.0), TQ3, quantiles(Arrays.copyOf(a, k), 0.0, 1.0), HQ3);
    }

    /** lo, the quantiles P of v, hi: rising, at least a little apart, so that map() never divides by 0. */
    private static double[] quantiles(double[] v, double lo, double hi) {
        Arrays.sort(v);
        double[] q = new double[P.length + 2];
        q[0] = lo;
        for (int i = 0; i < P.length; i++) q[i + 1] = Math.max(v[(int) (P[i] * v.length)], q[i] + 1e-3);
        q[P.length + 1] = Math.max(hi, q[P.length] + 1e-3);
        return q;
    }

    /** Multi-noise temperature at (x, z), given the vanilla temperature noise there. */
    public double temperature(ClimateField c, double x, double z, double vanilla) {
        double a = c.aridity(x, z);
        return RHO * map(c.warmth(x, z), wq, tq) + REST * vanilla + DRY * (smooth(0.6, 0.82, a) - 0.5 * smooth(0.3, 0.05, a));
    }

    /** Multi-noise vegetation (humidity) at (x, z), given the vanilla vegetation noise there. */
    public double vegetation(ClimateField c, double x, double z, double vanilla) {
        return RHO * map(c.aridity(x, z), aq, hq) + REST * vanilla;
    }

    /** Our warmth and aridity quantiles (p0 p5 p25 p50 p75 p95 p100), for /geo info and the tests. */
    public double[] warmthQuantiles() { return wq.clone(); }
    public double[] aridityQuantiles() { return aq.clone(); }

    static double map(double v, double[] from, double[] to) {
        if (v <= from[0]) return to[0];
        for (int i = 1; i < from.length; i++)
            if (v <= from[i]) {
                double f = (v - from[i - 1]) / (from[i] - from[i - 1]);
                return to[i - 1] + f * (to[i] - to[i - 1]);
            }
        return to[to.length - 1];
    }

    static double smooth(double a, double b, double v) {
        double t = Math.max(0, Math.min(1, (v - a) / (b - a)));
        return t * t * (3 - 2 * t);
    }
}
