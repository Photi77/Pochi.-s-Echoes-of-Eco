package pochimod.tool;

import pochimod.geo.GeoMap;
import pochimod.geo.GeoSample;
import pochimod.geo.HeightSource;
import pochimod.geo.config.GeoConfig;
import pochimod.geo.world.GeoWorld;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Locale;
import java.util.stream.IntStream;

/**
 * Ocean trenches (docs/landforms/plates.md).
 *
 * Usage: java -cp out/classes pochimod.tool.TrenchViewer <seed> <out>
 * Finds the most trench-like place near the origin, writes map.png (12000 blocks square around it,
 * 8 blocks a pixel: depth of the sea in blues, land green) and section.png (the ground along a line
 * across the trench, with the trench in red and the floor without it in grey), and prints how much of
 * the ocean is trench and how deep it goes.
 */
public final class TrenchViewer {
    public static void main(String[] a) throws Exception {
        long seed = Long.parseLong(a[0]);
        String out = a[1];
        new File(out).mkdirs();
        GeoConfig cfg = GeoConfig.defaults();
        GeoWorld w = GeoWorld.of(seed, cfg);
        HeightSource shaped = w.network().geo();
        GeoMap plain = new GeoMap(cfg.geo().withSeed(seed));
        int sea = cfg.geo().seaLevel();

        // the strongest trench nearest the origin, and the share of the ocean that is trench
        double bx = 0, bz = 0, best = -1;
        long ocean = 0, trench = 0;
        double deepest = Double.MAX_VALUE;
        for (int z = -20000; z <= 20000; z += 128)
            for (int x = -20000; x <= 20000; x += 128) {
                GeoSample s = shaped.sample(x, z);
                if (s.y() >= sea) continue;
                ocean++;
                if (s.trench() > 0.5) trench++;
                deepest = Math.min(deepest, s.y());
                double score = s.trench() - Math.hypot(x, z) / 200000.0;
                if (score > best) { best = score; bx = x; bz = z; }
            }
        System.out.printf(Locale.ROOT, "seed %d: ocean %.0f%% of 40000 x 40000, of it trench (> 0.5) %.1f%%; deepest Y %.0f; strongest near %.0f, %.0f%n",
                seed, 100.0 * ocean / (313.0 * 313), 100.0 * trench / Math.max(1, ocean), deepest, bx, bz);

        int sc = 8, n = 12000 / sc;
        double x0 = bx - 6000, z0 = bz - 6000;
        double[] y = new double[n * n];
        IntStream.range(0, n).parallel().forEach(j -> {
            for (int i = 0; i < n; i++) y[j * n + i] = shaped.sample(x0 + i * sc, z0 + j * sc).y();
        });
        BufferedImage img = new BufferedImage(n, n, BufferedImage.TYPE_INT_RGB);
        for (int k = 0; k < n * n; k++) {
            double h = y[k];
            int rgb;
            if (h < sea) { double d = Math.min(1, (sea - h) / 120); rgb = Viewer.rgb((int) (90 - 80 * d), (int) (150 - 120 * d), (int) (220 - 130 * d)); }
            else { double t = Math.min(1, (h - sea) / 250); rgb = Viewer.rgb((int) (90 + 100 * t), (int) (150 - 30 * t), (int) (80 + 40 * t)); }
            img.setRGB(k % n, k / n, rgb);
        }
        ImageIO.write(img, "png", new File(out, "map.png"));

        // across the trench: walk the line through the strongest point along which the trench changes most
        double gx = shaped.sample(bx + 64, bz).trench() - shaped.sample(bx - 64, bz).trench();
        double gz = shaped.sample(bx, bz + 64).trench() - shaped.sample(bx, bz - 64).trench();
        double gl = Math.hypot(gx, gz);
        double ux = gl > 0 ? gx / gl : 1, uz = gl > 0 ? gz / gl : 0;
        int W = 1200, H = 400, span = 3000;
        BufferedImage sec = new BufferedImage(W, H, BufferedImage.TYPE_INT_RGB);
        for (int i = 0; i < W; i++) {
            double t = (i - W / 2.0) / W * span, x = bx + ux * t, z = bz + uz * t;
            double yt = shaped.sample(x, z).y(), yp = plain.sample(x, z).y();
            for (int j = 0; j < H; j++) {
                double yy = 200 - j * (264.0 / H);                 // Y 200 at the top, -64 at the bottom
                int c = yy < -64 ? 0 : yy <= yt ? 0xb04040 : yy <= yp ? 0x909090 : yy <= sea ? 0x3a70c0 : 0xd0e0f0;
                sec.setRGB(i, j, c);
            }
        }
        ImageIO.write(sec, "png", new File(out, "section.png"));
    }
}
