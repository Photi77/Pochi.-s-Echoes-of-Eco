package net.pochi.pochimod.geo.mc;

import net.minecraft.core.HolderLookup;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.CarvingMask;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Aquifer;
import net.minecraft.world.level.levelgen.NoiseChunk;
import net.minecraft.world.level.levelgen.NoiseColumn;
import net.minecraft.world.level.levelgen.RandomState;
import net.pochi.pochimod.geo.world.GeoWorld;
import net.pochi.pochimod.world.biome.ModBiomes;
import org.jspecify.annotations.Nullable;

/**
 * The steps of GeoMap round the filling of a chunk (26.4: NoiseBasedChunkGenerator#buildTerrain, which does the
 * noise, the surface rules and the carvers column by column in ChunkTerrainBuilder#fillChunk).
 *
 * In the order of 26.3 and before:
 *   before   - biomes of landforms (worlds that are not "biomes first") and of crystal caverns
 *   column   - landforms cut to their exact shape, then river and lake water: on each noise column, right before
 *              the surface rules read it (see GeoCells)
 *   (vanilla fills the chunk: surface rules and carvers)
 *   after    - landforms, alpine ground, paddies and swamp ponds painted; then the carvers' cuts made again
 *              through what was painted (they came after the painting before 26.4); then beds and banks repaired,
 *              pools refilled, crystal caves, reefs, springs and pits
 */
public final class GeoTerrainPass {
    private record State(GeoWorld world, boolean water) {}

    private static final ThreadLocal<State> CURRENT = new ThreadLocal<>();

    private GeoTerrainPass() {}

    /** Before the chunk is filled; to be ended with {@link #end}. */
    public static void begin(ChunkAccess chunk, GeoWorld world) {
        HolderLookup.RegistryLookup<Biome> registry = GeoBiomes.registry();
        if (registry != null) {
            if (!world.biomesFirst()) GeoSurfaceBiomes.apply(registry, chunk, world);
            registry.get(ModBiomes.CRYSTAL_CAVERN).ifPresent(b -> GeoCavePlacer.biomes(chunk, world, b));
        }
        // as before 26.4: no water without the biome registry (a world being made outside a server)
        CURRENT.set(new State(world, registry != null));
    }

    public static void end() {
        CURRENT.remove();
    }

    /** Called by ChunkTerrainBuilderMixin for each noise column, before the surface rules read it. */
    public static void column(NoiseColumn column, int x, int z) {
        State s = CURRENT.get();
        if (s == null) return;
        GeoCells cells = GeoCells.of(column);
        GeoLandformPlacer.trim(cells, s.world(), x, z);
        if (s.water()) GeoWaterPlacer.place(cells, s.world(), x, z);
    }

    /** After the chunk is filled. */
    public static void after(ChunkAccess chunk, GeoWorld world, RandomState random, NoiseChunk noiseChunk, @Nullable CarvingMask carving) {
        GeoLandformPlacer.paint(chunk, world);
        GeoAlpinePlacer.paint(chunk, world);       // snow and bare rock (landform columns are left alone)
        GeoPaddyPlacer.paddies(chunk, world);      // before the ponds, which keep away from its water and banks
        GeoSwampPlacer.ponds(chunk, world, random);
        recarve(chunk, noiseChunk.aquifer(), carving);
        GeoWaterPlacer.repair(chunk, world);
        GeoLandformPlacer.refillPools(chunk, world);
        GeoCavePlacer.carve(chunk, world);
        GeoReefPlacer.paint(chunk, world);          // after the carvers, which cut the sea floor too
        GeoSpringPlacer.paint(chunk, world);
        GeoPitPlacer.paint(chunk, world);
    }

    /**
     * The carvers' cuts again, as ChunkTerrainBuilder#fillColumn makes them, through blocks painted since: air, or
     * the aquifer's fluid. Water is left alone (rivers were never carved), and so are uncarvable blocks.
     */
    private static void recarve(ChunkAccess chunk, Aquifer aquifer, @Nullable CarvingMask carving) {
        if (carving == null || carving.isEmpty()) return;
        ChunkPos cp = chunk.getPos();
        int minY = Math.max(carving.minY(), chunk.getMinY()), maxY = Math.min(carving.maxY(), chunk.getMaxY());
        for (int lx = 0; lx < 16; lx++)
            for (int lz = 0; lz < 16; lz++) {
                CarvingMask.Column carved = carving.getColumn(lx, lz);
                GeoCells cells = null;
                for (int y = minY; y <= maxY; y++) {
                    if (!carved.isCarved(y)) continue;
                    if (cells == null) cells = GeoCells.of(chunk, lx, lz);
                    BlockState b = cells.get(y);
                    if (b == null || b.isAir() || !b.getFluidState().isEmpty() || b.is(BlockTags.UNCARVABLE)) continue;
                    BlockState fill = aquifer.computeSubstance(cp.getMinBlockX() + lx, y, cp.getMinBlockZ() + lz, 0.0);
                    if (fill == NoiseColumn.SOLID) continue;
                    cells.set(y, fill);
                    if (fill != NoiseColumn.AIR && aquifer.shouldScheduleFluidUpdate()) cells.flow(y);
                }
            }
    }
}
