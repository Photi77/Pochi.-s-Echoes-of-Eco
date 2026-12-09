package net.pochi.pochimod.world.feature.misk;
import net.minecraft.world.item.DyeColor;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.pochi.pochimod.world.feature.PlaceContext;

import com.google.common.collect.ImmutableList;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.synth.Noise;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;

import java.util.Random;

public class MtTenchiFeature implements Feature {

    // 旧 PerlinSimplexNoise(rand, [0]) と同じ（バニラの BIOME_INFO_NOISE と同じ置き換え）
    private final Noise noiseGenerator = new SimplexNoise(new WorldgenRandom(new LegacyRandomSource(0L)), true);
    Random random = new Random();

    BlockState[] baseBlocks = new BlockState[] {
            Blocks.SANDSTONE.defaultBlockState(),
            Blocks.DYED_TERRACOTTA.pick(DyeColor.YELLOW).defaultBlockState()
    };

    BlockState[] midBlocks = new BlockState[] {
            Blocks.DIRT.defaultBlockState(),
            Blocks.MOSSY_COBBLESTONE.defaultBlockState(),
            Blocks.MOSS_BLOCK.defaultBlockState(),
    };

    BlockState[] surfaceBlocks = new BlockState[] {
            Blocks.GRASS_BLOCK.defaultBlockState(),
            Blocks.DIRT.defaultBlockState()
    };
    public static final MtTenchiFeature INSTANCE = new MtTenchiFeature();
    public static final MapCodec<MtTenchiFeature> CODEC = MapCodec.unit(INSTANCE);

    public MtTenchiFeature() {
    }

    @Override
    public MapCodec<MtTenchiFeature> codec() {
        return CODEC;
    }

    @Override
    public boolean place(WorldGenLevel level, ChunkGenerator chunkGenerator, RandomSource random, BlockPos origin) {
        return place(new PlaceContext<Void>(level, chunkGenerator, random, origin, null));
    }

    //少しリアルになった
    public boolean place(PlaceContext<Void> context) {
        // ワールド情報と乱数の取得
        WorldGenLevel world = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();

        // 高台のベース高さと変動範囲
        int startHeight = 0;
        int baseHeight = 120;                    // ベースとなる高さ
        int maxHeightVariation = 10;             // 最大高さの変動
        int maxRadius = 9;                      // 麓の最大半径
        int topRadius = 4;                       // 頂上の半径

        // ノイズのスケール設定
        double noiseScale = 0.01;                // ノイズスケールで滑らかさを調整

        // 高台の生成ループ
        for (int y = startHeight; y < baseHeight + maxHeightVariation; y++) {
            // 現在の高さに基づいて半径を線形に補間
            double heightFactor = (double)(baseHeight + maxHeightVariation - y) / (baseHeight + maxHeightVariation - startHeight);
            int currentRadius = (int)(topRadius + (maxRadius - topRadius) * heightFactor);

            for (int dx = -currentRadius; dx <= currentRadius; dx++) {
                for (int dz = -currentRadius; dz <= currentRadius; dz++) {
                    // 外周にノイズを適用
                    if (dx * dx + dz * dz <= currentRadius * currentRadius) {
                        // ノイズで外周の位置をわずかに変動
                        double noiseValue = noiseGenerator.get((origin.getX() + dx) * noiseScale, (origin.getZ() + dz)  * noiseScale);
                        int heightVariation = (int)(maxHeightVariation * noiseValue);
                        BlockPos newPos = origin.offset(dx, y + heightVariation, dz);
                        if(world.getBlockState(newPos).is(Blocks.AIR) || world.getBlockState(newPos).is(Blocks.GRASS_BLOCK)) {
                            if (y < baseHeight + maxHeightVariation - 10) {
                                world.setBlock(newPos, baseBlocks[random.nextInt(baseBlocks.length)], 2);
                            } else if (y < baseHeight + maxHeightVariation - 1) {
                                world.setBlock(newPos, midBlocks[random.nextInt(midBlocks.length)], 2);
                            } else {
                                world.setBlock(newPos, surfaceBlocks[random.nextInt(surfaceBlocks.length)], 2);
                            }
                        }
                    }
                }
            }
        }
        return true;
    }
}