package pochimod.tool;

import pochimod.geo.config.Frequency;
import pochimod.geo.config.GeoConfig;
import pochimod.geo.landform.Landforms;
import pochimod.geo.shape.Hotspot;
import pochimod.geo.shape.ShapeModule;
import pochimod.geo.world.GeoColumn;
import pochimod.geo.world.GeoWorld;
import pochimod.geo.world.WaterPlan;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

/**
 * Check 13 of McSimTest, on the youngest island of the two hotspot chains nearest to the origin
 * (docs/landforms/hotspot.md): two worlds asked in opposite orders agree (rivers included), the ground
 * stays inside the world, water plans are well formed, ground far from every island is that of a world
 * without hotspots, the youngest island stands above the sea, and a chunk stays within the time budget.
 */
final class HotspotChecks {
    private static final double BUDGET_MS = 10;

    private HotspotChecks() {}

    private static GeoWorld world(long seed, Frequency f) {
        Map<String, Frequency> m = new HashMap<>(GeoConfig.defaults().landforms());
        m.put(Hotspot.ID, f);
        GeoConfig c = GeoConfig.of(Map.of(), m);
        return new GeoWorld(seed, c, Landforms.shapes(c, c.geo().withSeed(seed)), List.of());
    }

    static int run(long seed) {
        GeoWorld a = world(seed, Frequency.NORMAL), b = world(seed, Frequency.NORMAL), plain = world(seed, Frequency.NONE);
        GeoConfig cfg = GeoConfig.defaults();
        Hotspot hs = null;
        for (ShapeModule m : Landforms.shapes(cfg, cfg.geo().withSeed(seed))) if (m instanceof Hotspot h) hs = h;
        List<List<Hotspot.Island>> chains = new ArrayList<>();
        for (long cz = -3; cz <= 2; cz++)
            for (long cx = -3; cx <= 2; cx++) if (!hs.chain(cx, cz).isEmpty()) chains.add(hs.chain(cx, cz));
        chains.sort((p, q) -> Double.compare(Math.hypot(p.get(0).x(), p.get(0).z()), Math.hypot(q.get(0).x(), q.get(0).z())));
        if (chains.isEmpty()) { System.out.println("13. hotspots: no chain within about 40000 blocks"); return 1; }
        int fails = 0;
        for (List<Hotspot.Island> chain : chains.subList(0, Math.min(2, chains.size()))) {
            Hotspot.Island c = chain.get(0);
            Random r = new Random(c.seed());
            int n = 20000, out = 0, plans = 0, diff = 0;
            int[][] p = new int[n][];
            for (int i = 0; i < n; i++) {
                double d = c.radius() * 1.3 * Math.sqrt(r.nextDouble()), t = r.nextDouble() * 2 * Math.PI;
                p[i] = new int[]{(int) (c.x() + d * Math.cos(t)), (int) (c.z() + d * Math.sin(t))};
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
            // far from every island of every chain: the ground before rivers is that of a world without hotspots
            int far = 0, changed = 0;
            for (int i = 0; i < 4000; i++) {
                double x = c.x() + (r.nextDouble() - 0.5) * 20000, z = c.z() + (r.nextDouble() - 0.5) * 20000;
                boolean near = false;
                for (Hotspot.Island k : hs.islandsNear(x, z)) near |= Math.hypot(x - k.x(), z - k.z()) < k.radius() * 1.4;
                if (near) continue;
                far++;
                if (a.network().geo().sample(x, z).y() != plain.network().geo().sample(x, z).y()) changed++;
            }
            double ms = slowest(seed, c);
            System.out.printf(Locale.ROOT, "13. hotspot island (%.0f, %.0f), %d in its chain, top Y %.0f: %d columns, order %d differ, "
                            + "out of the world %d, bad water plans %d; far from islands %d changed of %d; slowest 8x8 chunks %.2f ms/chunk%n",
                    c.x(), c.z(), chain.size(), c.top(), n, diff, out, plans, changed, far, ms);
            if (diff > 0 || out > 0 || plans > 0 || changed > 0 || c.top() <= 66 || ms > BUDGET_MS) fails++;
        }
        return fails;
    }

    private static double slowest(long seed, Hotspot.Island c) {
        GeoWorld w = world(seed, Frequency.NORMAL);
        int x0 = (int) c.x() - 512, z0 = (int) c.z() - 512;
        for (int z = 0; z < 1024; z += 64) for (int x = 0; x < 1024; x += 64) w.column(x0 + x, z0 + z);
        double worst = 0;
        for (int gz = 0; gz < 8; gz++) for (int gx = 0; gx < 8; gx++) {
            long t = System.nanoTime();
            for (int cz = 0; cz < 8; cz++) for (int cx = 0; cx < 8; cx++)
                McSimTest.chunk(w, x0 + gx * 128 + cx * 16, z0 + gz * 128 + cz * 16);
            worst = Math.max(worst, (System.nanoTime() - t) / 1e6 / 64);
        }
        return worst;
    }
}
