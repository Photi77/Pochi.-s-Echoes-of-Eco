package pochimod.tool;

import pochimod.geo.GeoSample;
import pochimod.geo.HeightSource;
import pochimod.geo.config.Frequency;
import pochimod.geo.config.GeoConfig;
import pochimod.geo.landform.Landforms;
import pochimod.geo.shape.PlateAge;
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
 * Ocean floor by age (docs/landforms/plate_age.md).
 *
 * Usage: java -cp out/classes pochimod.tool.AgeViewer <seed> <out>
 * Writes age.png and plain.png: 40000 blocks square around the origin, 32 blocks a pixel, the depth of
 * the sea in blues (land green), with and without the age of the ocean floor; and age_map.png, the age
 * itself (white = at a ridge, dark = old). Prints the share of the ocean floor at each depth.
 */
public final class AgeViewer {
    public static void main(String[] a) throws Exception {
        long seed = Long.parseLong(a[0]);
        String out = a[1];
        new File(out).mkdirs();
        HeightSource aged = world(seed, Frequency.NORMAL).network().geo(), plain = world(seed, Frequency.NONE).network().geo();
        draw(aged, new File(out, "age.png"), false);
        draw(plain, new File(out, "plain.png"), false);
        draw(aged, new File(out, "age_map.png"), true);
        for (HeightSource h : new HeightSource[]{plain, aged}) {
            long[] bins = new long[6];
            long sea = 0;
            for (int z = -20000; z < 20000; z += 64)
                for (int x = -20000; x < 20000; x += 64) {
                    double y = h.sample(x, z).y();
                    if (y >= 65) continue;
                    sea++;
                    double d = 65 - y;
                    bins[d < 20 ? 0 : d < 40 ? 1 : d < 55 ? 2 : d < 70 ? 3 : d < 85 ? 4 : 5]++;
                }
            System.out.printf(Locale.ROOT, "%s: sea depth <20 %.0f%%, 20-40 %.0f%%, 40-55 %.0f%%, 55-70 %.0f%%, 70-85 %.0f%%, >85 %.0f%%%n",
                    h == aged ? "with age   " : "without age", 100.0 * bins[0] / sea, 100.0 * bins[1] / sea, 100.0 * bins[2] / sea,
                    100.0 * bins[3] / sea, 100.0 * bins[4] / sea, 100.0 * bins[5] / sea);
        }
    }

    private static GeoWorld world(long seed, Frequency f) {
        Map<String, Frequency> m = new HashMap<>(GeoConfig.defaults().landforms());
        m.put(PlateAge.ID, f);
        GeoConfig c = GeoConfig.of(Map.of(), m);
        return new GeoWorld(seed, c, Landforms.shapes(c, c.geo().withSeed(seed)), List.of());
    }

    private static void draw(HeightSource h, File f, boolean ageMap) throws Exception {
        int sc = 32, n = 40000 / sc;
        BufferedImage img = new BufferedImage(n, n, BufferedImage.TYPE_INT_RGB);
        IntStream.range(0, n).parallel().forEach(j -> {
            for (int i = 0; i < n; i++) {
                GeoSample s = h.sample(-20000 + i * sc, -20000 + j * sc);
                int rgb;
                if (ageMap) {
                    int g = s.continental() ? 0 : (int) (240 - 200 * s.age());
                    rgb = s.continental() ? 0x406030 : (g << 16) | (g << 8) | g;
                } else if (s.y() < 65) {
                    double d = Math.min(1, (65 - s.y()) / 100);
                    rgb = Viewer.rgb((int) (120 - 110 * d), (int) (180 - 150 * d), (int) (240 - 150 * d));
                } else {
                    double t = Math.min(1, (s.y() - 65) / 250);
                    rgb = Viewer.rgb((int) (90 + 100 * t), (int) (150 - 30 * t), (int) (80 + 40 * t));
                }
                img.setRGB(i, j, rgb);
            }
        });
        ImageIO.write(img, "png", f);
    }
}
