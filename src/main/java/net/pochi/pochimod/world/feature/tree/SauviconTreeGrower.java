package net.pochi.pochimod.world.feature.tree;

import net.minecraft.util.random.Weighted;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.pochi.pochimod.world.feature.ModConfiguredFeatures;

public class SauviconTreeGrower {
    // 旧版：0.2 の確率で SAUVICON_KEY、それ以外は TALL_SAUVICON_KEY
    public static final TreeGrower INSTANCE = new TreeGrower(
        "pochimod_sauvicon",
        WeightedList.of(new Weighted<>(ModConfiguredFeatures.TALL_SAUVICON_KEY, 8), new Weighted<>(ModConfiguredFeatures.SAUVICON_KEY, 2)),
        WeightedList.of(), WeightedList.of(), ModConfiguredFeatures.TALL_SAUVICON_KEY);
}
