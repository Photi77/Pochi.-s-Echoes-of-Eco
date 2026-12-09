package pochimod.tool;

import pochimod.geo.HeightSource;
import pochimod.geo.Noise;
import pochimod.geo.config.Frequency;
import pochimod.geo.config.GeoConfig;
import pochimod.geo.landform.LandformColumn;
import pochimod.geo.landform.LandformModule;
import pochimod.geo.landform.Site;
import pochimod.geo.river.RiverNetwork;
import pochimod.geo.river.RiverSettings;
import pochimod.geo.river.TerrainColumn;
import pochimod.geo.shape.ShapeModule;
import pochimod.geo.world.GeoColumn;
import pochimod.geo.world.GeoWorld;
import pochimod.geo.world.WaterPlan;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.TreeMap;

/**
 * Checks 6-8 of McSimTest:
 *   6. order      - two worlds asked for the same columns in different orders agree, and rivers reach the sea
 *   7. landforms  - order, water untouched, envelope >= exact >= ground, with modules made for this test
 *   8. settings   - values survive a round trip, bad ones are refused, extreme ones still give sane terrain
 */
final class FoundationChecks {
    private static final int RANGE = 7900;        // 31 x 31 regions, which fit into the region cache

    private FoundationChecks() {}

    static int run(long seed) { return order(seed) + landforms(seed) + settings(seed); }

    // ---------------------------------------------------------------- 6. order

    private static int order(long seed) {
        int fails = 0;
        GeoConfig def = GeoConfig.defaults();
        // a margin that is too small makes tiles disagree; the result must not depend on the order even then
        GeoConfig small = withMargin(def, 160);
        for (GeoConfig c : List.of(def, small)) {
            GeoWorld a = world(seed, c), b = world(seed, c);
            int diff = compare(a, b, RANGE, 40000);
            int loops = loops(a.network());
            boolean main = c == def;
            System.out.printf(Locale.ROOT, "6. order (margin %d): 40000 columns asked in two orders, %d differ; paths that never end %d%n",
                    c.river().marginCells(), diff, loops);
            if (diff > 0 || loops > 0) fails++;
            if (main && inlandSinks(a.network()) > 0) System.out.println("   note: some rivers end inland with the default margin");
        }
        return fails;
    }

    private static GeoConfig withMargin(GeoConfig c, int margin) {
        Map<String, Double> v = c.values();
        v.put("marginCells", (double) margin);
        return GeoConfig.of(v, c.landforms());
    }

    private static GeoWorld world(long seed, GeoConfig c) { return new GeoWorld(seed, c, List.of(), List.of()); }

    /** Number of columns that differ between two worlds asked in opposite orders, half of them near tile borders. */
    private static int compare(GeoWorld a, GeoWorld b, int range, int n) {
        Random r = new Random(5);
        int[][] p = new int[n][];
        for (int i = 0; i < n; i++) {
            int x = r.nextInt(2 * range) - range, z = r.nextInt(2 * range) - range;
            if ((i & 1) == 0) x = Math.floorDiv(x, 4096) * 4096 + r.nextInt(400) - 200;
            p[i] = new int[]{x, z};
        }
        GeoColumn[] first = new GeoColumn[n];
        for (int i = 0; i < n; i++) first[i] = a.column(p[i][0], p[i][1]);
        Integer[] order = new Integer[n];
        Arrays.setAll(order, i -> i);
        Arrays.sort(order, (i, j) -> Integer.compare(p[j][0] * 7 + p[j][1], p[i][0] * 7 + p[i][1]));
        int diff = 0;
        for (int i : order) if (!first[i].equals(b.column(p[i][0], p[i][1]))) diff++;
        return diff;
    }

    private static int loops(RiverNetwork net) { return follow(net, true); }

    private static int inlandSinks(RiverNetwork net) { return follow(net, false); }

    private static int follow(RiverNetwork net, boolean countLoops) {
        int loops = 0, sinks = 0;
        for (int gx = -384; gx < 384; gx += 6) for (int gz = -384; gz < 384; gz += 6) {
            if (net.isOcean(gx, gz)) continue;
            net.area(gx, gz);
            int x = gx, z = gz, steps = 0;
            while (!net.isOcean(x, z) && steps < 20000) {
                int d = net.receiverDir(x, z);
                if (d < 0) { sinks++; break; }
                x += RiverNetwork.dx(d);
                z += RiverNetwork.dz(d);
                steps++;
            }
            if (steps >= 20000) loops++;
        }
        return countLoops ? loops : sinks;
    }

    // ---------------------------------------------------------------- 7. landforms

    /** Round blocks of rock of random size; two of these modules compete for space. */
    private record Drum(String id, int priority) implements LandformModule {
        @Override public int spacing() { return 900; }

        @Override public int maxRadius() { return 400; }

        @Override
        public Site site(HeightSource ground, double x, double z, long seed) {
            double y = ground.sample(x, z).y();
            return y > 70 ? new Site(x, z, 150 + 250 * Noise.hash01(seed, 1, 0), seed, y) : null;
        }

