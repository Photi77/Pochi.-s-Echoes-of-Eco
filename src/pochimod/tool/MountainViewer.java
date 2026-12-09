package pochimod.tool;

import pochimod.geo.GeoSample;
import pochimod.geo.config.Frequency;
import pochimod.geo.config.GeoConfig;
import pochimod.geo.landform.Landforms;
import pochimod.geo.river.TerrainColumn;
import pochimod.geo.shape.Basin;
import pochimod.geo.shape.FoldBelt;
import pochimod.geo.shape.ShapeModule;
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
 * Trial of fold mountains and intermontane basins (docs/landforms/fold.md, basin.md).
 *
 * Usage: java -cp out/classes pochimod.tool.MountainViewer <seed> <out> <fold|basin> [x z]
 * Draws the same 6000 blocks square (4 blocks a pixel) with and without, round a mountain belt near the origin
 * (fold) or the nearest basin (basin), and counts lakes on land in 40000 x 40000 (every 128 blocks).
 */
public final class MountainViewer {
    public static void main(String[] a) throws Exception {
        long seed = Long.parseLong(a[0]);
        String out = a[1], mode = a[2];
        new File(out).mkdirs();
        String id = mode.equals("fold") ? FoldBelt.ID : Basin.ID;
        GeoWorld on = world(seed, id, Frequency.NORMAL), off = world(seed, id, Frequency.NONE);
        double bx = 0, bz = 0;
        if (a.length >= 5) { bx = Double.parseDouble(a[3]); bz = Double.parseDouble(a[4]); }
        else if (mode.equals("basin")) {
            Basin b = null;
            for (ShapeModule m : on.shapes()) if (m instanceof Basin x) b = x;
            List<Basin.Site> s = new java.util.ArrayList<>(b.sites(-40000, -40000, 40000, 40000));
            s.sort((p, q) -> Double.compare(Math.hypot(p.x(), p.z()), Math.hypot(q.x(), q.z())));
            System.out.printf(Locale.ROOT, "%d basins within 40000%n", s.size());
            if (!s.isEmpty()) { bx = s.get(0).x(); bz = s.get(0).z(); System.out.printf(Locale.ROOT, "nearest (%.0f, %.0f) %.0f x %.0f, floor %.0f%n", bx, bz, s.get(0).a(), s.get(0).b(), s.get(0).floor()); }
        } else {
            double best = -1;
            for (int z = -16000; z <= 16000; z += 256)
                for (int x = -16000; x <= 16000; x += 256) {
                    GeoSample g = off.network().geo().sample(x, z);
                    double sc = g.uplift() - Math.hypot(x, z) / 100000.0;
                    if (g.continental() && sc > best) { best = sc; bx = x; bz = z; }
                }
        }
        System.out.printf(Locale.ROOT, "centre %.0f, %.0f%n", bx, bz);
        draw(on, bx, bz, new File(out, mode + ".png"));
        draw(off, bx, bz, new File(out, "plain.png"));
        long[] lon = lakes(on), loff = lakes(off);
        System.out.printf(Locale.ROOT, "lakes on land (40000 square): without %.2f%%, with %.2f%%%n", 100.0 * loff[0] / loff[1], 100.0 * lon[0] / lon[1]);
    }

    private static long[] lakes(GeoWorld w) {
        long[] n = new long[2];
        for (int z = -20000; z < 20000; z += 128)
            for (int x = -20000; x < 20000; x += 128) {
                TerrainColumn.Kind k = w.column(x, z).terrain().kind();
                if (k == TerrainColumn.Kind.OCEAN) continue;
                n[1]++;
                if (k == TerrainColumn.Kind.LAKE) n[0]++;
            }
        return n;
    }

    private static GeoWorld world(long seed, String id, Frequency f) {
        Map<String, Frequency> m = new HashMap<>(GeoConfig.defaults().landforms());
        if (f == Frequency.NONE) m.remove(id); else m.put(id, f);
        GeoConfig c = GeoConfig.of(Map.of(), m);
        return new GeoWorld(seed, c, Landforms.shapes(c, c.geo().withSeed(seed)), List.of());
    }

    private static void draw(GeoWorld w, double cx, double cz, File f) throws Exception {
        int sc = 4, n = 1500;
        double x0 = cx - n * sc / 2.0, z0 = cz - n * sc / 2.0;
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
                double shade = i > 0 && j > 0 ? Math.max(0.45, Math.min(1.5, 1 + (y[k] - y[k - 1] + y[k] - y[k - n]) / (sc * 1.5))) : 1;
                double t = Math.min(1, Math.max(0, (y[k] - 65) / 400));
                img.setRGB(i, j, Viewer.rgb((int) ((90 + 120 * t) * shade), (int) ((140 - 20 * t) * shade), (int) ((70 + 80 * t) * shade)));
            }
        ImageIO.write(img, "png", f);
    }
}
