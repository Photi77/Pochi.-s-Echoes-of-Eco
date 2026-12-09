package net.pochi.pochimod.world.feature.tree;

import net.minecraft.util.random.Weighted;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.pochi.pochimod.world.feature.ModConfiguredFeatures;

public class KiwiTreeGrower {
    // 旧版：0.2 の確率で KIWI_KEY、それ以外は TALL_KIWI_KEY
    public static final TreeGrower INSTANCE = new TreeGrower(
        "pochimod_kiwi",
        WeightedList.of(new Weighted<>(ModConfiguredFeatures.TALL_KIWI_KEY, 8), new Weighted<>(ModConfiguredFeatures.KIWI_KEY, 2)),
        WeightedList.of(), WeightedList.of(), ModConfiguredFeatures.TALL_KIWI_KEY);
}
