package pochimod.tool;

import pochimod.geo.GeoMap;
import pochimod.geo.GeoSample;
import pochimod.geo.config.Frequency;
import pochimod.geo.config.GeoConfig;
import pochimod.geo.landform.Site;
import pochimod.geo.river.TerrainColumn;
import pochimod.geo.shape.Stratovolcano;
import pochimod.geo.world.GeoWorld;

import javax.imageio.ImageIO;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** The stratovolcano part of LandformViewer. */
final class VolcanoView {
    private VolcanoView() {}

    /** Whether the views are about calderas: then they are switched on too, and only calderas are drawn. */
    static boolean calderas;

    static GeoConfig config(Frequency f) {
        // -DrimPeaks: as new worlds, with peaks along the caldera rims
        if (calderas && Boolean.getBoolean("rimPeaks"))
            return GeoConfig.of(Map.of(), Map.of(Stratovolcano.ID, f, Stratovolcano.CALDERA, f, Stratovolcano.RIM_PEAKS, f));
        return GeoConfig.of(Map.of(), calderas ? Map.of(Stratovolcano.ID, f, Stratovolcano.CALDERA, f) : Map.of(Stratovolcano.ID, f));
    }

    static GeoWorld world(long seed, Frequency f) { return GeoWorld.of(seed, config(f)); }

    static Stratovolcano module(long seed) {
        GeoConfig c = config(Frequency.NORMAL);
        return (Stratovolcano) pochimod.geo.landform.Landforms.shapes(c, c.geo().withSeed(seed)).get(0);
    }

    static void run(long seed, int pick, int range, String out) throws IOException {
        GeoWorld w = world(seed, Frequency.NORMAL);
        Stratovolcano v = module(seed);
        try (PrintStream log = new PrintStream(new File(out, "stats.txt"), "UTF-8")) {
            List<Stratovolcano.Cone> cones = new ArrayList<>(v.cones(-range, -range, range, range));
            cones.sort((a, b) -> Double.compare(Math.hypot(a.x(), a.z()), Math.hypot(b.x(), b.z())));
            say(log, "seed %d: %d volcanoes in %d x %d blocks (%d on islands)", seed, cones.size(), 2 * range, 2 * range,
                    cones.stream().filter(Stratovolcano.Cone::island).count());
            say(log, "nearest neighbour: %s", neighbours(cones));
            if (calderas) {
                say(log, "calderas: %d of %d volcanoes", cones.stream().filter(c -> c.caldera() != null).count(), cones.size());
                cones.removeIf(c -> c.caldera() == null);
            }
            List<Site> sites = cones.stream().map(c -> new Site(c.x(), c.z(), c.radius(), c.seed(), c.level())).toList();
            LandformViewer.map(w, sites, range, out);
            for (int i = 0; i < Math.min(10, cones.size()); i++) {
                Stratovolcano.Cone c = cones.get(i);
                say(log, "  %d: %.0f %.0f  radius %.0f  height %.0f on Y %.0f -> summit %.0f  crater %.0f  gullies %d%s%s", i, c.x(), c.z(),
                        c.radius(), c.height(), c.level(), c.summit(), c.crater(), 2 * c.gullies(), c.island() ? "  island" : "",
                        c.pRadius() > 0 ? "  parasitic cone" : "");
                if (c.caldera() != null)
                    say(log, "     caldera: diameter %.0f, depth %.0f%s%s", 2 * c.caldera().radius(), c.caldera().depth(),
                            Double.isNaN(c.caldera().notch()) ? "" : ", gap in the rim", c.caldera().cRadius() > 0 ? ", young cone" : "");
            }
            if (cones.isEmpty()) return;
            Stratovolcano.Cone c = cones.get(Math.min(pick, cones.size() - 1));
            int half = (int) (c.radius() * 1.12) + 40;
            LandformViewer lv = new LandformViewer(w, (int) c.x() - half, (int) c.z() - half, 2 * half, true);
            stats(log, w, c, lv, half);
            if (c.caldera() != null) caldera(log, w, c);
            lv.top(out);
            new File(out, "before").mkdirs();
            new LandformViewer(world(seed, Frequency.NONE), (int) c.x() - half, (int) c.z() - half, 2 * half, true).top(out + "/before");
            double m = half, g = c.level();
            lv.view(out, "oblique.png", 1400, 900, m - c.radius() * 1.3, g + c.height() * 1.6, m + c.radius() * 1.25,
                    m, g + c.height() * 0.45, m, 50);
            lv.view(out, "foot.png", 1400, 900, m + c.radius() * 0.95, lv.top(half + (int) (c.radius() * 0.95), half) + 6, m + c.radius() * 0.1,
                    m, g + c.height() * 0.75, m, 62);
            profile(out, w, c);
            cost(log, seed, c);
        }
    }

