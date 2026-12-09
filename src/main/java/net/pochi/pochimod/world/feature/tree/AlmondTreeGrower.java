package net.pochi.pochimod.world.feature.tree;

import net.minecraft.util.random.Weighted;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.pochi.pochimod.world.feature.ModConfiguredFeatures;

public class AlmondTreeGrower {
    public static final TreeGrower INSTANCE = new TreeGrower(
        "pochimod_almond", WeightedList.of(ModConfiguredFeatures.ALMOND_KEY), WeightedList.of(), WeightedList.of(), ModConfiguredFeatures.ALMOND_KEY);
}
