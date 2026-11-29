package net.pochi.pochimod.block.custom.budding;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BuddingAmethystBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.pochi.pochimod.block.ModBlocks;

public class BuddingJade extends BuddingAmethystBlock {
    public static final int GROWTH_CHANCE = 5;
    private static final Direction[] DIRECTIONS = Direction.values();

    public BuddingJade(BlockBehaviour.Properties p_152726_) {
        super(p_152726_);
    }

    @Override
    public void randomTick(BlockState p_220898_, ServerLevel p_220899_, BlockPos p_220900_, RandomSource p_220901_) {
        if (p_220901_.nextInt(5) == 0) {
            Direction direction = DIRECTIONS[p_220901_.nextInt(DIRECTIONS.length)];
            BlockPos blockpos = p_220900_.relative(direction);
            BlockState blockstate = p_220899_.getBlockState(blockpos);
            Block block = null;
            if (canClusterGrowAtState(blockstate)) {
                block = ModBlocks.JADE.smallBud().get();
            } else if (blockstate.is(ModBlocks.JADE.smallBud().get()) && blockstate.getValue(AmethystClusterBlock.FACING) == direction) {
                block = ModBlocks.JADE.mediumBud().get();
            } else if (blockstate.is(ModBlocks.JADE.mediumBud().get()) && blockstate.getValue(AmethystClusterBlock.FACING) == direction) {
                block = ModBlocks.JADE.largeBud().get();
            } else if (blockstate.is(ModBlocks.JADE.largeBud().get()) && blockstate.getValue(AmethystClusterBlock.FACING) == direction) {
                block = ModBlocks.JADE.cluster().get();
            }

            if (block != null) {
                BlockState blockstate1 = block.defaultBlockState().setValue(AmethystClusterBlock.FACING, direction).setValue(AmethystClusterBlock.WATERLOGGED, Boolean.valueOf(blockstate.getFluidState().getType() == Fluids.WATER));
                p_220899_.setBlockAndUpdate(blockpos, blockstate1);
                super.randomTick(p_220898_,  p_220899_,  p_220900_,  p_220901_);
            }
        }
    }

    @Override
    public boolean isRandomlyTicking(BlockState p_49921_) {
        return true;
    }

    public static boolean canClusterGrowAtState(BlockState p_152735_) {
        return p_152735_.isAir() || p_152735_.is(Blocks.WATER) && p_152735_.getFluidState().getAmount() == 8;
    }
}