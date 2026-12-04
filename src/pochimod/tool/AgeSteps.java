package pochimod.tool;

import pochimod.geo.GeoSample;
import pochimod.geo.HeightSource;
import pochimod.geo.config.GeoConfig;
import pochimod.geo.world.GeoWorld;

import java.util.Locale;

/**
 * Steps in the ocean floor at plate edges (docs/landforms/plate_age.md).
 *
 * Usage: java -cp out/classes pochimod.tool.AgeSteps <seed>
 * Walks a 40000 square in steps of 8 blocks and, where two neighbours lie on different oceanic plates
 * and both deeper than 50 below the sea, prints how far apart their floors are (the largest and the
 * share over 8 blocks), and the same for the age itself.
 */
public final class AgeSteps {
    public static void main(String[] a) {
        long seed = Long.parseLong(a[0]);
        HeightSource h = GeoWorld.of(seed, GeoConfig.defaults()).network().geo();
        double sea = GeoConfig.defaults().geo().seaLevel();
        int pairs = 0, big = 0;
        double worst = 0, worstAge = 0, wx = 0, wz = 0;
        for (int z = -20000; z < 20000; z += 8) {
            GeoSample prev = null;
            for (int x = -20000; x < 20000; x += 8) {
                GeoSample s = h.sample(x, z);
                if (prev != null && prev.plateId() != s.plateId() && !prev.continental() && !s.continental()
                        && prev.y() < sea - 50 && s.y() < sea - 50) {
                    pairs++;
                    double d = Math.abs(s.y() - prev.y());
                    if (d > 8) big++;
                    if (d > worst) { worst = d; wx = x; wz = z; }
                    worstAge = Math.max(worstAge, Math.abs(s.age() - prev.age()));
                }
                prev = s;
            }
        }
        System.out.printf(Locale.ROOT, "seed %d: %d plate-edge pairs 8 apart in deep sea; floor step largest %.1f at (%.0f, %.0f), "
                + "over 8 blocks %.1f%%; age step largest %.2f%n", seed, pairs, worst, wx, wz, 100.0 * big / Math.max(1, pairs), worstAge);
    }
}
