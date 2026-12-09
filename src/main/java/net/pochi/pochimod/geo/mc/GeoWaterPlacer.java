package net.pochi.pochimod.geo.mc;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.Heightmap;
import net.pochi.pochimod.geo.river.TerrainColumn;
import net.pochi.pochimod.geo.world.GeoWorld;
import net.pochi.pochimod.geo.world.WaterPlan;

/**
 * Places water per block and keeps it in. See WaterPlan for what is filled, cleared and sealed.
 *   place  - right before surface rules run, so beds get the underwater surface (sand, gravel, clay)
 *            and banks the surface of their biome
 *   repair - after the carvers, which may cut caves and ravines through beds and banks
 *
 * Writes through LevelChunkSection to avoid version differences of ChunkAccess#setBlockState,
 * and keeps the worldgen heightmaps in sync so later features see the water surface.
 */
public final class GeoWaterPlacer {
    private static final BlockState WATER = Blocks.WATER.defaultBlockState();
    private static final BlockState AIR = Blocks.AIR.defaultBlockState();

    private GeoWaterPlacer() {}

    public static void place(ChunkAccess chunk, GeoWorld world) {
        new Pass(chunk, world, Blocks.STONE.defaultBlockState(), Blocks.STONE.defaultBlockState(), true).run();
    }

    public static void repair(ChunkAccess chunk, GeoWorld world) {
        new Pass(chunk, world, Blocks.GRAVEL.defaultBlockState(), Blocks.DIRT.defaultBlockState(), false).run();
    }

    /** One pass over a chunk. */
    private record Pass(ChunkAccess chunk, GeoWorld world, BlockState bed, BlockState bank, boolean shape) {

        void run() {
            ChunkPos cp = chunk.getPos();
            int x0 = cp.getMinBlockX(), z0 = cp.getMinBlockZ();
            for (int lz = 0; lz < 16; lz++)
                for (int lx = 0; lx < 16; lx++) {
                    WaterPlan plan = WaterPlan.of(world, x0 + lx, z0 + lz);
                    if (plan == null) continue;
                    seal(plan, lx, lz);
                    if (!plan.hasWater()) continue;
                    fill(plan, lx, lz);
                    if (shape) clear(plan, lx, lz);
                    if (plan.flow()) chunk.markPosForPostProcessing(new BlockPos(x0 + lx, plan.fillTo(), z0 + lz));
                }
        }

        private void seal(WaterPlan plan, int lx, int lz) {
            for (int y = plan.sealFrom(); y <= plan.sealTo(); y++) {
                BlockState s = get(lx, y, lz);
                if (s == null) continue;
                boolean seaWater = !plan.hasWater() && y <= world.settings().seaLevel() && s.is(Blocks.WATER);
                if (s.isAir() || !s.getFluidState().isEmpty() && !seaWater) set(lx, y, lz, plan.hasWater() ? bed : bank);
            }
        }

        private void fill(WaterPlan plan, int lx, int lz) {
            boolean replaceGround = shape && plan.kind() != TerrainColumn.Kind.OCEAN;
            // the aquifer may wall off a shallow sea; above the floor (and any landform on it) it is sea again
            int seaFrom = Integer.MAX_VALUE;
            if (shape && !replaceGround && world.noSeaBarrier()) {
                ChunkPos cp = chunk.getPos();
                seaFrom = (int) Math.floor(world.column(cp.getMinBlockX() + lx, cp.getMinBlockZ() + lz).surfaceY()) + 1;
            }
            for (int y = plan.fillFrom(); y <= plan.fillTo(); y++) {
                BlockState s = get(lx, y, lz);
                if (s == null || s.is(Blocks.BEDROCK) || s == WATER) continue;
                if (replaceGround || s.isAir() || y >= seaFrom) set(lx, y, lz, WATER);
            }
        }

        private void clear(WaterPlan plan, int lx, int lz) {
            for (int y = plan.fillTo() + 1; y <= plan.clearTo(); y++) {
                BlockState s = get(lx, y, lz);
                if (s == null || s.isAir()) break;
                set(lx, y, lz, AIR);
            }
        }

        private BlockState get(int lx, int y, int lz) {
            LevelChunkSection s = section(y);
            return s == null ? null : s.getBlockState(lx, y & 15, lz);
        }

        private void set(int lx, int y, int lz, BlockState state) {
            LevelChunkSection s = section(y);
            if (s == null) return;
            s.setBlockState(lx, y & 15, lz, state, false);
            chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.WORLD_SURFACE_WG).update(lx, y, lz, state);
            chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.OCEAN_FLOOR_WG).update(lx, y, lz, state);
        }

        private LevelChunkSection section(int y) {
            int i = chunk.getSectionIndex(y);
            return i < 0 || i >= chunk.getSectionsCount() ? null : chunk.getSection(i);
        }
    }
}
