package net.pochi.pochimod.geo.mc;

import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.pochi.pochimod.geo.Noise;
import net.pochi.pochimod.geo.shape.Hotspot;
import net.pochi.pochimod.geo.world.GeoWorld;

/**
 * Blocks of the coral reefs round hotspot islands in warm water (fringing reefs, barrier reefs, atolls; see
 * docs/landforms/hotspot.md), after the carvers (they cut the sea floor too, and would take the sand away):
 *   - reef flat: the top two blocks living coral blocks, in patches of one colour; on part of it, in the
 *     water above, coral and coral fans
 *   - lagoon: the top three blocks sand
 *   - motu (the sand islets on a reef): the top three blocks sand
 * Every choice is a hash of the position, so it does not depend on the order of chunks.
 */
public final class GeoReefPlacer {
    private static final Block[] CORAL_BLOCK = {Blocks.TUBE_CORAL_BLOCK, Blocks.BRAIN_CORAL_BLOCK, Blocks.BUBBLE_CORAL_BLOCK,
            Blocks.FIRE_CORAL_BLOCK, Blocks.HORN_CORAL_BLOCK};
    private static final Block[] CORAL = {Blocks.TUBE_CORAL, Blocks.BRAIN_CORAL, Blocks.BUBBLE_CORAL, Blocks.FIRE_CORAL, Blocks.HORN_CORAL};
    private static final Block[] FAN = {Blocks.TUBE_CORAL_FAN, Blocks.BRAIN_CORAL_FAN, Blocks.BUBBLE_CORAL_FAN,
            Blocks.FIRE_CORAL_FAN, Blocks.HORN_CORAL_FAN};

    private GeoReefPlacer() {}

    public static void paint(ChunkAccess chunk, GeoWorld world) {
        if (!world.hasReefs()) return;
        ChunkPos cp = chunk.getPos();
        int x0 = cp.getMinBlockX(), z0 = cp.getMinBlockZ();
        int sea = world.settings().seaLevel();
        long seed = Noise.hash(world.seed(), 93, 1);
        BlockState sand = Blocks.SAND.defaultBlockState();
        for (int lz = 0; lz < 16; lz++)
            for (int lx = 0; lx < 16; lx++) {
                int x = x0 + lx, z = z0 + lz;
                double ground = world.column(x, z).terrain().baseY();
                int kind = world.reef(x, z, ground);
                if (kind == Hotspot.NONE) continue;
                int top = topSolid(chunk, lx, lz, sea + 8);
                if (top == Integer.MIN_VALUE) continue;
                if (kind == Hotspot.REEF) {
                    // patches of one colour, about 12 blocks across
                    int c = (int) (Noise.hash01(seed, Math.floorDiv(x, 12) * 31 + Math.floorDiv(z + 5 * Math.floorDiv(x, 12), 12), 0) * CORAL_BLOCK.length);
                    set(chunk, lx, top, lz, CORAL_BLOCK[c].defaultBlockState());
                    set(chunk, lx, top - 1, lz, CORAL_BLOCK[c].defaultBlockState());
                    BlockState above = get(chunk, lx, top + 1, lz);
                    double r = Noise.hash01(seed + 1, x, z);
                    if (above != null && above.is(Blocks.WATER) && r < 0.35) {
                        Block[] kinds = r < 0.2 ? CORAL : FAN;
                        set(chunk, lx, top + 1, lz, kinds[(int) (Noise.hash01(seed + 2, x, z) * kinds.length)].defaultBlockState());
                    }
                } else {
                    for (int y = top; y > top - 3; y--) {
                        BlockState s = get(chunk, lx, y, lz);
                        if (s == null || s.isAir() || !s.getFluidState().isEmpty()) break;
                        set(chunk, lx, y, lz, sand);
                    }
                }
            }
    }

    /** The highest block that is neither air nor water at or below from, or MIN_VALUE. */
    private static int topSolid(ChunkAccess chunk, int lx, int lz, int from) {
        for (int y = from; y > chunk.getMinY(); y--) {
            BlockState s = get(chunk, lx, y, lz);
            if (s == null) continue;
            if (!s.isAir() && s.getFluidState().isEmpty()) return y;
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