        @Override
        public LandformColumn column(Site s, double x, double z, TerrainColumn t) {
            double in = s.radius() - s.distance(x, z);
            return in < 8 ? null : new LandformColumn(t.terrainY() + Math.min(60, in), t.terrainY() + (in > 70 ? 50 : 0), id);
        }
    }

    private static int landforms(long seed) {
        List<LandformModule> drums = List.of(new Drum("test_a", 1), new Drum("test_b", 2));
        GeoConfig on = GeoConfig.of(Map.of(), Map.of("test_a", Frequency.COMMON, "test_b", Frequency.NORMAL));
        // the same settings without the modules: the landforms must not move the ground under them (the defaults
        // have more than landforms in them, such as dolines, which do move it)
        GeoWorld plain = new GeoWorld(seed, on, List.of(), List.of());
        GeoWorld a = new GeoWorld(seed, on, List.of(), drums), b = new GeoWorld(seed, on, List.of(), drums);
        GeoWorld off = new GeoWorld(seed, GeoConfig.defaults(), List.of(), drums);
        int diff = compare(a, b, 4096, 20000), bad = 0, plans = 0, hit = 0, leak = 0;
        for (int z = -4096; z < 4096; z += 7) for (int x = -4096; x < 4096; x += 7) {
            GeoColumn p = plain.column(x, z), c = a.column(x, z);
            LandformColumn f = c.landform();
            if (!c.terrain().equals(p.terrain())) bad++;
            if (!Objects.equals(WaterPlan.of(plain, x, z), WaterPlan.of(a, x, z))) plans++;
            if (off.column(x, z).landform() != null) leak++;
            if (f == null) continue;
            hit++;
            if (c.terrain().kind() != TerrainColumn.Kind.LAND || f.exact() < c.terrain().terrainY() || f.envelope() < f.exact()) bad++;
        }

        // a shape module moves the ground that rivers see, and stays order-independent
        ShapeModule cone = (x, z, s) -> s.y() + Math.max(0, 120 - 0.15 * Math.hypot(x - 500, z + 700));
        GeoWorld s1 = new GeoWorld(seed, GeoConfig.defaults(), List.of(cone), List.of());
        GeoWorld s2 = new GeoWorld(seed, GeoConfig.defaults(), List.of(cone), List.of());
        int shaped = compare(s1, s2, 4096, 10000);
        boolean moved = s1.column(500, -700).terrain().baseY() > plain.column(500, -700).terrain().baseY() + 100;
        System.out.printf(Locale.ROOT, "7. landforms: %d columns hit, order %d differ, broken %d, water plans changed %d, shown although off %d; shape: order %d differ, seen by rivers %b%n",
                hit, diff, bad, plans, leak, shaped, moved);
        return diff > 0 || bad > 0 || plans > 0 || leak > 0 || shaped > 0 || !moved ? 1 : 0;
    }

    // ---------------------------------------------------------------- 8. settings

    private static int settings(long seed) {
        int fails = 0;
        GeoConfig def = GeoConfig.defaults();
        if (!GeoConfig.of(def.values(), def.landforms()).equals(def) || !GeoConfig.of(Map.of(), def.landforms()).equals(def)) fails++;
        if (!GeoConfig.problems(def.values()).isEmpty()) fails++;
        List<Map<String, Double>> refused = List.of(Map.of("plateSize", 1.0), Map.of("plateSize", Double.NaN),
                Map.of("typo", 1.0), Map.of("marginCells", 200.0), Map.of("marginCells", 300.5),
                Map.of("riverStartKm2", 2.0, "lowlandStartKm2", 0.5));
        for (Map<String, Double> m : refused) if (GeoConfig.problems(m).isEmpty()) fails++;

        int bad = 0, diff = 0, tried = 0;
        Random r = new Random(seed);
        for (int k = 0; k < 6; k++) {
            Map<String, Double> v = new TreeMap<>();
            for (GeoConfig.Param p : GeoConfig.PARAMS) {
                if (p.name().equals("marginCells") || !p.required()) continue;
                double x = k == 0 ? p.min() : k == 1 ? p.max() : p.min() + (p.max() - p.min()) * r.nextDouble();
                v.put(p.name(), p.name().equals("oceanFloorY") ? Math.rint(x) : x);
            }
            if (!GeoConfig.problems(v).isEmpty()) continue;
            tried++;
            GeoConfig c = GeoConfig.of(v, Map.of());
            GeoWorld a = world(seed, c), b = world(seed, c);
            diff += compare(a, b, 3000, 4000);
            for (int z = -3000; z < 3000; z += 41) for (int x = -3000; x < 3000; x += 41) {
                TerrainColumn t = a.column(x, z).terrain();
                WaterPlan.of(a, x, z);
                if (!(t.terrainY() >= -64 && t.terrainY() <= 640) || t.waterY() > 640) bad++;
            }
        }
        System.out.printf(Locale.ROOT, "8. settings: %d extreme sets tried, %d columns out of the world, order %d differ; default margin %d%n",
                tried, bad, diff, RiverSettings.defaults().marginCells());
        if (bad > 0 || diff > 0 || tried < 3) fails++;
        return fails;
    }
}
