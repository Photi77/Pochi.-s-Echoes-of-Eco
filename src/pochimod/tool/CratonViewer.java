package pochimod.tool;

import pochimod.geo.GeoSample;
import pochimod.geo.HeightSource;
import pochimod.geo.config.Frequency;
import pochimod.geo.config.GeoConfig;
import pochimod.geo.landform.Landforms;
import pochimod.geo.shape.Craton;
import pochimod.geo.shape.ShapeModule;
import pochimod.geo.world.GeoWorld;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.IntStream;

/**
 * Old stable continental interiors (docs/landforms/craton.md).
 *
 * Usage: java -cp out/classes pochimod.tool.CratonViewer <seed> <out>
 * Writes craton.png and plain.png (40000 blocks square, 16 blocks a pixel, shaded relief, sea blue)
 * with and without cratons, and where.png (how much craton: white = full). Prints the share of the land
 * that is craton and the relief there (the mean height difference between points 64 blocks apart).
 */
public final class CratonViewer {
    public static void main(String[] a) throws Exception {
        long seed = Long.parseLong(a[0]);
        String out = a[1];
        new File(out).mkdirs();
        GeoWorld w = world(seed, Frequency.NORMAL);
        HeightSource with = w.network().geo(), plain = world(seed, Frequency.NONE).network().geo();
        Craton cr = null;
        GeoConfig cfg = GeoConfig.defaults();
        for (ShapeModule m : Landforms.shapes(cfg, cfg.geo().withSeed(seed))) if (m instanceof Craton c) cr = c;
        long land = 0, full = 0;
        double rw = 0, rp = 0, dy = 0, up = 0, down = 0;
        for (int z = -20000; z < 20000; z += 128)
            for (int x = -20000; x < 20000; x += 128) {
                GeoSample s = plain.sample(x, z);
                if (s.y() < 66) continue;
                land++;
                if (cr.craton(x, z, s) > 0.8) {
                    full++;
                    rw += Math.abs(with.sample(x, z).y() - with.sample(x + 64, z).y());
                    rp += Math.abs(s.y() - plain.sample(x + 64, z).y());
                    double d = with.sample(x, z).y() - s.y();
                    dy += d; up = Math.max(up, d); down = Math.min(down, d);
                }
            }
        System.out.printf(Locale.ROOT, "seed %d: craton (> 0.8) %.1f%% of land; relief there (64 apart) %.2f without, %.2f with; "
                + "height change mean %+.1f, from %+.0f to %+.0f%n",
                seed, 100.0 * full / Math.max(1, land), rp / Math.max(1, full), rw / Math.max(1, full), dy / Math.max(1, full), down, up);
        draw(with, null, new File(out, "craton.png"));
        draw(plain, null, new File(out, "plain.png"));
        draw(plain, cr, new File(out, "where.png"));
    }

    private static GeoWorld world(long seed, Frequency f) {
        Map<String, Frequency> m = new HashMap<>(GeoConfig.defaults().landforms());
        m.put(Craton.ID, f);
        GeoConfig c = GeoConfig.of(Map.of(), m);
        return new GeoWorld(seed, c, Landforms.shapes(c, c.geo().withSeed(seed)), List.of());
    }

    private static void draw(HeightSource h, Craton where, File f) throws Exception {
        int sc = 16, n = 40000 / sc;
        double[] y = new double[n * n];
        double[] k = new double[n * n];
        IntStream.range(0, n).parallel().forEach(j -> {
            for (int i = 0; i < n; i++) {
                GeoSample s = h.sample(-20000 + i * sc, -20000 + j * sc);
                y[j * n + i] = s.y();
                if (where != null) k[j * n + i] = where.craton(-20000 + i * sc, -20000 + j * sc, s);
            }
        });
        BufferedImage img = new BufferedImage(n, n, BufferedImage.TYPE_INT_RGB);
        for (int j = 0; j < n; j++)
            for (int i = 0; i < n; i++) {
                int q = j * n + i;
                int rgb;
                if (y[q] < 65) rgb = 0x2a5a9a;
                else if (where != null) { int g = (int) (60 + 195 * k[q]); rgb = (g << 16) | (g << 8) | g; }
                else {
                    double shade = i > 0 && j > 0 ? Math.max(0.5, Math.min(1.5, 1 + (y[q] - y[q - 1] + y[q] - y[q - n]) / 6)) : 1;
                    double t = Math.min(1, (y[q] - 65) / 250);
                    rgb = Viewer.rgb((int) ((90 + 90 * t) * shade), (int) ((140 - 30 * t) * shade), (int) ((70 + 40 * t) * shade));
                }
                img.setRGB(i, j, rgb);
            }
        ImageIO.write(img, "png", f);
    }
}
