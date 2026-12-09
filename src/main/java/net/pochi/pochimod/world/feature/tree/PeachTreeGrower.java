package net.pochi.pochimod.world.feature.tree;

import net.minecraft.util.random.Weighted;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.pochi.pochimod.world.feature.ModConfiguredFeatures;

public class PeachTreeGrower {
    // 旧版：0.2 の確率で PEACH_KEY、それ以外は TALL_PEACH_KEY
    public static final TreeGrower INSTANCE = new TreeGrower(
        "pochimod_peach",
        WeightedList.of(new Weighted<>(ModConfiguredFeatures.TALL_PEACH_KEY, 8), new Weighted<>(ModConfiguredFeatures.PEACH_KEY, 2)),
        WeightedList.of(), WeightedList.of(), ModConfiguredFeatures.TALL_PEACH_KEY);
}
