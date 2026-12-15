package net.pochi.pochimod.geo.mc;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseColumn;
import net.pochi.pochimod.geo.mc.mixin.NoiseColumnAccessor;
import org.jspecify.annotations.Nullable;

/**
 * The blocks of one column, for the steps that shape the ground (GeoLandformPlacer.trim, GeoWaterPlacer).
 *
 * 26.4 fills a chunk column by column, the noise, the surface (material) rules and the carvers in one go, so
 * there is no longer a moment when the whole chunk has its noise blocks and not yet its surface. The steps that
 * must come before the surface rules (beds under water get sand and clay, cut landform tops get grass) now
 * change the noise column itself, right before the rules read it: see {@link #of(NoiseColumn)}. The repair after
 * the carvers still works on the chunk: see {@link #of(ChunkAccess, int, int)}.
 */
public interface GeoCells {
    BlockState STONE = Blocks.STONE.defaultBlockState();

    /** The block at y, or null outside the column. In a noise column, the default block (still to be given its surface) reads as stone. */
    @Nullable BlockState get(int y);

    /** Stone is the default block: in a noise column it is left for the surface rules. */
    void set(int y, BlockState state);

    /** Water set here is to flow (scheduled when the chunk is done). */
    void flow(int y);

    /** A column of the chunk; keeps the worldgen heightmaps in step, as later steps read them. */
    static GeoCells of(ChunkAccess chunk, int lx, int lz) {
        return new GeoCells() {
            @Override
            public @Nullable BlockState get(int y) {
                LevelChunkSection s = section(y);
                return s == null ? null : s.getBlockState(lx, y & 15, lz);
            }

            @Override
            public void set(int y, BlockState state) {
                LevelChunkSection s = section(y);
                if (s == null) return;
                s.setBlockState(lx, y & 15, lz, state, false);
                chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.WORLD_SURFACE_WG).update(lx, y, lz, state);
                chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.OCEAN_FLOOR_WG).update(lx, y, lz, state);
            }

            @Override
            public void flow(int y) {
                chunk.markPosForPostProcessing(new BlockPos(chunk.getPos().getMinBlockX() + lx, y, chunk.getPos().getMinBlockZ() + lz));
            }

            private @Nullable LevelChunkSection section(int y) {
                int i = chunk.getSectionIndex(y);
                return i < 0 || i >= chunk.getSectionsCount() ? null : chunk.getSection(i);
            }
        };
    }

    /** A noise column, before the surface rules and the carvers fill the chunk from it. */
    static GeoCells of(NoiseColumn column) {
        NoiseColumnAccessor access = (NoiseColumnAccessor) column;
        return new GeoCells() {
            @Override
            public @Nullable BlockState get(int y) {
                int i = y - column.minBlockY();
                if (i < 0 || i >= column.sizeY()) return null;
                BlockState b = access.pochimod$blocks()[i];
                return b == NoiseColumn.SOLID ? STONE : b;
            }

            @Override
            public void set(int y, BlockState state) {
                int i = y - column.minBlockY();
                if (i < 0 || i >= column.sizeY()) return;
                if (state.isAir()) access.pochimod$blocks()[i] = NoiseColumn.AIR;
                else if (state == STONE) column.setSolid(y);
                else column.setFluid(y, state);       // any other block; it raises the top of the column if need be
                access.pochimod$fluidUpdates().clear(i);
            }

            @Override
            public void flow(int y) {
                int i = y - column.minBlockY();
                if (i >= 0 && i < column.sizeY()) access.pochimod$fluidUpdates().set(i);
            }
        };
    }
}
