package net.pochi.pochimod.block;

import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.pochi.pochimod.PochiMod;
import net.pochi.pochimod.block.custom.*;
import net.pochi.pochimod.block.custom.fruits.*;
import net.pochi.pochimod.block.custom.budding.*;
import net.pochi.pochimod.block.custom.bush.*;
import net.pochi.pochimod.block.custom.cauldrons.ModCauldronBlock;
import net.pochi.pochimod.block.custom.cauldrons.RiceMaltBlock;
import net.pochi.pochimod.block.custom.crops.*;
import net.pochi.pochimod.fluid.ModFluids;
import net.pochi.pochimod.item.ModItems;
import net.pochi.pochimod.util.ModCauldronInteraction;
import net.pochi.pochimod.world.feature.tree.*;

import java.util.function.Function;
import java.util.function.Supplier;

public class ModBlocks {

    public static final DeferredRegister.Blocks BLOCKS =
            DeferredRegister.createBlocks(PochiMod.MOD_ID);

    public static final DeferredHolder<Block, Block> SOLIDIFIED_LAVA =
            registryBlock("solidified_lava", SolidifiedLavaBlock::new,
                    () -> BlockBehaviour.Properties.of()
                            .mapColor(MapColor.FIRE)
                            .strength(0.5F)
                            .sound(SoundType.STONE)
                            .lightLevel((state) -> 15)
                            .noOcclusion());

    /* ---- 宝石（塊、芽生えたブロック、芽、クラスターの一式） ---- */

    public static final GemSet CINNABAR = GemSet.register("cinnabar");
    public static final GemSet BLACK_DIAMOND = GemSet.register("black_diamond");
    public static final GemSet YELLOW_DIAMOND = GemSet.register("yellow_diamond");
    public static final GemSet MORGANITE = GemSet.register("morganite");
    public static final GemSet GOSHENITE = GemSet.register("goshenite");
    public static final GemSet RUTILE = GemSet.register("rutile");
    public static final GemSet JADE = GemSet.register("jade", BuddingJade::new);
    public static final GemSet EUCLASE = GemSet.register("euclase");
    public static final GemSet ALEXANDRITE = GemSet.register("alexandrite");
    public static final GemSet PHOSPHOPHYLITE = GemSet.register("phosphophylite");

