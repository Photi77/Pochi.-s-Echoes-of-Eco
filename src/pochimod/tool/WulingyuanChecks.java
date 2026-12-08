package pochimod.tool;

import pochimod.geo.config.Frequency;
import pochimod.geo.config.GeoConfig;
import pochimod.geo.landform.LandformColumn;
import pochimod.geo.landform.Landforms;
import pochimod.geo.landform.Site;
import pochimod.geo.river.TerrainColumn;
import pochimod.geo.world.GeoColumn;
import pochimod.geo.world.GeoWorld;
import pochimod.geo.world.WaterPlan;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/**
 * Check 9 of McSimTest, on the three Wulingyuan sites nearest to the origin: the order of requests does
 * not matter, water and the ground below are untouched, rock keeps away from water, the interpolated
 * envelope covers the rock, pools that a landform holds are closed on all four sides, and a chunk stays
 * within the time budget.
 */
final class WulingyuanChecks {
    private static String ID = "wulingyuan";
    private static final double BUDGET_MS = 10;

    private WulingyuanChecks() {}

    static int run(long seed) {
        int fails = 0;
        for (String id : List.of("wulingyuan", "tower_karst", "tepui", "cappadocia", "basalt_coast", "pamukkale", "rainbow_forest", "mesa", "inselberg")) {
            ID = id;
            fails += runOne(seed);
        }
        ID = "wulingyuan";
        return fails;
    }

    private static int runOne(long seed) {
        GeoWorld a = world(seed, Frequency.NORMAL), b = world(seed, Frequency.NORMAL), plain = world(seed, Frequency.NONE);
        List<Site> sites = a.landforms().sites(ID, -24000, -24000, 24000, 24000);
        sites.sort(Comparator.comparingDouble(s -> Math.hypot(s.x(), s.z())));
        if (sites.size() > 3) sites = sites.subList(0, 3);
        int fails = sites.isEmpty() ? 1 : 0;
        for (Site s : sites) fails += site(a, b, plain, s);
        return fails;
    }

    private static GeoWorld world(long seed, Frequency f) {
        // the modules are made as for new worlds; the tower karst of new worlds stands only where the climate is wet
        Map<String, Frequency> on = ID.equals("tower_karst") ? Map.of(ID, f, pochimod.geo.landform.TowerKarst.WET, Frequency.NORMAL) : Map.of(ID, f);
        return new GeoWorld(seed, GeoConfig.of(Map.of(), on), List.of(), Landforms.modules(GeoConfig.defaults()));
    }

    private static int site(GeoWorld a, GeoWorld b, GeoWorld plain, Site s) {
        int r = (int) s.radius() + 20, x0 = (int) s.x() - r, z0 = (int) s.z() - r, n = 2 * r;
        boolean[] rock = new boolean[n * n];
        GeoColumn[] c = new GeoColumn[n * n];
        int hit = 0, broken = 0, plans = 0, order = 0, near = 0, bare = 0, pools = 0, open = 0;
        double worst = 0;
        for (int j = 0; j < n; j++) for (int i = 0; i < n; i++) {
            int k = j * n + i, x = x0 + i, z = z0 + j;
            c[k] = a.column(x, z);
            LandformColumn f = c[k].landform();
            if (!c[k].terrain().equals(plain.column(x, z).terrain())) broken++;
            if (!Objects.equals(WaterPlan.of(a, x, z), WaterPlan.of(plain, x, z))) plans++;
            if (f == null) continue;
            hit++;
            double ground = c[k].terrain().terrainY();
            if (c[k].terrain().kind() != TerrainColumn.Kind.LAND || f.exact() < ground || f.envelope() < f.exact()
                    || f.envelope() > 600) broken++;
            rock[k] = f.exact() > ground + 1;
        }
        for (int k = n * n - 1; k >= 0; k--) if (!c[k].equals(b.column(x0 + k % n, z0 + k / n))) order++;

        for (int j = 4; j < n - 4; j++) for (int i = 4; i < n - 4; i++) {
            int k = j * n + i;
            LandformColumn f = c[k].landform();
            if (f != null && !Double.isNaN(f.water())) {
                // every side is as high as the water, or a pool with the same water
                pools++;
                int w = (int) Math.floor(f.water());
                for (int o : new int[]{-1, 1, -n, n}) {
                    LandformColumn g = c[k + o].landform();
                    boolean shut = g != null && (Double.isNaN(g.water()) ? (int) Math.floor(g.exact()) >= w : (int) Math.floor(g.water()) == w);
                    if (!shut) { open++; break; }
                }
            }
            if (!rock[k]) continue;
            for (int d = 1; d <= 4; d++)
                for (int o : new int[]{-d, d, -d * n, d * n}) {
                    TerrainColumn.Kind kk = c[k + o].terrain().kind();
                    // a basalt coast stands at the sea on purpose; rivers and lakes must still be left alone
                    boolean counts = ID.equals("basalt_coast") ? kk == TerrainColumn.Kind.RIVER || kk == TerrainColumn.Kind.LAKE : kk != TerrainColumn.Kind.LAND;
                    if (counts) { near++; d = 5; break; }
                }
            double miss = c[k].landform().exact() - interpolated(a, x0 + i, z0 + j);
            if (miss > 1) bare++;
            worst = Math.max(worst, miss);
        }
        double ms = slowest(a.seed(), s);
        System.out.printf(Locale.ROOT, "9. " + ID + " (%.0f, %.0f): %d columns, order %d differ, broken %d, water plans changed %d, "
                        + "rock within 4 blocks of water %d, not covered by the envelope %d (worst %.1f), pools %d open %d, slowest 8x8 chunks %.2f ms/chunk%n",
                s.x(), s.z(), hit, order, broken, plans, near, bare, worst, pools, open, ms);
        // a few columns at the foot of a wall may lack up to 4 blocks
        return hit == 0 || order > 0 || broken > 0 || plans > 0 || near > 0 || bare > 20 || worst > 4 || open > 0 || ms > BUDGET_MS ? 1 : 0;
    }

    /** Ground that Minecraft builds from the envelope: sampled every 4 blocks, interpolated between. */
    private static double interpolated(GeoWorld w, int x, int z) {
        int ax = Math.floorDiv(x, 4) * 4, az = Math.floorDiv(z, 4) * 4;
        double fx = (x - ax) / 4.0, fz = (z - az) / 4.0;
        double p = w.column(ax, az).terrainY(), q = w.column(ax + 4, az).terrainY();
        double u = w.column(ax, az + 4).terrainY(), v = w.column(ax + 4, az + 4).terrainY();
        return (p * (1 - fx) + q * fx) * (1 - fz) + (u * (1 - fx) + v * fx) * fz;
    }

    private static double slowest(long seed, Site s) {
        GeoWorld w = world(seed, Frequency.NORMAL);
        int x0 = (int) s.x() - 512, z0 = (int) s.z() - 512;
        // one untimed pass first: the drainage tiles of the area are built on first use (timed by check 2),
        // which can make a single group several times slower without saying anything about the landform
        for (int cz = 0; cz < 64; cz++) for (int cx = 0; cx < 64; cx++) McSimTest.chunk(w, x0 + cx * 16, z0 + cz * 16);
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
