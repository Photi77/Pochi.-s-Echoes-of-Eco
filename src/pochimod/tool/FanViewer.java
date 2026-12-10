package pochimod.tool;

import pochimod.geo.config.Frequency;
import pochimod.geo.config.GeoConfig;
import pochimod.geo.landform.Landforms;
import pochimod.geo.river.TerrainColumn;
import pochimod.geo.shape.AlluvialFan;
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
 * Alluvial fans (docs/landforms/sediment.md).
 *
 * Usage: java -cp out/classes pochimod.tool.FanViewer <seed> <out> [site index | -1]
 * Lists the fans within -Drange (20000) blocks of the origin and draws one (the nearest by default, none for -1):
 * fan.png and plain.png, 2000 blocks square at 2 blocks a pixel, with and without the fans (sea blue by depth,
 * rivers and lakes light blue, land shaded by height).
 */
public final class FanViewer {
    public static void main(String[] a) throws Exception {
        long seed = Long.parseLong(a[0]);
        String out = a[1];
        new File(out).mkdirs();
        GeoWorld w = world(seed, Frequency.NORMAL), plain = world(seed, Frequency.NONE);
        double range = Double.parseDouble(System.getProperty("range", "20000"));
        List<AlluvialFan.Site> sites = new java.util.ArrayList<>(w.fanSites().sites(-range, -range, range, range));
        sites.sort((p, q) -> Double.compare(Math.hypot(p.x(), p.z()), Math.hypot(q.x(), q.z())));
        System.out.printf(Locale.ROOT, "seed %d: %d fans within %.0f%n", seed, sites.size(), range);
        for (int i = 0; i < Math.min(12, sites.size()); i++)
            System.out.printf(Locale.ROOT, "  %d: apex %.0f, %.0f (Y%.0f), radius %.0f, height %.0f%n", i, sites.get(i).x(), sites.get(i).z(), sites.get(i).y(), sites.get(i).radius(), sites.get(i).height());
        int pick = a.length > 2 ? Integer.parseInt(a[2]) : 0;
        if (sites.isEmpty() || pick < 0) return;                // -1: the list only
        AlluvialFan.Site s = sites.get(Math.min(pick, sites.size() - 1));
        double bx = s.x() + Math.cos(s.angle()) * s.radius() * 0.4, bz = s.z() + Math.sin(s.angle()) * s.radius() * 0.4;
        System.out.printf(Locale.ROOT, "drawing %d: centre %.0f, %.0f%n", pick, bx, bz);
        long[] on = draw(w, bx, bz, new File(out, "fan.png"));
        double[] yOn = last;
        long[] off = draw(plain, bx, bz, new File(out, "plain.png"));
        double[] yOff = last;
        // how much the fans raised the ground: grey shaded relief, green the higher
        int n = (int) Math.round(Math.sqrt(yOn.length));
        BufferedImage up = new BufferedImage(n, n, BufferedImage.TYPE_INT_RGB);
        double most = 0;
        for (int k = 0; k < yOn.length; k++) {
            double d = Math.max(0, Math.min(1, (yOn[k] - yOff[k]) / 20));
            most = Math.max(most, yOn[k] - yOff[k]);
            int base = (int) Math.min(255, 200 * Math.max(0.6, Math.min(1.2, 1 + (k % n > 0 && k >= n ? (yOn[k] - yOn[k - 1] + yOn[k] - yOn[k - n]) / 3 : 0))));
            up.setRGB(k % n, k / n, d <= 0.02 ? Viewer.rgb(base, base, base) : Viewer.rgb((int) (base * (1 - d) * 0.5), Math.min(255, (int) (120 + 135 * d)), (int) (base * (1 - d) * 0.5)));
        }
        javax.imageio.ImageIO.write(up, "png", new File(out, "raised.png"));
        System.out.printf(Locale.ROOT, "raised at most %.1f%n", most);
        System.out.printf(Locale.ROOT, "sea columns in the square: %d -> %d (%.1f%% of the square more)%n", off[0], on[0], 100.0 * (on[0] - off[0]) / on[1]);
        // no sections for a delta
    }

    private static GeoWorld world(long seed, Frequency f) {
        Map<String, Frequency> m = new HashMap<>(GeoConfig.defaults().landforms());
        m.put(AlluvialFan.ID, f);
        GeoConfig c = GeoConfig.of(Map.of(), m);
        return new GeoWorld(seed, c, Landforms.shapes(c, c.geo().withSeed(seed)), List.of());
    }

