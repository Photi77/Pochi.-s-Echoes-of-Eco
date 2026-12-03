package pochimod.tool;

import pochimod.geo.GeoSample;
import pochimod.geo.config.Frequency;
import pochimod.geo.config.GeoConfig;
import pochimod.geo.landform.Landforms;
import pochimod.geo.shape.PlateAge;
import pochimod.geo.world.GeoColumn;
import pochimod.geo.world.GeoWorld;
import pochimod.geo.world.WaterPlan;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

/**
 * Check 17 of McSimTest, around the youngest ocean floor near the origin (docs/landforms/plate_age.md):
 * two worlds asked in opposite orders agree (rivers included), water plans are well formed, land and
 * shallow sea are those of a world without it, the floor never lies deeper than there, and a chunk
 * stays within the time budget.
 */
final class AgeChecks {
    private static final double BUDGET_MS = 10;

    private AgeChecks() {}

    private static GeoWorld world(long seed, Frequency f) {
        Map<String, Frequency> m = new HashMap<>(GeoConfig.defaults().landforms());
        m.put(PlateAge.ID, f);
        GeoConfig c = GeoConfig.of(Map.of(), m);
        return new GeoWorld(seed, c, Landforms.shapes(c, c.geo().withSeed(seed)), List.of());
    }

    static int run(long seed) {
        GeoWorld a = world(seed, Frequency.NORMAL), b = world(seed, Frequency.NORMAL), plain = world(seed, Frequency.NONE);
        double bx = 0, bz = 0, best = 2;
        for (int z = -16000; z <= 16000; z += 128)
            for (int x = -16000; x <= 16000; x += 128) {
                GeoSample s = plain.network().geo().sample(x, z);
                double score = s.age() + Math.hypot(x, z) / 200000.0;
                if (!s.continental() && s.y() < 20 && score < best) { best = score; bx = x; bz = z; }
            }
        if (best > 0.5) { System.out.println("17. plate age: no young ocean floor within 16000 blocks"); return 1; }
        Random r = new Random(seed);
        int n = 20000, plans = 0, diff = 0, deeper = 0;
        double raised = 0;
        int[][] p = new int[n][];
        for (int i = 0; i < n; i++) p[i] = new int[]{(int) (bx + (r.nextDouble() - 0.5) * 1500), (int) (bz + (r.nextDouble() - 0.5) * 1500)};
        GeoColumn[] first = new GeoColumn[n];
        for (int i = 0; i < n; i++) {
            first[i] = a.column(p[i][0], p[i][1]);
            WaterPlan w = WaterPlan.of(a, p[i][0], p[i][1]);
            if (w != null && w.hasWater() && w.fillFrom() > w.fillTo()) plans++;
            double ya = a.network().geo().sample(p[i][0], p[i][1]).y(), yp = plain.network().geo().sample(p[i][0], p[i][1]).y();
            if (ya < yp - 1e-9) deeper++;
            raised = Math.max(raised, ya - yp);
        }
        for (int i = n - 1; i >= 0; i--) if (!first[i].equals(b.column(p[i][0], p[i][1]))) diff++;
        // land and shallow sea: as without it (the ground before rivers)
        int kept = 0, changed = 0;
        for (int i = 0; i < 4000; i++) {
            double x = bx + (r.nextDouble() - 0.5) * 30000, z = bz + (r.nextDouble() - 0.5) * 30000;
            GeoSample s = plain.network().geo().sample(x, z);
            if (!s.continental() && s.y() < 45) continue;
            kept++;
            if (a.network().geo().sample(x, z).y() != s.y()) changed++;
        }
        double ms = slowest(seed, bx, bz);
        System.out.printf(Locale.ROOT, "17. plate age near a ridge (%.0f, %.0f): %d columns, order %d differ, bad water plans %d, "
                + "deeper than without %d, raised by up to %.0f; land and shallow sea %d changed of %d; slowest 8x8 chunks %.2f ms/chunk%n",
                bx, bz, n, diff, plans, deeper, raised, changed, kept, ms);
        return diff > 0 || plans > 0 || deeper > 0 || changed > 0 || raised < 5 || ms > BUDGET_MS ? 1 : 0;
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
