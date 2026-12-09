package net.pochi.pochimod.world.feature.misk;

import com.mojang.serialization.MapCodec;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.pochi.pochimod.world.feature.PlaceContext;
import net.pochi.pochimod.world.feature.config.StateConfig;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;

import java.util.Random;

public class GuyanaLakeFeature implements Feature {
    Random random = new Random();
    private static final BlockState AIR = Blocks.CAVE_AIR.defaultBlockState();
    public static final MapCodec<GuyanaLakeFeature> CODEC = StateConfig.CODEC.xmap(GuyanaLakeFeature::new, f -> f.config);

    private final StateConfig config;

    public GuyanaLakeFeature(StateConfig config) {
        this.config = config;
    }

    @Override
    public MapCodec<GuyanaLakeFeature> codec() {
        return CODEC;
    }

    @Override
    public boolean place(WorldGenLevel level, ChunkGenerator chunkGenerator, RandomSource random, BlockPos origin) {
        return place(new PlaceContext<>(level, chunkGenerator, random, origin, this.config));
    }

    public boolean place(PlaceContext<StateConfig> context) {
        BlockPos pos = context.origin();
        LevelAccessor level = context.level();

        // 池の半径を設定（例：3～5のランダムな半径）
        int radius = 3 + random.nextInt(3);
        int depth = 2 + random.nextInt(3); // 池の深さ（例：2～3の深さ）

        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                double distance = Math.sqrt(x * x + z * z);

                // 池の範囲内でのみブロックを配置

                    for (int y = -depth; y <= 0; y++) {
                        BlockPos currentPos = pos.offset(x, y, z);
                        if (distance < radius) {
                            level.setBlock(currentPos, Blocks.WATER.defaultBlockState(), 3);
                        } else {
                            level.setBlock(currentPos, Blocks.MUD.defaultBlockState(), 3);
                        }

                    }
                }
            }

        return true;
    }
}