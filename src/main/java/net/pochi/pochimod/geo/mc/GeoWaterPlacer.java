package net.pochi.pochimod.geo.mc;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.Heightmap;
import net.pochi.pochimod.geo.world.GeoWorld;
import net.pochi.pochimod.geo.world.WaterPlan;

/**
 * Places river and lake water per block, right before surface rules run (so river beds get the
 * underwater surface: sand, gravel, clay). See WaterPlan for what is filled, cleared and marked.
 *
 * Writes through LevelChunkSection to avoid version differences of ChunkAccess#setBlockState,
 * and keeps the worldgen heightmaps in sync so later features see the water surface.
 */
public final class GeoWaterPlacer {
    private GeoWaterPlacer() {}

    public static void place(ChunkAccess chunk, GeoWorld world) {
        ChunkPos cp = chunk.getPos();
        int x0 = cp.getMinBlockX(), z0 = cp.getMinBlockZ();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();
        Heightmap surface = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.WORLD_SURFACE_WG);

        for (int lz = 0; lz < 16; lz++) {
            for (int lx = 0; lx < 16; lx++) {
                WaterPlan plan = WaterPlan.of(world, x0 + lx, z0 + lz);
                if (plan == null) continue;
                for (int y = plan.fillFrom(); y <= plan.fillTo(); y++) {
                    LevelChunkSection s = section(chunk, y);
                    if (s == null) continue;
                    if (s.getBlockState(lx, y & 15, lz).is(Blocks.BEDROCK)) continue;
                    s.setBlockState(lx, y & 15, lz, water, false);
                    surface.update(lx, y, lz, water);
                }
                for (int y = plan.fillTo() + 1; y <= plan.clearTo(); y++) {
                    LevelChunkSection s = section(chunk, y);
                    if (s == null) break;
                    BlockState st = s.getBlockState(lx, y & 15, lz);
                    if (st.isAir()) break;
                    s.setBlockState(lx, y & 15, lz, air, false);
                }
                if (plan.flow()) chunk.markPosForPostprocessing(new BlockPos(x0 + lx, plan.fillTo(), z0 + lz));
            }
        }
    }

    private static LevelChunkSection section(ChunkAccess chunk, int y) {
        int i = chunk.getSectionIndex(y);
        if (i < 0 || i >= chunk.getSectionsCount()) return null;
        return chunk.getSection(i);
    }
}
