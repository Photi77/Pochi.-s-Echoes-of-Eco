package pochimod.tool;

import pochimod.geo.config.GeoConfig;
import pochimod.geo.config.GeoPresets;
import pochimod.geo.river.RiverField;
import pochimod.geo.river.TerrainColumn;
import pochimod.geo.world.GeoColumn;
import pochimod.geo.world.GeoWorld;
import pochimod.geo.world.WaterPlan;

import java.util.Locale;

/**
 * Checks the Minecraft-facing layer without Minecraft:
 *   1. region seams   - a column must not depend on which 512-block region cache computed it
 *   2. chunk timing   - cold (first chunk of a new area) and warm cost of 256 columns + water plans
 *   3. water plans    - how many columns get water, cascade marks, worst fill depth
 *   4. biome values   - continentalness / erosion / weirdness ranges on land, sea and rivers
 *   5. channel depth  - rivers are as deep as their width says
 *   6-8. see FoundationChecks
 *   9. see WulingyuanChecks
 *  10. see VolcanoChecks
 *  11. see SaltChecks
 *  12. see CaveChecks
 *  13. see HotspotChecks
 *  14. see TrenchChecks
 *  15. the defaults of a new world pass the checks made when it is opened again
 *  16. see FaultChecks
 *  17. see AgeChecks
 *  18. see CratonChecks
 *  19. see ReefChecks
 *  20. see YellowstoneChecks
 *
 * Usage: java -cp build pochimod.tool.McSimTest [seed [preset]]
 *   preset: an index in GeoPresets.PRESETS (docs/BUGS.md L-15). Checks 1-5 run on that preset's world and
 *   15 checks its values; the landform checks (6-20) build their own worlds from the defaults and are skipped.
 */
