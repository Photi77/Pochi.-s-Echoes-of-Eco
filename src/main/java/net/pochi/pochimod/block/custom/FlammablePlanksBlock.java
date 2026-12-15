package net.pochi.pochimod.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** 燃える板材 */
public class FlammablePlanksBlock extends Block {
    public FlammablePlanksBlock(Properties properties) {
        super(properties);
    }

    @Override
    public boolean isFlammable(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return true;
    }

    @Override
    public int getBurnOdds(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return 5;
    }

    @Override
    public int getIgniteOdds(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return 20;
    }
}