    /** Rim, floor, and the water the river step left in the basin. */
    private static void caldera(PrintStream log, GeoWorld w, Stratovolcano.Cone c) {
        Stratovolcano.Caldera k = c.caldera();
        double rim = 0, low = Double.MAX_VALUE, lowRim = Double.MAX_VALUE;
        for (int a = 0; a < 180; a++) {
            double th = a * Math.PI / 90, best = 0;
            for (double q = 0.8; q < 1.25; q += 0.02)
                best = Math.max(best, w.column((int) (c.x() + q * k.radius() * Math.cos(th)), (int) (c.z() + q * k.radius() * Math.sin(th))).terrain().terrainY());
            rim += best / 180;
            lowRim = Math.min(lowRim, best);
        }
        int lake = 0, river = 0, dry = 0;
        double water = 0;
        for (int z = -(int) k.radius(); z <= k.radius(); z += 3)
            for (int x = -(int) k.radius(); x <= k.radius(); x += 3) {
                if (Math.hypot(x, z) > k.radius() * 0.6) continue;
                var t = w.column((int) c.x() + x, (int) c.z() + z).terrain();
                low = Math.min(low, t.terrainY());
                if (t.kind() != pochimod.geo.river.TerrainColumn.Kind.LAND && t.kind() != pochimod.geo.river.TerrainColumn.Kind.RIVER) { lake++; water = Math.max(water, t.waterY()); }
                else if (t.kind() == pochimod.geo.river.TerrainColumn.Kind.RIVER) river++;
                else dry++;
            }
        int all = lake + river + dry;
        say(log, "caldera: rim Y %.0f on average, lowest point of the rim Y %.0f, floor Y %.0f; inner 60%%: lake or sea %.0f %%, river %.0f %%, dry %.0f %%%s",
                rim, lowRim, low, 100.0 * lake / all, 100.0 * river / all, 100.0 * dry / all,
                lake > 0 ? String.format(Locale.ROOT, "; lake surface Y %.0f (%.0f below the lowest rim)", water, lowRim - water) : "");
    }

    private static String neighbours(List<Stratovolcano.Cone> cones) {
        double[] d = new double[cones.size()];
        for (int i = 0; i < d.length; i++) {
            d[i] = Double.MAX_VALUE;
            for (int j = 0; j < d.length; j++)
                if (i != j) d[i] = Math.min(d[i], Math.hypot(cones.get(i).x() - cones.get(j).x(), cones.get(i).z() - cones.get(j).z()));
        }
        Arrays.sort(d);
        if (d.length < 2) return "-";
        return String.format(Locale.ROOT, "10/50/90 %% %.0f / %.0f / %.0f blocks", d[(int) (0.1 * d.length)], d[d.length / 2], d[(int) (0.9 * d.length)]);
    }

    private static void stats(PrintStream log, GeoWorld w, Stratovolcano.Cone c, LandformViewer lv, int half) {
        // slope by distance from the centre, in eight directions
        double[] bands = {0.1, 0.2, 0.35, 0.5, 0.65, 0.8, 0.95};
        StringBuilder sb = new StringBuilder();
        for (double u : bands) {
            double sum = 0;
            for (int a = 0; a < 16; a++) {
                double th = a * Math.PI / 8, r = u * c.radius();
                double y1 = w.column((int) (c.x() + (r - 20) * Math.cos(th)), (int) (c.z() + (r - 20) * Math.sin(th))).terrain().terrainY();
                double y2 = w.column((int) (c.x() + (r + 20) * Math.cos(th)), (int) (c.z() + (r + 20) * Math.sin(th))).terrain().terrainY();
                sum += Math.toDegrees(Math.atan(Math.abs(y1 - y2) / 40));
            }
            sb.append(String.format(Locale.ROOT, "  %.2f: %.0f°", u, sum / 16));
        }
        say(log, "mean slope at share of the radius (16 directions):%s", sb);
        double rim = 0, floor = Double.MAX_VALUE;
        for (int z = -(int) c.crater(); z <= c.crater(); z++)
            for (int x = -(int) c.crater(); x <= c.crater(); x++) {
                double r = Math.hypot(x, z), y = w.column((int) c.x() + x, (int) c.z() + z).terrain().terrainY();
                if (r < c.crater() * 0.25) floor = Math.min(floor, y);
                if (r < c.crater() * 0.75) rim = Math.max(rim, y);
            }
        double avgH = 0;
        int n = 0;
        for (int a = 0; a < 64; a++) {
            double th = a * Math.PI / 32;
            avgH += w.column((int) (c.x() + c.radius() * 1.05 * Math.cos(th)), (int) (c.z() + c.radius() * 1.05 * Math.sin(th))).terrain().terrainY();
            n++;
        }
        avgH /= n;
        say(log, "highest ground %.0f, crater floor %.0f (depth %.0f), foot of the cone about Y %.0f: height %.0f, height / base width %.2f",
                rim, floor, rim - floor, avgH, rim - avgH, (rim - avgH) / (2 * c.radius()));

        // water on and around the cone
        int river = 0, lake = 0, cols = 0, inCrater = 0;
        int[] dirs = new int[8];
        for (int z = -half; z < half; z += 2)
            for (int x = -half; x < half; x += 2) {
                double r = Math.hypot(x, z);
                if (r > c.radius()) continue;
                cols++;
                TerrainColumn t = w.column((int) c.x() + x, (int) c.z() + z).terrain();
                if (t.kind() == TerrainColumn.Kind.RIVER) {
                    river++;
                    if (r > c.radius() * 0.3) dirs[(int) ((Math.atan2(z, x) + Math.PI) / (Math.PI / 4)) & 7]++;
                }
                if (t.kind() == TerrainColumn.Kind.LAKE) lake++;
                if (t.kind() != TerrainColumn.Kind.LAND && r < c.crater() / 2) inCrater++;
            }
        say(log, "water on the cone: river %.1f %%, lake %.1f %%; water in the crater %s; rivers by direction (8 sectors): %s",
                100.0 * river / cols, 100.0 * lake / cols, inCrater > 0 ? "yes" : "no", Arrays.toString(dirs));
    }

