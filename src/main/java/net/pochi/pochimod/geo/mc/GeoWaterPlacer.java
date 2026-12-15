package net.pochi.pochimod.geo.mc;

import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.pochi.pochimod.geo.river.TerrainColumn;
import net.pochi.pochimod.geo.world.GeoWorld;
import net.pochi.pochimod.geo.world.WaterPlan;

/**
 * Places water per block and keeps it in. See WaterPlan for what is filled, cleared and sealed.
 *   place  - right before surface rules run, so beds get the underwater surface (sand, gravel, clay)
 *            and banks the surface of their biome. 26.4: on the noise column of each block column (GeoCells)
 *   repair - after the carvers, which may cut caves and ravines through beds and banks
 *
 * Writes through GeoCells, which keeps the worldgen heightmaps in sync so later features see the water surface.
 */
public final class GeoWaterPlacer {
    private static final BlockState WATER = Blocks.WATER.defaultBlockState();
    private static final BlockState AIR = Blocks.AIR.defaultBlockState();
    private static final Pass PLACE = new Pass(Blocks.STONE.defaultBlockState(), Blocks.STONE.defaultBlockState(), true);
    private static final Pass REPAIR = new Pass(Blocks.GRAVEL.defaultBlockState(), Blocks.DIRT.defaultBlockState(), false);

    private GeoWaterPlacer() {}

    public static void place(GeoCells cells, GeoWorld world, int x, int z) {
        PLACE.column(cells, world, x, z);
    }

    public static void repair(ChunkAccess chunk, GeoWorld world) {
        ChunkPos cp = chunk.getPos();
        int x0 = cp.getMinBlockX(), z0 = cp.getMinBlockZ();
        for (int lz = 0; lz < 16; lz++)
            for (int lx = 0; lx < 16; lx++) REPAIR.column(GeoCells.of(chunk, lx, lz), world, x0 + lx, z0 + lz);
    }

    /** One pass, column by column. */
    private record Pass(BlockState bed, BlockState bank, boolean shape) {

        void column(GeoCells cells, GeoWorld world, int x, int z) {
            WaterPlan plan = WaterPlan.of(world, x, z);
            if (plan == null) return;
            seal(cells, world, plan);
            if (!plan.hasWater()) return;
            fill(cells, world, plan, x, z);
            if (shape) clear(cells, plan);
            if (plan.flow()) cells.flow(plan.fillTo());
        }

        private void seal(GeoCells cells, GeoWorld world, WaterPlan plan) {
            for (int y = plan.sealFrom(); y <= plan.sealTo(); y++) {
                BlockState s = cells.get(y);
                if (s == null) continue;
                boolean seaWater = !plan.hasWater() && y <= world.settings().seaLevel() && s.is(Blocks.WATER);
                if (s.isAir() || !s.getFluidState().isEmpty() && !seaWater) cells.set(y, plan.hasWater() ? bed : bank);
            }
        }

        private void fill(GeoCells cells, GeoWorld world, WaterPlan plan, int x, int z) {
            boolean replaceGround = shape && plan.kind() != TerrainColumn.Kind.OCEAN;
            // the aquifer may wall off a shallow sea; above the floor (and any landform on it) it is sea again
            int seaFrom = Integer.MAX_VALUE;
            if (shape && !replaceGround && world.noSeaBarrier()) {
                seaFrom = (int) Math.floor(world.column(x, z).surfaceY()) + 1;
            }
            for (int y = plan.fillFrom(); y <= plan.fillTo(); y++) {
                BlockState s = cells.get(y);
                if (s == null || s.is(Blocks.BEDROCK) || s == WATER) continue;
                if (replaceGround || s.isAir() || y >= seaFrom) cells.set(y, WATER);
            }
        }

        private void clear(GeoCells cells, WaterPlan plan) {
            for (int y = plan.fillTo() + 1; y <= plan.clearTo(); y++) {
                BlockState s = cells.get(y);
                if (s == null || s.isAir()) break;
                cells.set(y, AIR);
            }
        }
    }
}
