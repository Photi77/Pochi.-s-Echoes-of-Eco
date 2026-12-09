package net.pochi.pochimod.geo.mc;
import net.minecraft.world.item.DyeColor;

import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.pochi.pochimod.geo.Noise;
import net.pochi.pochimod.geo.shape.Yellowstone;
import net.pochi.pochimod.geo.world.GeoWorld;

/**
 * Hot springs and geysers in the young caldera of a hotspot under a continent (docs/landforms/hotspot.md),
 * after the carvers, on the levelled ground round each spring:
 *   - a hot spring: a pool of water two or three deep, then rings of coloured mats outwards (cyan, yellow,
 *     orange, brown terracotta, as at Grand Prismatic Spring), then white sinter (calcite) round it
 *   - a geyser: a low mound of sinter with a water-filled vent in the middle
 * The rings wander a little (noise), so they are not perfect circles.
 */
public final class GeoSpringPlacer {
    private static final BlockState WATER = Blocks.WATER.defaultBlockState();
    private static final BlockState SINTER = Blocks.CALCITE.defaultBlockState();
    private static final BlockState[] RINGS = {Blocks.DYED_TERRACOTTA.pick(DyeColor.CYAN).defaultBlockState(), Blocks.DYED_TERRACOTTA.pick(DyeColor.YELLOW).defaultBlockState(),
            Blocks.DYED_TERRACOTTA.pick(DyeColor.ORANGE).defaultBlockState(), Blocks.DYED_TERRACOTTA.pick(DyeColor.BROWN).defaultBlockState()};

    private GeoSpringPlacer() {}

    public static void paint(ChunkAccess chunk, GeoWorld world) {
        if (!world.hasSprings()) return;
        ChunkPos cp = chunk.getPos();
        int x0 = cp.getMinBlockX(), z0 = cp.getMinBlockZ();
        long seed = Noise.hash(world.seed(), 97, 5);
        for (int lz = 0; lz < 16; lz++)
            for (int lx = 0; lx < 16; lx++) {
                int x = x0 + lx, z = z0 + lz;
                Yellowstone.Spring s = world.spring(x + 0.5, z + 0.5);
                if (s == null) continue;
                int top = topSolid(chunk, lx, lz);
                if (top == Integer.MIN_VALUE) continue;
                double q = Math.hypot(x + 0.5 - s.x(), z + 0.5 - s.z()) / s.radius()
                        + 0.12 * Noise.fbm(seed, x / 6.0, z / 6.0, 2);
                if (s.geyser()) geyser(chunk, lx, lz, top, q);
                else spring(chunk, lx, lz, top, q);
            }
    }

    private static void spring(ChunkAccess chunk, int lx, int lz, int top, double q) {
        if (q < 1) {
            int depth = q < 0.6 ? 3 : 2;
            for (int y = top; y > top - depth; y--) set(chunk, lx, y, lz, WATER);
            set(chunk, lx, top - depth, lz, q < 0.6 ? Blocks.DYED_TERRACOTTA.pick(DyeColor.CYAN).defaultBlockState() : SINTER);
            clearAbove(chunk, lx, top + 1, lz);
            return;
        }
        BlockState b = q < 1.25 ? RINGS[0] : q < 1.5 ? RINGS[1] : q < 1.75 ? RINGS[2] : q < 2.0 ? RINGS[3] : SINTER;
        set(chunk, lx, top, lz, b);
        set(chunk, lx, top - 1, lz, SINTER);
        clearAbove(chunk, lx, top + 1, lz);
    }

    /** Height of the mound just outside a geyser's vent (q = 0.45 in the formula below). */
    private static final int VENT_RIM = (int) Math.round(3 * (1 - 0.45 / 2.0));

    private static void geyser(ChunkAccess chunk, int lx, int lz, int top, double q) {
        int h = (int) Math.round(3 * Math.max(0, 1 - q / 2.0));         // the mound
        for (int y = top - 1; y <= top + h; y++) set(chunk, lx, y, lz, SINTER);
        if (q < 0.45) {
            // the vent: its water a block under the top of the rim round it (the mound just outside the
            // vent, VENT_RIM above the ground), air above
            int water = top + VENT_RIM - 1;
            for (int y = top - 2; y <= water; y++) set(chunk, lx, y, lz, WATER);
            for (int y = water + 1; y <= top + h; y++) set(chunk, lx, y, lz, Blocks.AIR.defaultBlockState());
        }
        clearAbove(chunk, lx, top + h + 1, lz);
    }

    /** Takes away plants (grass, flowers, snow) standing on the new ground. */
    private static void clearAbove(ChunkAccess chunk, int lx, int y, int lz) {
        for (int k = 0; k < 2; k++) {
            BlockState s = get(chunk, lx, y + k, lz);
            if (s == null || s.isAir()) return;
            if (s.canBeReplaced() || s.is(Blocks.SNOW)) set(chunk, lx, y + k, lz, Blocks.AIR.defaultBlockState());
        }
    }

    /** The highest block that is not air, water or a plant, or MIN_VALUE. */
    private static int topSolid(ChunkAccess chunk, int lx, int lz) {
        int y = chunk.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE_WG, lx, lz);
        for (; y > chunk.getMinY(); y--) {
            BlockState s = get(chunk, lx, y, lz);
            if (s == null || s.isAir() || !s.getFluidState().isEmpty() || s.canBeReplaced()) continue;
            if (s.is(net.minecraft.tags.BlockTags.LEAVES) || s.is(net.minecraft.tags.BlockTags.LOGS)) continue;
            return y;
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
