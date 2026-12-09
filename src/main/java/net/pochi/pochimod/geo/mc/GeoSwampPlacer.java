package net.pochi.pochimod.geo.mc;

import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.Noises;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import net.pochi.pochimod.geo.river.TerrainColumn;
import net.pochi.pochimod.geo.world.GeoColumn;
import net.pochi.pochimod.geo.world.GeoWorld;

/**
 * The pools of swamps and mangroves (new worlds, landforms "swamp_ponds"). Vanilla's surface rules put them only
 * where the ground is at Y62 (mangroves Y60 to 62), a block under its sea. Here the sea is at Y65 and the
 * wetlands lie above it, so they had almost none.
 *
 * Where vanilla's swamp noise is above 0 in the wetland erosion band, the ground is dug down to a pool level and
 * filled with water: the lowest planned ground of the 5x5 columns round it, so that pools on a gentle slope are
 * level. Everything is decided from the plan (the same in every chunk), so a pool runs on across chunk borders:
 *   - no pool lies beside a lower one; where the levels differ, the higher column stays dry ground
 *   - a pool is at most 2 blocks below the ground it is dug into
 * Before the features, so lily pads and mangrove roots find the water.
 */
public final class GeoSwampPlacer {
    private static final BlockState WATER = Blocks.WATER.defaultBlockState();
    private static final BlockState AIR = Blocks.AIR.defaultBlockState();
    private static final double WET = 0.55;                            // the flattest erosion band, where vanilla has swamps
    private static final int DIG = 2;                                  // deepest cut into the ground
    private static final int SCAN = 6;                                 // how far round the planned surface the real top is looked for
    private static final int M = 3;                                    // margin of the plan round the chunk (5x5 window + a neighbour)

    private GeoSwampPlacer() {}

    public static void ponds(ChunkAccess chunk, GeoWorld world, RandomState random) {
        if (!world.swampPonds()) return;
        ChunkPos cp = chunk.getPos();
        int x0 = cp.getMinBlockX(), z0 = cp.getMinBlockZ();
        NormalNoise noise = random.getOrCreateNoise(Noises.SWAMP);
        int n = 16 + 2 * M;
        int[] plan = new int[n * n];
        boolean[] cand = new boolean[n * n], land = new boolean[n * n];
        boolean any = false;
        java.util.Map<Long, int[]> paddies = new java.util.HashMap<>();
        for (int j = 0; j < n; j++)
            for (int i = 0; i < n; i++) {
                int x = x0 + i - M, z = z0 + j - M;
                GeoColumn c = world.column(x, z);
                plan[j * n + i] = (int) Math.floor(c.surfaceY());
                land[j * n + i] = c.terrain().kind() == TerrainColumn.Kind.LAND;
                cand[j * n + i] = c.erosion() >= WET && c.surfaceY() <= c.terrain().terrainY() + 0.01 && c.terrain().kind() == TerrainColumn.Kind.LAND
                        && noise.getValue(x, 0.0, z) >= 0
                        && !GeoPaddyPlacer.claims(world, x, z, paddies);   // paddy fields and their banks
                any |= cand[j * n + i];
            }
        if (!any) return;
        // pool level: the lowest planned ground of the 5x5 round each column
        int[] level = new int[n * n];
        for (int j = 2; j < n - 2; j++)
            for (int i = 2; i < n - 2; i++) {
                int lo = Integer.MAX_VALUE;
                for (int dz = -2; dz <= 2; dz++) for (int dx = -2; dx <= 2; dx++) lo = Math.min(lo, plan[(j + dz) * n + i + dx]);
                level[j * n + i] = lo;
            }
        int[] pool = new int[256], tops = new int[256];
        java.util.Arrays.fill(pool, Integer.MIN_VALUE);
        for (int lz = 0; lz < 16; lz++)
            for (int lx = 0; lx < 16; lx++) {
                int k = (lz + M) * n + lx + M;
                if (!cand[k]) continue;
                int p = level[k];
                if (!held(k + 1, p, cand, level, plan, land) || !held(k - 1, p, cand, level, plan, land)
                        || !held(k + n, p, cand, level, plan, land) || !held(k - n, p, cand, level, plan, land)) continue;
                int top = top(chunk, lx, lz, plan[k]);
                if (top == Integer.MIN_VALUE || top < p || top - p > DIG) continue;
                int x = x0 + lx, z = z0 + lz;
                Holder<Biome> b = GeoLandformPlacer.storedBiome(chunk, QuartPos.fromBlock(x), QuartPos.fromBlock(top), QuartPos.fromBlock(z));
                if (!b.is(Biomes.SWAMP) && !b.is(Biomes.MANGROVE_SWAMP)) continue;
                pool[lz * 16 + lx] = p;
                tops[lz * 16 + lx] = top;
            }
        // the real ground beside a pool in this chunk may be a block off the plan: it must hold the water too
        // (giving up a pool leaves its ground standing, which never lets a neighbour's water out)
        for (int lz = 0; lz < 16; lz++)
            for (int lx = 0; lx < 16; lx++) {
                int p = pool[lz * 16 + lx];
                if (p == Integer.MIN_VALUE) continue;
                int t = tops[lz * 16 + lx];
                if (!holds(chunk, pool, lx + 1, lz, p, t) || !holds(chunk, pool, lx - 1, lz, p, t)
                        || !holds(chunk, pool, lx, lz + 1, p, t) || !holds(chunk, pool, lx, lz - 1, p, t))
                    pool[lz * 16 + lx] = Integer.MIN_VALUE;
            }
        for (int lz = 0; lz < 16; lz++)
            for (int lx = 0; lx < 16; lx++) {
                int p = pool[lz * 16 + lx];
                if (p == Integer.MIN_VALUE) continue;
                for (int y = tops[lz * 16 + lx]; y > p; y--) set(chunk, lx, y, lz, AIR);
                set(chunk, lx, p, lz, WATER);
            }
    }

