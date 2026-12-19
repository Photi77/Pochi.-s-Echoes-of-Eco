package net.pochi.pochimod.world.feature;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.pochi.pochimod.PochiMod;
import net.pochi.pochimod.world.feature.tree.HuangshanPineFeature;

/**
 * 独自 Feature の型（26.3 からは MapCodec そのものを worldgen/feature_type に登録する）。
 * 設定込みの Feature は ModConfiguredFeatures で worldgen/feature に登録する。
 */
public class ModFeature {
    public static final DeferredRegister<MapCodec<? extends Feature>> FEATURE =
            DeferredRegister.create(Registries.FEATURE_TYPE, PochiMod.MOD_ID);

    // 黄山松（武陵源の柱の上、L-16。形は geo/tree/HuangshanPine、ブロックはバニラのトウヒ）
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<HuangshanPineFeature>> HUANGSHAN_PINE =
            FEATURE.register("huangshan_pine", () -> HuangshanPineFeature.CODEC);

    public static void register(IEventBus eventBus) {
        FEATURE.register(eventBus);
    }
}
