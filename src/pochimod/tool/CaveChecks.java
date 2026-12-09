package pochimod.tool;

import pochimod.geo.cave.CrystalCave;
import pochimod.geo.config.GeoConfig;
import pochimod.geo.shape.Stratovolcano;
import pochimod.geo.world.GeoWorld;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Check 12 of McSimTest, on the two crystal caves nearest to the origin (docs/landforms/rainbow_crystal.md):
 * the same blocks whatever order they are asked in, crystals in the crystal room, dripstone in the rest,
 * the whole cave well under the ground, and the slowest chunk within the time budget (the game works
 * out a chunk as GeoCavePlacer does: the open space once, with a margin, then what fills it).
 */
final class CaveChecks {
    private static final double BUDGET_MS = 10;
    private static final int PASSES = 3;

    private CaveChecks() {}

    static int run(long seed) {
        GeoWorld a = new GeoWorld(seed, GeoConfig.defaults(), pochimod.geo.landform.Landforms.shapes(GeoConfig.defaults(),
                GeoConfig.defaults().geo().withSeed(seed)), pochimod.geo.landform.Landforms.modules(GeoConfig.defaults()));
        GeoWorld b = new GeoWorld(seed, GeoConfig.defaults(), pochimod.geo.landform.Landforms.shapes(GeoConfig.defaults(),
                GeoConfig.defaults().geo().withSeed(seed)), pochimod.geo.landform.Landforms.modules(GeoConfig.defaults()));
        Set<Long> seen = new HashSet<>();
        List<CrystalCave.Cave> found = new ArrayList<>();
        for (int z = -24000; z <= 24000; z += 400)
            for (int x = -24000; x <= 24000; x += 400) {
                Stratovolcano.Cone v = a.volcano(x, z);
                if (v == null || !seen.add(v.seed())) continue;
                CrystalCave.Cave c = a.crystalCave(v.x(), v.z());
                if (c != null) found.add(c);
            }
        found.sort((p, q) -> Double.compare(Math.hypot(p.crystalRoom().x(), p.crystalRoom().z()), Math.hypot(q.crystalRoom().x(), q.crystalRoom().z())));
        if (found.isEmpty()) { System.out.println("12. crystal caves: none within 24000 blocks"); return 1; }
        int fails = 0;
        for (CrystalCave.Cave c : found.subList(0, Math.min(2, found.size()))) fails += cave(a, b, c);
        return fails;
    }

    private static int cave(GeoWorld a, GeoWorld b, CrystalCave.Cave c) {
        // the same cave from a second world, its blocks asked for backwards
        CrystalCave.Cave c2 = b.crystalCave(c.crystalRoom().x(), c.crystalRoom().z());
        int order = 0, crystal = 0, drip = 0, open = 0, shallow = 0;
        for (int y = c.maxY(); y >= c.minY(); y--)
            for (int z = c.maxZ(); z >= c.minZ(); z -= 1)
                for (int x = c.maxX(); x >= c.minX(); x -= 1) {
                    boolean o = CrystalCave.open(c, x, y, z);
                    if (c2 == null || o != CrystalCave.open(c2, x, y, z)) { order++; continue; }
                    if (!o) continue;
                    open++;
                    int k = CrystalCave.fill(c, x, y, z);
                    if (k != CrystalCave.fill(c2, x, y, z)) order++;
                    if (k == CrystalCave.CRYSTAL) crystal++;
                    else if (k >= CrystalCave.DRIP) drip++;
                }
        // well under the ground: the roof of the cave at least 12 blocks below the ground above it
        for (int z = c.minZ(); z <= c.maxZ(); z += 2)
            for (int x = c.minX(); x <= c.maxX(); x += 2) {
                int roof = Integer.MIN_VALUE;
                for (int y = c.maxY(); y >= c.minY() && roof == Integer.MIN_VALUE; y--) if (CrystalCave.open(c, x, y, z)) roof = y;
                if (roof != Integer.MIN_VALUE && roof > a.column(x, z).terrain().terrainY() - 12) shallow++;
            }
        double ms = slowest(c);
        System.out.printf(Locale.ROOT, "12. crystal cave (%.0f, %.0f, Y %.0f): %d open blocks, crystal %d, dripstone %d, order %d differ, "
                        + "roof within 12 of the ground %d, slowest chunk %.2f ms%n",
                c.crystalRoom().x(), c.crystalRoom().z(), c.crystalRoom().y(), open, crystal, drip, order, shallow, ms);
        return order > 0 || crystal == 0 || drip == 0 || shallow > 0 || ms > BUDGET_MS ? 1 : 0;
    }

    /**
     * Worst time over the chunks of the cave, done as the game does it. Each chunk is timed {@link #PASSES} times
     * and its fastest run counts, so a JIT compile or a GC pause in one run does not decide the check (L-09:
     * a single run swung between 5 and 11 ms on the same cave).
     */
    private static double slowest(CrystalCave.Cave c) {
        int cx0 = Math.floorDiv(c.minX(), 16), cz0 = Math.floorDiv(c.minZ(), 16);
        int nx = Math.floorDiv(c.maxX(), 16) - cx0 + 1, nz = Math.floorDiv(c.maxZ(), 16) - cz0 + 1;
        double[] best = new double[nx * nz];
        java.util.Arrays.fill(best, Double.MAX_VALUE);
        int sink = 0;
        for (int pass = 0; pass < PASSES; pass++)
            for (int i = 0; i < nx * nz; i++) {
                int cx = cx0 + i % nx, cz = cz0 + i / nx;
                long t = System.nanoTime();
                int x0 = cx * 16, z0 = cz * 16, y0 = c.minY() - 2, h = c.maxY() - c.minY() + 5, w = 20;
                boolean[] open = new boolean[w * w * h];
                for (int y = 0; y < h; y++)
                    for (int z = 0; z < w; z++)
                        for (int x = 0; x < w; x++) open[(y * w + z) * w + x] = CrystalCave.open(c, x0 - 2 + x, y0 + y, z0 - 2 + z);
                for (int y = 0; y < h; y++)
                    for (int z = 2; z < 18; z++)
                        for (int x = 2; x < 18; x++)
                            if (open[(y * w + z) * w + x]) sink += CrystalCave.fill(c, x0 - 2 + x, y0 + y, z0 - 2 + z);
                best[i] = Math.min(best[i], (System.nanoTime() - t) / 1e6);
            }
        if (sink == 42) System.out.print("");
        double worst = 0;
        for (double b : best) worst = Math.max(worst, b);
        return worst;
    }
}
