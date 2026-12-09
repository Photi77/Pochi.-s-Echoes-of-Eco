package net.pochi.pochimod.datagen;

import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.pochi.pochimod.world.biome.ModBiomes;
import net.pochi.pochimod.world.feature.ModConfiguredFeatures;
import net.pochi.pochimod.world.feature.ModPlacedFeatures;

/** 地物・配置・バイオーム（ワールドのデータパックレジストリ）。DataGenerators で createWorldRegistryObjects に渡す */
public final class ModWorldGenProvider {
    private ModWorldGenProvider() {}

    public static final RegistrySetBuilder BUILDER = new RegistrySetBuilder()
            .add(Registries.FEATURE, ModConfiguredFeatures::bootstrap)
            .add(Registries.BIOME, ModBiomes::bootstrap)
            .add(Registries.PLACED_FEATURE, ModPlacedFeatures::bootstrap);
}
