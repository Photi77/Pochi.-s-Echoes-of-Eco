package net.pochi.pochimod.world.feature;

import com.google.common.base.Suppliers;
import com.google.common.collect.ImmutableList;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.random.WeightedList;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.GeodeBlockSettings;
import net.minecraft.world.level.levelgen.GeodeCrackSettings;
import net.minecraft.world.level.levelgen.GeodeLayerSettings;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.BlockReplacement;
import net.minecraft.world.level.levelgen.feature.GeodeFeature;
import net.minecraft.world.level.levelgen.feature.OreFeature;
import net.minecraft.world.level.levelgen.feature.SimpleBlockFeature;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.data.worldgen.BlockStateProviders;
import net.pochi.pochimod.world.feature.config.StateConfig;
import net.pochi.pochimod.world.feature.misk.*;
import net.minecraft.world.level.levelgen.feature.featuresize.TwoLayersFeatureSize;
import net.minecraft.world.level.levelgen.feature.foliageplacers.BlobFoliagePlacer;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.RandomizedIntStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider;
import net.minecraft.world.level.levelgen.feature.treedecorators.AttachedToLeavesDecorator;
import net.minecraft.world.level.levelgen.feature.treedecorators.LeaveVineDecorator;
import net.minecraft.world.level.levelgen.feature.treedecorators.TrunkVineDecorator;
import net.minecraft.world.level.levelgen.feature.trunkplacers.StraightTrunkPlacer;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockMatchTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;
import net.pochi.pochimod.PochiMod;
import net.pochi.pochimod.block.ModBlocks;
import net.pochi.pochimod.block.custom.fruits.*;
import net.pochi.pochimod.world.feature.config.PointyRockConfig;
import net.pochi.pochimod.world.feature.treedecorators.AlmondDecorator;
import net.pochi.pochimod.world.feature.treedecorators.CoffeeDecorator;
import net.pochi.pochimod.world.feature.treedecorators.ColaDecorator;
import net.pochi.pochimod.world.feature.treedecorators.DurianDecorator;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

public class ModConfiguredFeatures {


    //test
    public static final ResourceKey<Feature> ROCKY_STONE_BOULDER = registerKey("rocky_stone_boulder");


    public static final ResourceKey<Feature> SAUVICON_KEY = registerKey("cabernet_sauvignon");
    public static final ResourceKey<Feature> TALL_SAUVICON_KEY = registerKey("tall_cabernet_sauvignon");
    public static final ResourceKey<Feature> MAPLE_KEY = registerKey("maple");
    public static final ResourceKey<Feature> CINNAMON_KEY = registerKey("cinnamon");
    public static final ResourceKey<Feature> COLA_KEY = registerKey("cola");
    public static final ResourceKey<Feature> LEMON_KEY = registerKey("lemon");
    public static final ResourceKey<Feature> TALL_LEMON_KEY = registerKey("tall_lemon");
    public static final ResourceKey<Feature> PLUM_KEY = registerKey("plum");
    public static final ResourceKey<Feature> TALL_PLUM_KEY = registerKey("tall_plum");
    public static final ResourceKey<Feature> CHERRY_KEY = registerKey("cherry");
    public static final ResourceKey<Feature> TALL_CHERRY_KEY = registerKey("tall_cherry");
    public static final ResourceKey<Feature> BANANA_KEY = registerKey("banana");
    public static final ResourceKey<Feature> TALL_BANANA_KEY = registerKey("tall_banana");
    public static final ResourceKey<Feature> COCONUT_KEY = registerKey("coconut");
    public static final ResourceKey<Feature> TALL_COCONUT_KEY = registerKey("tall_coconut");
    public static final ResourceKey<Feature> PEACH_KEY = registerKey("peach");
    public static final ResourceKey<Feature> TALL_PEACH_KEY = registerKey("tall_peach");
    public static final ResourceKey<Feature> ALMOND_KEY = registerKey("almond");
    public static final ResourceKey<Feature> DURIAN_KEY = registerKey("durian");
    public static final ResourceKey<Feature> COFFEE_KEY = registerKey("coffee");
    public static final ResourceKey<Feature> KIWI_KEY = registerKey("kiwi");
    public static final ResourceKey<Feature> TALL_KIWI_KEY = registerKey("tall_kiwi");



    public static final ResourceKey<Feature> OVERWORLD_CHROMITE_ORE_KEY = registerKey("overworld_chromite_ore");
    public static final ResourceKey<Feature> NETHER_CHROMITE_ORE_KEY = registerKey("nether_chromite_ore");

    public static final ResourceKey<Feature> OVERWORLD_ALUNITE_ORE_KEY = registerKey("overworld_alunite_ore");
    public static final ResourceKey<Feature> NETHER_ALUNITE_ORE_KEY = registerKey("nether_alunite_ore");

    public static final ResourceKey<Feature> OVERWORLD_FLUORITE_ORE_KEY = registerKey("overworld_fluorite_ore");
    public static final ResourceKey<Feature> NETHER_FLUORITE_ORE_KEY = registerKey("nether_fluorite_ore");

    public static final ResourceKey<Feature> OVERWORLD_BAUXITE_ORE_KEY = registerKey("overworld_bauxite_ore");
    public static final ResourceKey<Feature> NETHER_BAUXITE_ORE_KEY = registerKey("nether_bauxite_ore");

    public static final ResourceKey<Feature> OVERWORLD_TITANIUM_ORE_KEY = registerKey("overworld_titanium_ore");
    public static final ResourceKey<Feature> NETHER_TITANIUM_ORE_KEY = registerKey("nether_titanium_ore");

    public static final ResourceKey<Feature> OVERWORLD_MAGUNESIUM_ORE_KEY = registerKey("overworld_magunesium_ore");
    public static final ResourceKey<Feature> NETHER_MAGUNESIUM_ORE_KEY = registerKey("nether_magunesium_ore");

    public static final ResourceKey<Feature> OVERWORLD_VANADIUM_ORE_KEY = registerKey("overworld_vanadium_ore");
    public static final ResourceKey<Feature> NETHER_VANADIUM_ORE_KEY = registerKey("nether_vanadium_ore");

    public static final ResourceKey<Feature> TEA_BUSH_KEY = registerKey("tea_bush");
    public static final ResourceKey<Feature> OLIVE_BUSH_KEY = registerKey("olive_bush");
    public static final ResourceKey<Feature> BLUE_BERRY_BUSH_KEY = registerKey("blue_berry_bush");
    public static final ResourceKey<Feature> HOP_BUSH_KEY = registerKey("hop_bush");
    public static final ResourceKey<Feature> PEPPER_BUSH_KEY = registerKey("pepper_bush");

