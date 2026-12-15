package net.pochi.pochimod.world.feature.trunkplacers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;
import net.pochi.pochimod.world.feature.ModTrunkPlacerTypes;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

/**
 * 縄文杉を模した太幹トランクプレーサー。
 * 蛇行・先細り・枝分かれで有機的なランダム形状を生成する。
 */
public class YakusugiTrunkPlacer extends TrunkPlacer {

    public static final MapCodec<YakusugiTrunkPlacer> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.intRange(0, 32).fieldOf("base_height").forGetter(p -> p.baseHeight),
                    Codec.intRange(0, 24).fieldOf("height_rand_a").forGetter(p -> p.heightRandA),
                    Codec.intRange(0, 24).fieldOf("height_rand_b").forGetter(p -> p.heightRandB),
                    Codec.intRange(1, 8).fieldOf("trunk_size").forGetter(p -> p.trunkSize)
            ).apply(instance, YakusugiTrunkPlacer::new));

    private final int trunkSize;

    public YakusugiTrunkPlacer(int baseHeight, int heightRandA, int heightRandB, int trunkSize) {
        super(baseHeight, heightRandA, heightRandB);
        this.trunkSize = trunkSize;
    }

    @Override
    protected TrunkPlacerType<?> type() {
        return ModTrunkPlacerTypes.YAKUSUGI_TRUNK.get();
    }

    @Override
    public List<FoliagePlacer.FoliageAttachment> placeTrunk(WorldGenLevel level,
                                                            BiConsumer<BlockPos, BlockState> blockSetter,
                                                            RandomSource random, int height,
                                                            BlockPos startPos, TreeFeature config) {
        List<FoliagePlacer.FoliageAttachment> attachments = new ArrayList<>();
        int driftX = 0;
        int driftZ = 0;
        int branchCount = 0;
        int maxBranches = trunkSize;

        for (int y = 0; y < height; y++) {
            // 3ブロックごとに蛇行（±2 以内に制限）
            if (y % 3 == 0 && y > 0) {
                driftX = Math.clamp(driftX + (random.nextInt(3) - 1), -2, 2);
                driftZ = Math.clamp(driftZ + (random.nextInt(3) - 1), -2, 2);
            }

            // 高さによる幹の太さ変化（先細り）
            int size;
            if (y < height / 3) {
                size = trunkSize;
            } else if (y < height * 2 / 3) {
                size = Math.max(1, trunkSize - 1);
            } else {
                size = Math.max(1, trunkSize - 2);
            }
            int currentHalf = size / 2;

            // 幹ブロック配置
            for (int x = -currentHalf; x < currentHalf; x++) {
                for (int z = -currentHalf; z < currentHalf; z++) {
                    placeLog(level, blockSetter, random, startPos.offset(driftX + x, y, driftZ + z), config);
                }
            }

            // 枝分かれ（y > height/2 かつ 25%の確率、最大 trunkSize 本まで）
            if (y > height / 2 && random.nextInt(4) == 0 && branchCount < maxBranches) {
                Direction dir = Direction.Plane.HORIZONTAL.getRandomDirection(random);
                int branchLen = 2 + random.nextInt(3); // 2〜4ブロック
                BlockPos branchTip = startPos.offset(driftX, y, driftZ);
                for (int i = 1; i <= branchLen; i++) {
                    branchTip = startPos.offset(driftX + dir.getStepX() * i, y, driftZ + dir.getStepZ() * i);
                    placeLog(level, blockSetter, random, branchTip, config);
                }
                attachments.add(new FoliagePlacer.FoliageAttachment(branchTip, 0, false));
                branchCount++;
            }
        }

        // 頂上に葉付着点（蛇行後の中央位置）
        BlockPos top = startPos.offset(driftX, height, driftZ);
        attachments.add(new FoliagePlacer.FoliageAttachment(top, 0, false));

        return attachments;
    }
}
