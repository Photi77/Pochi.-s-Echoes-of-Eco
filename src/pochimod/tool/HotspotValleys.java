package pochimod.tool;

import pochimod.geo.HeightSource;
import pochimod.geo.config.GeoConfig;
import pochimod.geo.landform.Landforms;
import pochimod.geo.shape.Hotspot;
import pochimod.geo.shape.ShapeModule;
import pochimod.geo.world.GeoWorld;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Valleys of the old hotspot islands (docs/landforms/hotspot.md).
 *
 * Usage: java -cp out/classes pochimod.tool.HotspotValleys <seed> <pick>
 * For each island of the pick-th nearest chain: its height above the sea, the deepest valley (how much
 * lower the ground is than without valleys), the share of its land cut more than 5 blocks, and closed
 * hollows (land points lower than all 8 neighbours 16 blocks away, which would hold a lake).
 */
public final class HotspotValleys {
    public static void main(String[] a) {
        long seed = Long.parseLong(a[0]);
        int pick = Integer.parseInt(a[1]);
        GeoConfig with = GeoConfig.defaults();
        Map<String, Double> p = new HashMap<>();
        p.put("hotspot.valleys", 0.0);
        GeoConfig without = GeoConfig.of(p, with.landforms());
        HeightSource hw = GeoWorld.of(seed, with).network().geo(), hp = GeoWorld.of(seed, without).network().geo();
        Hotspot hs = null;
        for (ShapeModule m : Landforms.shapes(with, with.geo().withSeed(seed))) if (m instanceof Hotspot h) hs = h;
        java.util.List<List<Hotspot.Island>> chains = new java.util.ArrayList<>();
        for (long cz = -3; cz <= 2; cz++) for (long cx = -3; cx <= 2; cx++) if (!hs.chain(cx, cz).isEmpty()) chains.add(hs.chain(cx, cz));
        chains.sort((u, v) -> Double.compare(Math.hypot(u.get(0).x(), u.get(0).z()), Math.hypot(v.get(0).x(), v.get(0).z())));
        double sea = with.geo().seaLevel();
        for (Hotspot.Island i : chains.get(pick)) {
            if (i.top() < sea + 8) continue;
            double deepest = 0;
            int land = 0, cut = 0, pits = 0, pits0 = 0;
            for (double z = i.z() - i.radius(); z <= i.z() + i.radius(); z += 16)
                for (double x = i.x() - i.radius(); x <= i.x() + i.radius(); x += 16) {
                    double y = hw.sample(x, z).y();
                    if (y <= sea + 1) continue;
                    land++;
                    double d = hp.sample(x, z).y() - y;
                    deepest = Math.max(deepest, d);
                    if (d > 5) cut++;
                    boolean pit = true;
                    for (int dz = -1; dz <= 1 && pit; dz++) for (int dx = -1; dx <= 1 && pit; dx++)
                        if ((dx != 0 || dz != 0) && hw.sample(x + 16 * dx, z + 16 * dz).y() <= y) pit = false;
                    if (pit) pits++;
                    double y0 = hp.sample(x, z).y();
                    boolean pit0 = true;
                    for (int dz = -1; dz <= 1 && pit0; dz++) for (int dx = -1; dx <= 1 && pit0; dx++)
                        if ((dx != 0 || dz != 0) && hp.sample(x + 16 * dx, z + 16 * dz).y() <= y0) pit0 = false;
                    if (pit0) pits0++;
                }
            System.out.printf(Locale.ROOT, "  age %d: %.0f above the sea, deepest valley %.0f, land cut > 5: %.0f%%, closed hollows %d (without valleys %d)%n",
                    i.age(), i.top() - sea, deepest, 100.0 * cut / Math.max(1, land), pits, pits0);
        }
    }
}
