package net.pochi.pochimod.world.feature;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;

/**
 * 26.3 で無くなった FeaturePlaceContext の代わり。
 * Feature#place の引数をまとめ、独自 Feature の中身を旧版と同じ書き方のまま使えるようにする。
 */
public record PlaceContext<C>(WorldGenLevel level, ChunkGenerator chunkGenerator, RandomSource random, BlockPos origin, C config) {
}
