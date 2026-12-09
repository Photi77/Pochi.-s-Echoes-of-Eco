package pochimod.tool;

import pochimod.geo.config.GeoConfig;
import pochimod.geo.shape.Hotspot;
import pochimod.geo.shape.ShapeModule;
import pochimod.geo.landform.Landforms;
import pochimod.geo.river.TerrainColumn;
import pochimod.geo.world.GeoColumn;
import pochimod.geo.world.GeoWorld;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.IntStream;

/**
 * Hotspot island chains (docs/landforms/hotspot.md).
 *
 * Usage: java -cp out/classes pochimod.tool.HotspotViewer <seed> <pick> <out> [age]
 * Counts the chains within 40000 blocks, then for the pick-th nearest writes chain.png (the whole chain
 * from above, 8 blocks a pixel, shaded) and island.png (the youngest island in perspective), and prints
 * every island: age, height, radius.
 */
public final class HotspotViewer {
    public static void main(String[] a) throws Exception {
        long seed = Long.parseLong(a[0]);
        int pick = Integer.parseInt(a[1]);
        String out = a[2];
        new File(out).mkdirs();
        GeoConfig cfg = GeoConfig.defaults();
        GeoWorld w = GeoWorld.of(seed, cfg);
        Hotspot hs = null;
        for (ShapeModule m : Landforms.shapes(cfg, cfg.geo().withSeed(seed))) if (m instanceof Hotspot h) hs = h;
        List<List<Hotspot.Island>> chains = new ArrayList<>();
        int islands = 0, above = 0;
        for (long cz = -3; cz <= 2; cz++)
            for (long cx = -3; cx <= 2; cx++) {
                List<Hotspot.Island> c = hs.chain(cx, cz);
                if (c.isEmpty()) continue;
                chains.add(c);
                islands += c.size();
                for (Hotspot.Island i : c) if (i.top() > 65) above++;
            }
        chains.sort((p, q) -> Double.compare(Math.hypot(p.get(0).x(), p.get(0).z()), Math.hypot(q.get(0).x(), q.get(0).z())));
        System.out.printf("seed %d: %d chains within about 40000 blocks, %d islands and seamounts, %d above the sea%n", seed, chains.size(), islands, above);
        List<Hotspot.Island> c = chains.get(pick);
        for (Hotspot.Island i : c)
            System.out.printf(Locale.ROOT, "  age %d at %.0f, %.0f: floor Y %.0f, top Y %.0f (%.0f above the sea), radius %.0f%n",
                    i.age(), i.x(), i.z(), i.floor(), i.top(), i.top() - 65, i.radius());

        // the whole chain from above
        double minX = Double.MAX_VALUE, maxX = -Double.MAX_VALUE, minZ = Double.MAX_VALUE, maxZ = -Double.MAX_VALUE;
        for (Hotspot.Island i : c) {
            minX = Math.min(minX, i.x() - i.radius() * 1.4); maxX = Math.max(maxX, i.x() + i.radius() * 1.4);
            minZ = Math.min(minZ, i.z() - i.radius() * 1.4); maxZ = Math.max(maxZ, i.z() + i.radius() * 1.4);
        }
        int sc = 8, W = (int) ((maxX - minX) / sc), H = (int) ((maxZ - minZ) / sc);
        double x0 = minX, z0 = minZ;
        double[] y = new double[W * H];
        boolean[] water = new boolean[W * H];
        IntStream.range(0, H).parallel().forEach(j -> {
            for (int i = 0; i < W; i++) {
                GeoColumn col = w.column((int) (x0 + i * sc), (int) (z0 + j * sc));
                y[j * W + i] = col.terrain().terrainY();
                water[j * W + i] = col.terrain().kind() != TerrainColumn.Kind.LAND;
            }
        });
        BufferedImage img = new BufferedImage(W, H, BufferedImage.TYPE_INT_RGB);
        for (int j = 0; j < H; j++)
            for (int i = 0; i < W; i++) {
                int k = j * W + i;
                double hgt = y[k], shade = 1;
                if (i > 0 && j > 0) shade = Math.max(0.55, Math.min(1.35, 1 + (y[k] - y[k - 1] + y[k] - y[k - W]) / (sc * 1.2)));
                int rgb;
                if (water[k] && hgt < 65) { double d = Math.min(1, (65 - hgt) / 80); rgb = Viewer.rgb((int) (60 - 30 * d), (int) (120 - 50 * d), (int) (190 - 50 * d)); }
                else if (water[k]) rgb = Viewer.rgb(70, 130, 200);
                else { double t = Math.min(1, (hgt - 65) / 220); rgb = Viewer.rgb((int) ((90 + 90 * t) * shade), (int) ((140 - 30 * t) * shade), (int) ((70 + 40 * t) * shade)); }
                img.setRGB(i, j, rgb);
            }
        ImageIO.write(img, "png", new File(out, "chain.png"));

        // the youngest island (or the one of the age given) in perspective
        Hotspot.Island i0 = c.get(Math.min(c.size() - 1, a.length > 3 ? Integer.parseInt(a[3]) : 0));
        int n = (int) Math.min(2000, i0.radius() * 2.6);
        LandformViewer v = new LandformViewer(w, (int) i0.x() - n / 2, (int) i0.z() - n / 2, n, true);
        double m = n / 2.0, g = 65;
        v.view(out, "island.png", 1400, 900, m - n * 0.55, g + n * 0.32, m + n * 0.6, m, g + 30, m, 48);
    }
}
