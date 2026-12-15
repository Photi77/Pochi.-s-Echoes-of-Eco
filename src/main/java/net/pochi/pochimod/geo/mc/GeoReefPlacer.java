package net.pochi.pochimod.geo.mc;

import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeResolver;
import net.minecraft.world.level.biome.Biomes;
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

    /** Out to this far past the reef flat the sea is warm; out to HALO lukewarm (blocks). */
    private static final double WARM_PAD = 64, HALO = 320;

    private GeoReefPlacer() {}

    /**
     * The sea round coral reefs: the climate of vanilla oceans does not know where reefs grow (they follow
     * ClimateField.seaWarmth), so in new worlds the ocean biomes there become warm_ocean, and lukewarm (deep
     * lukewarm over deep ocean) round that. Only ocean biomes are changed, and none to a colder one: islands,
     * beaches and caves keep theirs. Done before the surface rules, which look at it.
     */
    public static void biomes(ChunkAccess chunk, GeoWorld world, Holder<Biome> warm, Holder<Biome> lukewarm, Holder<Biome> deepLukewarm) {
        if (!world.reefSea()) return;
        ChunkPos cp = chunk.getPos();
        int qx0 = QuartPos.fromBlock(cp.getMinBlockX()), qz0 = QuartPos.fromBlock(cp.getMinBlockZ());
        int[] zone = new int[16];                              // 0 none, 1 lukewarm, 2 warm
        boolean any = false;
        for (int i = 0; i < 16; i++) {
            int x = QuartPos.toBlock(qx0 + (i & 3)) + 2, z = QuartPos.toBlock(qz0 + (i >> 2)) + 2;
            double d = world.reefDistance(x, z, HALO);
            zone[i] = d <= WARM_PAD ? 2 : d <= HALO ? 1 : 0;
            any |= zone[i] != 0;
        }
        if (!any) return;
        BiomeResolver swap = (x, y, z) -> {   // 26.4: asked per block; the zone stays per quart
            Holder<Biome> b = GeoLandformPlacer.storedBiome(chunk, x, y, z);
            int k = zone[(QuartPos.fromBlock(x) - qx0) + 4 * (QuartPos.fromBlock(z) - qz0)];
            if (k == 0 || !b.is(BiomeTags.IS_OCEAN) || b.is(Biomes.WARM_OCEAN)) return b;
            if (k == 2) return warm;
            if (b.is(Biomes.LUKEWARM_OCEAN) || b.is(Biomes.DEEP_LUKEWARM_OCEAN)) return b;
            return b.is(BiomeTags.IS_DEEP_OCEAN) ? deepLukewarm : lukewarm;
        };
        chunk.fillBiomes(swap);
    }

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
