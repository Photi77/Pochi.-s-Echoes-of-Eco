package net.pochi.pochimod.world.feature.tree;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.pochi.pochimod.geo.tree.HuangshanPine;
import net.pochi.pochimod.geo.tree.HuangshanPine.Part;
import net.pochi.pochimod.geo.tree.HuangshanPine.Pos;

import java.util.Map;

/**
 * A Huangshan pine (geo/tree/HuangshanPine) of spruce logs and leaves, for the tops of the Wulingyuan pillars
 * (biome pochimod:wulingyuan_peak, docs/BUGS.md L-16). Only the shape is new: the blocks are vanilla's.
 */
public final class HuangshanPineFeature implements Feature {
    public static final HuangshanPineFeature INSTANCE = new HuangshanPineFeature();
    public static final MapCodec<HuangshanPineFeature> CODEC = MapCodec.unit(INSTANCE);

    private HuangshanPineFeature() {}

    @Override
    public MapCodec<HuangshanPineFeature> codec() {
        return CODEC;
    }

    @Override
    public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
        // as a spruce sapling: grass, dirt, podzol, moss... (26.x: #dirt no longer has the grass block)
        if (!Blocks.SPRUCE_SAPLING.defaultBlockState().canSurvive(level, origin)) return false;
        Map<Pos, Part> tree = HuangshanPine.grow(random.nextLong());
        // the logs need room; leaves only go where there is room
        for (var e : tree.entrySet())
            if (e.getValue() != Part.LEAVES && !free(level.getBlockState(at(origin, e.getKey())))) return false;
        Map<Pos, Integer> steps = HuangshanPine.steps(tree, 6);
        BlockState log = Blocks.SPRUCE_LOG.defaultBlockState();
        BlockState leaves = Blocks.SPRUCE_LEAVES.defaultBlockState();
        for (var e : tree.entrySet()) {
            BlockPos p = at(origin, e.getKey());
            switch (e.getValue()) {
                case LOG_Y -> level.setBlock(p, log.setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y), Block.UPDATE_ALL);
                case LOG_X -> level.setBlock(p, log.setValue(RotatedPillarBlock.AXIS, Direction.Axis.X), Block.UPDATE_ALL);
                case LOG_Z -> level.setBlock(p, log.setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z), Block.UPDATE_ALL);
                case LEAVES -> {
                    if (!free(level.getBlockState(p))) continue;
                    int d = Math.max(1, Math.min(LeavesBlock.DECAY_DISTANCE, steps.getOrDefault(e.getKey(), LeavesBlock.DECAY_DISTANCE)));
                    level.setBlock(p, leaves.setValue(LeavesBlock.DISTANCE, d), Block.UPDATE_ALL);
                }
            }
        }
        level.setBlock(origin.below(), Blocks.DIRT.defaultBlockState(), Block.UPDATE_ALL);
        return true;
    }

    private static BlockPos at(BlockPos origin, Pos p) {
        return origin.offset(p.x(), p.y(), p.z());
    }

    private static boolean free(BlockState s) {
        return s.isAir() || s.canBeReplaced() || s.is(BlockTags.LEAVES);
    }
}
