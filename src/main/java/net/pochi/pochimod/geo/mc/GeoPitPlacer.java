package net.pochi.pochimod.geo.mc;

import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.pochi.pochimod.geo.Noise;
import net.pochi.pochimod.geo.river.TerrainColumn;
import net.pochi.pochimod.geo.world.GeoWorld;
import net.pochi.pochimod.geo.world.WaterPlan;

/**
 * The lava lake in the pit crater at the top of the youngest hotspot island (Kilauea's Halemaumau; see
 * docs/landforms/hotspot.md). The river step makes a lake of the closed pit; in new worlds its water becomes
 * lava. After the carvers and the water repair, so that nothing puts water back. The shape of the ground is
 * not changed; with bare_pit_rim its soil round the lake becomes basalt, as round Halemaumau, so that no plant
 * grows where the lava can set it on fire (docs/BUGS.md L-10).
 */
public final class GeoPitPlacer {
    /** Blocks round the pit that still count as in it (the lake reaches a little up its walls). */
    private static final double MARGIN = 8;
    /** The bare ring beyond MARGIN: RIM ± RIM_WOBBLE blocks wide. Lava lights fire up to 3 blocks away. */
    private static final double RIM = 14, RIM_WOBBLE = 6;
    /** How deep the soil under the bare ring turns to basalt. */
    private static final int SOIL_DEPTH = 4;
    private static final long RIM_SALT = 0x50495452494DL;
    private static final BlockState LAVA = Blocks.LAVA.defaultBlockState();
    private static final BlockState BASALT = Blocks.BASALT.defaultBlockState();
    private static final BlockState[] TOPS = {
            Blocks.SMOOTH_BASALT.defaultBlockState(), Blocks.SMOOTH_BASALT.defaultBlockState(),
            Blocks.SMOOTH_BASALT.defaultBlockState(), Blocks.BASALT.defaultBlockState(), Blocks.BLACKSTONE.defaultBlockState()};

    private GeoPitPlacer() {}

    public static void paint(ChunkAccess chunk, GeoWorld world) {
        if (!world.pitLava()) return;
        ChunkPos cp = chunk.getPos();
        int x0 = cp.getMinBlockX(), z0 = cp.getMinBlockZ();
        boolean rim = world.barePitRim();
        double reach = rim ? MARGIN + RIM + RIM_WOBBLE : MARGIN;
        if (!world.inPit(x0 + 8, z0 + 8, reach + 12)) return;          // 12 > half the chunk's diagonal
        for (int lz = 0; lz < 16; lz++)
            for (int lx = 0; lx < 16; lx++) {
                int x = x0 + lx, z = z0 + lz;
                if (rim && !world.inPit(x, z, MARGIN)) {
                    if (world.inPit(x, z, MARGIN + RIM + RIM_WOBBLE * Noise.perlin(world.seed() ^ RIM_SALT, x / 12.0, z / 12.0)))
                        bare(chunk, world, lx, lz, x, z);
                    continue;
                }
                if (!world.inPit(x, z, MARGIN)) continue;
                WaterPlan plan = WaterPlan.of(world, x, z);
                if (plan == null || plan.kind() != TerrainColumn.Kind.LAKE) {
                    if (rim) bare(chunk, world, lx, lz, x, z);                 // the pit's walls above the lake
                    continue;
                }
                for (int y = plan.fillTo(); y >= plan.fillFrom(); y--) {
                    BlockState s = get(chunk, lx, y, lz);
                    if (s == null || !s.is(Blocks.WATER)) break;
                    set(chunk, lx, y, lz, LAVA);
                }
            }
    }

    /** Turns the soil (dirt, grass, sand...) at the top of the column into basalt. Rock and water stay. */
    private static void bare(ChunkAccess chunk, GeoWorld world, int lx, int lz, int x, int z) {
        int s = (int) Math.floor(world.column(x, z).surfaceY());
        int top = Integer.MIN_VALUE;
        for (int y = s + 8; y >= s - 8; y--) {
            BlockState b = get(chunk, lx, y, lz);
            if (b != null && !b.isAir()) { top = y; break; }
        }
        if (top == Integer.MIN_VALUE) return;
        for (int y = top; y > top - SOIL_DEPTH; y--) {
            BlockState b = get(chunk, lx, y, lz);
            if (b == null || !(b.is(BlockTags.DIRT) || b.is(BlockTags.SAND) || b.is(Blocks.GRAVEL))) break;
            set(chunk, lx, y, lz, y == top ? TOPS[(int) (Noise.hash01(world.seed() ^ RIM_SALT, x, z) * TOPS.length)] : BASALT);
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
