package net.pochi.pochimod.geo.climate;

/**
 * The climate field as the biome climate (docs/landforms/climate.md 9, option C): the multi-noise temperature
 * and vegetation become a mix of our warmth and dryness and the vanilla noise.
 *
 *   T = RHO * q(warmth) + sqrt(1 - RHO^2) * vanilla T + DRY * (ss(0.6, 0.82, aridity) - 0.5 * ss(0.3, 0.05, aridity))
 *   H = RHO * q(aridity) + sqrt(1 - RHO^2) * vanilla H
 *
 * q maps our values onto the spread of the vanilla noise on land (quantiles of seed 777), so the share of each
 * temperature and humidity band stays near vanilla. The vanilla part keeps biomes changing within a few hundred
 * blocks; our warmth alone changes over tens of thousands. The dry term is there because vanilla puts deserts and
 * badlands only in the hottest band: dry places are made hotter, wet ones a little cooler.
 */
public final class ClimateBiomes {
    public static final double RHO = 0.8, DRY = 0.3;
    private static final double REST = Math.sqrt(1 - RHO * RHO);

    // land quantiles p0 p5 p25 p50 p75 p95 p100 (seed 777): our warmth -> vanilla T, our aridity -> vanilla H (inverted)
    private static final double[] WQ = {-2.0, -0.620, -0.309, -0.207, -0.005, 0.202, 1.0};
    private static final double[] TQ = {-1.0, -0.607, -0.252, 0.008, 0.251, 0.643, 1.0};
    private static final double[] AQ = {0.0, 0.009, 0.314, 0.539, 0.695, 0.804, 1.0};
    private static final double[] HQ = {0.6, 0.399, 0.169, 0.002, -0.163, -0.405, -0.7};

    private ClimateBiomes() {}

    /** Multi-noise temperature at (x, z), given the vanilla temperature noise there. */
    public static double temperature(ClimateField c, double x, double z, double vanilla) {
        double a = c.aridity(x, z);
        return RHO * map(c.warmth(x, z), WQ, TQ) + REST * vanilla + DRY * (smooth(0.6, 0.82, a) - 0.5 * smooth(0.3, 0.05, a));
    }

    /** Multi-noise vegetation (humidity) at (x, z), given the vanilla vegetation noise there. */
    public static double vegetation(ClimateField c, double x, double z, double vanilla) {
        return RHO * map(c.aridity(x, z), AQ, HQ) + REST * vanilla;
    }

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
