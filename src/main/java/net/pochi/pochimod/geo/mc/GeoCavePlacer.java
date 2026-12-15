package net.pochi.pochimod.geo.mc;

import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeResolver;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PointedDripstoneBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SpeleothemThickness;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.Heightmap;
import net.pochi.pochimod.block.ModBlocks;
import net.pochi.pochimod.geo.Noise;
import net.pochi.pochimod.geo.cave.CrystalCave;
import net.pochi.pochimod.geo.world.GeoWorld;

/**
 * Cuts the limestone crystal caves under volcanoes into a chunk (geo/cave/CrystalCave), after the carvers
 * so that no other cave runs over them:
 *   - the open space of rooms and passages becomes air, with its crystals and dripstone
 *   - rock within two blocks of the open space becomes limestone; water and lava there become rock,
 *     so that nothing pours in. Air there (another cave crossing) is left open: a way in
 *   - the open space gets the crystal cave biome, which has no features of its own
 *
 * Whether a block is open is worked out once for the chunk and a margin of two blocks; the lining is
 * read from that, which is much cheaper than asking around every block.
 */
public final class GeoCavePlacer {
    private static final int M = 2;                    // the lining is this thick

    /** Grey limestone with a few white beds, as in the tower karst. */
    private static final BlockState[] LIMESTONE = {
            Blocks.STONE.defaultBlockState(), Blocks.ANDESITE.defaultBlockState(), Blocks.STONE.defaultBlockState(),
            Blocks.DIORITE.defaultBlockState(), Blocks.CALCITE.defaultBlockState(), Blocks.STONE.defaultBlockState()};

    private GeoCavePlacer() {}

    public static void carve(ChunkAccess chunk, GeoWorld world) {
        ChunkPos cp = chunk.getPos();
        int x0 = cp.getMinBlockX(), z0 = cp.getMinBlockZ();
        CrystalCave.Cave c = world.crystalCave(x0 + 8, z0 + 8);
        if (c == null || x0 + 15 < c.minX() - M || x0 > c.maxX() + M || z0 + 15 < c.minZ() - M || z0 > c.maxZ() + M) return;
        int y0 = c.minY() - M, y1 = c.maxY() + M, w = 16 + 2 * M, h = y1 - y0 + 1;
        boolean[] open = new boolean[w * w * h];
        boolean any = false;
        for (int y = 0; y < h; y++)
            for (int z = 0; z < w; z++)
                for (int x = 0; x < w; x++)
                    any |= open[(y * w + z) * w + x] = CrystalCave.open(c, x0 - M + x, y0 + y, z0 - M + z);
        if (!any) return;
        BlockState selenite = ModBlocks.SELENITE.get().defaultBlockState(), drip = Blocks.DRIPSTONE_BLOCK.defaultBlockState();
        for (int y = 0; y < h; y++)
            for (int lz = 0; lz < 16; lz++)
                for (int lx = 0; lx < 16; lx++) {
                    int x = lx + M, z = lz + M, wy = y0 + y, wx = x0 + lx, wz = z0 + lz;
                    BlockState s = get(chunk, lx, wy, lz);
                    if (s == null || s.is(Blocks.BEDROCK)) continue;
                    if (open[(y * w + z) * w + x]) {
                        int k = CrystalCave.fill(c, wx, wy, wz);
                        set(chunk, lx, wy, lz, k == CrystalCave.CRYSTAL ? selenite : k == CrystalCave.DRIP ? drip
                                : k == CrystalCave.TIP_DOWN || k == CrystalCave.TIP_UP ? tip(k == CrystalCave.TIP_DOWN)
                                : Blocks.AIR.defaultBlockState());
                        continue;
                    }
                    if (!near(open, w, h, x, y, z) || s.isAir()) continue;
                    set(chunk, lx, wy, lz, LIMESTONE[(int) (Noise.hash01(c.seed() + 7, Math.floorDiv(wy, 3), 0) * LIMESTONE.length)]);
                }
        shapeTips(chunk, y0, y1);
    }

    /** Whether an open block lies within M along an axis (the lining is a shell M thick). */
    private static boolean near(boolean[] open, int w, int h, int x, int y, int z) {
        for (int d = 1; d <= M; d++) {
            if (x - d >= 0 && open[(y * w + z) * w + x - d] || x + d < w && open[(y * w + z) * w + x + d]) return true;
            if (z - d >= 0 && open[(y * w + z - d) * w + x] || z + d < w && open[(y * w + z + d) * w + x]) return true;
            if (y - d >= 0 && open[((y - d) * w + z) * w + x] || y + d < h && open[((y + d) * w + z) * w + x]) return true;
        }
        return false;
    }

