package net.pochi.pochimod.world.feature.tree;

import net.minecraft.util.random.Weighted;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.pochi.pochimod.world.feature.ModConfiguredFeatures;

public class PlumTreeGrower {
    // 旧版：0.2 の確率で PLUM_KEY、それ以外は TALL_PLUM_KEY
    public static final TreeGrower INSTANCE = new TreeGrower(
        "pochimod_plum",
        WeightedList.of(new Weighted<>(ModConfiguredFeatures.TALL_PLUM_KEY, 8), new Weighted<>(ModConfiguredFeatures.PLUM_KEY, 2)),
        WeightedList.of(), WeightedList.of(), ModConfiguredFeatures.TALL_PLUM_KEY);
}
