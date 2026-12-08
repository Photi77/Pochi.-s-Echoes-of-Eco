package net.pochi.pochimod.geo.mc;

import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.pochi.pochimod.geo.Noise;
import net.pochi.pochimod.geo.landform.TowerKarst;
import net.pochi.pochimod.geo.river.TerrainColumn;
import net.pochi.pochimod.geo.world.GeoColumn;
import net.pochi.pochimod.geo.world.GeoWorld;

import java.util.HashMap;
import java.util.Map;

/**
 * Paddy fields between the towers of a wet tower karst (new worlds, landforms "tower_karst_paddies"), as on the
 * plains of the Li river round Guilin and Yangshuo: flat fields of shallow water, each a step lower than the one
 * above it, with low earth banks between them.
 *
 * Fields are FW x FH blocks on a grid whose rows are shifted against each other, so that they do not line up.
 * A field is made only where all of it, banks included, is wet plain (the swamp band of erosion, dry land, no
 * tower) inside a tower karst site and in a patch of the paddy noise. Its water is the lowest planned ground of the
 * field, at most DIG below the highest; a bank stands a block above the higher of the fields beside it, so it holds
 * both, and fields on a slope become terraces. Everything is decided from the plan (the same in every chunk), so a
 * field runs on across chunk borders.
 * Before the swamp ponds: those keep away from water already there, and do not dig into the banks.
 */
public final class GeoPaddyPlacer {
    private static final BlockState WATER = Blocks.WATER.defaultBlockState();
    private static final BlockState AIR = Blocks.AIR.defaultBlockState();
    private static final BlockState MUD = Blocks.MUD.defaultBlockState();
    private static final BlockState DIRT = Blocks.DIRT.defaultBlockState();
    private static final BlockState GRASS = Blocks.GRASS_BLOCK.defaultBlockState();
    private static final int FW = 10, FH = 7;           // a field with its bank on the -x and -z side
    private static final int DIG = 2;                   // the water at most this far below the highest ground of the field
    private static final int CLEAR = 4;                 // cleared above the highest planned ground (grass, a block off the plan)
    private static final double WET = 0.55;             // the swamp band of erosion
    private static final double PATCH = -0.15;          // paddy noise above this: about 55 % of the wet plain
    private static final double FOOT = 2;               // ground raised this little by a tower karst is still plain
    private static final int NONE = Integer.MIN_VALUE;

    private GeoPaddyPlacer() {}

    public static void paddies(ChunkAccess chunk, GeoWorld world) {
        if (!world.karstPaddies()) return;
        ChunkPos cp = chunk.getPos();
        int x0 = cp.getMinBlockX(), z0 = cp.getMinBlockZ();
        // every column of a field is wet plain, so a chunk with none has no field in it
        boolean any = false;
        for (int lz = 0; lz < 16 && !any; lz += 3)
            for (int lx = 0; lx < 16 && !any; lx += 3) any = wetPlain(world.column(x0 + lx, z0 + lz));
        if (!any) return;
        long seed = Noise.hash(world.settings().seed(), 98, 7);
        Map<Long, int[]> fields = new HashMap<>();
        for (int lz = 0; lz < 16; lz++)
            for (int lx = 0; lx < 16; lx++) {
                int x = x0 + lx, z = z0 + lz;
                int row = Math.floorDiv(z, FH), shift = shift(seed, row);
                int col = Math.floorDiv(x + shift, FW);
                int fx = x + shift - col * FW, fz = z - row * FH;    // 0 on the bank sides
                int p = level(fields, world, seed, row, col);
                if (fx > 0 && fz > 0) {
                    if (p == NONE) continue;
                    // a field: mud under the water, open sky above it
                    int top = p + DIG + CLEAR;
                    for (int y = top; y > p; y--) set(chunk, lx, y, lz, AIR);
                    set(chunk, lx, p, lz, WATER);
                    set(chunk, lx, p - 1, lz, MUD);
                    continue;
                }
                // a bank: a block above the higher of the fields it lies between
                int q = p;
                if (fx == 0) q = Math.max(q, level(fields, world, seed, row, col - 1));
                if (fz == 0) {
                    int up = Math.floorDiv(x + shift(seed, row - 1), FW);
                    q = Math.max(q, level(fields, world, seed, row - 1, up));
                }
                if (fx == 0 && fz == 0) {
                    q = Math.max(q, level(fields, world, seed, row, col - 1));
                    q = Math.max(q, level(fields, world, seed, row - 1, Math.floorDiv(x - 1 + shift(seed, row - 1), FW)));
                }
                if (q == NONE) continue;
                for (int y = q + DIG + CLEAR; y > q + 1; y--) set(chunk, lx, y, lz, AIR);
                set(chunk, lx, q + 1, lz, GRASS);
                for (int y = q; y >= q - DIG; y--) set(chunk, lx, y, lz, DIRT);
            }
    }