public final class McSimTest {
    private static final int WIDEST = 64;
    public static void main(String[] args) {
        long seed = args.length > 0 ? Long.parseLong(args[0]) : 19980907L;
        int preset = args.length > 1 ? Integer.parseInt(args[1]) : -1;
        GeoConfig config = preset < 0 ? GeoConfig.defaults()
                : GeoConfig.of(GeoPresets.values(GeoPresets.PRESETS.get(preset)), GeoConfig.defaults().landforms());
        if (preset >= 0) System.out.println("preset " + preset + " " + GeoPresets.PRESETS.get(preset).name() + ": " + GeoPresets.values(GeoPresets.PRESETS.get(preset)));
        GeoWorld w = GeoWorld.of(seed, config);
        int fails = 0;

        // ---------------------------------------------------------------- 1. region seams
        long t0 = System.nanoTime();
        int checked = 0, mismatch = 0;
        double maxDiff = 0;
        int R = GeoWorld.REGION;
        for (int rx = -2; rx <= 1; rx++) {
            int bx = rx * R + R;                                   // a region border along x
            RiverField big = new RiverField(w.network(), bx - 64, -2048, bx + 64, 2048);
            for (int z = -2048; z < 2048; z += 3) {
                for (int x = bx - 3; x <= bx + 2; x++) {
                    GeoColumn c = w.column(x, z);
                    TerrainColumn ref = big.column(x + 0.5, z + 0.5, c.terrain().baseY());
                    double d = Math.abs(ref.terrainY() - c.terrain().terrainY());   // the river step only: landforms come later
                    boolean same = d < 1e-9 && ref.kind() == c.terrain().kind()
                            && (Double.isNaN(ref.waterY()) == Double.isNaN(c.terrain().waterY()))
                            && (Double.isNaN(ref.waterY()) || Math.abs(ref.waterY() - c.terrain().waterY()) < 1e-9);
                    if (!same) mismatch++;
                    maxDiff = Math.max(maxDiff, d);
                    checked++;
                }
            }
        }
        System.out.printf(Locale.ROOT, "1. region seams: %d columns along 4 borders, %d differ (max terrain diff %.4f)  [%.1f s]%n",
                checked, mismatch, maxDiff, (System.nanoTime() - t0) / 1e9);
        if (mismatch > 0) fails++;

        // ---------------------------------------------------------------- 2. chunk timing
        int cold0 = 40, n = 0;
        long tc = System.nanoTime();
        chunk(w, 3000 + 1000, 3000 + 1000);                       // far from part 1 -> new tiles & regions
        double coldMs = (System.nanoTime() - tc) / 1e6;
        long tw = System.nanoTime();
        for (int cz = 0; cz < 16; cz++) for (int cx = 0; cx < 16; cx++) { chunk(w, (cold0 + cx) * 16 * 4, (cold0 + cz) * 16 * 4); n++; }
        double first = (System.nanoTime() - tw) / 1e6;
        long tw2 = System.nanoTime();
        for (int cz = 0; cz < 16; cz++) for (int cx = 0; cx < 16; cx++) chunkFresh(w, 4000 + cx * 16, 4000 + cz * 16);
        double warm = (System.nanoTime() - tw2) / 1e6;
        System.out.printf(Locale.ROOT, "2. timing: first chunk in a new area %.0f ms (builds drainage tiles); 256 scattered chunks %.0f ms; 256 adjacent chunks %.1f ms (%.2f ms/chunk)%n",
                coldMs, first, warm, warm / 256);

        // ---------------------------------------------------------------- 3. water plans
        int water = 0, river = 0, lake = 0, flows = 0, deepest = 0, cols = 0, clearable = 0;
        for (int z = -4096; z < 4096; z += 2) for (int x = -4096; x < 4096; x += 2) {
            cols++;
            WaterPlan p = WaterPlan.of(w, x, z);
            if (p == null || !p.hasWater()) continue;
            water++;
            TerrainColumn.Kind k = w.column(x, z).terrain().kind();
            if (k == TerrainColumn.Kind.OCEAN) { water--; continue; }
            if (k == TerrainColumn.Kind.RIVER) river++; else lake++;
            if (p.flow()) flows++;
            deepest = Math.max(deepest, p.fillTo() - p.fillFrom() + 1);
            if (p.clearTo() > p.fillTo()) clearable++;
            if (p.fillFrom() > p.fillTo()) fails++;
        }
        System.out.printf(Locale.ROOT, "3. water: %.2f %% of columns get river/lake water (river %d, lake %d), cascade marks %d, deepest fill %d blocks%n",
                100.0 * water / cols, river, lake, flows, deepest);

        // ---------------------------------------------------------------- 4. biome values
        double[] cMin = {9, 9, 9}, cMax = {-9, -9, -9};   // ocean, land, river
        int riverNotValley = 0, landBelowCoast = 0, oceanAboveCoast = 0, land = 0, ocean = 0;
        for (int z = -8192; z < 8192; z += 16) for (int x = -8192; x < 8192; x += 16) {
            GeoColumn c = w.column(x, z);
            int k = switch (c.terrain().kind()) { case OCEAN -> 0; case RIVER -> 2; default -> 1; };
            cMin[k] = Math.min(cMin[k], c.continents());
            cMax[k] = Math.max(cMax[k], c.continents());
            if (k == 0) { ocean++; if (c.continents() > -0.19) oceanAboveCoast++; }
            if (k == 1) { land++; if (c.continents() < -0.19) landBelowCoast++; }
            if (k == 2 && Math.abs(c.ridges()) > 0.05) riverNotValley++;
        }
        System.out.printf(Locale.ROOT, "4. continentalness: ocean %.2f..%.2f, land %.2f..%.2f, river %.2f..%.2f; land classed as sea %d / %d, sea classed as land %d / %d, river not valley %d%n",
                cMin[0], cMax[0], cMin[1], cMax[1], cMin[2], cMax[2], landBelowCoast, land, oceanAboveCoast, ocean, riverNotValley);
        if (landBelowCoast > 0 || oceanAboveCoast > 0 || riverNotValley > 0) fails++;

        // ---------------------------------------------------------------- 5. channel depth
        // A river must actually be as deep as its width says (depth = width / widthDepthRatio).
        // Regression check for the meander fold bug: too strong a warp flattened channels to ~0.5 block.
        double[] maxDepth = new double[WIDEST + 1];
        int[] seen = new int[WIDEST + 1];
        for (int z = -6144; z < 6144; z += 1) for (int x = -6144; x < 6144; x += 7) {
            TerrainColumn t = w.column(x, z).terrain();
            if (t.kind() != TerrainColumn.Kind.RIVER) continue;
            int wd = (int) Math.round(t.width());
            maxDepth[wd] = Math.max(maxDepth[wd], t.waterY() - t.terrainY());
            seen[wd]++;
        }
        int badDepth = 0;
        StringBuilder sb = new StringBuilder();
        for (int wd = 5; wd <= WIDEST; wd++) {
            if (seen[wd] < 30) continue;
            double expect = Math.max(1, wd / 10.0);
            if (maxDepth[wd] < 0.8 * expect) badDepth++;
            if (wd % 5 == 0) sb.append(String.format(Locale.ROOT, " w%d:%.1f/%.1f", wd, maxDepth[wd], expect));
        }
        System.out.println("5. channel depth (max found / expected):" + sb + (badDepth > 0 ? "  -> " + badDepth + " widths too shallow" : ""));
        if (badDepth > 0) fails++;

        if (preset < 0) {
            fails += FoundationChecks.run(seed);
            fails += WulingyuanChecks.run(seed);
            fails += VolcanoChecks.run(seed);
            fails += SaltChecks.run(seed);
            fails += CaveChecks.run(seed);
            fails += HotspotChecks.run(seed);
            fails += TrenchChecks.run(seed);
            fails += FaultChecks.run(seed);
            fails += AgeChecks.run(seed);
            fails += CratonChecks.run(seed);
            fails += ReefChecks.run(seed);
            fails += YellowstoneChecks.run(seed);
        }
        // a new world writes its values, and opening it again checks them: they must be within their ranges
        var bad = GeoConfig.problems(config.values());
        System.out.println("15. " + (preset < 0 ? "defaults" : "preset values") + " within their ranges: " + (bad.isEmpty() ? "yes" : bad));
        if (!bad.isEmpty()) fails++;

        System.out.println(fails == 0 ? "ALL CHECKS PASSED" : ("FAILED CHECKS: " + fails));
        if (fails > 0) System.exit(1);
    }

    /** Simulates what one chunk costs: 16x16 columns + water plans (cache may hit). */
    static void chunk(GeoWorld w, int x0, int z0) {
        for (int z = 0; z < 16; z++) for (int x = 0; x < 16; x++) {
            w.column(x0 + x, z0 + z);
            WaterPlan.of(w, x0 + x, z0 + z);
        }
    }

    static void chunkFresh(GeoWorld w, int x0, int z0) { chunk(w, x0, z0); }
}
