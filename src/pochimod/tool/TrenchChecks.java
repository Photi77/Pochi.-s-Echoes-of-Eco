package pochimod.tool;

import pochimod.geo.GeoSample;
import pochimod.geo.config.Frequency;
import pochimod.geo.config.GeoConfig;
import pochimod.geo.landform.Landforms;
import pochimod.geo.shape.Trench;
import pochimod.geo.world.GeoColumn;
import pochimod.geo.world.GeoWorld;
import pochimod.geo.world.WaterPlan;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

/**
 * Check 14 of McSimTest, around the strongest trench near the origin (docs/landforms/plates.md): two
 * worlds asked in opposite orders agree (rivers included), the floor stays above the floor of the
 * settings, water plans are well formed, ground away from trenches is that of a world without them, and
 * a chunk stays within the time budget.
 */
final class TrenchChecks {
    private static final double BUDGET_MS = 10;

    private TrenchChecks() {}

    private static GeoWorld world(long seed, Frequency f) {
        Map<String, Frequency> m = new HashMap<>(GeoConfig.defaults().landforms());
        m.put(Trench.ID, f);
        GeoConfig c = GeoConfig.of(Map.of(), m);
        return new GeoWorld(seed, c, Landforms.shapes(c, c.geo().withSeed(seed)), List.of());
    }

    static int run(long seed) {
        GeoWorld a = world(seed, Frequency.NORMAL), b = world(seed, Frequency.NORMAL), plain = world(seed, Frequency.NONE);
        double bx = 0, bz = 0, best = -1;
        for (int z = -16000; z <= 16000; z += 128)
            for (int x = -16000; x <= 16000; x += 128) {
                GeoSample s = a.network().geo().sample(x, z);
                double score = s.trench() - Math.hypot(x, z) / 200000.0;
                if (s.y() < 50 && score > best) { best = score; bx = x; bz = z; }
            }
        if (best < 0.3) { System.out.println("14. trench: none within 16000 blocks"); return 1; }
        double floor = GeoConfig.defaults().trench().floor();
        Random r = new Random(seed);
        int n = 20000, low = 0, plans = 0, diff = 0, far = 0, changed = 0;
        double deepest = Double.MAX_VALUE;
        int[][] p = new int[n][];
        for (int i = 0; i < n; i++) p[i] = new int[]{(int) (bx + (r.nextDouble() - 0.5) * 1200), (int) (bz + (r.nextDouble() - 0.5) * 1200)};
        GeoColumn[] first = new GeoColumn[n];
        for (int i = 0; i < n; i++) {
            first[i] = a.column(p[i][0], p[i][1]);
            double y = first[i].terrain().terrainY();
            deepest = Math.min(deepest, y);
            if (y < Math.min(floor, plain.column(p[i][0], p[i][1]).terrain().terrainY()) - 0.01) low++;
            WaterPlan w = WaterPlan.of(a, p[i][0], p[i][1]);
            if (w != null && w.hasWater() && w.fillFrom() > w.fillTo()) plans++;
        }
        for (int i = n - 1; i >= 0; i--) if (!first[i].equals(b.column(p[i][0], p[i][1]))) diff++;
        for (int i = 0; i < 4000; i++) {
            double x = bx + (r.nextDouble() - 0.5) * 20000, z = bz + (r.nextDouble() - 0.5) * 20000;
            if (plain.network().geo().sample(x, z).trench() > 0.001) continue;
            far++;
            if (a.network().geo().sample(x, z).y() != plain.network().geo().sample(x, z).y()) changed++;
        }
        double ms = slowest(seed, bx, bz);
        System.out.printf(Locale.ROOT, "14. trench (%.0f, %.0f), strength %.2f: %d columns, deepest Y %.0f, below the floor %d, order %d differ, "
                + "bad water plans %d; away from trenches %d changed of %d; slowest 8x8 chunks %.2f ms/chunk%n",
                bx, bz, best, n, deepest, low, diff, plans, changed, far, ms);
        return diff > 0 || low > 0 || plans > 0 || changed > 0 || ms > BUDGET_MS ? 1 : 0;
    }

    private static double slowest(long seed, double cx, double cz) {
        GeoWorld w = world(seed, Frequency.NORMAL);
        int x0 = (int) cx - 512, z0 = (int) cz - 512;
        for (int z = 0; z < 1024; z += 64) for (int x = 0; x < 1024; x += 64) w.column(x0 + x, z0 + z);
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
