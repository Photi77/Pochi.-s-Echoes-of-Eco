package pochimod.tool;

import pochimod.geo.GeoMap;
import pochimod.geo.climate.ClimateField;
import pochimod.geo.config.GeoConfig;
import pochimod.geo.river.RiverNetwork;
import pochimod.geo.world.GeoWorld;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.PrintStream;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * The climate field of a world (docs/landforms/climate.md) and the lakes that would dry to salt flats.
 *
 * Usage: java -cp out/classes pochimod.tool.ClimateViewer --seed 777 --out out/climate [--range 32000] [--dry 0.7]
 * Writes aridity.png (one pixel per river cell: sea blue, land green to brown by dryness, lakes blue,
 * lakes that would become salt flats white, red marks on them) and stats.txt.
 */
public final class ClimateViewer {
    public static void main(String[] args) throws IOException {
        long seed = 777;
        int range = 32000;
        double dry = 0.7;
        String out = "out/climate";
        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "--seed" -> seed = Long.parseLong(args[++i]);
                case "--range" -> range = Integer.parseInt(args[++i]);
                case "--dry" -> dry = Double.parseDouble(args[++i]);
                case "--out" -> out = args[++i];
                default -> { System.err.println("unknown option " + args[i]); System.exit(1); }
            }
        }
        new File(out).mkdirs();
        GeoWorld w = GeoWorld.of(seed, GeoConfig.defaults());
        RiverNetwork net = w.network();
        ClimateField climate = new ClimateField(new GeoMap(w.settings()), pochimod.geo.climate.ClimateSettings.defaults());
        int C = GeoConfig.defaults().river().cellSize(), n = 2 * range / C, g0 = -range / C;
        double sea = w.settings().seaLevel();

        long t0 = System.nanoTime();
        BufferedImage img = new BufferedImage(n, n, BufferedImage.TYPE_INT_RGB);
        long[] bins = new long[6];
        long land = 0, lakeCells = 0;
        Map<Long, int[]> lakes = new HashMap<>();          // outlet cell -> {cells, x, z}
        for (int j = 0; j < n; j++)
            for (int i = 0; i < n; i++) {
                int gx = g0 + i, gz = g0 + j;
                double x = (gx + 0.5) * C, z = (gz + 0.5) * C;
                if (net.isOcean(gx, gz)) { img.setRGB(i, j, 0x1d3f72); continue; }
                double a = climate.aridity(x, z);
                land++;
                bins[a < 0.2 ? 0 : a < 0.4 ? 1 : a < 0.6 ? 2 : a < 0.7 ? 3 : a < 0.8 ? 4 : 5]++;
                double level = net.lakeLevel(gx, gz);
                if (Double.isNaN(level)) { img.setRGB(i, j, land(a, net.base(gx, gz) - sea)); continue; }
                lakeCells++;
                long out2 = outlet(net, gx, gz, level);
                int[] l = lakes.computeIfAbsent(out2, k -> new int[]{0, (int) (k >> 32), (int) (long) k});
                l[0]++;
                img.setRGB(i, j, 0x3f76e4);
            }
        // lakes that would dry: dryness where their water leaves
        int dryLakes = 0, dryCells = 0, big = 0;
        Map<Long, Boolean> isDry = new HashMap<>();
        StringBuilder list = new StringBuilder();
        for (var e : lakes.entrySet()) {
            int[] l = e.getValue();
            double a = climate.aridity((l[1] + 0.5) * C, (l[2] + 0.5) * C);
            boolean d = a > dry;
            isDry.put(e.getKey(), d);
            if (d) {
                dryLakes++; dryCells += l[0];
                if (l[0] >= 20) big++;
                if (l[0] >= 20) list.append(String.format(Locale.ROOT, "  salt flat at about %d, %d: %d cells (%.1f km2), aridity %.2f%n",
                        l[1] * C, l[2] * C, l[0], l[0] * C * C / 1e6, a));
            }
        }
        for (int j = 0; j < n; j++)
            for (int i = 0; i < n; i++) {
                int gx = g0 + i, gz = g0 + j;
                if (net.isOcean(gx, gz)) continue;
                double level = net.lakeLevel(gx, gz);
                if (Double.isNaN(level)) continue;
                if (Boolean.TRUE.equals(isDry.get(outlet(net, gx, gz, level)))) img.setRGB(i, j, 0xf4f1ea);
            }
        ImageIO.write(img, "png", new File(out, "aridity.png"));
        double secs = (System.nanoTime() - t0) / 1e9;

        // cost of one node
        long t1 = System.nanoTime();
        ClimateField fresh = new ClimateField(new GeoMap(w.settings()), pochimod.geo.climate.ClimateSettings.defaults());
        fresh.aridity(range * 3.0, range * 3.0);
        double tileMs = (System.nanoTime() - t1) / 1e6;

        try (PrintStream log = new PrintStream(new File(out, "stats.txt"), "UTF-8")) {
            PrintStream[] both = {System.out, log};
            for (PrintStream p : both) {
                p.printf(Locale.ROOT, "seed %d, %d x %d blocks, dry above %.2f (%.0f s)%n", seed, 2 * range, 2 * range, dry, secs);
                p.printf(Locale.ROOT, "land by aridity: <0.2 %.1f%%, 0.2-0.4 %.1f%%, 0.4-0.6 %.1f%%, 0.6-0.7 %.1f%%, 0.7-0.8 %.1f%%, >0.8 %.1f%%%n",
                        100.0 * bins[0] / land, 100.0 * bins[1] / land, 100.0 * bins[2] / land, 100.0 * bins[3] / land,
                        100.0 * bins[4] / land, 100.0 * bins[5] / land);
                p.printf(Locale.ROOT, "lakes: %d (%.2f%% of land); would dry to salt flats: %d lakes, %d cells (%.2f%% of land), %d of 20 cells or more%n",
                        lakes.size(), 100.0 * lakeCells / land, dryLakes, dryCells, 100.0 * dryCells / land, big);
                p.printf(Locale.ROOT, "one climate tile (%d x %d nodes) %.0f ms%n", 32, 32, tileMs);
                p.print(list);
            }
        }
    }

    /** The cell where a lake's water leaves: walk downstream while the water stays at the lake's level. */
    static long outlet(RiverNetwork net, int gx, int gz, double level) {
        for (int k = 0; k < 4000; k++) {
            int d = net.receiverDir(gx, gz);
            if (d < 0) break;
            int nx = gx + dx(d), nz = gz + dz(d);
            if (net.isOcean(nx, nz) || net.lakeLevel(nx, nz) != level) break;
            gx = nx; gz = nz;
        }
        return ((long) gx << 32) ^ (gz & 0xffffffffL);
    }

    private static int dx(int d) { return new int[]{1, 1, 0, -1, -1, -1, 0, 1}[d]; }
    private static int dz(int d) { return new int[]{0, 1, 1, 1, 0, -1, -1, -1}[d]; }

    /** Green when wet, through yellow to brown when dry; lighter higher up. */
    private static int land(double a, double h) {
        double r, g, b;
        if (a < 0.6) { double t = a / 0.6; r = 70 + 130 * t; g = 140 + 50 * t; b = 60 + 20 * t; }
        else { double t = (a - 0.6) / 0.4; r = 200 - 20 * t; g = 190 - 70 * t; b = 80 - 10 * t; }
        double k = 0.85 + 0.25 * Math.min(1, Math.max(0, h / 300));
        return ((int) Math.min(255, r * k) << 16) | ((int) Math.min(255, g * k) << 8) | (int) Math.min(255, b * k);
    }
}
