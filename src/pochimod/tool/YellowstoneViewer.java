package pochimod.tool;

import pochimod.geo.HeightSource;
import pochimod.geo.config.GeoConfig;
import pochimod.geo.landform.Landforms;
import pochimod.geo.shape.ShapeModule;
import pochimod.geo.shape.Yellowstone;
import pochimod.geo.world.GeoWorld;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.IntStream;

/**
 * The hotspot under a continent (docs/landforms/yellowstone.md).
 *
 * Usage: java -cp out/classes pochimod.tool.YellowstoneViewer <seed> <pick> <out>
 * Lists the plumes within about 100000 blocks, then for the pick-th nearest writes track.png (plateau,
 * caldera and plain, 12 blocks a pixel, shaded relief) and caldera.png (the young caldera, 3 blocks a
 * pixel, springs marked: pools blue, geysers white).
 */
public final class YellowstoneViewer {
    public static void main(String[] a) throws Exception {
        long seed = Long.parseLong(a[0]);
        int pick = Integer.parseInt(a[1]);
        String out = a[2];
        new File(out).mkdirs();
        GeoConfig cfg = GeoConfig.defaults();
        GeoWorld w = GeoWorld.of(seed, cfg);
        HeightSource h = w.network().geo();
        Yellowstone ys = null;
        for (ShapeModule m : Landforms.shapes(cfg, cfg.geo().withSeed(seed))) if (m instanceof Yellowstone y) ys = y;
        List<Yellowstone.Plume> plumes = new ArrayList<>();
        for (long cz = -4; cz <= 3; cz++) for (long cx = -4; cx <= 3; cx++) { Yellowstone.Plume p = ys.plume(cx, cz); if (p != null) plumes.add(p); }
        plumes.sort((p, q) -> Double.compare(Math.hypot(p.x(), p.z()), Math.hypot(q.x(), q.z())));
        System.out.printf("seed %d: %d plumes within about 100000 blocks%n", seed, plumes.size());
        for (Yellowstone.Plume p : plumes) System.out.printf(Locale.ROOT, "  at %.0f, %.0f, ground Y %.0f, plate moving %.2f, %.2f%n", p.x(), p.z(), p.ground(), p.ux(), p.uz());
        if (plumes.isEmpty()) return;
        Yellowstone.Plume p = plumes.get(pick);
        System.out.printf(Locale.ROOT, "picked: %d springs%n", ys.springs(p).size());
        double sea = cfg.geo().seaLevel();
        // the whole: from 3000 before the plume to the end of the plain
        double cx = p.x() + p.ux() * 2500, cz = p.z() + p.uz() * 2500;
        draw(w, h, null, cx, cz, 12, 1100, sea, new File(out, "track.png"));
        draw(w, h, ys, p.x() + p.ux() * -120, p.z() + p.uz() * -120, 3, 600, sea, new File(out, "caldera.png"));
    }

    private static void draw(GeoWorld w, HeightSource h, Yellowstone ys, double cx, double cz, int sc, int n, double sea, File f) throws Exception {
        double x0 = cx - n * sc / 2.0, z0 = cz - n * sc / 2.0;
        double[] y = new double[n * n];
        boolean[] water = new boolean[n * n];
        int[] spring = new int[n * n];
        IntStream.range(0, n).parallel().forEach(j -> {
            for (int i = 0; i < n; i++) {
                var col = w.column((int) (x0 + i * sc), (int) (z0 + j * sc));
                y[j * n + i] = col.terrain().terrainY();
                water[j * n + i] = !Double.isNaN(col.terrain().waterY()) && col.terrain().waterY() > col.terrain().terrainY();
                if (ys != null) {
                    Yellowstone.Spring s = ys.springAt(x0 + i * sc, z0 + j * sc);
                    if (s != null) spring[j * n + i] = Math.hypot(x0 + i * sc - s.x(), z0 + j * sc - s.z()) < s.radius() ? (s.geyser() ? 2 : 1) : 3;
                }
            }
        });
        BufferedImage img = new BufferedImage(n, n, BufferedImage.TYPE_INT_RGB);
        for (int j = 0; j < n; j++)
            for (int i = 0; i < n; i++) {
                int k = j * n + i, rgb;
                double shade = i > 0 && j > 0 ? Math.max(0.5, Math.min(1.5, 1 + (y[k] - y[k - 1] + y[k] - y[k - n]) / (sc * 0.8))) : 1;
                if (spring[k] == 1) rgb = 0x2f7fd8;
                else if (spring[k] == 2) rgb = 0xf0f0f0;
                else if (spring[k] == 3) rgb = 0xe0a040;
                else if (water[k]) rgb = 0x3a6ab0;
                else { double t = Math.min(1, Math.max(0, (y[k] - sea) / 220)); rgb = Viewer.rgb((int) ((90 + 110 * t) * shade), (int) ((140 - 20 * t) * shade), (int) ((70 + 50 * t) * shade)); }
                img.setRGB(i, j, rgb);
            }
        ImageIO.write(img, "png", f);
    }
}