    private static BlockState tip(boolean down) {
        return Blocks.POINTED_DRIPSTONE.defaultBlockState()
                .setValue(PointedDripstoneBlock.TIP_DIRECTION, down ? Direction.DOWN : Direction.UP)
                .setValue(PointedDripstoneBlock.THICKNESS, SpeleothemThickness.TIP);
    }

    /** Pointed dripstone in a run gets the thickness by its place: base, middle, frustum, tip. */
    private static void shapeTips(ChunkAccess chunk, int y0, int y1) {
        for (int lz = 0; lz < 16; lz++)
            for (int lx = 0; lx < 16; lx++)
                for (int y = y0; y <= y1; y++) {
                    BlockState s = get(chunk, lx, y, lz);
                    if (s == null || !s.is(Blocks.POINTED_DRIPSTONE)) continue;
                    Direction dir = s.getValue(PointedDripstoneBlock.TIP_DIRECTION);
                    int end = y;
                    while (end + 1 <= y1) {
                        BlockState n = get(chunk, lx, end + 1, lz);
                        if (n == null || !n.is(Blocks.POINTED_DRIPSTONE) || n.getValue(PointedDripstoneBlock.TIP_DIRECTION) != dir) break;
                        end++;
                    }
                    int len = end - y + 1;
                    for (int i = 0; i < len; i++) {
                        int fromTip = dir == Direction.UP ? len - 1 - i : i;                // stalagmites point up
                        SpeleothemThickness t = fromTip == 0 ? SpeleothemThickness.TIP : fromTip == 1 ? SpeleothemThickness.FRUSTUM
                                : fromTip == len - 1 ? SpeleothemThickness.BASE : SpeleothemThickness.MIDDLE;
                        set(chunk, lx, y + i, lz, s.setValue(PointedDripstoneBlock.THICKNESS, t));
                    }
                    y = end;
                }
    }

    /**
     * Rooms and passages get the crystal cave biome: each 4x4x4 cell with its centre or one of the eight
     * points around it open, so that cells at the walls count too. Done with the other biome changes,
     * before the surface rules and features.
     */
    public static void biomes(ChunkAccess chunk, GeoWorld world, Holder<Biome> cave) {
        ChunkPos cp = chunk.getPos();
        int x0 = cp.getMinBlockX(), z0 = cp.getMinBlockZ();
        CrystalCave.Cave c = world.crystalCave(x0 + 8, z0 + 8);
        if (c == null || x0 + 15 < c.minX() || x0 > c.maxX() || z0 + 15 < c.minZ() || z0 > c.maxZ()) return;
        // 26.4: the resolver is asked per block; whether a quart is open is still decided per quart, once
        int qMinY = QuartPos.fromBlock(chunk.getMinY());
        byte[] memo = new byte[16 * QuartPos.fromBlock(chunk.getHeight())];   // 0 unknown, 1 closed, 2 open
        BiomeResolver keep = (bx, by, bz) -> {
            int qx = QuartPos.fromBlock(bx), qy = QuartPos.fromBlock(by), qz = QuartPos.fromBlock(bz);
            int m = ((qy - qMinY) * 4 + (qz & 3)) * 4 + (qx & 3);
            if (memo[m] == 0) {
                int x = QuartPos.toBlock(qx) + 2, y = QuartPos.toBlock(qy) + 2, z = QuartPos.toBlock(qz) + 2;
                boolean open = CrystalCave.open(c, x, y, z);
                for (int k = 0; k < 8 && !open; k++) open = CrystalCave.open(c, x - 1 + 2 * (k & 1), y - 1 + (k & 2), z - 1 + (k >> 1 & 2));
                memo[m] = (byte) (open ? 2 : 1);
            }
            return memo[m] == 2 ? cave : GeoLandformPlacer.storedBiome(chunk, bx, by, bz);
        };
        chunk.fillBiomes(keep);
    }

    private static BlockState get(ChunkAccess chunk, int lx, int y, int lz) {
        LevelChunkSection s = section(chunk, y);
        return s == null ? null : s.getBlockState(lx, y & 15, lz);
    }

    private static void set(ChunkAccess chunk, int lx, int y, int lz, BlockState state) {
        LevelChunkSection s = section(chunk, y);
        if (s == null) return;
        s.setBlockState(lx, y & 15, lz, state, false);
        chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.WORLD_SURFACE_WG).update(lx, y, lz, state);
        chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.OCEAN_FLOOR_WG).update(lx, y, lz, state);
    }

    private static LevelChunkSection section(ChunkAccess chunk, int y) {
        int i = chunk.getSectionIndex(y);
        return i < 0 || i >= chunk.getSectionsCount() ? null : chunk.getSection(i);
    }
}
