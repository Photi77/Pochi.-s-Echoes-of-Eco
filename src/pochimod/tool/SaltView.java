package pochimod.tool;

import pochimod.geo.config.GeoConfig;
import pochimod.geo.river.TerrainColumn;
import pochimod.geo.world.GeoColumn;
import pochimod.geo.world.GeoWorld;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

/**
 * Views of a salt flat (docs/landforms/climate.md) and a few numbers.
 *
 * Usage: java -cp out/classes pochimod.tool.SaltView <seed> <x> <z> <size> <out>
 * Writes oblique.png and low.png (from the shore, a few blocks up) around (x, z), and prints how many
 * salt columns there are, how many levels the salt lies at, and water beside the salt that stands
 * higher than the flat (which would spill onto it).
 */
public final class SaltView {
    public static void main(String[] a) throws Exception {
        long seed = Long.parseLong(a[0]);
        int cx = Integer.parseInt(a[1]), cz = Integer.parseInt(a[2]), n = Integer.parseInt(a[3]);
        String out = a[4];
        new File(out).mkdirs();
        GeoWorld w = GeoWorld.of(seed, GeoConfig.defaults());
        int x0 = cx - n / 2, z0 = cz - n / 2;
        int salt = 0, spill = 0;
        Map<Integer, Integer> levels = new HashMap<>();
        double sx = 0, sz = 0;
        for (int j = 0; j < n; j++)
            for (int i = 0; i < n; i++) {
                GeoColumn c = w.column(x0 + i, z0 + j);
                TerrainColumn t = c.terrain();
                if (!t.salt()) continue;
                salt++; sx += x0 + i; sz += z0 + j;
                int y = (int) Math.floor(t.terrainY());
                levels.merge(y, 1, Integer::sum);
                for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                    TerrainColumn u = w.column(x0 + i + d[0], z0 + j + d[1]).terrain();
                    if (u.kind() != TerrainColumn.Kind.LAND && Math.floor(u.waterY()) > y) { spill++; break; }
                }
            }
        System.out.printf("salt columns %d, at %d levels %s, beside higher water %d%n", salt, levels.size(), levels, spill);
        if (salt == 0) return;
        int mx = (int) (sx / salt) - x0, mz = (int) (sz / salt) - z0;
        LandformViewer v = new LandformViewer(w, x0, z0, n, false);
        double g = v.top(mx, mz);
        v.view(out, "oblique.png", 1400, 900, mx - n * 0.45, g + n * 0.35, mz + n * 0.55, mx, g, mz, 50);
        // from just above the salt, looking across it; and a close look at the crust
        v.view(out, "low.png", 1400, 900, mx, g + 6, mz, mx + n * 0.3, g + 2, mz - n * 0.3, 70);
        v.view(out, "near.png", 1400, 900, mx, g + 14, mz, mx + 30, g, mz - 30, 70);
        System.out.println("centre of the salt " + (x0 + mx) + ", " + (z0 + mz) + " at Y " + g);
    }
}
