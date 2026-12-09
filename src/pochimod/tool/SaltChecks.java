package pochimod.tool;

import pochimod.geo.config.Frequency;
import pochimod.geo.config.GeoConfig;
import pochimod.geo.river.RiverNetwork;
import pochimod.geo.river.TerrainColumn;
import pochimod.geo.world.GeoColumn;
import pochimod.geo.world.GeoWorld;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Check 11 of McSimTest, on the three largest salt flats within 16000 blocks of the origin
 * (docs/landforms/climate.md): the order of requests does not matter, each flat lies at one level,
 * no water beside it stands higher than it, no landform stands on it, and it lies where the world
 * without salt flats has a lake.
 */
final class SaltChecks {
    private static final int RANGE = 16000, BOX = 700;

    private SaltChecks() {}

    static int run(long seed) {
        GeoWorld a = world(seed, Frequency.NORMAL), b = world(seed, Frequency.NORMAL), plain = world(seed, Frequency.NONE);
        RiverNetwork net = a.network();
        int C = GeoConfig.defaults().river().cellSize();
        double bar = GeoConfig.defaults().climate().saltAridity();
        // lakes by outlet: cells and the sum of their positions
        Map<Long, long[]> lakes = new HashMap<>();
        for (int gz = -RANGE / C; gz < RANGE / C; gz++)
            for (int gx = -RANGE / C; gx < RANGE / C; gx++) {
                if (net.isOcean(gx, gz) || Double.isNaN(net.lakeLevel(gx, gz))) continue;
                int[] o = net.lakeOutlet(gx, gz);
                long[] l = lakes.computeIfAbsent(((long) o[0] << 32) ^ (o[1] & 0xffffffffL), k -> new long[]{0, 0, 0, o[0], o[1]});
                l[0]++; l[1] += gx; l[2] += gz;
            }
        List<long[]> dry = new ArrayList<>();
        for (long[] l : lakes.values())
            if (a.climate().aridity((l[3] + 0.5) * C, (l[4] + 0.5) * C) > bar) dry.add(l);
        dry.sort((p, q) -> Long.compare(q[0], p[0]));
        int fails = dry.isEmpty() ? 1 : 0;
        if (dry.isEmpty()) System.out.println("11. salt flats: none within " + RANGE + " blocks");
        for (long[] l : dry.subList(0, Math.min(3, dry.size()))) {
            int cx = (int) ((l[1] / (double) l[0] + 0.5) * C), cz = (int) ((l[2] / (double) l[0] + 0.5) * C);
            fails += flat(a, b, plain, cx, cz, (int) l[0]);
        }
        return fails;
    }

    private static GeoWorld world(long seed, Frequency f) {
        Map<String, Frequency> m = new HashMap<>(GeoConfig.defaults().landforms());
        m.put(GeoWorld.SALT_FLAT, f);
        GeoConfig c = GeoConfig.of(Map.of(), m);
        return new GeoWorld(seed, c, pochimod.geo.landform.Landforms.shapes(c, c.geo().withSeed(seed)),
                pochimod.geo.landform.Landforms.modules(c));
    }

    private static int flat(GeoWorld a, GeoWorld b, GeoWorld plain, int cx, int cz, int cells) {
        int x0 = cx - BOX / 2, z0 = cz - BOX / 2;
        int salt = 0, spill = 0, landform = 0, notLake = 0, order = 0;
        Set<Integer> levels = new HashSet<>();
        GeoColumn[] col = new GeoColumn[BOX * BOX];
        for (int j = 0; j < BOX; j++)
            for (int i = 0; i < BOX; i++) col[j * BOX + i] = a.column(x0 + i, z0 + j);
        for (int k = BOX * BOX - 1; k >= 0; k--) if (!col[k].equals(b.column(x0 + k % BOX, z0 + k / BOX))) order++;
        for (int j = 1; j < BOX - 1; j++)
            for (int i = 1; i < BOX - 1; i++) {
                GeoColumn c = col[j * BOX + i];
                TerrainColumn t = c.terrain();
                if (!t.salt()) continue;
                salt++;
                int y = (int) Math.floor(t.terrainY());
                levels.add(y);
                if (c.landform() != null) landform++;
                if (plain.column(x0 + i, z0 + j).terrain().kind() != TerrainColumn.Kind.LAKE) notLake++;
                for (int o : new int[]{-1, 1, -BOX, BOX}) {
                    TerrainColumn u = col[j * BOX + i + o].terrain();
                    if (u.kind() != TerrainColumn.Kind.LAND && Math.floor(u.waterY()) > y) { spill++; break; }
                }
            }
        System.out.printf(Locale.ROOT, "11. salt flat (%d, %d, %d cells): %d salt columns, levels %d, order %d differ, "
                        + "beside higher water %d, under a landform %d, not a lake without salt flats %d%n",
                cx, cz, cells, salt, levels.size(), order, spill, landform, notLake);
        return salt == 0 || levels.size() > 1 || order > 0 || spill > 0 || landform > 0 || notLake > 0 ? 1 : 0;
    }
}
