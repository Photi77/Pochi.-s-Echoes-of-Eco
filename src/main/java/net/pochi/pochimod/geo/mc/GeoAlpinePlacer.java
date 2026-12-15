package net.pochi.pochimod.geo.mc;

import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.Heightmap;
import net.pochi.pochimod.geo.climate.AlpineGround;
import net.pochi.pochimod.geo.world.GeoWorld;

import java.util.Set;

/**
 * Snow and bare rock on the ground (geo/climate/AlpineGround, docs/landforms/alpine.md), right after the surface is
 * built: rock strips the soil off steep ground above the tree line and off cliffs, snow covers the ground above the
 * snow line two blocks deep. Trees and grass grow only on soil, so none grow there. Worlds with alpine_ground only.
 */
public final class GeoAlpinePlacer {
    private GeoAlpinePlacer() {}

    /** Loose ground that rock replaces; snow replaces these and stone. */
    private static final Set<Block> SOIL = Set.of(Blocks.GRASS_BLOCK, Blocks.DIRT, Blocks.COARSE_DIRT, Blocks.PODZOL,
            Blocks.MYCELIUM, Blocks.ROOTED_DIRT, Blocks.SAND, Blocks.RED_SAND, Blocks.GRAVEL, Blocks.SNOW_BLOCK, Blocks.POWDER_SNOW);
    private static final int ROCK_DEPTH = 4, SNOW_DEPTH = 2;

    public static void paint(ChunkAccess chunk, GeoWorld world) {
        if (!world.alpineGround()) return;
        ChunkPos cp = chunk.getPos();
        int x0 = cp.getMinBlockX(), z0 = cp.getMinBlockZ();
        BlockState stone = Blocks.STONE.defaultBlockState(), snow = Blocks.SNOW_BLOCK.defaultBlockState();
        for (int lz = 0; lz < 16; lz++)
            for (int lx = 0; lx < 16; lx++) {
                AlpineGround.Ground g = world.ground(x0 + lx, z0 + lz);
                if (g == AlpineGround.Ground.SOIL) continue;
                int top = top(chunk, lx, lz, (int) Math.floor(world.column(x0 + lx, z0 + lz).terrain().terrainY()));
                if (top == Integer.MIN_VALUE) continue;
                if (g == AlpineGround.Ground.ROCK) {
                    for (int y = top; y > top - ROCK_DEPTH; y--) {
                        BlockState s = get(chunk, lx, y, lz);
                        if (s == null || !SOIL.contains(s.getBlock())) break;
                        set(chunk, lx, y, lz, stone);
                    }
                } else {
                    for (int y = top; y > top - SNOW_DEPTH; y--) {
                        BlockState s = get(chunk, lx, y, lz);
                        if (s == null || !(SOIL.contains(s.getBlock()) || s.is(Blocks.STONE))) break;
                        set(chunk, lx, y, lz, snow);
                    }
                }
                if (world.rockBeds()) beds(chunk, world, x0 + lx, z0 + lz, lx, lz, top);
            }
    }

    private static final BlockState[] BEDS = {Blocks.STONE.defaultBlockState(), Blocks.ANDESITE.defaultBlockState(),
            Blocks.TUFF.defaultBlockState(), Blocks.DEEPSLATE.defaultBlockState()};

    /**
     * Beds of rock (AlpineGround.bed, docs/landforms/strata.md) in the stone of a bare column, from its top down to
     * the lowest neighbour (the face that shows) and at least ROCK_DEPTH. Snow on top and ores stay.
     */
    private static void beds(ChunkAccess chunk, GeoWorld world, int x, int z, int lx, int lz, int top) {
        double low = top;
        for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}})
            low = Math.min(low, world.column(x + d[0], z + d[1]).terrain().terrainY());
        int bottom = Math.min(top - ROCK_DEPTH, (int) Math.floor(low) - 1);
        long seed = world.seed();
        for (int y = top; y >= bottom; y--) {
            BlockState s = get(chunk, lx, y, lz);
            if (s == null || !s.is(Blocks.STONE)) continue;
            int b = AlpineGround.bed(seed, x, y, z);
            if (b != AlpineGround.STONE) set(chunk, lx, y, lz, BEDS[b]);
        }
    }

    /** The highest solid block near the planned ground, or MIN_VALUE when the column is open or under water there. */
    private static int top(ChunkAccess chunk, int lx, int lz, int planned) {
        for (int y = planned + 4; y >= planned - 6; y--) {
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