    private static double[] last;

    /** {sea columns, all}; the heights stay in last. */
    private static long[] draw(GeoWorld w, double cx, double cz, File f) throws Exception {
        int sc = 1, n = 1200;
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
        last = y;
        BufferedImage img = new BufferedImage(n, n, BufferedImage.TYPE_INT_RGB);
        long sea = 0;
        for (int j = 0; j < n; j++)
            for (int i = 0; i < n; i++) {
                int k = j * n + i;
                if (kind[k] == TerrainColumn.Kind.OCEAN.ordinal()) {
                    sea++;
                    double d = Math.max(0, Math.min(1, (65 - y[k]) / 40));
                    img.setRGB(i, j, Viewer.rgb((int) (60 - 40 * d), (int) (110 - 60 * d), (int) (190 - 60 * d)));
                    continue;
                }
                if (kind[k] != TerrainColumn.Kind.LAND.ordinal()) { img.setRGB(i, j, 0x3f86e0); continue; }
                double shade = i > 0 && j > 0 ? Math.max(0.45, Math.min(1.5, 1 + (y[k] - y[k - 1] + y[k] - y[k - n]) / (sc * 2.5))) : 1;
                double t = Math.min(1, (y[k] - 65) / 250);
                int r = (int) ((90 + 150 * t) * shade), g = (int) ((140 + 90 * t) * shade), b = (int) ((70 + 170 * t) * shade);
                img.setRGB(i, j, Viewer.rgb(Math.min(255, r), Math.min(255, g), Math.min(255, b)));
            }
        ImageIO.write(img, "png", f);
        return new long[]{sea, (long) n * n};
    }

    /** Two cross sections and the long profile of the main fjord, 1 block a pixel across, heights 1:1. */
    private static void section(GeoWorld w, double[][] trunk, File f) throws Exception {
        int width = 800, height = 300, gap = 20;
        BufferedImage img = new BufferedImage(width, 3 * height + 2 * gap, BufferedImage.TYPE_INT_RGB);
        for (int p = 0; p < 2; p++) {
            int i = (int) ((p + 1) / 3.0 * (trunk.length - 1));
            double[] q = trunk[i], r = trunk[Math.min(trunk.length - 1, i + 1)];
            double dx = r[0] - q[0], dz = r[1] - q[1], d = Math.hypot(dx, dz);
            double nx = -dz / d, nz = dx / d;
            double[] ys = new double[width];
            for (int k = 0; k < width; k++) ys[k] = w.column((int) (q[0] + nx * (k - width / 2)), (int) (q[1] + nz * (k - width / 2))).terrain().terrainY();
            plot(img, ys, p * (height + gap), height, 1);
            System.out.printf(Locale.ROOT, "section %d at %.0f, %.0f: floor %.1f, half width %.0f, lowest %.1f, highest %.1f%n",
                    p, q[0], q[1], q[2], q[3], java.util.Arrays.stream(ys).min().getAsDouble(), java.util.Arrays.stream(ys).max().getAsDouble());
        }
        // along the trunk, 1 pixel per step of the trace scaled to the width
        double[] ys = new double[width];
        for (int k = 0; k < width; k++) {
            double t = (double) k / (width - 1) * (trunk.length - 1);
            int i = Math.min(trunk.length - 2, (int) t);
            double u = t - i;
            ys[k] = w.column((int) (trunk[i][0] + (trunk[i + 1][0] - trunk[i][0]) * u), (int) (trunk[i][1] + (trunk[i + 1][1] - trunk[i][1]) * u)).terrain().terrainY();
        }
        plot(img, ys, 2 * (height + gap), height, 1);
        ImageIO.write(img, "png", f);
    }

    private static void plot(BufferedImage img, double[] ys, int top, int height, double scale) {
        for (int k = 0; k < ys.length; k++)
            for (int j = 0; j < height; j++) {
                double y = 300 - j * scale;                // Y300 at the top .. Y0 at the bottom
                int c = y <= ys[k] ? 0x7a6a58 : y <= 65 ? 0x2a5a9a : 0xd8e8f8;
                if (Math.abs(y - 65) < 0.5) c = 0x204070;
                img.setRGB(k, top + j, c);
            }
    }
}