    public static final ResourceKey<Feature> QUEEN_OF_NIGHT_KEY = registerKey("queen_of_night");
    public static final ResourceKey<Feature> ROSE_KEY = registerKey("rose");
    public static final ResourceKey<Feature> CAMOMILE_KEY = registerKey("camomile");
    public static final ResourceKey<Feature> THYME_KEY = registerKey("thyme");
    public static final ResourceKey<Feature> OREGANO_KEY = registerKey("oregano");

    public static final ResourceKey<Feature> SEED_PLAIN_KEY = registerKey("seed_plain_key");

    public static final ResourceKey<Feature> SEED_JUNGLE_KEY = registerKey("seed_jungle_key");

    public static final ResourceKey<Feature> SEED_TAIGA_KEY = registerKey("seed_taiga_key");

    public static final ResourceKey<Feature> SEED_SAVANNA_KEY = registerKey("seed_savanna_key");

    public static final ResourceKey<Feature> CALCITE_PILLAR_KEY = registerKey("calcite_pillar");
    public static final ResourceKey<Feature> LOW_PECK_KEY = registerKey("low_peck");
    public static final ResourceKey<Feature> POINTY_ROCK_KEY = registerKey("pointy_rock");
    public static final ResourceKey<Feature> PAMUKALE_LAKE_KEY = registerKey("pamukale_lake");
    public static final ResourceKey<Feature> GUYANA_LAND = registerKey("guyana_land");
    public static final ResourceKey<Feature> TENSHI_LAND = registerKey("tenshi_land");
    public static final ResourceKey<Feature> GUYANA_LAKE = registerKey("guyana_lake");

    //public static final ResourceKey<Feature> JUNGLE_PILLAR = registerKey("jungle_pillar");

    public static final ResourceKey<Feature> STONE_PILLAR_CONFIGURED = registerKey("stone_pillar_configured");

    public static final ResourceKey<Feature> NATURAL_BRIDGE_CONFIGURED = registerKey("natural_bridge_configured");

    public static final ResourceKey<Feature> CINNABAR_GEODE = registerKey("cinnabar_geode");
    public static final ResourceKey<Feature> BLACK_DIAMOND_GEODE = registerKey("black_diamond_geode");
    public static final ResourceKey<Feature> YELLOW_DIAMOND_GEODE = registerKey("yellow_diamond_geode");
    public static final ResourceKey<Feature> MORGANITE_GEODE = registerKey("morganite_geode");
    public static final ResourceKey<Feature> GOSHENITE_GEODE = registerKey("goshenite_geode");
    public static final ResourceKey<Feature> RUTILE_GEODE = registerKey("rutile_geode");
    public static final ResourceKey<Feature> JADE_GEODE = registerKey("jade_geode");
    public static final ResourceKey<Feature> EUCLASE_GEODE = registerKey("euclase_geode");
    public static final ResourceKey<Feature> ALEXANDRITE_GEODE = registerKey("alexandrite_geode");
    public static final ResourceKey<Feature> PHOSPHOPHYLITE_GEODE = registerKey("phosphophylite_geode");




