package pochimod.tool;

import pochimod.geo.config.Frequency;
import pochimod.geo.config.GeoConfig;
import pochimod.geo.landform.Landforms;
import pochimod.geo.shape.ShapeModule;
import pochimod.geo.shape.Yellowstone;
import pochimod.geo.world.GeoColumn;
import pochimod.geo.world.GeoWorld;
import pochimod.geo.world.WaterPlan;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

/**
 * Check 20 of McSimTest, around the nearest plume under a continent (docs/landforms/yellowstone.md): two
 * worlds asked in opposite orders agree (rivers included), the ground stays inside the world, water plans
 * are well formed, ground far from plumes is that of a world without them, the young caldera holds a lake,
 * and a chunk stays within the time budget.
 */
final class YellowstoneChecks {
    private static final double BUDGET_MS = 10;

    private YellowstoneChecks() {}

    private static GeoWorld world(long seed, Frequency f) {
        Map<String, Frequency> m = new HashMap<>(GeoConfig.defaults().landforms());
        m.put(Yellowstone.ID, f);
        GeoConfig c = GeoConfig.of(Map.of(), m);
        return new GeoWorld(seed, c, Landforms.shapes(c, c.geo().withSeed(seed)), Landforms.modules(c));
    }

    static int run(long seed) {
        GeoWorld a = world(seed, Frequency.NORMAL), b = world(seed, Frequency.NORMAL), plain = world(seed, Frequency.NONE);
        GeoConfig cfg = GeoConfig.defaults();
        Yellowstone ys = null;
        for (ShapeModule m : Landforms.shapes(cfg, cfg.geo().withSeed(seed))) if (m instanceof Yellowstone y) ys = y;
        Yellowstone.Plume best = null;
        for (long cz = -4; cz <= 3; cz++)
            for (long cx = -4; cx <= 3; cx++) {
                Yellowstone.Plume p = ys.plume(cx, cz);
                if (p != null && (best == null || Math.hypot(p.x(), p.z()) < Math.hypot(best.x(), best.z()))) best = p;
            }
        if (best == null) { System.out.println("20. yellowstone: no plume within about 100000 blocks"); return 0; }
        Random r = new Random(seed);
        int n = 20000, out = 0, plans = 0, diff = 0, lake = 0;
        int[][] p = new int[n][];
        for (int i = 0; i < n; i++) {
            double along = (r.nextDouble() - 0.2) * 3000, across = (r.nextDouble() - 0.5) * 1600;
            p[i] = new int[]{(int) (best.x() + along * best.ux() - across * best.uz()), (int) (best.z() + along * best.uz() + across * best.ux())};
        }
        GeoColumn[] first = new GeoColumn[n];
        for (int i = 0; i < n; i++) {
            first[i] = a.column(p[i][0], p[i][1]);
            double y = first[i].terrain().terrainY();
            if (!(y >= -64 && y <= 600)) out++;
            WaterPlan w = WaterPlan.of(a, p[i][0], p[i][1]);
            if (w != null && w.hasWater() && w.fillFrom() > w.fillTo()) plans++;
        }
        for (int i = n - 1; i >= 0; i--) if (!first[i].equals(b.column(p[i][0], p[i][1]))) diff++;
        // the lake in the caldera: water within half the caldera from the plume
        for (int i = 0; i < 4000; i++) {
            double x = best.x() + (r.nextDouble() - 0.5) * 800, z = best.z() + (r.nextDouble() - 0.5) * 800;
            if (!Double.isNaN(a.column((int) x, (int) z).terrain().waterY())) lake++;
        }
        int far = 0, changed = 0;
        for (int i = 0; i < 4000; i++) {
            double x = best.x() + (r.nextDouble() - 0.5) * 60000, z = best.z() + (r.nextDouble() - 0.5) * 60000;
            if (!ys.plumesNear(x, z).isEmpty()) continue;
            far++;
            if (a.network().geo().sample(x, z).y() != plain.network().geo().sample(x, z).y()) changed++;
        }
        double ms = slowest(seed, best);
        System.out.printf(Locale.ROOT, "20. yellowstone (%.0f, %.0f): %d columns, order %d differ, out of the world %d, bad water plans %d; "
                + "water in the caldera %d of 4000; far from plumes %d changed of %d; slowest 8x8 chunks %.2f ms/chunk%n",
                best.x(), best.z(), n, diff, out, plans, lake, changed, far, ms);
        return diff > 0 || out > 0 || plans > 0 || lake < 100 || changed > 0 || ms > BUDGET_MS ? 1 : 0;
    }

    private static double slowest(long seed, Yellowstone.Plume c) {
        GeoWorld w = world(seed, Frequency.NORMAL);
        int x0 = (int) c.x() - 512, z0 = (int) c.z() - 512;
        for (int z = 0; z < 1024; z += 64) for (int x = 0; x < 1024; x += 64) w.column(x0 + x, z0 + z);
        double worst = 0;
        for (int gz = 0; gz < 8; gz++) for (int gx = 0; gx < 8; gx++) {
            long t = System.nanoTime();
            for (int cz = 0; cz < 8; cz++) for (int cx = 0; cx < 8; cx++) McSimTest.chunk(w, x0 + gx * 128 + cx * 16, z0 + gz * 128 + cz * 16);
            worst = Math.max(worst, (System.nanoTime() - t) / 1e6 / 64);
        }
        return worst;
    }
}
