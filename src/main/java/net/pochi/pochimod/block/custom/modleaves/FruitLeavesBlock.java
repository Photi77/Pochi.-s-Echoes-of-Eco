package net.pochi.pochimod.block.custom.modleaves;
import net.minecraft.world.level.block.BonemealSource;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.pochi.pochimod.block.custom.fruits.HangingFruitBlock;

import java.util.function.Supplier;

/** 骨粉を使うと、下に実がぶら下がる葉 */
public class FruitLeavesBlock extends FlammableLeavesBlock implements BonemealableBlock {
    private final Supplier<? extends Block> fruitBlock;

    public FruitLeavesBlock(Properties properties, Supplier<? extends Block> fruitBlock) {
        super(0.02F, properties);
        this.fruitBlock = fruitBlock;
    }


    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, BonemealSource source) {
        return level.getBlockState(pos.below()).isAir();
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
        level.setBlock(pos.below(), HangingFruitBlock.newHangingState(this.fruitBlock.get()), 2);
    }
}
