package pochimod.tool;

import pochimod.geo.GeoSample;
import pochimod.geo.config.Frequency;
import pochimod.geo.config.GeoConfig;
import pochimod.geo.landform.Landforms;
import pochimod.geo.shape.Craton;
import pochimod.geo.shape.ShapeModule;
import pochimod.geo.world.GeoColumn;
import pochimod.geo.world.GeoWorld;
import pochimod.geo.world.WaterPlan;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

/**
 * Check 18 of McSimTest, around the middle of the nearest craton (docs/landforms/plates.md): two worlds
 * asked in opposite orders agree (rivers included), water plans are well formed, land stays land, the
 * ground away from cratons is that of a world without them, the relief there is lower, and a chunk
 * stays within the time budget.
 */
final class CratonChecks {
    private static final double BUDGET_MS = 10;

    private CratonChecks() {}

    private static GeoWorld world(long seed, Frequency f) {
        Map<String, Frequency> m = new HashMap<>(GeoConfig.defaults().landforms());
        m.put(Craton.ID, f);
        GeoConfig c = GeoConfig.of(Map.of(), m);
        return new GeoWorld(seed, c, Landforms.shapes(c, c.geo().withSeed(seed)), List.of());
    }

    static int run(long seed) {
        GeoWorld a = world(seed, Frequency.NORMAL), b = world(seed, Frequency.NORMAL), plain = world(seed, Frequency.NONE);
        GeoConfig cfg = GeoConfig.defaults();
        Craton cr = null;
        for (ShapeModule m : Landforms.shapes(cfg, cfg.geo().withSeed(seed))) if (m instanceof Craton c) cr = c;
        double sea = cfg.geo().seaLevel();
        double bx = 0, bz = 0, best = -1;
        for (int z = -16000; z <= 16000; z += 128)
            for (int x = -16000; x <= 16000; x += 128) {
                GeoSample s = plain.network().geo().sample(x, z);
                double score = cr.craton(x, z, s) - Math.hypot(x, z) / 200000.0;
                if (s.y() > sea + 1 && score > best) { best = score; bx = x; bz = z; }
            }
        if (best < 0.8) { System.out.println("18. craton: none on land within 16000 blocks"); return 1; }
        Random r = new Random(seed);
        int n = 20000, plans = 0, diff = 0, sunk = 0;
        double rw = 0, rp = 0;
        int[][] p = new int[n][];
        for (int i = 0; i < n; i++) p[i] = new int[]{(int) (bx + (r.nextDouble() - 0.5) * 2000), (int) (bz + (r.nextDouble() - 0.5) * 2000)};
        GeoColumn[] first = new GeoColumn[n];
        for (int i = 0; i < n; i++) {
            first[i] = a.column(p[i][0], p[i][1]);
            WaterPlan w = WaterPlan.of(a, p[i][0], p[i][1]);
            if (w != null && w.hasWater() && w.fillFrom() > w.fillTo()) plans++;
            double ya = a.network().geo().sample(p[i][0], p[i][1]).y(), yp = plain.network().geo().sample(p[i][0], p[i][1]).y();
            if (yp > sea + 1 && ya < sea + 1 - 1e-9) sunk++;
            rw += Math.abs(ya - a.network().geo().sample(p[i][0] + 64, p[i][1]).y());
            rp += Math.abs(yp - plain.network().geo().sample(p[i][0] + 64, p[i][1]).y());
        }
        for (int i = n - 1; i >= 0; i--) if (!first[i].equals(b.column(p[i][0], p[i][1]))) diff++;
        int far = 0, changed = 0;
        for (int i = 0; i < 4000; i++) {
            double x = bx + (r.nextDouble() - 0.5) * 30000, z = bz + (r.nextDouble() - 0.5) * 30000;
            GeoSample s = plain.network().geo().sample(x, z);
            if (cr.craton(x, z, s) > 0) continue;
            far++;
            if (a.network().geo().sample(x, z).y() != s.y()) changed++;
        }
        double ms = slowest(seed, bx, bz);
        System.out.printf(Locale.ROOT, "18. craton (%.0f, %.0f), strength %.2f: %d columns, order %d differ, bad water plans %d, "
                + "land sunk below the sea %d, relief (64 apart) %.2f -> %.2f; away from cratons %d changed of %d; slowest 8x8 chunks %.2f ms/chunk%n",
                bx, bz, best, n, diff, plans, sunk, rp / n, rw / n, changed, far, ms);
        return diff > 0 || plans > 0 || sunk > 0 || changed > 0 || rw >= rp || ms > BUDGET_MS ? 1 : 0;
    }

    private static double slowest(long seed, double cx, double cz) {
        GeoWorld w = world(seed, Frequency.NORMAL);
        int x0 = (int) cx - 512, z0 = (int) cz - 512;
        // warm up a little beyond the chunks too: they look at their neighbours, and a river tile built
        // the first time (about a second, once) is not the cost of a chunk
        for (int z = -64; z <= 1088; z += 64) for (int x = -64; x <= 1088; x += 64) w.column(x0 + x, z0 + z);
        double worst = 0;
        for (int gz = 0; gz < 8; gz++) for (int gx = 0; gx < 8; gx++) {
            long t = System.nanoTime();
            for (int cz2 = 0; cz2 < 8; cz2++) for (int cx2 = 0; cx2 < 8; cx2++)
                McSimTest.chunk(w, x0 + gx * 128 + cx2 * 16, z0 + gz * 128 + cz2 * 16);
            worst = Math.max(worst, (System.nanoTime() - t) / 1e6 / 64);
        }
        return worst;
    }
}