    /**
     * Whether the column (lx, lz) of this chunk holds a pool at level p dug from top: a pool at that level, or
     * solid at p with no water beside the dug part (it would run in).
     */
    private static boolean holds(ChunkAccess chunk, int[] pool, int lx, int lz, int p, int top) {
        if (lx < 0 || lz < 0 || lx > 15 || lz > 15) return true;          // in the next chunk: the plan has to do
        int q = pool[lz * 16 + lx];
        if (q != Integer.MIN_VALUE) return q == p;
        BlockState s = get(chunk, lx, p, lz);
        if (s == null || s.isAir() || !s.getFluidState().isEmpty()) return false;
        for (int y = p + 1; y <= top + 1; y++) {
            BlockState a = get(chunk, lx, y, lz);
            if (a != null && !a.getFluidState().isEmpty()) return false;
        }
        return true;
    }

    /**
     * Whether the column beside a pool at level p keeps its water in. Only a lower pool beside it lets the water
     * out (that one is dug below p). A higher one gives up its pool instead (it sees this lower one), and stays
     * ground at least as high as p, as does any column that is no pool: p is the lowest ground round both.
     */
    private static boolean held(int k, int p, boolean[] cand, int[] level, int[] plan, boolean[] land) {
        // nor beside a river, a lake or the sea: their water would run into the dug pool
        return cand[k] ? level[k] >= p : land[k] && plan[k] >= p;
    }

    /** Y of the highest solid block near the planned surface, or MIN_VALUE if there is none or it is water. */
    private static int top(ChunkAccess chunk, int lx, int lz, int planned) {
        for (int y = planned + SCAN; y >= planned - SCAN; y--) {
            BlockState s = get(chunk, lx, y, lz);
            if (s == null || s.isAir()) continue;
            return s.getFluidState().isEmpty() ? y : Integer.MIN_VALUE;
        }
        return Integer.MIN_VALUE;
    }

    private static BlockState get(ChunkAccess chunk, int lx, int y, int lz) {
        LevelChunkSection s = section(chunk, y);
        return s == null ? null : s.getBlockState(lx, y & 15, lz);
    }

    private static void set(ChunkAccess chunk, int lx, int y, int lz, BlockState state) {
        LevelChunkSection s = section(chunk, y);
        if (s != null) s.setBlockState(lx, y & 15, lz, state, false);
    }

    private static LevelChunkSection section(ChunkAccess chunk, int y) {
        int i = chunk.getSectionIndex(y);
        return i < 0 || i >= chunk.getSectionsCount() ? null : chunk.getSection(i);
    }
}
