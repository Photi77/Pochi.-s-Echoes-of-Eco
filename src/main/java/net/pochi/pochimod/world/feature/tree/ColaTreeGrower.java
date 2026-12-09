package net.pochi.pochimod.world.feature.tree;

import net.minecraft.util.random.Weighted;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.pochi.pochimod.world.feature.ModConfiguredFeatures;

public class ColaTreeGrower {
    public static final TreeGrower INSTANCE = new TreeGrower(
        "pochimod_cola", WeightedList.of(ModConfiguredFeatures.COLA_KEY), WeightedList.of(), WeightedList.of(), ModConfiguredFeatures.COLA_KEY);
}
