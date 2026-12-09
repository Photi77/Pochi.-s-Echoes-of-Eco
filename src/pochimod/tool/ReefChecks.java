package pochimod.tool;

import pochimod.geo.config.GeoConfig;
import pochimod.geo.landform.Landforms;
import pochimod.geo.shape.Hotspot;
import pochimod.geo.shape.ShapeModule;
import pochimod.geo.world.GeoColumn;
import pochimod.geo.world.GeoWorld;
import pochimod.geo.world.WaterPlan;

import java.util.Locale;
import java.util.Random;

/**
 * Check 19 of McSimTest, around the nearest barrier reef or atoll (docs/landforms/hotspot.md): two worlds
 * asked in opposite orders agree (rivers and the reef kinds included), water plans are well formed, every
 * kind (reef, lagoon, motu) is there, the reef flat lies just under the sea and the lagoon under it, and a
 * chunk stays within the time budget.
 */
final class ReefChecks {
    private static final double BUDGET_MS = 10;

    private ReefChecks() {}

    static int run(long seed) {
        GeoConfig cfg = GeoConfig.defaults();
        GeoWorld a = new GeoWorld(seed, cfg, Landforms.shapes(cfg, cfg.geo().withSeed(seed)), Landforms.modules(cfg));
        GeoWorld b = new GeoWorld(seed, cfg, Landforms.shapes(cfg, cfg.geo().withSeed(seed)), Landforms.modules(cfg));
        Hotspot hs = null;
        for (ShapeModule m : Landforms.shapes(cfg, cfg.geo().withSeed(seed))) if (m instanceof Hotspot h) hs = h;
        Hotspot.Island best = null;
        for (long cz = -4; cz <= 3; cz++)
            for (long cx = -4; cx <= 3; cx++)
                for (Hotspot.Island i : hs.chain(cx, cz))
                    if (i.reef() >= Hotspot.BARRIER && (best == null || Math.hypot(i.x(), i.z()) < Math.hypot(best.x(), best.z()))) best = i;
        if (best == null) { System.out.println("19. reefs: no barrier reef or atoll within about 50000 blocks"); return 0; }
        double sea = cfg.geo().seaLevel();
        Random r = new Random(seed);
        int n = 20000, plans = 0, diff = 0, highReef = 0, highLagoon = 0;
        int[] kinds = new int[4];
        int[][] p = new int[n][];
        double span = best.radius() * 2.2;
        for (int k = 0; k < n; k++) p[k] = new int[]{(int) (best.x() + (r.nextDouble() - 0.5) * span), (int) (best.z() + (r.nextDouble() - 0.5) * span)};
        GeoColumn[] first = new GeoColumn[n];
        int[] firstKind = new int[n];
        for (int k = 0; k < n; k++) {
            first[k] = a.column(p[k][0], p[k][1]);
            double g = first[k].terrain().baseY();
            firstKind[k] = a.reef(p[k][0], p[k][1], g);
            kinds[firstKind[k]]++;
            if (firstKind[k] == Hotspot.REEF && g > sea) highReef++;
            if (firstKind[k] == Hotspot.LAGOON && g > sea - 0.5) highLagoon++;
            WaterPlan w = WaterPlan.of(a, p[k][0], p[k][1]);
            if (w != null && w.hasWater() && w.fillFrom() > w.fillTo()) plans++;
        }
        for (int k = n - 1; k >= 0; k--) {
            GeoColumn c = b.column(p[k][0], p[k][1]);
            if (!first[k].equals(c) || b.reef(p[k][0], p[k][1], c.terrain().baseY()) != firstKind[k]) diff++;
        }
        double ms = slowest(seed, best);
        System.out.printf(Locale.ROOT, "19. reef (%.0f, %.0f), kind %d: %d columns, order %d differ, bad water plans %d; reef %d, lagoon %d, motu %d; "
                        + "reef above the sea %d, lagoon not under it %d; slowest 8x8 chunks %.2f ms/chunk%n",
                best.x(), best.z(), best.reef(), n, diff, plans, kinds[Hotspot.REEF], kinds[Hotspot.LAGOON], kinds[Hotspot.MOTU], highReef, highLagoon, ms);
        return diff > 0 || plans > 0 || kinds[Hotspot.REEF] == 0 || kinds[Hotspot.LAGOON] == 0 || kinds[Hotspot.MOTU] == 0
                || highReef > 0 || highLagoon > 0 || ms > BUDGET_MS ? 1 : 0;
    }

    private static double slowest(long seed, Hotspot.Island c) {
        GeoConfig cfg = GeoConfig.defaults();
        GeoWorld w = new GeoWorld(seed, cfg, Landforms.shapes(cfg, cfg.geo().withSeed(seed)), Landforms.modules(cfg));
        int x0 = (int) c.x() - 512, z0 = (int) c.z() - 512;
        for (int z = 0; z < 1024; z += 64) for (int x = 0; x < 1024; x += 64) w.column(x0 + x, z0 + z);
        double worst = 0;
        for (int gz = 0; gz < 8; gz++) for (int gx = 0; gx < 8; gx++) {
            long t = System.nanoTime();
            for (int cz = 0; cz < 8; cz++) for (int cx = 0; cx < 8; cx++) {
                int bx = x0 + gx * 128 + cx * 16, bz = z0 + gz * 128 + cz * 16;
                McSimTest.chunk(w, bx, bz);
                for (int k = 0; k < 256; k++) w.reef(bx + (k & 15), bz + (k >> 4), w.column(bx + (k & 15), bz + (k >> 4)).terrain().baseY());
            }
            worst = Math.max(worst, (System.nanoTime() - t) / 1e6 / 64);
        }
        return worst;
    }
}