    //クローム
    public static final Supplier<List<BlockReplacement>> OVERWORLD_CHROMITE_ORES = Suppliers.memoize(() -> List.of(
            BlockReplacement.replace(new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES), ModBlocks.CHROMITE_ORE.get().defaultBlockState()),
            BlockReplacement.replace(new TagMatchTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES), ModBlocks.DEEPSLATE_CHROMITE_ORE.get().defaultBlockState())));
    public static final Supplier<List<BlockReplacement>> NETHER_CHROMITE_ORES = Suppliers.memoize(() -> List.of(
            BlockReplacement.replace(new BlockMatchTest(Blocks.NETHERRACK), ModBlocks.NETHERRACK_CHROMITE_ORE.get().defaultBlockState())));

    //蛍石
    public static final Supplier<List<BlockReplacement>> OVERWORLD_FLUORITE_ORES = Suppliers.memoize(() -> List.of(
            BlockReplacement.replace(new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES), ModBlocks.FLUORITE_ORE.get().defaultBlockState()),
            BlockReplacement.replace(new TagMatchTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES), ModBlocks.DEEPSLATE_FLUORITE_ORE.get().defaultBlockState())));
    public static final Supplier<List<BlockReplacement>> NETHER_FLUORITE_ORES = Suppliers.memoize(() -> List.of(
            BlockReplacement.replace(new BlockMatchTest(Blocks.NETHERRACK), ModBlocks.NETHERRACK_FLUORITE_ORE.get().defaultBlockState())));

    //ミョウバン
    public static final Supplier<List<BlockReplacement>> OVERWORLD_ALUNITE_ORES = Suppliers.memoize(() -> List.of(
            BlockReplacement.replace(new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES), ModBlocks.ALUNITE_ORE.get().defaultBlockState()),
            BlockReplacement.replace(new TagMatchTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES), ModBlocks.DEEPSLATE_ALUNITE_ORE.get().defaultBlockState())));
    public static final Supplier<List<BlockReplacement>> NETHER_ALUNITE_ORES = Suppliers.memoize(() -> List.of(
            BlockReplacement.replace(new BlockMatchTest(Blocks.NETHERRACK), ModBlocks.NETHERRACK_ALUNITE_ORE.get().defaultBlockState())));

    //ボーキサイト
    public static final Supplier<List<BlockReplacement>> OVERWORLD_BAUXITE_ORES = Suppliers.memoize(() -> List.of(
            BlockReplacement.replace(new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES), ModBlocks.BAUXITE_ORE.get().defaultBlockState()),
            BlockReplacement.replace(new TagMatchTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES), ModBlocks.DEEPSLATE_BAUXITE_ORE.get().defaultBlockState())));
    public static final Supplier<List<BlockReplacement>> NETHER_BAUXITE_ORES = Suppliers.memoize(() -> List.of(
            BlockReplacement.replace(new BlockMatchTest(Blocks.NETHERRACK), ModBlocks.NETHERRACK_BAUXITE_ORE.get().defaultBlockState())));

    //チタン
    public static final Supplier<List<BlockReplacement>> OVERWORLD_TITANIUM_ORES = Suppliers.memoize(() -> List.of(
            BlockReplacement.replace(new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES), ModBlocks.TITANIUM_ORE.get().defaultBlockState()),
            BlockReplacement.replace(new TagMatchTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES), ModBlocks.DEEPSLATE_TITANIUM_ORE.get().defaultBlockState())));
    public static final Supplier<List<BlockReplacement>> NETHER_TITANIUM_ORES = Suppliers.memoize(() -> List.of(
            BlockReplacement.replace(new BlockMatchTest(Blocks.NETHERRACK), ModBlocks.NETHERRACK_TITANIUM_ORE.get().defaultBlockState())));

    //マグネシウム
    public static final Supplier<List<BlockReplacement>> OVERWORLD_MAGUNESIUM_ORES = Suppliers.memoize(() -> List.of(
            BlockReplacement.replace(new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES), ModBlocks.MAGUNESIUM_ORE.get().defaultBlockState()),
            BlockReplacement.replace(new TagMatchTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES), ModBlocks.DEEPSLATE_MAGUNESIUM_ORE.get().defaultBlockState())));
    public static final Supplier<List<BlockReplacement>> NETHER_MAGUNESIUM_ORES = Suppliers.memoize(() -> List.of(
            BlockReplacement.replace(new BlockMatchTest(Blocks.NETHERRACK), ModBlocks.NETHERRACK_MAGUNESIUM_ORE.get().defaultBlockState())));

    //バナジウム
    public static final Supplier<List<BlockReplacement>> OVERWORLD_VANADIUM_ORES = Suppliers.memoize(() -> List.of(
            BlockReplacement.replace(new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES), ModBlocks.VANADIUM_ORE.get().defaultBlockState()),
            BlockReplacement.replace(new TagMatchTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES), ModBlocks.DEEPSLATE_VANADIUM_ORE.get().defaultBlockState())));
    public static final Supplier<List<BlockReplacement>> NETHER_VANADIUM_ORES = Suppliers.memoize(() -> List.of(
            BlockReplacement.replace(new BlockMatchTest(Blocks.NETHERRACK), ModBlocks.NETHERRACK_VANADIUM_ORE.get().defaultBlockState())));




    public static void bootstrap(BootstrapContext<Feature> context) {
        HolderGetter<Block> blocks = context.lookup(Registries.BLOCK);
        Holder<BlockStateProvider> belowTrunk = context.lookup(Registries.BLOCK_STATE_PROVIDER).getOrThrow(BlockStateProviders.SOIL_BENEATH_TREE);
        context.register(CALCITE_PILLAR_KEY, CalciteSpikeFeature.INSTANCE);
        context.register(GUYANA_LAND, HighPlatformFeature.INSTANCE);
        context.register(TENSHI_LAND, MtTenchiFeature.INSTANCE);
        context.register(LOW_PECK_KEY, new StoneLowPeackFeature(new StateConfig(Blocks.BASALT.defaultBlockState())));
        context.register(PAMUKALE_LAKE_KEY, new PamukaleLakeFeature(new PamukaleLakeFeature.Configuration(BlockStateProvider.of(Blocks.WATER.defaultBlockState()), BlockStateProvider.of(ModBlocks.PAMMUKALE_BLOCK.get().defaultBlockState()))));
        context.register(GUYANA_LAKE, new GuyanaLakeFeature(new StateConfig(Blocks.MUD.defaultBlockState())));
        context.register(STONE_PILLAR_CONFIGURED, StonePillarFeature.INSTANCE);
        context.register(NATURAL_BRIDGE_CONFIGURED, NaturalBridgeFeature.INSTANCE);

        context.register(POINTY_ROCK_KEY, new PointyRockFeature(new PointyRockConfig.Builder().setBlock(new WeightedStateProvider(WeightedList.<BlockState>builder()
                        .add(Blocks.SANDSTONE.defaultBlockState(), 3)
                        .add(Blocks.SMOOTH_BASALT.defaultBlockState(), 2))
                )
                .setSeed(85)
                .build()));

        //register(context,GUYANA_LAND,Feature.RANDOM_SELECTOR, new RandomFeatureConfiguration(nre));

        //カベルネソービニヨン
        context.register(SAUVICON_KEY, new TreeFeature.Builder(
                BlockStateProvider.of(ModBlocks.CABERNET_SAUVIGNON.log().get()),
                new StraightTrunkPlacer(5, 6, 3),
                BlockStateProvider.of(ModBlocks.CABERNET_SAUVIGNON.leaves().get()),
                new BlobFoliagePlacer(ConstantInt.of(2), ConstantInt.of(0), 4),
                new TwoLayersFeatureSize(1, 0, 2), belowTrunk)
                .decorators(List.of(
                        new AttachedToLeavesDecorator(0.14F, 1, 0,
                                Holder.direct(new RandomizedIntStateProvider(BlockStateProvider.of(ModBlocks.GRAPE_BLOCK.get().defaultBlockState().setValue(HangingFruitBlock.HANGING,
                                        Boolean.valueOf(true))),
                                        HangingFruitBlock.AGE,
                                        UniformInt.of(0, 4))), 2, List.of(Direction.DOWN)))).ignoreVines().build());

        context.register(TALL_SAUVICON_KEY, new TreeFeature.Builder(
                BlockStateProvider.of(ModBlocks.CABERNET_SAUVIGNON.log().get()),
                new StraightTrunkPlacer(4, 5, 2),
                BlockStateProvider.of(ModBlocks.CABERNET_SAUVIGNON.leaves().get()),
                new BlobFoliagePlacer(ConstantInt.of(2), ConstantInt.of(0), 4),
                new TwoLayersFeatureSize(1, 0, 2), belowTrunk)
                .decorators(List.of(
                        new AttachedToLeavesDecorator(0.14F, 1, 0,
                                Holder.direct(new RandomizedIntStateProvider(BlockStateProvider.of(ModBlocks.GRAPE_BLOCK.get().defaultBlockState().setValue(HangingFruitBlock.HANGING,
                                        Boolean.valueOf(true))),
                                        HangingFruitBlock.AGE,
                                        UniformInt.of(0, 4))), 2, List.of(Direction.DOWN)))).ignoreVines().build());


        //楓
        context.register(MAPLE_KEY, new TreeFeature.Builder(
                BlockStateProvider.of(ModBlocks.MAPLE.log().get()),
                new StraightTrunkPlacer(5, 6, 3),
                BlockStateProvider.of(ModBlocks.MAPLE.leaves().get()),
                new BlobFoliagePlacer(ConstantInt.of(2), ConstantInt.of(0), 4),
                new TwoLayersFeatureSize(1, 0, 2), belowTrunk).build());

        //シナモン
        context.register(CINNAMON_KEY, new TreeFeature.Builder(
                BlockStateProvider.of(ModBlocks.CINNAMON.log().get()),
                new StraightTrunkPlacer(5, 6, 3),
                BlockStateProvider.of(ModBlocks.CINNAMON.leaves().get()),
                new BlobFoliagePlacer(ConstantInt.of(2), ConstantInt.of(0), 4),
                new TwoLayersFeatureSize(1, 0, 2), belowTrunk).build());

        //コーラ
        context.register(COLA_KEY, createColaTree(belowTrunk).decorators(ImmutableList.of(new ColaDecorator(0.5F),
                TrunkVineDecorator.INSTANCE,
                new LeaveVineDecorator(0.25F))).ignoreVines().build());

        //lemon
        context.register(LEMON_KEY, new TreeFeature.Builder(
                BlockStateProvider.of(ModBlocks.LEMON.log().get()),
                new StraightTrunkPlacer(5, 6, 3),
                BlockStateProvider.of(ModBlocks.LEMON.leaves().get()),
                new BlobFoliagePlacer(ConstantInt.of(2), ConstantInt.of(0), 4),
                new TwoLayersFeatureSize(1, 0, 2), belowTrunk)
                .decorators(List.of(
                        new AttachedToLeavesDecorator(0.14F, 1, 0,
                                Holder.direct(new RandomizedIntStateProvider(BlockStateProvider.of(ModBlocks.LEMON_BLOCK.get().defaultBlockState().setValue(HangingFruitBlock.HANGING,
                                        Boolean.valueOf(true))),
                                        HangingFruitBlock.AGE,
                                        UniformInt.of(0, 4))), 2, List.of(Direction.DOWN)))).ignoreVines().build());



        context.register(TALL_LEMON_KEY, new TreeFeature.Builder(
                BlockStateProvider.of(ModBlocks.LEMON.log().get()),
                new StraightTrunkPlacer(4, 5, 2),
                BlockStateProvider.of(ModBlocks.LEMON.leaves().get()),
                new BlobFoliagePlacer(ConstantInt.of(2), ConstantInt.of(0), 4),
                new TwoLayersFeatureSize(1, 0, 2), belowTrunk)
                .decorators(List.of(
                        new AttachedToLeavesDecorator(0.14F, 1, 0,
                                Holder.direct(new RandomizedIntStateProvider(BlockStateProvider.of(ModBlocks.LEMON_BLOCK.get().defaultBlockState().setValue(HangingFruitBlock.HANGING,
                                        Boolean.valueOf(true))),
                                        HangingFruitBlock.AGE,
                                        UniformInt.of(0, 4))), 2, List.of(Direction.DOWN)))).ignoreVines().build());

        context.register(PLUM_KEY, new TreeFeature.Builder(
                BlockStateProvider.of(ModBlocks.PLUM.log().get()),
                new StraightTrunkPlacer(5, 6, 3),
                BlockStateProvider.of(ModBlocks.PLUM.leaves().get()),
                new BlobFoliagePlacer(ConstantInt.of(2), ConstantInt.of(0), 4),
                new TwoLayersFeatureSize(1, 0, 2), belowTrunk)
                .decorators(List.of(
                        new AttachedToLeavesDecorator(0.14F, 1, 0,
                                Holder.direct(new RandomizedIntStateProvider(BlockStateProvider.of(ModBlocks.PLUM_BLOCK.get().defaultBlockState().setValue(HangingFruitBlock.HANGING,
                                        Boolean.valueOf(true))),
                                        HangingFruitBlock.AGE,
                                        UniformInt.of(0, 4))), 2, List.of(Direction.DOWN)))).ignoreVines().build());

        context.register(TALL_PLUM_KEY, new TreeFeature.Builder(
                BlockStateProvider.of(ModBlocks.PLUM.log().get()),
                new StraightTrunkPlacer(4, 5, 2),
                BlockStateProvider.of(ModBlocks.PLUM.leaves().get()),
                new BlobFoliagePlacer(ConstantInt.of(2), ConstantInt.of(0), 4),
                new TwoLayersFeatureSize(1, 0, 2), belowTrunk)
                .decorators(List.of(
                        new AttachedToLeavesDecorator(0.14F, 1, 0,
                                Holder.direct(new RandomizedIntStateProvider(BlockStateProvider.of(ModBlocks.PLUM_BLOCK.get().defaultBlockState().setValue(HangingFruitBlock.HANGING,
                                        Boolean.valueOf(true))),
                                        HangingFruitBlock.AGE,
                                        UniformInt.of(0, 4))), 2, List.of(Direction.DOWN)))).ignoreVines().build());

        context.register(CHERRY_KEY, new TreeFeature.Builder(
                BlockStateProvider.of(ModBlocks.CHERRY.log().get()),
                new StraightTrunkPlacer(5, 6, 3),
                BlockStateProvider.of(ModBlocks.CHERRY.leaves().get()),
                new BlobFoliagePlacer(ConstantInt.of(2), ConstantInt.of(0), 4),
                new TwoLayersFeatureSize(1, 0, 2), belowTrunk)
                .decorators(List.of(
                        new AttachedToLeavesDecorator(0.14F, 1, 0,
                                Holder.direct(new RandomizedIntStateProvider(BlockStateProvider.of(ModBlocks.CHERRY_BLOCK.get().defaultBlockState().setValue(HangingFruitBlock.HANGING,
                                        Boolean.valueOf(true))),
                                        HangingFruitBlock.AGE,
                                        UniformInt.of(0, 4))), 2, List.of(Direction.DOWN)))).ignoreVines().build());

        context.register(TALL_CHERRY_KEY, new TreeFeature.Builder(
                BlockStateProvider.of(ModBlocks.CHERRY.log().get()),
                new StraightTrunkPlacer(4, 5, 2),
                BlockStateProvider.of(ModBlocks.CHERRY.leaves().get()),
                new BlobFoliagePlacer(ConstantInt.of(2), ConstantInt.of(0), 4),
                new TwoLayersFeatureSize(1, 0, 2), belowTrunk)
                .decorators(List.of(
                        new AttachedToLeavesDecorator(0.14F, 1, 0,
                                Holder.direct(new RandomizedIntStateProvider(BlockStateProvider.of(ModBlocks.CHERRY_BLOCK.get().defaultBlockState().setValue(HangingFruitBlock.HANGING,
                                        Boolean.valueOf(true))),
                                        HangingFruitBlock.AGE,
                                        UniformInt.of(0, 4))), 2, List.of(Direction.DOWN)))).ignoreVines().build());

        context.register(BANANA_KEY, new TreeFeature.Builder(
                BlockStateProvider.of(ModBlocks.BANANA.log().get()),
                new StraightTrunkPlacer(5, 6, 3),
                BlockStateProvider.of(ModBlocks.BANANA.leaves().get()),
                new BlobFoliagePlacer(ConstantInt.of(2), ConstantInt.of(0), 4),
                new TwoLayersFeatureSize(1, 0, 2), belowTrunk)
                .decorators(List.of(
                        new AttachedToLeavesDecorator(0.14F, 1, 0,
                                Holder.direct(new RandomizedIntStateProvider(BlockStateProvider.of(ModBlocks.BANANA_BLOCK.get().defaultBlockState().setValue(HangingFruitBlock.HANGING,
                                        Boolean.valueOf(true))),
                                        HangingFruitBlock.AGE,
                                        UniformInt.of(0, 4))), 2, List.of(Direction.DOWN)))).ignoreVines().build());

        context.register(TALL_BANANA_KEY, new TreeFeature.Builder(
                BlockStateProvider.of(ModBlocks.BANANA.log().get()),
                new StraightTrunkPlacer(4, 5, 2),
                BlockStateProvider.of(ModBlocks.BANANA.leaves().get()),
                new BlobFoliagePlacer(ConstantInt.of(2), ConstantInt.of(0), 4),
                new TwoLayersFeatureSize(1, 0, 2), belowTrunk)
                .decorators(List.of(
                        new AttachedToLeavesDecorator(0.14F, 1, 0,
                                Holder.direct(new RandomizedIntStateProvider(BlockStateProvider.of(ModBlocks.BANANA_BLOCK.get().defaultBlockState().setValue(HangingFruitBlock.HANGING,
                                        Boolean.valueOf(true))),
                                        HangingFruitBlock.AGE,
                                        UniformInt.of(0, 4))), 2, List.of(Direction.DOWN)))).ignoreVines().build());

        context.register(COCONUT_KEY, new TreeFeature.Builder(
                BlockStateProvider.of(ModBlocks.COCONUT.log().get()),
                new StraightTrunkPlacer(5, 6, 3),
                BlockStateProvider.of(ModBlocks.COCONUT.leaves().get()),
                new BlobFoliagePlacer(ConstantInt.of(2), ConstantInt.of(0), 4),
                new TwoLayersFeatureSize(1, 0, 2), belowTrunk)
                .decorators(List.of(
                        new AttachedToLeavesDecorator(0.14F, 1, 0,
                                Holder.direct(new RandomizedIntStateProvider(BlockStateProvider.of(ModBlocks.COCONUT_BLOCK.get().defaultBlockState().setValue(HangingFruitBlock.HANGING,
                                        Boolean.valueOf(true))),
                                        HangingFruitBlock.AGE,
                                        UniformInt.of(0, 4))), 2, List.of(Direction.DOWN)))).ignoreVines().build());

        context.register(TALL_COCONUT_KEY, new TreeFeature.Builder(
                BlockStateProvider.of(ModBlocks.COCONUT.log().get()),
                new StraightTrunkPlacer(4, 5, 2),
                BlockStateProvider.of(ModBlocks.COCONUT.leaves().get()),
                new BlobFoliagePlacer(ConstantInt.of(2), ConstantInt.of(0), 4),
                new TwoLayersFeatureSize(1, 0, 2), belowTrunk)
                .decorators(List.of(
                        new AttachedToLeavesDecorator(0.14F, 1, 0,
                                Holder.direct(new RandomizedIntStateProvider(BlockStateProvider.of(ModBlocks.COCONUT_BLOCK.get().defaultBlockState().setValue(HangingFruitBlock.HANGING,
                                        Boolean.valueOf(true))),
                                        HangingFruitBlock.AGE,
                                        UniformInt.of(0, 4))), 2, List.of(Direction.DOWN)))).ignoreVines().build());

        context.register(PEACH_KEY, new TreeFeature.Builder(
                BlockStateProvider.of(ModBlocks.PEACH.log().get()),
                new StraightTrunkPlacer(5, 6, 3),
                BlockStateProvider.of(ModBlocks.PEACH.leaves().get()),
                new BlobFoliagePlacer(ConstantInt.of(2), ConstantInt.of(0), 4),
                new TwoLayersFeatureSize(1, 0, 2), belowTrunk)
                .decorators(List.of(
                        new AttachedToLeavesDecorator(0.14F, 1, 0,
                                Holder.direct(new RandomizedIntStateProvider(BlockStateProvider.of(ModBlocks.PEACH_BLOCK.get().defaultBlockState().setValue(HangingFruitBlock.HANGING,
                                        Boolean.valueOf(true))),
                                        HangingFruitBlock.AGE,
                                        UniformInt.of(0, 4))), 2, List.of(Direction.DOWN)))).ignoreVines().build());

        context.register(TALL_PEACH_KEY, new TreeFeature.Builder(
                BlockStateProvider.of(ModBlocks.PEACH.log().get()),
                new StraightTrunkPlacer(4, 5, 2),
                BlockStateProvider.of(ModBlocks.PEACH.leaves().get()),
                new BlobFoliagePlacer(ConstantInt.of(2), ConstantInt.of(0), 4),
                new TwoLayersFeatureSize(1, 0, 2), belowTrunk)
                .decorators(List.of(
                        new AttachedToLeavesDecorator(0.14F, 1, 0,
                                Holder.direct(new RandomizedIntStateProvider(BlockStateProvider.of(ModBlocks.PEACH_BLOCK.get().defaultBlockState().setValue(HangingFruitBlock.HANGING,
                                        Boolean.valueOf(true))),
                                        HangingFruitBlock.AGE,
                                        UniformInt.of(0, 4))), 2, List.of(Direction.DOWN)))).ignoreVines().build());

        context.register(ALMOND_KEY, creatAlmondTree(belowTrunk).decorators(ImmutableList.of(new AlmondDecorator(0.5F),
                TrunkVineDecorator.INSTANCE,
                new LeaveVineDecorator(0.25F))).ignoreVines().build());

        context.register(DURIAN_KEY, createDurianTree(belowTrunk).decorators(ImmutableList.of(new DurianDecorator(0.5F),
                TrunkVineDecorator.INSTANCE,
                new LeaveVineDecorator(0.25F))).ignoreVines().build());

        context.register(COFFEE_KEY, createCoffeeTree(belowTrunk).decorators(ImmutableList.of(new CoffeeDecorator(0.5F),
                TrunkVineDecorator.INSTANCE,
                new LeaveVineDecorator(0.25F))).ignoreVines().build());


        context.register(KIWI_KEY, new TreeFeature.Builder(
                BlockStateProvider.of(ModBlocks.KIWI.log().get()),
                new StraightTrunkPlacer(5, 6, 3),
                BlockStateProvider.of(ModBlocks.KIWI.leaves().get()),
                new BlobFoliagePlacer(ConstantInt.of(2), ConstantInt.of(0), 4),
                new TwoLayersFeatureSize(1, 0, 2), belowTrunk)
                .decorators(List.of(
                        new AttachedToLeavesDecorator(0.14F, 1, 0,
                                Holder.direct(new RandomizedIntStateProvider(BlockStateProvider.of(ModBlocks.KIWI_BLOCK.get().defaultBlockState().setValue(HangingFruitBlock.HANGING,
                                        Boolean.valueOf(true))),
                                        HangingFruitBlock.AGE,
                                        UniformInt.of(0, 4))), 2, List.of(Direction.DOWN)))).ignoreVines().build());

        context.register(TALL_KIWI_KEY, new TreeFeature.Builder(
                BlockStateProvider.of(ModBlocks.KIWI.log().get()),
                new StraightTrunkPlacer(4, 5, 2),
                BlockStateProvider.of(ModBlocks.KIWI.leaves().get()),
                new BlobFoliagePlacer(ConstantInt.of(2), ConstantInt.of(0), 4),
                new TwoLayersFeatureSize(1, 0, 2), belowTrunk)
                .decorators(List.of(
                        new AttachedToLeavesDecorator(0.14F, 1, 0,
                                Holder.direct(new RandomizedIntStateProvider(BlockStateProvider.of(ModBlocks.KIWI_BLOCK.get().defaultBlockState().setValue(HangingFruitBlock.HANGING,
                                        Boolean.valueOf(true))),
                                        HangingFruitBlock.AGE,
                                        UniformInt.of(0, 4))), 2, List.of(Direction.DOWN)))).ignoreVines().build());



        context.register(OVERWORLD_CHROMITE_ORE_KEY, new OreFeature(OVERWORLD_CHROMITE_ORES.get(),12));
        context.register(NETHER_CHROMITE_ORE_KEY, new OreFeature(NETHER_CHROMITE_ORES.get(), 12));
        context.register(OVERWORLD_FLUORITE_ORE_KEY, new OreFeature(OVERWORLD_FLUORITE_ORES.get(),12));
        context.register(NETHER_FLUORITE_ORE_KEY, new OreFeature(NETHER_FLUORITE_ORES.get(), 12));
        context.register(OVERWORLD_ALUNITE_ORE_KEY, new OreFeature(OVERWORLD_ALUNITE_ORES.get(),12));
        context.register(NETHER_ALUNITE_ORE_KEY, new OreFeature(NETHER_ALUNITE_ORES.get(), 12));
        context.register(OVERWORLD_BAUXITE_ORE_KEY, new OreFeature(OVERWORLD_BAUXITE_ORES.get(),12));
        context.register(NETHER_BAUXITE_ORE_KEY, new OreFeature(NETHER_BAUXITE_ORES.get(), 12));
        context.register(OVERWORLD_TITANIUM_ORE_KEY, new OreFeature(OVERWORLD_TITANIUM_ORES.get(),12));
        context.register(NETHER_TITANIUM_ORE_KEY, new OreFeature(NETHER_TITANIUM_ORES.get(), 12));
        context.register(OVERWORLD_MAGUNESIUM_ORE_KEY, new OreFeature(OVERWORLD_MAGUNESIUM_ORES.get(),12));
        context.register(NETHER_MAGUNESIUM_ORE_KEY, new OreFeature(NETHER_MAGUNESIUM_ORES.get(), 12));
        context.register(OVERWORLD_VANADIUM_ORE_KEY, new OreFeature(OVERWORLD_VANADIUM_ORES.get(),12));
        context.register(NETHER_VANADIUM_ORE_KEY, new OreFeature(NETHER_VANADIUM_ORES.get(), 12));



        context.register(QUEEN_OF_NIGHT_KEY, new SimpleBlockFeature(BlockStateProvider.of(ModBlocks.QUEEN_OF_NIGHT.get())));

        context.register(ROSE_KEY, new SimpleBlockFeature(BlockStateProvider.of(ModBlocks.ROSE.get())));

        context.register(CAMOMILE_KEY, new SimpleBlockFeature(BlockStateProvider.of(ModBlocks.CAMOMILE.get())));

        context.register(THYME_KEY, new SimpleBlockFeature(BlockStateProvider.of(ModBlocks.THYME.get())));

        context.register(OREGANO_KEY, new SimpleBlockFeature(BlockStateProvider.of(ModBlocks.OREGANO.get())));


        context.register(SEED_PLAIN_KEY, new SimpleBlockFeature(BlockStateProvider.of(ModBlocks.SEED_PLAIN.get())));

        context.register(SEED_JUNGLE_KEY, new SimpleBlockFeature(BlockStateProvider.of(ModBlocks.SEED_JUNGLE.get())));

        context.register(SEED_TAIGA_KEY, new SimpleBlockFeature(BlockStateProvider.of(ModBlocks.SEED_TAIGA.get())));

        context.register(SEED_SAVANNA_KEY, new SimpleBlockFeature(BlockStateProvider.of(ModBlocks.SEED_SAVANNA.get())));


        context.register(TEA_BUSH_KEY, new SimpleBlockFeature(BlockStateProvider.of(ModBlocks.TEA_BUSH.get())));

        context.register(OLIVE_BUSH_KEY, new SimpleBlockFeature(BlockStateProvider.of(ModBlocks.OLIVE_BUSH.get())));

        context.register(BLUE_BERRY_BUSH_KEY, new SimpleBlockFeature(BlockStateProvider.of(ModBlocks.BLUE_BERRY_BUSH.get())));

        context.register(HOP_BUSH_KEY, new SimpleBlockFeature(BlockStateProvider.of(ModBlocks.HOP_BUSH.get())));

        context.register(PEPPER_BUSH_KEY, new SimpleBlockFeature(BlockStateProvider.of(ModBlocks.PEPPER_BUSH.get())));


        context.register(CINNABAR_GEODE, new GeodeFeature(new GeodeBlockSettings(BlockStateProvider.holderOf(Blocks.AIR),
                        BlockStateProvider.holderOf(ModBlocks.CINNABAR.block().get()), BlockStateProvider.holderOf(ModBlocks.CINNABAR.budding().get()),
                        BlockStateProvider.holderOf(Blocks.CALCITE), BlockStateProvider.holderOf(Blocks.SMOOTH_BASALT),
                        List.of(ModBlocks.CINNABAR.smallBud().get().defaultBlockState(), ModBlocks.CINNABAR.mediumBud().get().defaultBlockState(),
                                ModBlocks.CINNABAR.largeBud().get().defaultBlockState(), ModBlocks.CINNABAR.cluster().get().defaultBlockState()),
                        blocks.getOrThrow(BlockTags.FEATURES_CANNOT_REPLACE), blocks.getOrThrow(BlockTags.GEODE_INVALID_BLOCKS)), new GeodeLayerSettings(1.7D, 2.2D, 3.2D, 4.2D),
                        new GeodeCrackSettings(0.95D, 2.0D, 2), 0.35D, 0.083D, true,
                        UniformInt.of(4, 6), UniformInt.of(3, 4), UniformInt.of(1, 2), -16, 16, 0.05D, 1));

        context.register(BLACK_DIAMOND_GEODE, new GeodeFeature(new GeodeBlockSettings(BlockStateProvider.holderOf(Blocks.AIR),
                        BlockStateProvider.holderOf(ModBlocks.BLACK_DIAMOND.block().get()), BlockStateProvider.holderOf(ModBlocks.BLACK_DIAMOND.budding().get()),
                        BlockStateProvider.holderOf(Blocks.CALCITE), BlockStateProvider.holderOf(Blocks.SMOOTH_BASALT),
                        List.of(ModBlocks.BLACK_DIAMOND.smallBud().get().defaultBlockState(), ModBlocks.BLACK_DIAMOND.mediumBud().get().defaultBlockState(),
                                ModBlocks.BLACK_DIAMOND.largeBud().get().defaultBlockState(), ModBlocks.BLACK_DIAMOND.cluster().get().defaultBlockState()),
                        blocks.getOrThrow(BlockTags.FEATURES_CANNOT_REPLACE), blocks.getOrThrow(BlockTags.GEODE_INVALID_BLOCKS)), new GeodeLayerSettings(1.7D, 2.2D, 3.2D, 4.2D),
                        new GeodeCrackSettings(0.95D, 2.0D, 2), 0.35D, 0.083D, true,
                        UniformInt.of(4, 6), UniformInt.of(3, 4), UniformInt.of(1, 2), -16, 16, 0.05D, 1));

        context.register(YELLOW_DIAMOND_GEODE, new GeodeFeature(new GeodeBlockSettings(BlockStateProvider.holderOf(Blocks.AIR),
                        BlockStateProvider.holderOf(ModBlocks.YELLOW_DIAMOND.block().get()), BlockStateProvider.holderOf(ModBlocks.YELLOW_DIAMOND.budding().get()),
                        BlockStateProvider.holderOf(Blocks.CALCITE), BlockStateProvider.holderOf(Blocks.SMOOTH_BASALT),
                        List.of(ModBlocks.YELLOW_DIAMOND.smallBud().get().defaultBlockState(), ModBlocks.YELLOW_DIAMOND.mediumBud().get().defaultBlockState(),
                                ModBlocks.YELLOW_DIAMOND.largeBud().get().defaultBlockState(), ModBlocks.YELLOW_DIAMOND.cluster().get().defaultBlockState()),
                        blocks.getOrThrow(BlockTags.FEATURES_CANNOT_REPLACE), blocks.getOrThrow(BlockTags.GEODE_INVALID_BLOCKS)), new GeodeLayerSettings(1.7D, 2.2D, 3.2D, 4.2D),
                        new GeodeCrackSettings(0.95D, 2.0D, 2), 0.35D, 0.083D, true,
                        UniformInt.of(4, 6), UniformInt.of(3, 4), UniformInt.of(1, 2), -16, 16, 0.05D, 1));


        context.register(MORGANITE_GEODE, new GeodeFeature(new GeodeBlockSettings(BlockStateProvider.holderOf(Blocks.AIR),
                        BlockStateProvider.holderOf(ModBlocks.MORGANITE.block().get()), BlockStateProvider.holderOf(ModBlocks.MORGANITE.budding().get()),
                        BlockStateProvider.holderOf(Blocks.CALCITE), BlockStateProvider.holderOf(Blocks.SMOOTH_BASALT),
                        List.of(ModBlocks.MORGANITE.smallBud().get().defaultBlockState(), ModBlocks.MORGANITE.mediumBud().get().defaultBlockState(),
                                ModBlocks.MORGANITE.largeBud().get().defaultBlockState(), ModBlocks.MORGANITE.cluster().get().defaultBlockState()),
                        blocks.getOrThrow(BlockTags.FEATURES_CANNOT_REPLACE), blocks.getOrThrow(BlockTags.GEODE_INVALID_BLOCKS)), new GeodeLayerSettings(1.7D, 2.2D, 3.2D, 4.2D),
                        new GeodeCrackSettings(0.95D, 2.0D, 2), 0.35D, 0.083D, true,
                        UniformInt.of(4, 6), UniformInt.of(3, 4), UniformInt.of(1, 2), -16, 16, 0.05D, 1));

        context.register(GOSHENITE_GEODE, new GeodeFeature(new GeodeBlockSettings(BlockStateProvider.holderOf(Blocks.AIR),
                        BlockStateProvider.holderOf(ModBlocks.GOSHENITE.block().get()), BlockStateProvider.holderOf(ModBlocks.GOSHENITE.budding().get()),
                        BlockStateProvider.holderOf(Blocks.CALCITE), BlockStateProvider.holderOf(Blocks.SMOOTH_BASALT),
                        List.of(ModBlocks.GOSHENITE.smallBud().get().defaultBlockState(), ModBlocks.GOSHENITE.mediumBud().get().defaultBlockState(),
                                ModBlocks.GOSHENITE.largeBud().get().defaultBlockState(), ModBlocks.GOSHENITE.cluster().get().defaultBlockState()),
                        blocks.getOrThrow(BlockTags.FEATURES_CANNOT_REPLACE), blocks.getOrThrow(BlockTags.GEODE_INVALID_BLOCKS)), new GeodeLayerSettings(1.7D, 2.2D, 3.2D, 4.2D),
                        new GeodeCrackSettings(0.95D, 2.0D, 2), 0.35D, 0.083D, true,
                        UniformInt.of(4, 6), UniformInt.of(3, 4), UniformInt.of(1, 2), -16, 16, 0.05D, 1));

        context.register(RUTILE_GEODE, new GeodeFeature(new GeodeBlockSettings(BlockStateProvider.holderOf(Blocks.AIR),
                        BlockStateProvider.holderOf(ModBlocks.RUTILE.block().get()), BlockStateProvider.holderOf(ModBlocks.RUTILE.budding().get()),
                        BlockStateProvider.holderOf(Blocks.CALCITE), BlockStateProvider.holderOf(Blocks.SMOOTH_BASALT),
                        List.of(ModBlocks.RUTILE.smallBud().get().defaultBlockState(), ModBlocks.RUTILE.mediumBud().get().defaultBlockState(),
                                ModBlocks.RUTILE.largeBud().get().defaultBlockState(), ModBlocks.RUTILE.cluster().get().defaultBlockState()),
                        blocks.getOrThrow(BlockTags.FEATURES_CANNOT_REPLACE), blocks.getOrThrow(BlockTags.GEODE_INVALID_BLOCKS)), new GeodeLayerSettings(1.7D, 2.2D, 3.2D, 4.2D),
                        new GeodeCrackSettings(0.95D, 2.0D, 2), 0.35D, 0.083D, true,
                        UniformInt.of(4, 6), UniformInt.of(3, 4), UniformInt.of(1, 2), -16, 16, 0.05D, 1));

        context.register(JADE_GEODE, new GeodeFeature(new GeodeBlockSettings(BlockStateProvider.holderOf(Blocks.AIR),
                        BlockStateProvider.holderOf(ModBlocks.JADE.block().get()), BlockStateProvider.holderOf(ModBlocks.JADE.budding().get()),
                        BlockStateProvider.holderOf(Blocks.CALCITE), BlockStateProvider.holderOf(Blocks.SMOOTH_BASALT),
                        List.of(ModBlocks.JADE.smallBud().get().defaultBlockState(), ModBlocks.JADE.mediumBud().get().defaultBlockState(),
                                ModBlocks.JADE.largeBud().get().defaultBlockState(), ModBlocks.JADE.cluster().get().defaultBlockState()),
                        blocks.getOrThrow(BlockTags.FEATURES_CANNOT_REPLACE), blocks.getOrThrow(BlockTags.GEODE_INVALID_BLOCKS)), new GeodeLayerSettings(1.7D, 2.2D, 3.2D, 4.2D),
                        new GeodeCrackSettings(0.95D, 2.0D, 2), 0.35D, 0.083D, true,
                        UniformInt.of(4, 6), UniformInt.of(3, 4), UniformInt.of(1, 2), -16, 16, 0.05D, 1));

        context.register(EUCLASE_GEODE, new GeodeFeature(new GeodeBlockSettings(BlockStateProvider.holderOf(Blocks.AIR),
                        BlockStateProvider.holderOf(ModBlocks.EUCLASE.block().get()), BlockStateProvider.holderOf(ModBlocks.EUCLASE.budding().get()),
                        BlockStateProvider.holderOf(Blocks.CALCITE), BlockStateProvider.holderOf(Blocks.SMOOTH_BASALT),
                        List.of(ModBlocks.EUCLASE.smallBud().get().defaultBlockState(), ModBlocks.EUCLASE.mediumBud().get().defaultBlockState(),
                                ModBlocks.EUCLASE.largeBud().get().defaultBlockState(), ModBlocks.EUCLASE.cluster().get().defaultBlockState()),
                        blocks.getOrThrow(BlockTags.FEATURES_CANNOT_REPLACE), blocks.getOrThrow(BlockTags.GEODE_INVALID_BLOCKS)), new GeodeLayerSettings(1.7D, 2.2D, 3.2D, 4.2D),
                        new GeodeCrackSettings(0.95D, 2.0D, 2), 0.35D, 0.083D, true,
                        UniformInt.of(4, 6), UniformInt.of(3, 4), UniformInt.of(1, 2), -16, 16, 0.05D, 1));

        context.register(ALEXANDRITE_GEODE, new GeodeFeature(new GeodeBlockSettings(BlockStateProvider.holderOf(Blocks.AIR),
                        BlockStateProvider.holderOf(ModBlocks.ALEXANDRITE.block().get()), BlockStateProvider.holderOf(ModBlocks.ALEXANDRITE.budding().get()),
                        BlockStateProvider.holderOf(Blocks.CALCITE), BlockStateProvider.holderOf(Blocks.SMOOTH_BASALT),
                        List.of(ModBlocks.ALEXANDRITE.smallBud().get().defaultBlockState(), ModBlocks.ALEXANDRITE.mediumBud().get().defaultBlockState(),
                                ModBlocks.ALEXANDRITE.largeBud().get().defaultBlockState(), ModBlocks.ALEXANDRITE.cluster().get().defaultBlockState()),
                        blocks.getOrThrow(BlockTags.FEATURES_CANNOT_REPLACE), blocks.getOrThrow(BlockTags.GEODE_INVALID_BLOCKS)), new GeodeLayerSettings(1.7D, 2.2D, 3.2D, 4.2D),
                        new GeodeCrackSettings(0.95D, 2.0D, 2), 0.35D, 0.083D, true,
                        UniformInt.of(4, 6), UniformInt.of(3, 4), UniformInt.of(1, 2), -16, 16, 0.05D, 1));

        context.register(PHOSPHOPHYLITE_GEODE, new GeodeFeature(new GeodeBlockSettings(BlockStateProvider.holderOf(Blocks.AIR),
                        BlockStateProvider.holderOf(ModBlocks.PHOSPHOPHYLITE.block().get()), BlockStateProvider.holderOf(ModBlocks.PHOSPHOPHYLITE.budding().get()),
                        BlockStateProvider.holderOf(Blocks.CALCITE), BlockStateProvider.holderOf(Blocks.SMOOTH_BASALT),
                        List.of(ModBlocks.PHOSPHOPHYLITE.smallBud().get().defaultBlockState(), ModBlocks.PHOSPHOPHYLITE.mediumBud().get().defaultBlockState(),
                                ModBlocks.PHOSPHOPHYLITE.largeBud().get().defaultBlockState(), ModBlocks.PHOSPHOPHYLITE.cluster().get().defaultBlockState()),
                        blocks.getOrThrow(BlockTags.FEATURES_CANNOT_REPLACE), blocks.getOrThrow(BlockTags.GEODE_INVALID_BLOCKS)), new GeodeLayerSettings(1.7D, 2.2D, 3.2D, 4.2D),
                        new GeodeCrackSettings(0.95D, 2.0D, 2), 0.35D, 0.083D, true,
                        UniformInt.of(4, 6), UniformInt.of(3, 4), UniformInt.of(1, 2), -16, 16, 0.05D, 1));
    }

    private static TreeFeature.Builder createStraightBlobTree(DeferredHolder<Block, Block> wBlock, DeferredHolder<Block, Block> lBlock, int pBaseHeight, int pHeightRandA, int pHeightRandB, int p_195152_, Holder<BlockStateProvider> belowTrunk) {
        return new TreeFeature.Builder(BlockStateProvider.of(wBlock.get()), new StraightTrunkPlacer(pBaseHeight, pHeightRandA, pHeightRandB), BlockStateProvider.of(lBlock.get()), new BlobFoliagePlacer(ConstantInt.of(p_195152_), ConstantInt.of(0), 3), new TwoLayersFeatureSize(1, 0, 1), belowTrunk);
    }

    private static TreeFeature.Builder createColaTree(Holder<BlockStateProvider> belowTrunk) {
        return createStraightBlobTree(ModBlocks.COLA.log(), ModBlocks.COLA.leaves(), 4, 8, 0, 2, belowTrunk);
    }

    private static TreeFeature.Builder creatAlmondTree(Holder<BlockStateProvider> belowTrunk) {
        return createStraightBlobTree(ModBlocks.ALMOND.log(), ModBlocks.ALMOND.leaves(), 4, 8, 0, 2, belowTrunk);
    }

    private static TreeFeature.Builder createDurianTree(Holder<BlockStateProvider> belowTrunk) {
        return createStraightBlobTree(ModBlocks.DURIAN.log(), ModBlocks.DURIAN.leaves(), 4, 8, 0, 2, belowTrunk);
    }

    private static TreeFeature.Builder createCoffeeTree(Holder<BlockStateProvider> belowTrunk) {
        return createStraightBlobTree(ModBlocks.COFFEE.log(), ModBlocks.COFFEE.leaves(), 4, 8, 0, 2, belowTrunk);
    }

    public static ResourceKey<Feature> registerKey(String name) {
        return ResourceKey.create(Registries.FEATURE, Identifier.fromNamespaceAndPath(PochiMod.MOD_ID, name));
    }



}