    private static void profile(String out, GeoWorld w, Stratovolcano.Cone c) throws IOException {
        int W = 1400, H = 520;
        double span = c.radius() * 1.15, top = c.summit() + 30, bottom = Math.min(c.level(), 60) - 30;
        BufferedImage img = new BufferedImage(W, H, BufferedImage.TYPE_INT_RGB);
        var g = img.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, W, H);
        g.setColor(new Color(220, 220, 220));
        for (int y = (int) Math.ceil(bottom / 50) * 50; y < top; y += 50) {
            int py = (int) (H - (y - bottom) / (top - bottom) * H);
            g.drawLine(0, py, W, py);
            g.drawString("Y " + y, 4, py - 2);
        }
        Color[] col = {new Color(200, 60, 40), new Color(40, 110, 200), new Color(40, 150, 60), new Color(150, 90, 180)};
        g.setStroke(new BasicStroke(1.6f));
        for (int a = 0; a < 4; a++) {
            double th = a * Math.PI / 4;
            int lx = -1, ly = -1;
            for (int px = 0; px < W; px++) {
                double d = -span + 2 * span * px / W;
                double y = w.column((int) (c.x() + d * Math.cos(th)), (int) (c.z() + d * Math.sin(th))).terrain().terrainY();
                int py = (int) (H - (y - bottom) / (top - bottom) * H);
                g.setColor(col[a]);
                if (lx >= 0) g.drawLine(lx, ly, px, py);
                lx = px;
                ly = py;
            }
        }
        g.setColor(Color.BLACK);
        g.drawString(String.format(Locale.ROOT, "cross sections through the summit, 4 directions; %.0f blocks across; vertical scale %.1fx",
                2 * span, (2 * span / W) / ((top - bottom) / H)), 60, 16);
        g.dispose();
        ImageIO.write(img, "png", new File(out, "profile.png"));
    }

    /** Fresh worlds, so that caches are equal; the whole cone and its surroundings. */
    private static void cost(PrintStream log, long seed, Stratovolcano.Cone c) {
        for (Frequency f : new Frequency[]{Frequency.NONE, Frequency.NORMAL}) {
            GeoWorld t = new GeoWorld(seed, config(f), pochimod.geo.landform.Landforms.shapes(config(f), config(f).geo().withSeed(seed)), List.of());
            int a = (int) c.x() - 256, b = (int) c.z() - 256;
            for (int z = 0; z < 512; z += 16) for (int x = 0; x < 512; x += 16) t.column(a + x, b + z);
            for (int pass = 0; pass < 3; pass++) {
                long t0 = System.nanoTime();
                for (int z = 0; z < 512; z++) for (int x = 0; x < 512; x++) t.column(a + x, b + z);
                if (pass == 2) say(log, "cost near the summit, volcanoes %s: %.2f ms per chunk", f, (System.nanoTime() - t0) / 1e6 / 1024);
            }
        }
        GeoSample s = new GeoMap(config(Frequency.NONE).geo().withSeed(seed)).sample(c.x(), c.z());
        say(log, "arc value at the centre %.2f, uplift %.2f, ground before the volcano Y %.0f", s.arc(), s.uplift(), s.y());
    }

    private static void say(PrintStream log, String f, Object... a) {
        String line = String.format(Locale.ROOT, f, a);
        System.out.println(line);
        log.println(line);
    }
}
