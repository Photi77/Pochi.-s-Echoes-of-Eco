package pochimod.tool;

import pochimod.geo.GeoMap;
import pochimod.geo.climate.GlacialField;
import pochimod.geo.config.GeoConfig;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Locale;
import java.util.stream.IntStream;

/**
 * The strength of the past ice (docs/landforms/glacial.md).
 *
 * Usage: java -cp out/classes pochimod.tool.GlacialViewer <seed> <out> [range]
 * Draws glacial.png, range blocks square round the origin (48000 by default) at 600 pixels: land shaded by height,
 * whitened by the strength of the ice, sea blue (paler where the ice reached the coast). Prints the thresholds and
 * the share of land under strong ice.
 */
public final class GlacialViewer {
    public static void main(String[] a) throws Exception {
        long seed = Long.parseLong(a[0]);
        File out = new File(a[1]);
        out.mkdirs();
        double range = a.length > 2 ? Double.parseDouble(a[2]) : 48000;
        GeoMap m = new GeoMap(GeoConfig.defaults().geo().withSeed(seed));
        double sea = m.settings().seaLevel();
        long t0 = System.nanoTime();
        GlacialField g = new GlacialField(m);
        long t1 = System.nanoTime();
        int n = 600;
        double sc = range / n, x0 = -range / 2, z0 = -range / 2;
        double[] y = new double[n * n], s = new double[n * n];
        IntStream.range(0, n).parallel().forEach(j -> {
            for (int i = 0; i < n; i++) {
                double x = x0 + (i + 0.5) * sc, z = z0 + (j + 0.5) * sc;
                y[j * n + i] = m.sample(x, z).y();
                s[j * n + i] = g.strength(x, z);
            }
        });
        long t2 = System.nanoTime();
        BufferedImage img = new BufferedImage(n, n, BufferedImage.TYPE_INT_RGB);
        int land = 0, ice5 = 0, ice8 = 0;
        for (int j = 0; j < n; j++)
            for (int i = 0; i < n; i++) {
                int k = j * n + i;
                double v = s[k];
                if (y[k] <= sea) {
                    img.setRGB(i, j, mix(0x2a5a9a, 0x9ab8d8, 0.6 * v));
                    continue;
                }
                land++;
                if (v > 0.5) ice5++;
                if (v > 0.8) ice8++;
                double t = Math.min(1, (y[k] - sea) / 250);
                int base = Viewer.rgb((int) (90 + 110 * t), (int) (140 - 20 * t), (int) (70 + 50 * t));
                img.setRGB(i, j, mix(base, 0xf4f8ff, 0.85 * v));
            }
        ImageIO.write(img, "png", new File(out, "glacial.png"));
        double[] th = g.thresholds();
        System.out.printf(Locale.ROOT, "seed %d: sea warmth p5 %.3f, median %.3f; land under ice >0.5 %.1f%%, >0.8 %.1f%%; field %.1f s, map %.1f s%n",
                seed, th[0], th[1], 100.0 * ice5 / land, 100.0 * ice8 / land, (t1 - t0) / 1e9, (t2 - t1) / 1e9);
    }

    static int mix(int a, int b, double t) {
        t = Math.max(0, Math.min(1, t));
        int r = (int) (((a >> 16) & 255) * (1 - t) + ((b >> 16) & 255) * t);
        int gg = (int) (((a >> 8) & 255) * (1 - t) + ((b >> 8) & 255) * t);
        int bb = (int) ((a & 255) * (1 - t) + (b & 255) * t);
        return (r << 16) | (gg << 8) | bb;
    }
}
