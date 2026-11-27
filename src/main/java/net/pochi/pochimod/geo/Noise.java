package net.pochi.pochimod.geo;

/**
 * Stateless, seeded 2D noise. No lookup tables, so it is thread-safe and
 * gives the same value for the same (seed, x, z) anywhere — the property
 * Minecraft chunk generation needs.
 */
public final class Noise {
    private Noise() {}

    private static final int GRADS = 16;
    private static final double[] GX = new double[GRADS];
    private static final double[] GY = new double[GRADS];
    static {
        for (int i = 0; i < GRADS; i++) {
            double a = i * Math.PI * 2.0 / GRADS;
            GX[i] = Math.cos(a);
            GY[i] = Math.sin(a);
        }
    }

    /** 64-bit mix of a seed and two integer coordinates. */
    public static long hash(long seed, long x, long y) {
        long h = seed ^ (x * 0x9E3779B97F4A7C15L) ^ (y * 0xC2B2AE3D27D4EB4FL);
        h ^= h >>> 33;
        h *= 0xFF51AFD7ED558CCDL;
        h ^= h >>> 33;
        h *= 0xC4CEB9FE1A85EC53L;
        h ^= h >>> 33;
        return h;
    }

    /** Uniform value in [0, 1). */
    public static double hash01(long seed, long x, long y) {
        return (hash(seed, x, y) >>> 11) * 0x1.0p-53;
    }

    private static double fade(double t) {
        return t * t * t * (t * (t * 6 - 15) + 10);
    }

    private static double corner(long seed, int ix, int iy, double dx, double dy) {
        int g = (int) (hash(seed, ix, iy) & (GRADS - 1));
        return GX[g] * dx + GY[g] * dy;
    }

    /** Gradient (Perlin-style) noise, roughly in [-1, 1]. */
    public static double perlin(long seed, double x, double y) {
        int x0 = (int) Math.floor(x);
        int y0 = (int) Math.floor(y);
        double fx = x - x0, fy = y - y0;
        double u = fade(fx), v = fade(fy);
        double n00 = corner(seed, x0, y0, fx, fy);
        double n10 = corner(seed, x0 + 1, y0, fx - 1, fy);
        double n01 = corner(seed, x0, y0 + 1, fx, fy - 1);
        double n11 = corner(seed, x0 + 1, y0 + 1, fx - 1, fy - 1);
        double a = n00 + u * (n10 - n00);
        double b = n01 + u * (n11 - n01);
        return (a + v * (b - a)) * 1.4142;
    }

    /** Fractal Brownian motion, normalized to roughly [-1, 1] (typically within ±0.6). */
    public static double fbm(long seed, double x, double y, int octaves) {
        double sum = 0, amp = 1, norm = 0, f = 1;
        for (int i = 0; i < octaves; i++) {
            sum += amp * perlin(seed + i * 1013L, x * f + i * 17.31, y * f - i * 11.17);
            norm += amp;
            amp *= 0.5;
            f *= 2.0;
        }
        return sum / norm;
    }

    /**
     * Ridged multifractal in [0, 1]. Sharp crests where the base noise crosses zero;
     * each octave is weighted by the previous one, so detail concentrates on the ridges
     * (the way real ranges are rough at the top and smooth in the valleys).
     */
    public static double ridged(long seed, double x, double y, int octaves) {
        double sum = 0, amp = 1, norm = 0, f = 1, weight = 1;
        for (int i = 0; i < octaves; i++) {
            double n = 1.0 - Math.abs(perlin(seed + i * 7919L, x * f + i * 5.7, y * f + i * 9.1));
            n *= n;
            n *= weight;
            weight = Math.min(1.0, Math.max(0.0, n * 1.8));
            sum += n * amp;
            norm += amp;
            amp *= 0.5;
            f *= 2.0;
        }
        return sum / norm;
    }

    public static double smoothstep(double e0, double e1, double x) {
        double t = Math.min(1.0, Math.max(0.0, (x - e0) / (e1 - e0)));
        return t * t * (3 - 2 * t);
    }
}
