package pochimod.tool;

import pochimod.geo.config.Frequency;
import pochimod.geo.config.GeoConfig;
import pochimod.geo.landform.Landforms;
import pochimod.geo.river.TerrainColumn;
import pochimod.geo.shape.Canyon;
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
 * Canyons (docs/landforms/canyon.md).
 *
 * Usage: java -cp out/classes pochimod.tool.CanyonViewer <seed> <out> [site index]
 * Lists the canyon sites within 40000 blocks of the origin, and draws one (the nearest by default):
 * canyon.png, 9000 blocks square at 6 blocks a pixel, shaded, rivers and lakes in blue; zoom.png, the middle
 * 1500 blocks at 1 block a pixel; section.txt, the ground across the canyon at its centre.
 */
public final class CanyonViewer {
    public static void main(String[] a) throws Exception {
        long seed = Long.parseLong(a[0]);
        String out = a[1];
        int pick = a.length > 2 ? Integer.parseInt(a[2]) : 0;
        new File(out).mkdirs();
        GeoWorld w = world(seed, Frequency.NORMAL);
        Canyon cn = null;
        for (ShapeModule m : w.shapes()) if (m instanceof Canyon c) cn = c;
        List<Canyon.Site> sites = new java.util.ArrayList<>(cn.sites(-40000, -40000, 40000, 40000));
        sites.sort((p, q) -> Double.compare(Math.hypot(p.x(), p.z()), Math.hypot(q.x(), q.z())));
        System.out.printf(Locale.ROOT, "seed %d: %d canyons within 40000%n", seed, sites.size());
        for (int i = 0; i < sites.size(); i++) {
            Canyon.Site s = sites.get(i);
            System.out.printf(Locale.ROOT, "  %d: (%.0f, %.0f) radius %.0f, floor %.0f -> %.0f%n", i, s.x(), s.z(), s.radius(), s.floorIn(), s.floorOut());
        }
        if (sites.isEmpty()) return;
        Canyon.Site s = sites.get(Math.min(pick, sites.size() - 1));
        long[] k = draw(w, s.x(), s.z(), 1500, 6, new File(out, "canyon.png"));
        draw(w, s.x(), s.z(), 1500, 1, new File(out, "zoom.png"));
        System.out.printf(Locale.ROOT, "in the big picture: lake %d, river %d of %d columns%n", k[0], k[1], k[2]);
        StringBuilder sec = new StringBuilder("across\tground\tkind\n");
        for (int d = -900; d <= 900; d += 6) {
            double x = s.x() - s.uz() * d, z = s.z() + s.ux() * d;
            GeoColumn c = w.column((int) x, (int) z);
            sec.append(d).append('\t').append(Math.round(c.terrain().terrainY())).append('\t').append(c.terrain().kind()).append('\n');
        }
        java.nio.file.Files.writeString(new File(out, "section.txt").toPath(), sec);
    }

    private static GeoWorld world(long seed, Frequency f) {
        Map<String, Frequency> m = new HashMap<>(GeoConfig.defaults().landforms());
        m.put(Canyon.ID, f);
        GeoConfig c = GeoConfig.of(Map.of(), m);
        return new GeoWorld(seed, c, Landforms.shapes(c, c.geo().withSeed(seed)), List.of());
    }

    /** {lake columns, river columns, all}. */
    private static long[] draw(GeoWorld w, double cx, double cz, int n, int sc, File f) throws Exception {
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
        long lakes = 0, rivers = 0;
        for (int j = 0; j < n; j++)
            for (int i = 0; i < n; i++) {
                int k = j * n + i;
                if (kind[k] == TerrainColumn.Kind.LAKE.ordinal()) lakes++;
                if (kind[k] == TerrainColumn.Kind.RIVER.ordinal()) rivers++;
                if (kind[k] != TerrainColumn.Kind.LAND.ordinal()) { img.setRGB(i, j, kind[k] == TerrainColumn.Kind.OCEAN.ordinal() ? 0x2a5a9a : 0x3f86e0); continue; }
                double shade = i > 0 && j > 0 ? Math.max(0.45, Math.min(1.5, 1 + (y[k] - y[k - 1] + y[k] - y[k - n]) / (sc * 1.5))) : 1;
                double t = Math.min(1, Math.max(0, (y[k] - 65) / 260));
                // red rock colours, paler higher up
                img.setRGB(i, j, Viewer.rgb((int) ((150 + 80 * t) * shade), (int) ((80 + 90 * t) * shade), (int) ((50 + 70 * t) * shade)));
            }
        ImageIO.write(img, "png", f);
        return new long[]{lakes, rivers, (long) n * n};
    }
}
