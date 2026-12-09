package pochimod.tool;

import pochimod.geo.config.Frequency;
import pochimod.geo.config.GeoConfig;
import pochimod.geo.landform.Landforms;
import pochimod.geo.river.TerrainColumn;
import pochimod.geo.shape.SeaCliff;
import pochimod.geo.GeoMap;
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
 * Sea cliffs and stacks (docs/landforms/sea_cliff.md).
 *
 * Usage: java -cp out/classes pochimod.tool.SeaCliffViewer <seed> <out> [site index | x z]
 * Lists the ria sites within 40000 blocks and draws one (the nearest by default, or round x z): ria.png and plain.png, the
 * same 3000 blocks square at 2 blocks a pixel, with and without the ria, sea dark blue, rivers and lakes light
 * blue. Prints how many columns became sea.
 */
public final class SeaCliffViewer {
    public static void main(String[] a) throws Exception {
        long seed = Long.parseLong(a[0]);
        String out = a[1];
        new File(out).mkdirs();
        GeoWorld w = world(seed, Frequency.NORMAL), plain = world(seed, Frequency.NONE);
        SeaCliff sc = new SeaCliff(new GeoMap(GeoConfig.defaults().geo().withSeed(seed)), 0.5 * Frequency.NORMAL.chance);
        double bx = 0, bz = 0;
        if (a.length >= 4) { bx = Double.parseDouble(a[2]); bz = Double.parseDouble(a[3]); }
        else {
            // the nearest coast well inside a cliff province, with land behind it
            double best = Double.MAX_VALUE;
            for (int z = -20000; z <= 20000; z += 256)
                for (int x = -20000; x <= 20000; x += 256) {
                    if (sc.province(x, z) < 0.99) continue;
                    double r = Math.hypot(x, z);
                    if (r >= best) continue;
                    GeoColumn c = plain.column(x, z);
                    if (c.terrain().kind() != TerrainColumn.Kind.LAND || !c.sample().continental()) continue;
                    if (!nearSea(plain, x, z)) continue;
                    best = r; bx = x; bz = z;
                }
        }
        System.out.printf(Locale.ROOT, "seed %d: centre %.0f, %.0f%n", seed, bx, bz);
        long[] on = draw(w, bx, bz, new File(out, "cliff.png")), off = draw(plain, bx, bz, new File(out, "plain.png"));
        System.out.printf(Locale.ROOT, "sea columns in the square: %d -> %d%n", off[0], on[0]);
    }

    private static boolean nearSea(GeoWorld w, double x, double z) {
        for (int k = 0; k < 8; k++)
            if (w.column((int) (x + 300 * Math.cos(k * Math.PI / 4)), (int) (z + 300 * Math.sin(k * Math.PI / 4))).terrain().kind() == TerrainColumn.Kind.OCEAN)
                return true;
        return false;
    }

    private static GeoWorld world(long seed, Frequency f) {
        Map<String, Frequency> m = new HashMap<>(GeoConfig.defaults().landforms());
        m.put(SeaCliff.ID, f);
        GeoConfig c = GeoConfig.of(Map.of(), m);
        return new GeoWorld(seed, c, Landforms.shapes(c, c.geo().withSeed(seed)), List.of());
    }

    /** {sea columns, all}. */
    private static long[] draw(GeoWorld w, double cx, double cz, File f) throws Exception {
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
        long sea = 0;
        for (int j = 0; j < n; j++)
            for (int i = 0; i < n; i++) {
                int k = j * n + i;
                if (kind[k] == TerrainColumn.Kind.OCEAN.ordinal()) { sea++; img.setRGB(i, j, 0x2a5a9a); continue; }
                if (kind[k] != TerrainColumn.Kind.LAND.ordinal()) { img.setRGB(i, j, 0x3f86e0); continue; }
                double shade = i > 0 && j > 0 ? Math.max(0.5, Math.min(1.4, 1 + (y[k] - y[k - 1] + y[k] - y[k - n]) / (sc * 1.5))) : 1;
                double t = Math.min(1, (y[k] - 65) / 120);
                img.setRGB(i, j, Viewer.rgb((int) ((90 + 90 * t) * shade), (int) ((140 - 30 * t) * shade), (int) ((70 + 40 * t) * shade)));
            }
        ImageIO.write(img, "png", f);
        return new long[]{sea, (long) n * n};
    }
}
