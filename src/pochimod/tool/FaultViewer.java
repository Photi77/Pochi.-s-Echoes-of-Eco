package pochimod.tool;

import pochimod.geo.GeoSample;
import pochimod.geo.config.Frequency;
import pochimod.geo.config.GeoConfig;
import pochimod.geo.landform.Landforms;
import pochimod.geo.river.TerrainColumn;
import pochimod.geo.shape.Fault;
import pochimod.geo.world.GeoColumn;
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
 * Transform faults (docs/landforms/plates.md).
 *
 * Usage: java -cp out/classes pochimod.tool.FaultViewer <seed> <out>
 * Finds the strongest fault on land near the origin and writes fault.png and plain.png: the same
 * 3000 blocks square, 2 blocks a pixel, shaded, rivers and lakes in blue, with and without faults.
 * Prints how much of the land lies near a fault.
 */
public final class FaultViewer {
    public static void main(String[] a) throws Exception {
        long seed = Long.parseLong(a[0]);
        String out = a[1];
        new File(out).mkdirs();
        GeoWorld w = world(seed, Frequency.NORMAL), plain = world(seed, Frequency.NONE);
        int sea = 65;
        double bx = 0, bz = 0, best = -1;
        long land = 0, near = 0;
        for (int z = -20000; z <= 20000; z += 128)
            for (int x = -20000; x <= 20000; x += 128) {
                GeoSample s = w.network().geo().sample(x, z);
                if (s.y() < sea + 5) continue;
                land++;
                if (s.fault() > 0.5) near++;
                double score = s.fault() * Math.exp(-sq(s.faultSide() / 100)) - Math.hypot(x, z) / 200000.0;
                if (s.y() > sea + 40 && w.volcano(x, z) == null && score > best && inland(w, x, z, sea)) { best = score; bx = x; bz = z; }
            }
        System.out.printf(Locale.ROOT, "seed %d: land near a fault (> 0.5) %.1f%% of land in 40000 x 40000; strongest at %.0f, %.0f (%.2f)%n",
                seed, 100.0 * near / Math.max(1, land), bx, bz, best);
        draw(w, bx, bz, new File(out, "fault.png"), true);
        draw(plain, bx, bz, new File(out, "plain.png"), false);
    }

    private static GeoWorld world(long seed, Frequency f) {
        Map<String, Frequency> m = new HashMap<>(GeoConfig.defaults().landforms());
        m.put(Fault.ID, f);
        GeoConfig c = GeoConfig.of(Map.of(), m);
        return new GeoWorld(seed, c, Landforms.shapes(c, c.geo().withSeed(seed)), List.of());
    }

    private static void draw(GeoWorld w, double cx, double cz, File f, boolean line) throws Exception {
        int sc = 2, n = 1500;
        double x0 = cx - n, z0 = cz - n;
        double[] y = new double[n * n];
        byte[] kind = new byte[n * n];
        IntStream.range(0, n).parallel().forEach(j -> {
            for (int i = 0; i < n; i++) {
                GeoColumn c = w.column((int) (x0 + i * sc), (int) (z0 + j * sc));
                y[j * n + i] = c.terrain().terrainY();
                kind[j * n + i] = (byte) c.terrain().kind().ordinal();
            }
        });
        BufferedImage img = new BufferedImage(n, n, BufferedImage.TYPE_INT_RGB);
        for (int j = 0; j < n; j++)
            for (int i = 0; i < n; i++) {
                int k = j * n + i;
                if (kind[k] != TerrainColumn.Kind.LAND.ordinal()) { img.setRGB(i, j, kind[k] == TerrainColumn.Kind.OCEAN.ordinal() ? 0x2a5a9a : 0x3f86e0); continue; }
                double shade = i > 0 && j > 0 ? Math.max(0.5, Math.min(1.4, 1 + (y[k] - y[k - 1] + y[k] - y[k - n]) / (sc * 1.5))) : 1;
                double t = Math.min(1, (y[k] - 65) / 250);
                img.setRGB(i, j, Viewer.rgb((int) ((90 + 90 * t) * shade), (int) ((140 - 30 * t) * shade), (int) ((70 + 40 * t) * shade)));
                if (line && (i + j) % 6 < 2) {
                    GeoSample s = w.network().geo().sample(x0 + i * sc, z0 + j * sc);
                    if (s.fault() > 0.3 && Math.abs(s.faultSide()) < 2.5) img.setRGB(i, j, 0xe02020);
                }
            }
        ImageIO.write(img, "png", f);
    }

    /** Land for 500 blocks every way: a fault on the coast shows little. */
    private static boolean inland(GeoWorld w, double x, double z, int sea) {
        for (int k = 0; k < 8; k++)
            if (w.network().geo().sample(x + 500 * Math.cos(k * Math.PI / 4), z + 500 * Math.sin(k * Math.PI / 4)).y() < sea + 5) return false;
        return true;
    }

    private static double sq(double v) { return v * v; }
}
