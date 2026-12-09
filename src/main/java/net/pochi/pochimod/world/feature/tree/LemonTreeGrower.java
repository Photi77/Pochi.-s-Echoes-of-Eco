package net.pochi.pochimod.world.feature.tree;

import net.minecraft.util.random.Weighted;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.pochi.pochimod.world.feature.ModConfiguredFeatures;

public class LemonTreeGrower {
    // 旧版：0.2 の確率で LEMON_KEY、それ以外は TALL_LEMON_KEY
    public static final TreeGrower INSTANCE = new TreeGrower(
        "pochimod_lemon",
        WeightedList.of(new Weighted<>(ModConfiguredFeatures.TALL_LEMON_KEY, 8), new Weighted<>(ModConfiguredFeatures.LEMON_KEY, 2)),
        WeightedList.of(), WeightedList.of(), ModConfiguredFeatures.TALL_LEMON_KEY);
}