    /**
     * Whether the column (x, z) is part of a paddy field, its water or a bank beside one. The swamp ponds keep off
     * these: across a chunk border they see only the plan, and would dig into a bank. fields caches the fields
     * between calls (null for none).
     */
    public static boolean claims(GeoWorld world, int x, int z, Map<Long, int[]> fields) {
        if (!world.karstPaddies()) return false;
        long seed = Noise.hash(world.settings().seed(), 98, 7);
        Map<Long, int[]> f = fields != null ? fields : new HashMap<>();
        int row = Math.floorDiv(z, FH), shift = shift(seed, row);
        int col = Math.floorDiv(x + shift, FW);
        int fx = x + shift - col * FW, fz = z - row * FH;
        if (level(f, world, seed, row, col) != NONE) return true;
        if (fx == 0 && level(f, world, seed, row, col - 1) != NONE) return true;
        if (fz == 0 && level(f, world, seed, row - 1, Math.floorDiv(x + shift(seed, row - 1), FW)) != NONE) return true;
        return fx == 0 && fz == 0 && level(f, world, seed, row - 1, Math.floorDiv(x - 1 + shift(seed, row - 1), FW)) != NONE;
    }

    /** How far the fields of a row are shifted along x. */
    private static int shift(long seed, int row) {
        return (int) Math.floor(Noise.hash01(seed, row, 1) * FW);
    }

    /** Water level of field (row, col), or NONE where there is no field. */
    private static int level(Map<Long, int[]> fields, GeoWorld world, long seed, int row, int col) {
        long key = ((long) row << 32) ^ (col & 0xffffffffL);
        int[] f = fields.get(key);
        if (f == null) {
            f = new int[]{field(world, seed, row, col)};
            fields.put(key, f);
        }
        return f[0];
    }

    private static int field(GeoWorld world, long seed, int row, int col) {
        int z0 = row * FH, x0 = col * FW - shift(seed, row);    // the bank corner
        double cx = x0 + FW / 2.0, cz = z0 + FH / 2.0;
        if (Noise.fbm(seed + 1, cx / 220.0, cz / 220.0, 2) < PATCH) return NONE;
        if (!TowerKarst.ID.equals(world.landforms().siteAt(cx, cz))) return NONE;
        int lo = Integer.MAX_VALUE, hi = Integer.MIN_VALUE;
        for (int dz = 0; dz < FH; dz++)
            for (int dx = 0; dx < FW; dx++) {
                GeoColumn c = world.column(x0 + dx, z0 + dz);
                if (!wetPlain(c)) return NONE;
                int y = (int) Math.floor(c.surfaceY());
                if (dx > 0 && dz > 0) lo = Math.min(lo, y);
                hi = Math.max(hi, y);
            }
        int sea = world.settings().seaLevel();
        return lo <= sea + 1 || hi - lo > DIG ? NONE : lo;
    }

    /** Dry land in the swamp band of erosion, with no tower standing on it (the low foot of one may be). */
    private static boolean wetPlain(GeoColumn c) {
        return c.terrain().kind() == TerrainColumn.Kind.LAND && !c.terrain().salt() && c.erosion() >= WET
                && c.surfaceY() <= c.terrain().terrainY() + FOOT;
    }

    private static void set(ChunkAccess chunk, int lx, int y, int lz, BlockState state) {
        int i = chunk.getSectionIndex(y);
        if (i < 0 || i >= chunk.getSectionsCount()) return;
        LevelChunkSection s = chunk.getSection(i);
        s.setBlockState(lx, y & 15, lz, state, false);
    }
}
