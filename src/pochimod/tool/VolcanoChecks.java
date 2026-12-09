package pochimod.tool;

import pochimod.geo.config.Frequency;
import pochimod.geo.landform.Landforms;
import pochimod.geo.shape.Stratovolcano;
import pochimod.geo.world.GeoColumn;
import pochimod.geo.world.GeoWorld;
import pochimod.geo.world.WaterPlan;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 * Check 10 of McSimTest, around the three volcanoes nearest to the origin: two worlds asked in opposite
 * orders agree (rivers included), the ground stays inside the world, water plans are well formed, and
 * columns far from every volcano are exactly those of a world without them.
 */
final class VolcanoChecks {
    private VolcanoChecks() {}

    private static GeoWorld world(long seed, Frequency f) {
        var c = VolcanoView.config(f);
        return new GeoWorld(seed, c, Landforms.shapes(c, c.geo().withSeed(seed)), List.of());
    }

    static int run(long seed) {
        VolcanoView.calderas = false;
        int fails = run(seed, "volcano");
        VolcanoView.calderas = true;
        fails += run(seed, "caldera");
        VolcanoView.calderas = false;
        return fails;
    }

    private static int run(long seed, String what) {
        GeoWorld a = world(seed, Frequency.NORMAL), b = world(seed, Frequency.NORMAL), plain = world(seed, Frequency.NONE);
        int range = VolcanoView.calderas ? 60000 : 24000;                  // calderas are few
        List<Stratovolcano.Cone> cones = new ArrayList<>(VolcanoView.module(seed).cones(-range, -range, range, range));
        if (VolcanoView.calderas) cones.removeIf(c -> c.caldera() == null);
        cones.sort(Comparator.comparingDouble(c -> Math.hypot(c.x(), c.z())));
        if (cones.size() > 3) cones = cones.subList(0, 3);
        int fails = cones.isEmpty() ? 1 : 0;
        for (Stratovolcano.Cone c : cones) {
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
            // far from all volcanoes: nothing changed (rivers may differ downstream, so compare the ground before rivers)
            int far = 0, changed = 0;
            for (int i = 0; i < 4000; i++) {
                double x = c.x() + (r.nextDouble() - 0.5) * 20000, z = c.z() + (r.nextDouble() - 0.5) * 20000;
                if (a.landforms() == null) break;
                if (nearAny(VolcanoView.module(seed), x, z)) continue;
                far++;
                if (a.network().geo().sample(x, z).y() != plain.network().geo().sample(x, z).y()) changed++;
            }
            // a closed caldera whose floor is above the sea holds a lake
            String lake = "";
            boolean dry = false;
            Stratovolcano.Caldera k = c.caldera();
            if (k != null) {
                int wet = 0, all = 0;
                for (int z = -(int) k.radius(); z <= k.radius(); z += 4)
                    for (int x = -(int) k.radius(); x <= k.radius(); x += 4) {
                        if (Math.hypot(x, z) > k.radius() * 0.5 || Math.hypot(c.x() + x - k.cx(), c.z() + z - k.cz()) < k.cRadius()) continue;
                        all++;
                        if (a.column((int) c.x() + x, (int) c.z() + z).terrain().kind() != pochimod.geo.river.TerrainColumn.Kind.LAND) wet++;
                    }
                boolean closed = Double.isNaN(k.notch());
                lake = String.format(Locale.ROOT, "; %s rim, water on %.0f %% of the floor", closed ? "closed" : "open", 100.0 * wet / Math.max(1, all));
                dry = closed && wet < all / 2;
            }
            System.out.printf(Locale.ROOT, "10. %s (%.0f, %.0f): %d columns, order %d differ, out of the world %d, bad water plans %d; far from volcanoes %d changed of %d%s%n",
                    what, c.x(), c.z(), n, diff, out, plans, changed, far, lake);
            if (diff > 0 || out > 0 || plans > 0 || changed > 0 || dry) fails++;
        }
        return fails;
    }

    private static boolean nearAny(Stratovolcano v, double x, double z) {
        for (Stratovolcano.Cone c : v.cones(x - 3000, z - 3000, x + 3000, z + 3000))
            if (Math.hypot(x - c.x(), z - c.z()) < c.radius() * 1.1 + 20) return true;
        return false;
    }
}
