package net.pochi.pochimod.geo.mc;

import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.pochi.pochimod.geo.river.TerrainColumn;
import net.pochi.pochimod.geo.world.GeoWorld;
import net.pochi.pochimod.geo.world.WaterPlan;

/**
 * The lava lake in the pit crater at the top of the youngest hotspot island (Kilauea's Halemaumau; see
 * docs/landforms/hotspot.md). The river step makes a lake of the closed pit; in new worlds its water becomes
 * lava. After the carvers and the water repair, so that nothing puts water back. The ground is not changed.
 */
public final class GeoPitPlacer {
    /** Blocks round the pit that still count as in it (the lake reaches a little up its walls). */
    private static final double MARGIN = 8;
    private static final BlockState LAVA = Blocks.LAVA.defaultBlockState();

    private GeoPitPlacer() {}

    public static void paint(ChunkAccess chunk, GeoWorld world) {
        if (!world.pitLava()) return;
        ChunkPos cp = chunk.getPos();
        int x0 = cp.getMinBlockX(), z0 = cp.getMinBlockZ();
        if (!world.inPit(x0 + 8, z0 + 8, MARGIN + 12)) return;          // 12 > half the chunk's diagonal
        for (int lz = 0; lz < 16; lz++)
            for (int lx = 0; lx < 16; lx++) {
                int x = x0 + lx, z = z0 + lz;
                if (!world.inPit(x, z, MARGIN)) continue;
                WaterPlan plan = WaterPlan.of(world, x, z);
                if (plan == null || plan.kind() != TerrainColumn.Kind.LAKE) continue;
                for (int y = plan.fillTo(); y >= plan.fillFrom(); y--) {
                    BlockState s = get(chunk, lx, y, lz);
                    if (s == null || !s.is(Blocks.WATER)) break;
                    set(chunk, lx, y, lz, LAVA);
                }
            }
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