    //鉱石
    public static final DeferredHolder<Block, Block> SALT_BLOCK = registryBlock("salt_block",
            Block::new,
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.SAND).strength(3f)
                    .requiresCorrectToolForDrops());

    public static final DeferredHolder<Block, Block> RAINBOW_WOOD = registryBlock("rainbow_wood",
            Block::new,
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).strength(3f)
                    .requiresCorrectToolForDrops());

    public static final DeferredHolder<Block, Block> CHROMITE_ORE = registryBlock("chromite_ore",
            Block::new,
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).strength(3f)
                    .requiresCorrectToolForDrops());

    public static final DeferredHolder<Block, Block> DEEPSLATE_CHROMITE_ORE = registryBlock("deepslate_chromite_ore",
            Block::new,
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).strength(3f)
                    .requiresCorrectToolForDrops());

    public static final DeferredHolder<Block, Block> NETHERRACK_CHROMITE_ORE = registryBlock("netherrack_chromite_ore",
            Block::new,
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).strength(3f)
                    .requiresCorrectToolForDrops());
    //ここまでで一つの鉱石
    //蛍石
    public static final DeferredHolder<Block, Block> FLUORITE_ORE = registryBlock("fluorite_ore",
            Block::new,
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).strength(4f)
                    .requiresCorrectToolForDrops());

    public static final DeferredHolder<Block, Block> DEEPSLATE_FLUORITE_ORE = registryBlock("deepslate_fluorite_ore",
            Block::new,
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).strength(4f)
                    .requiresCorrectToolForDrops());

    public static final DeferredHolder<Block, Block> NETHERRACK_FLUORITE_ORE = registryBlock("netherrack_fluorite_ore",
            Block::new,
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).strength(4f)
                    .requiresCorrectToolForDrops());
    //ここまでで一つの鉱石
    //ミョウバン
    public static final DeferredHolder<Block, Block> ALUNITE_ORE = registryBlock("alunite_ore",
            Block::new,
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).strength(3f)
                    .requiresCorrectToolForDrops());

    public static final DeferredHolder<Block, Block> DEEPSLATE_ALUNITE_ORE = registryBlock("deepslate_alunite_ore",
            Block::new,
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).strength(3f)
                    .requiresCorrectToolForDrops());

    public static final DeferredHolder<Block, Block> NETHERRACK_ALUNITE_ORE = registryBlock("netherrack_alunite_ore",
            Block::new,
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).strength(3f)
                    .requiresCorrectToolForDrops());

    //ボーキサイト
    public static final DeferredHolder<Block, Block> BAUXITE_ORE = registryBlock("bauxite_ore",
            Block::new,
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).strength(3f)
                    .requiresCorrectToolForDrops());

    public static final DeferredHolder<Block, Block> DEEPSLATE_BAUXITE_ORE = registryBlock("deepslate_bauxite_ore",
            Block::new,
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).strength(3f)
                    .requiresCorrectToolForDrops());

    public static final DeferredHolder<Block, Block> NETHERRACK_BAUXITE_ORE = registryBlock("netherrack_bauxite_ore",
            Block::new,
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).strength(3f)
                    .requiresCorrectToolForDrops());

    //チタン
    public static final DeferredHolder<Block, Block> TITANIUM_ORE = registryBlock("titanium_ore",
            Block::new,
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).strength(6f)
                    .requiresCorrectToolForDrops());

    public static final DeferredHolder<Block, Block> DEEPSLATE_TITANIUM_ORE = registryBlock("deepslate_titanium_ore",
            Block::new,
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).strength(6f)
                    .requiresCorrectToolForDrops());

    public static final DeferredHolder<Block, Block> NETHERRACK_TITANIUM_ORE = registryBlock("netherrack_titanium_ore",
            Block::new,
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).strength(6f)
                    .requiresCorrectToolForDrops());

    //マグネシウム
    public static final DeferredHolder<Block, Block> MAGUNESIUM_ORE = registryBlock("magunesium_ore",
            Block::new,
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).strength(3f)
                    .requiresCorrectToolForDrops());

    public static final DeferredHolder<Block, Block> DEEPSLATE_MAGUNESIUM_ORE = registryBlock("deepslate_magunesium_ore",
            Block::new,
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).strength(3f)
                    .requiresCorrectToolForDrops());

    public static final DeferredHolder<Block, Block> NETHERRACK_MAGUNESIUM_ORE = registryBlock("netherrack_magunesium_ore",
            Block::new,
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).strength(3f)
                    .requiresCorrectToolForDrops());

    //バナジウム
    public static final DeferredHolder<Block, Block> VANADIUM_ORE = registryBlock("vanadium_ore",
            Block::new,
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).strength(3f)
                    .requiresCorrectToolForDrops());

    public static final DeferredHolder<Block, Block> DEEPSLATE_VANADIUM_ORE = registryBlock("deepslate_vanadium_ore",
            Block::new,
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).strength(3f)
                    .requiresCorrectToolForDrops());

    public static final DeferredHolder<Block, Block> NETHERRACK_VANADIUM_ORE = registryBlock("netherrack_vanadium_ore",
            Block::new,
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).strength(3f)
                    .requiresCorrectToolForDrops());

    //建材・塊
    public static final DeferredHolder<Block, Block> CHROMITE_BLOCK = registryBlock("chromite_block",
            Block::new,
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).strength(5f)
                    .requiresCorrectToolForDrops());

    public static final DeferredHolder<Block, Block> STAINLESS_BLOCK = registryBlock("stainless_block",
            Block::new,
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).strength(5f)
                    .requiresCorrectToolForDrops());

    public static final DeferredHolder<Block, Block> FLUORITE_BLOCK = registryBlock("fluorite_block",
            TransparentBlock::new,
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS).strength(5f)
                    .noOcclusion().requiresCorrectToolForDrops());

    public static final DeferredHolder<Block, Block> ALUNITE_BLOCK = registryBlock("alunite_block",
            TransparentBlock::new,
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS).strength(5f)
                    .noOcclusion().requiresCorrectToolForDrops());

    public static final DeferredHolder<Block, Block> ALUMINUM_BLOCK = registryBlock("aluminum_block",
            TransparentBlock::new,
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS).strength(5f)
                    .noOcclusion().requiresCorrectToolForDrops());

    public static final DeferredHolder<Block, Block> TITANIUM_BLOCK = registryBlock("titanium_block",
            TransparentBlock::new,
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS).strength(5f)
                    .noOcclusion().requiresCorrectToolForDrops());

    public static final DeferredHolder<Block, Block> MAGUNESIUM_BLOCK = registryBlock("magunesium_block",
            TransparentBlock::new,
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS).strength(5f)
                    .noOcclusion().requiresCorrectToolForDrops());

    public static final DeferredHolder<Block, Block> VANADIUM_BLOCK = registryBlock("vanadium_block",
            TransparentBlock::new,
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS).strength(5f)
                    .noOcclusion().requiresCorrectToolForDrops());

    public static final DeferredHolder<Block, Block> PAMMUKALE_BLOCK = registryBlock("pammukale_block",
            Block::new,
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).strength(3f)
                    .requiresCorrectToolForDrops());

    //特殊ブロック
    public static final DeferredHolder<Block, Block> SANITARY_BLOCK = registryBlock("sanitary_block",
            SanitaryBlock::new,
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).strength(5f)
                    .requiresCorrectToolForDrops());

    //農作物
    public static final DeferredHolder<Block, Block> ASPARAGUS = crop("asparagus", () -> ModItems.ASPARAGUS_SEEDS.get());
    public static final DeferredHolder<Block, Block> CABBAGE = crop("cabbage", () -> ModItems.CABBAGE_SEEDS.get());
    public static final DeferredHolder<Block, Block> RICE_BLOCK = crop("rice", () -> ModItems.RICE_SEEDS.get());
    public static final DeferredHolder<Block, Block> MINT_BLOCK = crop("mint", () -> ModItems.MINT_SEEDS.get());
    public static final DeferredHolder<Block, Block> TOMATO_BLOCK = crop("tomato", () -> ModItems.TOMATO_SEEDS.get());
    public static final DeferredHolder<Block, Block> CORN_BLOCK = crop("corn", () -> ModItems.CORN_SEEDS.get());
    public static final DeferredHolder<Block, Block> ONION_BLOCK = crop("onion", () -> ModItems.ONION_SEEDS.get());
    public static final DeferredHolder<Block, Block> GINGER_BLOCK = crop("ginger", () -> ModItems.GINGER_SEEDS.get());
    public static final DeferredHolder<Block, Block> GREEN_PEPPER_BLOCK = crop("green_pepper", () -> ModItems.GREEN_PEPPER_SEEDS.get());
    public static final DeferredHolder<Block, Block> PAPRIKA_BLOCK = crop("paprika", () -> ModItems.PAPRIKA_SEEDS.get());
    public static final DeferredHolder<Block, Block> EGGPLANT_BLOCK = crop("eggplant", () -> ModItems.EGGPLANT_SEEDS.get());
    public static final DeferredHolder<Block, Block> WHITE_RADISH_BLOCK = crop("white_radish", () -> ModItems.WHITE_RADISH_SEEDS.get());
    // FIXME: 唐辛子の種がアスパラガスの種になっている（整理前からの挙動）。意図したものでなければ CHILI_PEPPER_SEEDS に直す
    public static final DeferredHolder<Block, Block> CHILI_PEPPER_BLOCK = crop("chili_pepper", () -> ModItems.ASPARAGUS_SEEDS.get());
    // FIXME: バジルの種がキャベツの種になっている（整理前からの挙動）。意図したものでなければ BASIL_SEEDS に直す
    public static final DeferredHolder<Block, Block> BASIL_BLOCK = crop("basil", () -> ModItems.CABBAGE_SEEDS.get());
    public static final DeferredHolder<Block, Block> LOTUS_ROOT_BLOCK = crop("lotus_root", () -> ModItems.LOTUS_ROOT_SEEDS.get());

    //鉱石の作物
    public static final DeferredHolder<Block, Block> CROP_DIAMOND = crop("crop_diamond", () -> Items.DIAMOND);
    public static final DeferredHolder<Block, Block> CROP_COAL = crop("crop_coal", () -> Items.COAL);
    public static final DeferredHolder<Block, Block> CROP_COPPER = crop("crop_copper", () -> Items.RAW_COPPER);
    public static final DeferredHolder<Block, Block> CROP_REDSTONE = crop("crop_redstone", () -> Items.REDSTONE);
    public static final DeferredHolder<Block, Block> CROP_LAPIS = crop("crop_lapis", () -> Items.LAPIS_LAZULI);
    public static final DeferredHolder<Block, Block> CROP_IRON = crop("crop_iron", () -> Items.RAW_IRON);
    public static final DeferredHolder<Block, Block> CROP_GOLD = crop("crop_gold", () -> Items.RAW_GOLD);
    public static final DeferredHolder<Block, Block> CROP_EMERALD = crop("crop_emerald", () -> Items.EMERALD);

    //作業台
    public static final DeferredHolder<Block, Block> BFURNACE_BLOCK = registryBlock("bfurnace_block",
            BFurnaceBlock::new,
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).strength(4f)
                    .requiresCorrectToolForDrops().noOcclusion());

    public static final DeferredHolder<Block, Block> DISTILLER_BLOCK = registryBlock("distiller_block",
            DistillerBlock::new,
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).strength(4f)
                    .noOcclusion());

    public static final DeferredHolder<Block, Block> SAKE_DARU_BLOCK = registryBlock("sakedaru_block",
            SakeDaruBlock::new,
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).strength(4f)
                    .noOcclusion());

    public static final DeferredHolder<Block, Block> MIXER_BLOCK = registryBlock("mixer_block",
            MixerBlock::new,
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).strength(1f)
                    .noOcclusion());

    public static final DeferredHolder<Block, Block> FRYPAN_BLOCK = registryBlock("frypan_block",
            FryPanBlock::new,
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).strength(1f)
                    .noOcclusion());

    /* ---- 木（原木、葉、苗木、建材の一式）。木を足すときはここに1つ足す ---- */

    public static final WoodSet CABERNET_SAUVIGNON = WoodSet.builder("cabernet_sauvignon", () -> SauviconTreeGrower.INSTANCE)
            .hangingFruit(() -> ModBlocks.GRAPE_BLOCK.get()).vanillaGateAndPlate().build();
    public static final WoodSet MAPLE = WoodSet.builder("maple", () -> MapleTreeGrower.INSTANCE).build();
    // 原木の皮をはぐとシナモンが採れる
    public static final WoodSet CINNAMON = WoodSet.builder("cinnamon", () -> CinnamonTreeGrower.INSTANCE)
            .logs(ModFlammableRotatedPillarDropBlock::new).build();
    public static final WoodSet COLA = WoodSet.builder("cola", () -> ColaTreeGrower.INSTANCE).build();
    public static final WoodSet LEMON = WoodSet.builder("lemon", () -> LemonTreeGrower.INSTANCE)
            .hangingFruit(() -> ModBlocks.LEMON_BLOCK.get()).build();
    // FIXME: プラム、チェリー、バナナ、ピーチ、ココナッツの葉は、骨粉でレモンがぶら下がる（整理前からの挙動）。
    //        意図したものでなければ、LEMON_BLOCK を PLUM_BLOCK などに直す
    public static final WoodSet PLUM = WoodSet.builder("plum", () -> PlumTreeGrower.INSTANCE)
            .hangingFruit(() -> ModBlocks.LEMON_BLOCK.get()).build();
    public static final WoodSet CHERRY = WoodSet.builder("cherry", () -> CherryTreeGrower.INSTANCE)
            .hangingFruit(() -> ModBlocks.LEMON_BLOCK.get()).build();
    public static final WoodSet BANANA = WoodSet.builder("banana", () -> BananaTreeGrower.INSTANCE)
            .hangingFruit(() -> ModBlocks.LEMON_BLOCK.get()).build();
    public static final WoodSet PEACH = WoodSet.builder("peach", () -> PeachTreeGrower.INSTANCE)
            .hangingFruit(() -> ModBlocks.LEMON_BLOCK.get()).build();
    public static final WoodSet COCONUT = WoodSet.builder("coconut", () -> CoconutTreeGrower.INSTANCE)
            .hangingFruit(() -> ModBlocks.LEMON_BLOCK.get()).build();
    public static final WoodSet ALMOND = WoodSet.builder("almond", () -> AlmondTreeGrower.INSTANCE).build();
    public static final WoodSet DURIAN = WoodSet.builder("durian", () -> DurianTreeGrower.INSTANCE).build();
    // FIXME: コーヒーの木だけ、斧で皮をはげない（整理前からの挙動）。意図したものでなければ notStrippable() を消す
    public static final WoodSet COFFEE = WoodSet.builder("coffee", () -> CoffeeTreeGrower.INSTANCE).notStrippable().build();
    public static final WoodSet KIWI = WoodSet.builder("kiwi", () -> KiwiTreeGrower.INSTANCE)
            .hangingFruit(() -> ModBlocks.KIWI_BLOCK.get()).vanillaGateAndPlate().build();

    /* ---- 葉にぶら下がる実（苗木としても植えられる） ---- */

    public static final DeferredHolder<Block, Block> GRAPE_BLOCK = hangingFruit("grape_block", () -> SauviconTreeGrower.INSTANCE, () -> ModItems.GRAPE.get(), CABERNET_SAUVIGNON);
    public static final DeferredHolder<Block, Block> LEMON_BLOCK = hangingFruit("lemon_block", () -> LemonTreeGrower.INSTANCE, () -> ModItems.LEMON.get(), LEMON);
    public static final DeferredHolder<Block, Block> PLUM_BLOCK = hangingFruit("plum_block", () -> PlumTreeGrower.INSTANCE, () -> ModItems.PLUM.get(), PLUM);
    public static final DeferredHolder<Block, Block> CHERRY_BLOCK = hangingFruit("cherry_block", () -> CherryTreeGrower.INSTANCE, () -> ModItems.CHERRY.get(), CHERRY);
    public static final DeferredHolder<Block, Block> BANANA_BLOCK = hangingFruit("banana_block", () -> BananaTreeGrower.INSTANCE, () -> ModItems.BANANA.get(), BANANA);
    public static final DeferredHolder<Block, Block> PEACH_BLOCK = hangingFruit("peach_block", () -> PeachTreeGrower.INSTANCE, () -> ModItems.PEACH.get(), PEACH);
    public static final DeferredHolder<Block, Block> COCONUT_BLOCK = hangingFruit("coconut_block", () -> CoconutTreeGrower.INSTANCE, () -> ModItems.COCONUT.get(), COCONUT);
    // FIXME: キウイの実を植えると、レモンの木が育つ（整理前からの挙動）。意図したものでなければ KiwiTreeGrower に直す
    public static final DeferredHolder<Block, Block> KIWI_BLOCK = hangingFruit("kiwi_block", () -> LemonTreeGrower.INSTANCE, () -> ModItems.KIWI.get(), KIWI);

    /* ---- 幹の横に付く実 ---- */

    public static final DeferredHolder<Block, Block> COLA_FRUIT = wallFruit("cola_fruit", COLA);
    public static final DeferredHolder<Block, Block> ALMOND_FRUIT = wallFruit("almond_fruit", ALMOND);
    public static final DeferredHolder<Block, Block> DURIAN_FRUIT = wallFruit("durian_fruit", DURIAN);
    public static final DeferredHolder<Block, Block> COFFEE_FRUIT = wallFruit("coffee_fruit", COFFEE);

    public static final DeferredHolder<Block, Block> TEA_BUSH = bush("tea_bush", () -> ModItems.TEA.get());
    public static final DeferredHolder<Block, Block> OLIVE_BUSH = bush("olive_bush", () -> ModItems.OLIVE.get());
    public static final DeferredHolder<Block, Block> BLUE_BERRY_BUSH = bush("blue_berry_bush", () -> ModItems.BLUE_BERRY.get());
    public static final DeferredHolder<Block, Block> HOP_BUSH = bush("hop_bush", () -> ModItems.HOP.get());
    public static final DeferredHolder<Block, Block> PEPPER_BUSH = bush("pepper_bush", () -> ModItems.PEPPER.get());

    public static final DeferredHolder<Block, Block> RAW_COFFEE_BLOCK = registryBlock("raw_coffee_block",
            Block::new,
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).strength(3f)
                    .requiresCorrectToolForDrops());

    public static final DeferredHolder<Block, Block> COFFEE_BLOCK = registryBlock("coffee_block",
            Block::new,
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).strength(3f)
                    .requiresCorrectToolForDrops());

    public static final DeferredHolder<Block, Block> MUSK_COFFEE_BLOCK = registryBlock("musk_coffee_block",
            Block::new,
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).strength(3f)
                    .requiresCorrectToolForDrops());

    //花
    public static final DeferredHolder<Block, Block> QUEEN_OF_NIGHT = registryBlock("queen_of_night",
            TallFlowerBlock::new,
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.SUNFLOWER));

    public static final DeferredHolder<Block, Block> ROSE = registryBlock("rose",
            props -> new FlowerBlock(MobEffects.GLOWING, 5, props),
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.DANDELION));

    public static final DeferredHolder<Block, Block> CAMOMILE = registryBlock("camomile",
            props -> new FlowerBlock(MobEffects.GLOWING, 5, props),
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.DANDELION));

    public static final DeferredHolder<Block, Block> THYME = registryBlock("thyme",
            props -> new FlowerBlock(MobEffects.GLOWING, 5, props),
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.DANDELION));

    public static final DeferredHolder<Block, Block> OREGANO = registryBlock("oregano",
            props -> new FlowerBlock(MobEffects.GLOWING, 5, props),
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.DANDELION));

    public static final DeferredHolder<Block, Block> SEED_PLAIN = registryBlock("seed_plain",
            props -> new FlowerBlock(MobEffects.GLOWING, 5, props),
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.DANDELION));

    public static final DeferredHolder<Block, Block> SEED_JUNGLE = registryBlock("seed_jungle",
            props -> new FlowerBlock(MobEffects.GLOWING, 5, props),
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.DANDELION));

    public static final DeferredHolder<Block, Block> SEED_TAIGA = registryBlock("seed_taiga",
            props -> new FlowerBlock(MobEffects.GLOWING, 5, props),
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.DANDELION));

    public static final DeferredHolder<Block, Block> SEED_SAVANNA = registryBlock("seed_savanna",
            props -> new FlowerBlock(MobEffects.GLOWING, 5, props),
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.DANDELION));

    //public static final DeferredHolder<Block, Block> CHAIR = registryBlock("chair",
    //        () -> new ChainBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).strength(4f)
    //                .requiresCorrectToolForDrops().noOcclusion()));

    //液体とCauldron
    public static final DeferredHolder<Block, LiquidBlock> CLEAN_WATER_BLOCK = BLOCKS.registerBlock("clean_water_block",
            props -> new LiquidBlock(ModFluids.SOURCE_CLEAN.get(), props),
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.WATER).noLootTable());
    public static final DeferredHolder<Block, Block> CLEAN_WATER_CAULDRON = BLOCKS.registerBlock("clean_water_cauldron",
            props -> new ModCauldronBlock(props, ModCauldronInteraction.CLEAN_WATER),
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.CAULDRON).noLootTable());
    public static final DeferredHolder<Block, LiquidBlock> WHISKEY_BLOCK = BLOCKS.registerBlock("whiskey_block",
            props -> new LiquidBlock(ModFluids.SOURCE_WHISKEY.get(), props),
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.WATER).noLootTable());

    public static final DeferredHolder<Block, Block> WHISKEY_CAULDRON = BLOCKS.registerBlock("whiskey_cauldron",
            props -> new ModCauldronBlock(props, ModCauldronInteraction.WHISKEY),
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.CAULDRON).noLootTable());

    public static final DeferredHolder<Block, Block> ROW_WHISKEY_CAULDRON = BLOCKS.registerBlock("row_whiskey_cauldron",
            props -> new ModCauldronBlock(props, ModCauldronInteraction.CLEAN_WATER),
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.CAULDRON).noLootTable());

    public static final DeferredHolder<Block, LiquidBlock> MAPLE_BLOCK = BLOCKS.registerBlock("maple_block",
            props -> new LiquidBlock(ModFluids.SOURCE_MAPLE.get(), props),
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.WATER).noLootTable());

    public static final DeferredHolder<Block, Block> MAPLE_CAULDRON = BLOCKS.registerBlock("maple_cauldron",
            props -> new ModCauldronBlock(props, ModCauldronInteraction.MAPLE),
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.CAULDRON).noLootTable());

    public static final DeferredHolder<Block, LiquidBlock> SAKE_BLOCK = BLOCKS.registerBlock("sake_block",
            props -> new LiquidBlock(ModFluids.SOURCE_SAKE.get(), props),
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.WATER).noLootTable());

    public static final DeferredHolder<Block, Block> SAKE_CAULDRON = BLOCKS.registerBlock("sake_cauldron",
            props -> new ModCauldronBlock(props, ModCauldronInteraction.SAKE),
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.CAULDRON).noLootTable());

    public static final DeferredHolder<Block, Block> WHITE_LIQUEUR_CAULDRON = BLOCKS.registerBlock("white_liqueur_cauldron",
            props -> new ModCauldronBlock(props, ModCauldronInteraction.WHITE_LIQUEUR),
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.CAULDRON).noLootTable());

    public static final DeferredHolder<Block, Block> HABU_LIQUEUR_CAULDRON = BLOCKS.registerBlock("habu_liqueur_cauldron",
            props -> new ModCauldronBlock(props, ModCauldronInteraction.HABU_LIQUEUR),
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.CAULDRON).noLootTable());

    public static final DeferredHolder<Block, LiquidBlock> WINE_BLOCK = BLOCKS.registerBlock("wine_block",
            props -> new LiquidBlock(ModFluids.SOURCE_WINE.get(), props),
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.WATER).noLootTable());

    public static final DeferredHolder<Block, Block> WINE_CAULDRON = BLOCKS.registerBlock("wine_cauldron",
            props -> new ModCauldronBlock(props, ModCauldronInteraction.WINE),
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.CAULDRON).noLootTable());

    public static final DeferredHolder<Block, LiquidBlock> WHITE_WINE_BLOCK = BLOCKS.registerBlock("white_wine_block",
            props -> new LiquidBlock(ModFluids.SOURCE_WHITE_WINE.get(), props),
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.WATER).noLootTable());

    public static final DeferredHolder<Block, Block> WHITE_WINE_CAULDRON = BLOCKS.registerBlock("white_wine_cauldron",
            props -> new ModCauldronBlock(props, ModCauldronInteraction.WHITE_WINE),
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.CAULDRON).noLootTable());

    public static final DeferredHolder<Block, Block> RICE_CAULDRON_ROW = BLOCKS.registerBlock("rice_cauldron_row",
            props -> new ModCauldronBlock(props, ModCauldronInteraction.R_RICE),
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.CAULDRON).noLootTable());

    public static final DeferredHolder<Block, Block> RICE_CAULDRON_PROCESSED = BLOCKS.registerBlock("rice_cauldron_processed",
            props -> new ModCauldronBlock(props, ModCauldronInteraction.P_RICE),
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.CAULDRON).noLootTable());
    public static final DeferredHolder<Block, Block> J_MALT_CAULDRON = BLOCKS.registerBlock("j_malt_cauldron",
            props -> new ModCauldronBlock(props, ModCauldronInteraction.J_MALT),
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.CAULDRON).noLootTable());

    public static final DeferredHolder<Block, Block> YEAST_STARTER_CAULDRON_ROW = BLOCKS.registerBlock("yeast_starter_cauldron_row",
            props -> new ModCauldronBlock(props, ModCauldronInteraction.R_YEAST),
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.CAULDRON).noLootTable());

    public static final DeferredHolder<Block, Block> YEAST_STARTER_CAULDRON_PROCESSED = BLOCKS.registerBlock("yeast_starter_cauldron_processed",
            props -> new ModCauldronBlock(props, ModCauldronInteraction.P_YEAST),
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.CAULDRON).noLootTable());

    public static final DeferredHolder<Block, Block> MASH_CAULDRON_ROW = BLOCKS.registerBlock("mash_cauldron_row",
            props -> new ModCauldronBlock(props, ModCauldronInteraction.R_MASH),
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.CAULDRON).noLootTable());

    public static final DeferredHolder<Block, Block> MASH_CAULDRON_PROCESSED = BLOCKS.registerBlock("mash_cauldron_processed",
            props -> new ModCauldronBlock(props, ModCauldronInteraction.P_MASH),
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.CAULDRON).noLootTable());

    public static final DeferredHolder<Block, Block> MASH_RICE_CAULDRON_PROCESSED = BLOCKS.registerBlock("mash_rice_cauldron_processed",
            props -> new ModCauldronBlock(props, ModCauldronInteraction.P_MASH_RICE),
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.CAULDRON).noLootTable());

    public static final DeferredHolder<Block, Block> BOILED_RICE_BLOCK = registryBlock("boiled_rice_block",
            RiceMaltBlock::new,
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.SNOW_BLOCK).noLootTable());

    public static final DeferredHolder<Block, Block> JAPANESE_MALT_P = registryBlock("japanese_malt_p",
            RiceMaltBlock::new,
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.SNOW_BLOCK).noLootTable());

    public static final DeferredHolder<Block, Block> JAPANESE_MALT_R = registryBlock("japanese_malt_r",
            RiceMaltBlock::new,
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.SNOW_BLOCK).noLootTable());

    public static final DeferredHolder<Block, LiquidBlock> MASH_BLOCK = BLOCKS.registerBlock("mash_block",
            props -> new LiquidBlock(ModFluids.SOURCE_MASH.get(), props),
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.WATER).noLootTable());

    public static final DeferredHolder<Block, LiquidBlock> YEAST_BLOCK = BLOCKS.registerBlock("yeast_block",
            props -> new LiquidBlock(ModFluids.SOURCE_YEAST.get(), props),
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.WATER).noLootTable());

    public static final DeferredHolder<Block, Block> GRAPE_CAULDRON = BLOCKS.registerBlock("gapre_cauldron",
            props -> new ModCauldronBlock(props, ModCauldronInteraction.GRAPE),
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.CAULDRON).noLootTable());

    public static final DeferredHolder<Block, Block> GRAPE_JUICE_CAULDRON = BLOCKS.registerBlock("grape_juice_cauldron",
            props -> new ModCauldronBlock(props, ModCauldronInteraction.GRAPE_JUICE),
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.CAULDRON).noLootTable());

    public static final DeferredHolder<Block, Block> WHITE_GRAPE_JUICE_CAULDRON = BLOCKS.registerBlock("white_grape_juice_cauldron",
            props -> new ModCauldronBlock(props, ModCauldronInteraction.WHITE_GRAPE_JUICE),
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.CAULDRON).noLootTable());

    public static final DeferredHolder<Block, Block> APPLE_CAULDRON = BLOCKS.registerBlock("apple_cauldron",
            props -> new ModCauldronBlock(props, ModCauldronInteraction.APPLE),
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.CAULDRON).noLootTable());

    public static final DeferredHolder<Block, Block> APPLE_JUICE_CAULDRON = BLOCKS.registerBlock("apple_juice_cauldron",
            props -> new ModCauldronBlock(props, ModCauldronInteraction.APPLE_JUICE),
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.CAULDRON).noLootTable());

    public static final DeferredHolder<Block, Block> APPLE_LIQUEUR_CAULDRON = BLOCKS.registerBlock("apple_liqueur_cauldron",
            props -> new ModCauldronBlock(props, ModCauldronInteraction.APPLE_LIQUEUR),
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.CAULDRON).noLootTable());

    public static final DeferredHolder<Block, Block> LEMON_CAULDRON = BLOCKS.registerBlock("lemon_cauldron",
            props -> new ModCauldronBlock(props, ModCauldronInteraction.LEMON),
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.CAULDRON).noLootTable());

    public static final DeferredHolder<Block, Block> LEMON_JUICE_CAULDRON = BLOCKS.registerBlock("lemon_juice_cauldron",
            props -> new ModCauldronBlock(props, ModCauldronInteraction.LEMON_JUICE),
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.CAULDRON).noLootTable());

    public static final DeferredHolder<Block, Block> LEMON_LIQUEUR_CAULDRON = BLOCKS.registerBlock("lemon_liqueur_cauldron",
            props -> new ModCauldronBlock(props, ModCauldronInteraction.LEMON_LIQUEUR),
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.CAULDRON).noLootTable());

    public static final DeferredHolder<Block, Block> PEACH_CAULDRON = BLOCKS.registerBlock("peach_cauldron",
            props -> new ModCauldronBlock(props, ModCauldronInteraction.PEACH),
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.CAULDRON).noLootTable());

    public static final DeferredHolder<Block, Block> PEACH_JUICE_CAULDRON = BLOCKS.registerBlock("peach_juice_cauldron",
            props -> new ModCauldronBlock(props, ModCauldronInteraction.PEACH_JUICE),
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.CAULDRON).noLootTable());

    public static final DeferredHolder<Block, Block> PEACH_LIQUEUR_CAULDRON = BLOCKS.registerBlock("peach_liqueur_cauldron",
            props -> new ModCauldronBlock(props, ModCauldronInteraction.PEACH_LIQUEUR),
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.CAULDRON).noLootTable());

    public static final DeferredHolder<Block, Block> PLUM_CAULDRON = BLOCKS.registerBlock("plum_cauldron",
            props -> new ModCauldronBlock(props, ModCauldronInteraction.PLUM),
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.CAULDRON).noLootTable());

    public static final DeferredHolder<Block, Block> PLUM_JUICE_CAULDRON = BLOCKS.registerBlock("plum_juice_cauldron",
            props -> new ModCauldronBlock(props, ModCauldronInteraction.PLUM_JUICE),
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.CAULDRON).noLootTable());

    public static final DeferredHolder<Block, Block> PLUM_LIQUEUR_CAULDRON = BLOCKS.registerBlock("plum_liqueur_cauldron",
            props -> new ModCauldronBlock(props, ModCauldronInteraction.PLUM_LIQUEUR),
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.CAULDRON).noLootTable());

    public static final DeferredHolder<Block, Block> BANANA_CAULDRON = BLOCKS.registerBlock("banana_cauldron",
            props -> new ModCauldronBlock(props, ModCauldronInteraction.BANANA),
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.CAULDRON).noLootTable());

    public static final DeferredHolder<Block, Block> BANANA_JUICE_CAULDRON = BLOCKS.registerBlock("banana_juice_cauldron",
            props -> new ModCauldronBlock(props, ModCauldronInteraction.BANANA_JUICE),
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.CAULDRON).noLootTable());

    public static final DeferredHolder<Block, Block> ALMON_CAULDRON = BLOCKS.registerBlock("almond_cauldron",
            props -> new ModCauldronBlock(props, ModCauldronInteraction.ALMOND),
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.CAULDRON).noLootTable());

    public static final DeferredHolder<Block, Block> ALMON_JUICE_CAULDRON = BLOCKS.registerBlock("almond_juice_cauldron",
            props -> new ModCauldronBlock(props, ModCauldronInteraction.ALMOND_JUICE),
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.CAULDRON).noLootTable());

    public static final DeferredHolder<Block, Block> COCONUT_CAULDRON = BLOCKS.registerBlock("coconut_cauldron",
            props -> new ModCauldronBlock(props, ModCauldronInteraction.COCONUT),
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.CAULDRON).noLootTable());

    public static final DeferredHolder<Block, Block> COCONUT_JUICE_CAULDRON = BLOCKS.registerBlock("coconut_juice_cauldron",
            props -> new ModCauldronBlock(props, ModCauldronInteraction.COCONUT_JUICE),
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.CAULDRON).noLootTable());

    public static final DeferredHolder<Block, Block> COFFEE_CAULDRON = BLOCKS.registerBlock("coffee_cauldron",
            props -> new ModCauldronBlock(props, ModCauldronInteraction.COFFEE),
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.CAULDRON).noLootTable());

    public static final DeferredHolder<Block, Block> MUSK_COFFEE_CAULDRON = BLOCKS.registerBlock("musk_coffee_cauldron",
            props -> new ModCauldronBlock(props, ModCauldronInteraction.MUSK_COFFEE),
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.CAULDRON).noLootTable());

    public static final DeferredHolder<Block, Block> POTTERS_WHEEL = BLOCKS.registerBlock("potters_wheel",
            PottersWheelBlock::new,
            () -> BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .strength(2.0f)
                    .sound(SoundType.WOOD)
                    .noOcclusion());

    public static final DeferredHolder<Block, Block> POTTERY_ON_WHEEL = BLOCKS.registerBlock("pottery_on_wheel",
            PotteryOnWheelBlock::new,
            () -> BlockBehaviour.Properties.of()
                    .mapColor(MapColor.CLAY)
                    .strength(0.5f)
                    .sound(SoundType.GRAVEL)
                    .noOcclusion());

    //僕が創造する世界で
    //public static final DeferredHolder<Block, Block> CREATE_TNT = registryBlock("create_tnt",
    //        () -> new CreateTnt(BlockBehaviour.Properties.ofFullCopy(Blocks.TNT).mapColor(MapColor.GRASS)));

    public static final DeferredHolder<Block, Block> BUBBLE = registryBlock("bubble",
            Bubble::new,
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS).strength(6f).noOcclusion()
                    .requiresCorrectToolForDrops());

    /** 成長段階が4つの作物 */
    private static DeferredHolder<Block, Block> crop(String name, Supplier<? extends ItemLike> seed) {
        return BLOCKS.registerBlock(name, props -> new SeedCropBlock(props, seed),
                () -> BlockBehaviour.Properties.ofFullCopy(Blocks.BEETROOTS).strength(0.2f).noCollision().noOcclusion());
    }

    /** 右クリックで収穫できる茂み */
    private static DeferredHolder<Block, Block> bush(String name, Supplier<? extends ItemLike> harvest) {
        return registryBlock(name, props -> new HarvestBushBlock(props, harvest),
                () -> BlockBehaviour.Properties.ofFullCopy(Blocks.AZALEA).randomTicks().strength(0.2F, 3.0F).sound(SoundType.WOOD).noOcclusion());
    }

    /** 葉にぶら下がる実 */
    private static DeferredHolder<Block, Block> hangingFruit(String name, Supplier<TreeGrower> grower, Supplier<? extends ItemLike> fruit, WoodSet wood) {
        return BLOCKS.registerBlock(name, props -> new HangingFruitBlock(props, grower.get(), fruit, wood.leaves()),
                () -> BlockBehaviour.Properties.ofFullCopy(Blocks.MANGROVE_PROPAGULE).noCollision().randomTicks().instabreak()
                        .sound(SoundType.GRASS).offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.DESTROY));
    }

    /** 幹の横に付く実 */
    private static DeferredHolder<Block, Block> wallFruit(String name, WoodSet wood) {
        return BLOCKS.registerBlock(name, props -> new WallFruitBlock(props, wood.wood()),
                () -> BlockBehaviour.Properties.ofFullCopy(Blocks.COCOA).randomTicks().strength(0.2F, 3.0F).sound(SoundType.WOOD).noOcclusion());
    }

    /** ブロックと、そのアイテムを登録する */
    static <T extends Block> DeferredHolder<Block, T> registryBlock(String name, Function<BlockBehaviour.Properties, T> factory, Supplier<BlockBehaviour.Properties> props) {
        DeferredHolder<Block, T> toReturn = BLOCKS.registerBlock(name, factory, props);
        registryBlockItem(name, toReturn);
        return toReturn;
    }

    private static void registryBlockItem(String name, DeferredHolder<Block, ?> block){
        ModItems.ITEMS.registerItem(name, props -> new BlockItem(block.get(), props));
    }

    public static void register (IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}
