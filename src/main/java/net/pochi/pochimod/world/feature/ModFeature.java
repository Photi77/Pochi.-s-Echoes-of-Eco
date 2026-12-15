package net.pochi.pochimod.world.feature;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.pochi.pochimod.PochiMod;
import net.pochi.pochimod.world.feature.misk.*;

/**
 * 独自 Feature の型（26.3 からは MapCodec そのものを worldgen/feature_type に登録する）。
 * 設定込みの Feature は ModConfiguredFeatures で worldgen/feature に登録する。
 */
public class ModFeature {
    public static final DeferredRegister<MapCodec<? extends Feature>> FEATURE =
            DeferredRegister.create(Registries.FEATURE_TYPE, PochiMod.MOD_ID);

    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<CalciteSpikeFeature>> CALCITE_PILLAR =
            FEATURE.register("calcite_pillar", () -> CalciteSpikeFeature.CODEC);

    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<HighPlatformFeature>> HIGH_PLATFORM =
            FEATURE.register("high_platform", () -> HighPlatformFeature.CODEC);

    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<MtTenchiFeature>> MTTENSHI_PLATFORM =
            FEATURE.register("mttenshi_platform", () -> MtTenchiFeature.CODEC);

    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<StoneLowPeackFeature>> LOW_STONE_PECK =
            FEATURE.register("low_stone_peck", () -> StoneLowPeackFeature.CODEC);

    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<PointyRockFeature>> POINTY_ROCK =
            FEATURE.register("pointy_rock", () -> PointyRockFeature.CODEC);

    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<PamukaleLakeFeature>> PAMUKALE_LAKE =
            FEATURE.register("pamukale_lake", () -> PamukaleLakeFeature.CODEC);

    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<GuyanaLakeFeature>> GUYANA_LAKE =
            FEATURE.register("guyana_lake", () -> GuyanaLakeFeature.CODEC);

    // 石柱生成機能
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<StonePillarFeature>> STONE_PILLAR =
            FEATURE.register("stone_pillar", () -> StonePillarFeature.CODEC);

    // 天然橋生成機能
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<NaturalBridgeFeature>> NATURAL_BRIDGE =
            FEATURE.register("natural_bridge", () -> NaturalBridgeFeature.CODEC);

    // 黄山松（武陵源の柱の上、L-16。形は geo/tree/HuangshanPine、ブロックはバニラのトウヒ）
    public static final DeferredHolder<MapCodec<? extends Feature>, MapCodec<net.pochi.pochimod.world.feature.tree.HuangshanPineFeature>> HUANGSHAN_PINE =
            FEATURE.register("huangshan_pine", () -> net.pochi.pochimod.world.feature.tree.HuangshanPineFeature.CODEC);

    public static void register(IEventBus eventBus) {
        FEATURE.register(eventBus);
    }
}
