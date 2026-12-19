package net.pochi.pochimod.datagen;

import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.pochi.pochimod.world.feature.ModConfiguredFeatures;
import net.pochi.pochimod.world.feature.ModPlacedFeatures;

/**
 * 地物・配置（ワールドのデータパックレジストリ）。DataGenerators で createWorldRegistryObjects に渡す。
 * バイオームは datagen で作らず、src/main/resources に手で書く（ModBiomes）
 */
public final class ModWorldGenProvider {
    private ModWorldGenProvider() {}

    public static final RegistrySetBuilder BUILDER = new RegistrySetBuilder()
            .add(Registries.FEATURE, ModConfiguredFeatures::bootstrap)
            .add(Registries.PLACED_FEATURE, ModPlacedFeatures::bootstrap);
}
