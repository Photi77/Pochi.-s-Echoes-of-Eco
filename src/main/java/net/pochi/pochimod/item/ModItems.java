package net.pochi.pochimod.item;

import java.util.function.UnaryOperator;
import net.pochi.pochimod.nutrition.FoodNutritionRegistry;
import net.pochi.pochimod.nutrition.FoodNutritionData;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.*;
import net.minecraft.world.item.equipment.ArmorType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.pochi.pochimod.PochiMod;
import net.pochi.pochimod.block.ModBlocks;
import net.pochi.pochimod.fluid.ModFluids;
import net.pochi.pochimod.item.custom.*;
import net.pochi.pochimod.item.custom.armor.*;
import net.pochi.pochimod.item.custom.spell.*;
import net.pochi.pochimod.item.custom.tool.HammerHeadPickaxe;
import net.pochi.pochimod.item.custom.tool.VitalCheckItem;
import net.pochi.pochimod.item.custom.weapon.*;
import net.pochi.pochimod.mineral.MineralChunkItem;
import net.pochi.pochimod.mineral.RiverBrushItem;
import net.pochi.pochimod.mineral.tools.*;
import java.util.function.Function;
import net.pochi.pochimod.pottery.PotteryPattern;

public class ModItems {
    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(PochiMod.MOD_ID);

    public static final DeferredHolder<Item, Item> MINERAL_SWORD = ITEMS.registerItem("mineral_sword",
            MineralSwordItem::new);
    public static final DeferredHolder<Item, Item> MINERAL_PICKAXE = ITEMS.registerItem("mineral_pickaxe",
            MineralPickaxeItem::new);
    public static final DeferredHolder<Item, Item> MINERAL_SHOVEL = ITEMS.registerItem("mineral_shovel",
            MineralShovelItem::new);
    public static final DeferredHolder<Item, Item> MINERAL_AXE = ITEMS.registerItem("mineral_axe",
            MineralAxeItem::new);

    public static final DeferredHolder<Item, Item> MINERAL_HELMET = ITEMS.registerItem("mineral_helmet",
            props -> new MineralArmorItem(ArmorType.HELMET, props));
    public static final DeferredHolder<Item, Item> MINERAL_CHESTPLATE = ITEMS.registerItem("mineral_chestplate",
            props -> new MineralArmorItem(ArmorType.CHESTPLATE, props));
    public static final DeferredHolder<Item, Item> MINERAL_LEGGINGS = ITEMS.registerItem("mineral_leggings",
            props -> new MineralArmorItem(ArmorType.LEGGINGS, props));
    public static final DeferredHolder<Item, Item> MINERAL_BOOTS = ITEMS.registerItem("mineral_boots",
            props -> new MineralArmorItem(ArmorType.BOOTS, props));

    public static final DeferredHolder<Item, Item> MINERAL_RING = ITEMS.registerItem("mineral_ring",
            Item::new);

    //特殊アイテム
    public static final DeferredHolder<Item, Item> MINERAL_CHUNK = ITEMS.registerItem("mineral_chunk",
            MineralChunkItem::new,
            () -> new Item.Properties()
                            .stacksTo(64));

    public static final DeferredHolder<Item, Item> RIVER_BRUSH = ITEMS.registerItem("river_brush",
            RiverBrushItem::new,
            () -> new Item.Properties().durability(64)); // バニラブラシと同耐久

    public static final DeferredHolder<Item, Item> COMPOST = ITEMS.registerItem("compost",
            CompostItem::new,
            () -> new Item.Properties().stacksTo(64));
    public static final DeferredHolder<Item, Item> BAKED_ALUM = ITEMS.registerItem("baked_alum",
            Item::new);

    public static final DeferredHolder<Item, Item> DRAGONFLY_WINGS = ITEMS.registerItem("dragonfly_wings",
            Item::new);

    public static final DeferredHolder<Item, Item> SALT = ITEMS.registerItem("salt",
            Item::new);

    public static final DeferredHolder<Item, Item> HABU = ITEMS.registerItem("habu",
            Item::new);

    public static final DeferredHolder<Item, Item> FLY_BOAT = ITEMS.registerItem("fly_boat",
            FlyBoatItem::new);

    public static final DeferredHolder<Item, Item> FLY_CHEST_BOAT = ITEMS.registerItem("fly_chest_boat",
            FlyChestBoatItem::new);

    //インゴット
    public static final DeferredHolder<Item, Item> CHROMITE_INGOT = ITEMS.registerItem("chromite_ingot",
            Item::new);
    public static final DeferredHolder<Item, Item> ALUMINIUM_INGOT = ITEMS.registerItem("aluminium_ingot",
            Item::new);
    public static final DeferredHolder<Item, Item> TITANIUM_INGOT = ITEMS.registerItem("titanium_ingot",
            Item::new);
    public static final DeferredHolder<Item, Item> MAGUNESIUM_INGOT = ITEMS.registerItem("magunesium_ingot",
            Item::new);
    public static final DeferredHolder<Item, Item> VANADIUM_INGOT = ITEMS.registerItem("vanadium_ingot",
            Item::new);

    //インゴットfrom BFURNACE
    public static final DeferredHolder<Item, Item> STAINLESS = ITEMS.registerItem("stainless",
            Item::new);
    public static final DeferredHolder<Item, Item> DURALUMIN = ITEMS.registerItem("duralumin",
            Item::new);
    public static final DeferredHolder<Item, Item> TITAN_ALLOY = ITEMS.registerItem("titan_alloy",
            Item::new);
    public static final DeferredHolder<Item, Item> ELECTRON = ITEMS.registerItem("electron",
            Item::new);
    public static final DeferredHolder<Item, Item> VANADIUM_ALLOY = ITEMS.registerItem("vanadium_alloy",
            Item::new);

    //原石
    public static final DeferredHolder<Item, Item> ROW_CHROMITE = ITEMS.registerItem("row_chromite",
            Item::new);
    public static final DeferredHolder<Item, Item> ROW_FLUORITE = ITEMS.registerItem("row_fluorite",
            Item::new);
    public static final DeferredHolder<Item, Item> ROW_ALUNITE = ITEMS.registerItem("row_alunite",
            Item::new);
    public static final DeferredHolder<Item, Item> ROW_BAUXITE = ITEMS.registerItem("row_bauxite",
            Item::new);
    public static final DeferredHolder<Item, Item> ROW_TITANIUM = ITEMS.registerItem("row_titanium",
            Item::new);
    public static final DeferredHolder<Item, Item> ROW_MAGUNESIUM = ITEMS.registerItem("row_magunesium",
            Item::new);
    public static final DeferredHolder<Item, Item> ROW_VANADIUM = ITEMS.registerItem("row_vanadium",
            Item::new);

    public static final DeferredHolder<Item, Item> HAMMER_HEAD = ITEMS.registerItem("hammer_head",
            Item::new);

    //ツール
    public static final DeferredHolder<Item, Item> HAMMER_HEAD_PICKAXE = ITEMS.registerItem("hammer_head_pickaxe",
            props -> new HammerHeadPickaxe(props.pickaxe(ToolMaterial.IRON, 1.0F, -2.8F)));

    //public static final DeferredHolder<Item, Item> MANTIS_SHRIMP_GRAB = ITEMS.register("mantis_shrimp_grab",
    //        () -> new HammerHeadPickaxe(3, -2.4F,
    //                new Item.Properties()));
//
    //public static final DeferredHolder<Item, Item> PORCUPINE_SWORD = ITEMS.register("porcupine_sword",
    //        () -> new HammerHeadPickaxe(3, -2.4F,
    //                new Item.Properties()));

    public static final ToolSet CHROMITE_TOOLS = ToolSet.register("chromite", ToolMaterial.IRON, () -> ModItems.CHROMITE_INGOT.get());
    public static final ToolSet FLUORITE_TOOLS = ToolSet.register("fluorite", ModTiers.FLUORITE, () -> ModItems.ROW_FLUORITE.get());
    public static final ToolSet ALUNITE_TOOLS = ToolSet.register("alunite", ToolMaterial.IRON, () -> ModItems.ROW_ALUNITE.get());
    public static final ToolSet STAINLESS_TOOLS = ToolSet.register("stainless", ModTiers.STAINLESS, () -> ModItems.STAINLESS.get());
    public static final ToolSet ALUMINIUM_TOOLS = ToolSet.register("aluminium", ToolMaterial.IRON, () -> ModItems.ALUMINIUM_INGOT.get());
    public static final ToolSet TITANIUM_TOOLS = ToolSet.register("titanium", ToolMaterial.IRON, () -> ModItems.TITANIUM_INGOT.get());
    public static final ToolSet MAGUNESIUM_TOOLS = ToolSet.register("magunesium", ToolMaterial.IRON, () -> ModItems.MAGUNESIUM_INGOT.get());
    public static final ToolSet VANADIUM_TOOLS = ToolSet.register("vanadium", ToolMaterial.IRON, () -> ModItems.VANADIUM_INGOT.get());
    public static final ToolSet DURALUMIN_TOOLS = ToolSet.register("duralumin", ToolMaterial.IRON, () -> ModItems.DURALUMIN.get());
    public static final ToolSet TITAN_ALLOY_TOOLS = ToolSet.register("titan_alloy", ToolMaterial.IRON, () -> ModItems.TITAN_ALLOY.get());
    public static final ToolSet ELECTRON_TOOLS = ToolSet.register("electron", ToolMaterial.IRON, () -> ModItems.ELECTRON.get());
    public static final ToolSet VANADIUM_ALLOY_TOOLS = ToolSet.register("vanadium_alloy", ToolMaterial.IRON, () -> ModItems.VANADIUM_ALLOY.get());

    //呪文系
   public static final DeferredHolder<Item, Item> CROCODILE_JAW_CHAIN = ITEMS.registerItem("crocodile_jaw_chain",
            CrocodileJawChainItem::new,
            () -> new Item.Properties()
                            .stacksTo(1)
                            .rarity(Rarity.RARE));

    public static final DeferredHolder<Item, Item> LUNAR_CLAW_BLADE = ITEMS.registerItem("lunar_claw_blade",
            LunarClawBladeItem::new,
            () -> new Item.Properties()
                            .stacksTo(1)
                            .rarity(Rarity.RARE));

    public static final DeferredHolder<Item, Item> FLOWER_MANTIS_STAFF = ITEMS.registerItem("flower_staff",
            FlowerMantisStaffItem::new);

    public static final DeferredHolder<Item, Item> CLIONE_STAFF = ITEMS.registerItem("clione_staff",
            ClioneStaffItem::new);

    public static final DeferredHolder<Item, Item> SHIELD_CAST = ITEMS.registerItem("shield_cast",
            ShieldCast::new);

    public static final DeferredHolder<Item, Item> REVERSAL = ITEMS.registerItem("reversal",
            Reversal::new);

    public static final DeferredHolder<Item, Item> GOLEM_SUMMON = ITEMS.registerItem("golem_summon",
            GolemSummon::new);

    public static final DeferredHolder<Item, Item> ENDER_SPELL = ITEMS.registerItem("ender_spell",
            EnderManItem::new);

    public static final DeferredHolder<Item, Item> SOUL_SPELL = ITEMS.registerItem("soul_spell",
            SoulSandItem::new);

    public static final DeferredHolder<Item, Item> WEB_SHOOTER = ITEMS.registerItem("web_shooter",
            WebShooterItem::new);

    public static final DeferredHolder<Item, Item> TONBOKIRI = ITEMS.registerItem("tonbokiri",
            Tonbokiri::new);

    public static final DeferredHolder<Item, Item> MANTIS_GRAB = ITEMS.registerItem("mantis_grab",
            MantisGrab::new,
            () -> new Item.Properties().durability(125));

    public static final DeferredHolder<Item, Item> PICKAXE_ROD = ITEMS.registerItem("pickaxe_rod",
            PickaxeRod::new);

    public static final DeferredHolder<Item, Item> PICKAXE_STICK = ITEMS.registerItem("pickaxe_stick",
            PickaxeShoot::new);

    public static final DeferredHolder<Item, Item> WOODEN_NET = ITEMS.registerItem("wooden_net",
            CaptureNet::new,
            () -> new Item.Properties().durability(10));

    public static final DeferredHolder<Item, Item> IRON_NET = ITEMS.registerItem("iron_net",
            CaptureNet::new,
            () -> new Item.Properties().durability(20));

    public static final DeferredHolder<Item, Item> DIAMOND_NET = ITEMS.registerItem("diamond_net",
            CaptureNet::new,
            () -> new Item.Properties().durability(30));

    //防具
    public static final ArmorSet CHROMITE_ARMOR = ArmorSet.register("chromite", ModArmorMaterials.CHROMITE, () -> ModItems.CHROMITE_INGOT.get());
    public static final ArmorSet FLUORITE_ARMOR = ArmorSet.register("fluorite", ModArmorMaterials.FLUORITE, () -> ModItems.ROW_FLUORITE.get());
    public static final ArmorSet STAINLESS_ARMOR = ArmorSet.register("stainless", ModArmorMaterials.STAINLESS, () -> ModItems.STAINLESS.get());
    public static final ArmorSet ALUMINIUM_ARMOR = ArmorSet.register("aluminium", ModArmorMaterials.ALUMINIUM, () -> ModItems.ALUMINIUM_INGOT.get());
    public static final ArmorSet TITANIUM_ARMOR = ArmorSet.register("titanium", ModArmorMaterials.TITANIUM, () -> ModItems.TITANIUM_INGOT.get());
    public static final ArmorSet MAGUNESIUM_ARMOR = ArmorSet.register("magunesium", ModArmorMaterials.MAGUNESIUM, () -> ModItems.MAGUNESIUM_INGOT.get());
    public static final ArmorSet VANADIUM_ARMOR = ArmorSet.register("vanadium", ModArmorMaterials.VANADIUM, () -> ModItems.VANADIUM_INGOT.get());
    public static final ArmorSet DURALUMIN_ARMOR = ArmorSet.register("duralumin", ModArmorMaterials.DURALUMIN, () -> ModItems.DURALUMIN.get(), DuraluminArmorItem::new);
    public static final ArmorSet TITAN_ALLOY_ARMOR = ArmorSet.register("titan_alloy", ModArmorMaterials.TITAN_ALLOY, () -> ModItems.TITAN_ALLOY.get());
    public static final ArmorSet ELECTRON_ARMOR = ArmorSet.register("electron", ModArmorMaterials.ELECTRON, () -> ModItems.ELECTRON.get(), ElectronArmorItem::new);
    public static final ArmorSet VANADIUM_ALLOY_ARMOR = ArmorSet.register("vanadium_alloy", ModArmorMaterials.VANADIUM_ALLOY, () -> ModItems.VANADIUM_ALLOY.get());

    public static final DeferredHolder<Item, Item> PERISO_HELMET = ArmorSet.piece("periso_helmet", ModArmorMaterials.PERISO, ArmorType.HELMET, PerissoArmor::new);

    public static final DeferredHolder<Item, Item> ROCK_PENGUIN_BOOTS = ArmorSet.piece("rock_penguin_boots", ModArmorMaterials.ROCK_PENGUIN, ArmorType.BOOTS, RockPenguinArmor::new);

    public static final DeferredHolder<Item, Item> EMU_BOOTS = ArmorSet.piece("emu_boots", ModArmorMaterials.EMU, ArmorType.BOOTS, EmuArmorItem::new);

    public static final DeferredHolder<Item, Item> CASSOWARY_BOOTS = ArmorSet.piece("cassowary_boots", ModArmorMaterials.CASSOWARY, ArmorType.BOOTS, CassowaryArmorItem::new);

    public static final DeferredHolder<Item, Item> ANCIENT_LIZARD_HELMET = ArmorSet.piece("ancient_lizard_boots", ModArmorMaterials.ANCIENT, ArmorType.HELMET, AncientLizardArmor::new);

    public static final DeferredHolder<Item, Item> LEOPARD_GECKO_TAIL_BELT = ITEMS.registerItem("leopard_gecko_tail_belt",
            props -> new LeopardGeckoArmor(ModArmorMaterials.LEOPA,
                    ArmorType.LEGGINGS, props));

    //public static final DeferredHolder<Item, Item> PANGOLIN_CHESTPLATE = ITEMS.register("pangolin_chestplate",
    //        () -> new PangolinArmor(ModArmorMaterials.ROCK_PENGUIN, ArmorType.BOOTS, new Item.Properties()));

    /*
     * 食べ物と飲み物
     * - バニラ満腹度20相当の食事量で、各栄養素が100に届くように決める
     * - 食べ物：食材の実態に合わせる（スパイス=1、野菜=2〜4、料理=7〜10）
     * - 飲み物：水分補給を中心に、素材に応じた栄養素を足す
     * - 栄養素は、食材の実際の成分に基づく
     */
    public static final DeferredHolder<Item, Item> CAVIAR = food("caviar", 6, 1.5f, data -> data.protein(40).lipid(20).mineral(20)); // キャビア: 高タンパク・高ミネラルの高級食材
    public static final DeferredHolder<Item, Item> CABBAGE_LEAF = food("cabbage", 3, 0.4f, data -> data.vitamin(25).mineral(10).hydration(15)); // キャベツ
    public static final DeferredHolder<Item, Item> ASPARAGUS = food("asparagus", 2, 0.4f, data -> data.vitamin(35).mineral(15).hydration(10)); // アスパラガス
    public static final DeferredHolder<Item, Item> GRAPE = food("grape", 3, 0.5f, data -> data.vitamin(25).carbohydrate(20)); // ぶどう
    public static final DeferredHolder<Item, Item> LEMON = food("lemon", 2, 0.3f, data -> data.vitamin(50).carbohydrate(5)); // レモン: ビタミンC筆頭
    public static final DeferredHolder<Item, Item> CINNAMON = food("cinnamon", 1, 0.2f, data -> data.mineral(10).vitamin(10)); // シナモン（スパイス）
    public static final DeferredHolder<Item, Item> ROW_RICE = food("row_rice", 1, 0.2f, data -> data.carbohydrate(15)); // 籾米: 炊く前
    public static final DeferredHolder<Item, Item> RICE = food("rice", 5, 0.7f, data -> data.carbohydrate(50)); // 米: 炭水化物の主役
    public static final DeferredHolder<Item, Item> MINT = food("mint", 1, 0.2f, data -> data.vitamin(20).mineral(10)); // ミント

    public static final DeferredHolder<Item, Item> COLA = ITEMS.registerItem("cola",
            props -> withNutrition(new BlockItem(ModBlocks.COLA_FRUIT.get(), props), data -> data.carbohydrate(20).vitamin(10)),
            () -> new Item.Properties().food(ModFoods.VEGETABLE1, ModFoods.FAST));

    public static final DeferredHolder<Item, Item> TOMATO = food("tomato", 2, 0.3f, data -> data.vitamin(30).carbohydrate(10).hydration(15)); // トマト
    public static final DeferredHolder<Item, Item> CORN = food("corn", 4, 0.5f, data -> data.carbohydrate(30).vitamin(15)); // コーン
    public static final DeferredHolder<Item, Item> ONION = food("onion", 2, 0.3f, data -> data.vitamin(20).mineral(15).hydration(10)); // タマネギ
    public static final DeferredHolder<Item, Item> GINGER = food("ginger", 1, 0.2f, data -> data.vitamin(15).mineral(10)); // ショウガ（スパイス）
    public static final DeferredHolder<Item, Item> GREEN_PEPPER = food("green_pepper", 2, 0.3f, data -> data.vitamin(40).mineral(10)); // ピーマン: ビタミンC豊富
    public static final DeferredHolder<Item, Item> PAPRIKA = food("paprika", 2, 0.3f, data -> data.vitamin(45).carbohydrate(5)); // パプリカ: ビタミンC最高峰野菜
    public static final DeferredHolder<Item, Item> EGGPLANT = food("eggplant", 2, 0.3f, data -> data.vitamin(15).carbohydrate(10).mineral(10).hydration(10)); // ナス
    public static final DeferredHolder<Item, Item> WHITE_RADISH = food("white_radish", 2, 0.3f, data -> data.vitamin(20).mineral(15).hydration(15)); // 大根
    public static final DeferredHolder<Item, Item> PLUM = food("plum", 3, 0.5f, data -> data.vitamin(20).carbohydrate(15).mineral(10)); // 梅
    public static final DeferredHolder<Item, Item> CHERRY = food("cherry", 3, 0.5f, data -> data.vitamin(20).carbohydrate(20)); // チェリー
    public static final DeferredHolder<Item, Item> BANANA = food("banana", 4, 0.6f, data -> data.carbohydrate(40).vitamin(25).mineral(15)); // バナナ: カリウム豊富
    public static final DeferredHolder<Item, Item> COCONUT = food("coconut", 4, 0.7f, data -> data.lipid(25).carbohydrate(15).mineral(15)); // ココナッツ
    public static final DeferredHolder<Item, Item> PEACH = food("peach", 3, 0.5f, data -> data.vitamin(20).carbohydrate(20).hydration(10)); // 桃
    public static final DeferredHolder<Item, Item> KIWI = food("kiwi", 3, 0.5f, data -> data.vitamin(45).carbohydrate(15).mineral(10)); // キウイ: ビタミンC豊富

    public static final DeferredHolder<Item, Item> ALMOND = ITEMS.registerItem("almond",
            props -> withNutrition(new BlockItem(ModBlocks.ALMOND_FRUIT.get(), props), data -> data.lipid(30).protein(25).vitamin(20).mineral(15)),
            () -> new Item.Properties().food(ModFoods.VEGETABLE1, ModFoods.FAST));

    public static final DeferredHolder<Item, Item> DURIAN = ITEMS.registerItem("durian",
            props -> withNutrition(new BlockItem(ModBlocks.DURIAN_FRUIT.get(), props), data -> data.carbohydrate(25).lipid(10).vitamin(15)),
            () -> new Item.Properties().food(ModFoods.VEGETABLE1, ModFoods.FAST));

    public static final DeferredHolder<Item, Item> OLIVE = food("olive", 2, 0.5f, data -> data.lipid(35).vitamin(10).mineral(10)); // オリーブ: 良質な脂質
    public static final DeferredHolder<Item, Item> BLUE_BERRY = food("blue_berry", 2, 0.5f, data -> data.vitamin(35).carbohydrate(15)); // ブルーベリー: アントシアニン
    public static final DeferredHolder<Item, Item> CHILI_PEPPER = food("chili_pepper", 1, 0.2f, data -> data.vitamin(40)); // チリペッパー（スパイス）: カプサイシン
    public static final DeferredHolder<Item, Item> BASIL = food("basil", 1, 0.2f, data -> data.vitamin(20).mineral(10)); // バジル（ハーブ）
    public static final DeferredHolder<Item, Item> LOTUS_ROOT = food("lotus_root", 3, 0.5f, data -> data.carbohydrate(25).vitamin(15).mineral(20)); // レンコン: ミネラル・炭水化物
    public static final DeferredHolder<Item, Item> TOMATO_SAND = food("tomato_sand", 6, 0.7f, data -> data.carbohydrate(30).vitamin(20)); // トマトサンド
    public static final DeferredHolder<Item, Item> BANANA_SAND = food("banana_sand", 6, 0.7f, data -> data.carbohydrate(40).vitamin(15).mineral(10)); // バナナサンド
    public static final DeferredHolder<Item, Item> PEACH_SAND = food("peach_sand", 6, 0.7f, data -> data.carbohydrate(30).vitamin(15)); // 桃サンド
    public static final DeferredHolder<Item, Item> APPLE_SAND = food("apple_sand", 6, 0.7f, data -> data.carbohydrate(35).vitamin(15)); // りんごサンド
    public static final DeferredHolder<Item, Item> GRAPE_SAND = food("grape_sand", 6, 0.7f, data -> data.carbohydrate(35).vitamin(20)); // ぶどうサンド

    //frypanレシピ
    public static final DeferredHolder<Item, Item> ASPARAGUS_BACON = food("asparagus_bacon", 8, 1.0f, data -> data.protein(30).lipid(25).vitamin(20)); // アスパラガスベーコン
    public static final DeferredHolder<Item, Item> GINGER_PORK = food("ginger_pork", 8, 1.1f, data -> data.protein(40).lipid(30).vitamin(10)); // 生姜焼き
    public static final DeferredHolder<Item, Item> FRIED_EGGPLANT = food("fried_eggplant", 7, 0.9f, data -> data.vitamin(20).lipid(25).carbohydrate(15)); // 揚げナス
    public static final DeferredHolder<Item, Item> CHINJAOLOSE = food("chinjaolose", 8, 1.0f, data -> data.protein(35).vitamin(30).lipid(20)); // 青椒肉絲
    public static final DeferredHolder<Item, Item> POPCORN = food("popcorn", 5, 0.6f, data -> data.carbohydrate(35).lipid(10)); // ポップコーン
    public static final DeferredHolder<Item, Item> PIZZA_BRED = food("pizza_bread", 8, 0.9f, data -> data.carbohydrate(40).protein(25).lipid(20)); // ピザパン
    public static final DeferredHolder<Item, Item> BOILED_FISH = food("boiled_fish", 8, 1.1f, data -> data.protein(45).mineral(20).hydration(10)); // 煮魚
    public static final DeferredHolder<Item, Item> CORN_SOUP = food("corn_soup", 7, 0.8f, data -> data.carbohydrate(30).vitamin(20).hydration(20)); // コーンスープ
    public static final DeferredHolder<Item, Item> HAMBURGER = food("hamburger", 9, 1.0f, data -> data.protein(35).carbohydrate(35).lipid(30)); // ハンバーガー
    public static final DeferredHolder<Item, Item> PEPERONCINO = food("peperoncino", 8, 0.9f, data -> data.carbohydrate(40).vitamin(20).lipid(15)); // ペペロンチーノ
    public static final DeferredHolder<Item, Item> MABO_NASU = food("mabo_nasu", 8, 1.0f, data -> data.protein(25).vitamin(20).lipid(15).carbohydrate(15)); // 麻婆茄子
    public static final DeferredHolder<Item, Item> BAKED_CORN = food("baked_corn", 6, 0.8f, data -> data.carbohydrate(35).vitamin(15)); // 焼きとうもろこし
    public static final DeferredHolder<Item, Item> RADISH_MINCED_MEAT = food("radish_minced_meat", 8, 1.0f, data -> data.protein(30).vitamin(20).mineral(15)); // 大根のひき肉炒め
    public static final DeferredHolder<Item, Item> CHICKEN_EGG = food("chicken_egg", 4, 0.8f, data -> data.protein(35).lipid(25).mineral(20)); // 鶏の卵
    public static final DeferredHolder<Item, Item> GENOVESE = food("genovese", 8, 0.9f, data -> data.carbohydrate(40).vitamin(20).lipid(20)); // ジェノベーゼ
    public static final DeferredHolder<Item, Item> FRIED_ALMOND = food("fried_almond", 6, 0.9f, data -> data.lipid(30).protein(20).carbohydrate(10)); // 揚げアーモンド
    public static final DeferredHolder<Item, Item> GREEN_CARRY = food("green_carry", 9, 1.1f, data -> data.protein(25).vitamin(30).lipid(20).carbohydrate(20)); // グリーンカレー
    public static final DeferredHolder<Item, Item> GREEN_PEPPER_MINCED_MEAT = food("green_pepper_minced_meat", 8, 1.0f, data -> data.protein(35).vitamin(25).lipid(20)); // ピーマンのひき肉詰め
    public static final DeferredHolder<Item, Item> PEPE_CABBAGE = food("pepe_cabbage", 5, 0.7f, data -> data.vitamin(30).carbohydrate(15).mineral(10)); // ぺぺキャベツ
    public static final DeferredHolder<Item, Item> FRIED_LOTUS_ROOT = food("fried_lotus_root", 7, 0.9f, data -> data.carbohydrate(30).lipid(20).mineral(15)); // 揚げレンコン
    public static final DeferredHolder<Item, Item> LOTUS_ROOT_MINCED_MEAT = food("lotus_root_minced_meat", 8, 1.0f, data -> data.protein(30).carbohydrate(20).mineral(15)); // レンコンのひき肉炒め
    public static final DeferredHolder<Item, Item> GAPRAO = food("gaprao", 9, 1.1f, data -> data.protein(35).vitamin(25).lipid(20).carbohydrate(15)); // ガパオライス
    public static final DeferredHolder<Item, Item> TACOS = food("tacos", 9, 1.0f, data -> data.protein(30).carbohydrate(35).lipid(20).vitamin(15)); // タコス

    public static final DeferredHolder<Item, Item> TEA = ITEMS.registerItem("tea",
            Item::new);

    public static final DeferredHolder<Item, Item> HOP = ITEMS.registerItem("hop",
            Item::new);

    public static final DeferredHolder<Item, Item> PEPPER = ITEMS.registerItem("pepper",
            Item::new);

    public static final DeferredHolder<Item, Item> ROW_COFFEE_BEANS = ITEMS.registerItem("row_coffee_beans",
            props -> new BlockItem(ModBlocks.COFFEE_FRUIT.get(), props));

    public static final DeferredHolder<Item, Item> COFFEE_BEANS = ITEMS.registerItem("coffee_beans",
            Item::new);

    public static final DeferredHolder<Item, Item> MUSK_COFFEE_BEANS = ITEMS.registerItem("musk_coffee_beans",
            Item::new);

    //燃料
    public static final DeferredHolder<Item, Item> FIREWOOD = ITEMS.registerItem("fire_wood",
            FireWood::new);

    //飲み物
    public static final DeferredHolder<Item, Item> FILTERED_WATER = drink("filtered_water", data -> data.hydration(80)); // 浄水: 純粋な水分補給
    public static final DeferredHolder<Item, Item> BOTTLE_OF_MILK = drink("bottle_of_milk", data -> data.protein(20).lipid(15).mineral(25).hydration(50)); // 牛乳: タンパク質・カルシウム豊富
    public static final DeferredHolder<Item, Item> MAPLE_WATER = drink("maple_water", data -> data.carbohydrate(10).mineral(10).hydration(65)); // メープルウォーター: 微糖・ミネラル入り
    public static final DeferredHolder<Item, Item> MAPLE_SYRUP = drink("maple_syrup", data -> data.carbohydrate(50).mineral(15).hydration(20)); // メープルシロップ: 高糖質・ミネラル
    public static final DeferredHolder<Item, Item> COFFEE = drink("coffe", data -> data.vitamin(15).hydration(35)); // コーヒー: ポリフェノール・抗酸化
    public static final DeferredHolder<Item, Item> MUSK_COFFEE = drink("musk_coffe", data -> data.vitamin(20).hydration(35)); // コピ・ルアク: 高品質コーヒー、抗酸化物質豊富

    //distiller
    public static final DeferredHolder<Item, Item> BOTTLE_OF_WHISKEY = drink("bottle_of_whiskey", data -> data.carbohydrate(15).hydration(15)); // ウイスキー: アルコール脱水
    public static final DeferredHolder<Item, Item> BOTTLE_OF_WHITE_LIQUOR = drink("bottle_of_white_liquor", data -> data.carbohydrate(10).hydration(15)); // 白酒: 蒸留酒
    public static final DeferredHolder<Item, Item> BOTTLE_OF_COLA = drink("bottle_of_cola", data -> data.carbohydrate(35).hydration(40)); // コーラ: 高糖質炭酸

    //酒樽
    public static final DeferredHolder<Item, Item> BOTTLE_OF_RED_WINE = drink("bottle_of_red_wine", data -> data.vitamin(25).carbohydrate(10).hydration(25)); // 赤ワイン: ポリフェノール豊富
    public static final DeferredHolder<Item, Item> BOTTLE_OF_WHITE_WINE = drink("bottle_of_white_wine", data -> data.vitamin(10).carbohydrate(15).hydration(30)); // 白ワイン
    public static final DeferredHolder<Item, Item> BOTTLE_OF_SAKE = drink("bottle_of_sake", data -> data.carbohydrate(20).protein(5).hydration(25)); // 日本酒: 米由来
    public static final DeferredHolder<Item, Item> PEACH_LIQUEUR = drink("peach_liqueur", data -> data.vitamin(15).carbohydrate(20).hydration(20)); // 桃リキュール
    public static final DeferredHolder<Item, Item> PLUM_LIQUEUR = drink("plum_liqueur", data -> data.vitamin(20).mineral(10).hydration(20)); // 梅酒: ミネラル豊富
    public static final DeferredHolder<Item, Item> LEMON_LIQUEUR = drink("lemon_liqueur", data -> data.vitamin(25).carbohydrate(15).hydration(20)); // レモンリキュール: ビタミンC
    public static final DeferredHolder<Item, Item> MINT_LIQUEUR = drink("mint_liqueur", data -> data.vitamin(15).carbohydrate(15).hydration(20)); // ミントリキュール
    public static final DeferredHolder<Item, Item> APPLE_LIQUEUR = drink("apple_liqueur", data -> data.vitamin(15).carbohydrate(20).hydration(20)); // りんごリキュール
    public static final DeferredHolder<Item, Item> HABU_LIQUEUR = drink("habu_liqueur", data -> data.protein(15).vitamin(10).hydration(15)); // ハブ酒: ハブ由来タンパク質

    //大釜で酒作る
    public static final DeferredHolder<Item, Item> ASPERGILLUS = drink("aspergillus", data -> data.mineral(20).vitamin(25).hydration(5)); // 麹: ビタミンB群・ミネラル
    public static final DeferredHolder<Item, Item> JAPANESE_YEAST = drink("japanese_yeast", data -> data.vitamin(30).mineral(15).protein(10).hydration(5)); // 酵母: ビタミンB群豊富

    //mixerで作る飲み物
    public static final DeferredHolder<Item, Item> GRAPE_JUICE = drink("grape_juice", data -> data.vitamin(30).carbohydrate(25).hydration(55)); // ぶどうジュース: ポリフェノール
    public static final DeferredHolder<Item, Item> APPLE_JUICE = drink("apple_juice", data -> data.vitamin(25).carbohydrate(20).hydration(55)); // りんごジュース
    public static final DeferredHolder<Item, Item> LEMON_JUICE = drink("lemon_juice", data -> data.vitamin(45).carbohydrate(10).hydration(60)); // レモンジュース: ビタミンC最強
    public static final DeferredHolder<Item, Item> PEACH_JUICE = drink("peach_juice", data -> data.vitamin(25).carbohydrate(20).hydration(55)); // 桃ジュース
    public static final DeferredHolder<Item, Item> PLUM_JUICE = drink("plum_juice", data -> data.vitamin(25).mineral(15).hydration(55)); // 梅ジュース: ミネラル豊富
    public static final DeferredHolder<Item, Item> BANANA_JUICE = drink("banana_juice", data -> data.carbohydrate(35).vitamin(20).mineral(15).hydration(45)); // バナナジュース: カリウム豊富
    public static final DeferredHolder<Item, Item> ALMOND_MILK = drink("almond_juice", data -> data.protein(20).lipid(15).mineral(15).hydration(50)); // アーモンドジュース(アーモンドミルク): 植物性タンパク
    public static final DeferredHolder<Item, Item> COCONUT_MILK = drink("coconut_milk", data -> data.mineral(30).carbohydrate(10).hydration(70)); // ココナッツジュース: 電解質豊富
    public static final DeferredHolder<Item, Item> SMOOTHIE = drink("smoothie", data -> data.vitamin(30).carbohydrate(20).protein(10).hydration(50)); // スムージー: 総合栄養
    public static final DeferredHolder<Item, Item> MIX_JUICE = drink("mix_juice", data -> data.vitamin(30).carbohydrate(25).hydration(55)); // ミックスジュース
    public static final DeferredHolder<Item, Item> MIX_AU_LAIT = drink("mix_au_lait", data -> data.protein(20).carbohydrate(20).lipid(15).mineral(15).hydration(40)); // ミックスオレ: 牛乳入りジュース
    public static final DeferredHolder<Item, Item> CHOCOLATE = drink("chocolate", data -> data.carbohydrate(30).lipid(20).mineral(10).hydration(35)); // チョコジュース
    public static final DeferredHolder<Item, Item> CHOCO_MINT = drink("choco_mint", data -> data.carbohydrate(25).lipid(15).vitamin(10).hydration(40)); // チョコミントジュース

    //種
    public static final DeferredHolder<Item, Item> ASPARAGUS_SEEDS = ITEMS.registerItem("asparagus_seeds",
            props -> new BlockItem(ModBlocks.ASPARAGUS.get(), props));
    public static final DeferredHolder<Item, Item> CABBAGE_SEEDS = ITEMS.registerItem("cabbage_seeds",
            props -> new BlockItem(ModBlocks.CABBAGE.get(), props));
    public static final DeferredHolder<Item, Item> RICE_SEEDS = ITEMS.registerItem("rice_seeds",
            props -> new BlockItem(ModBlocks.RICE_BLOCK.get(), props));
    public static final DeferredHolder<Item, Item> MINT_SEEDS = ITEMS.registerItem("mint_seeds",
            props -> new BlockItem(ModBlocks.MINT_BLOCK.get(), props));
    public static final DeferredHolder<Item, Item> COLA_SEEDS = ITEMS.registerItem("cola_seeds",
            props -> new BlockItem(ModBlocks.COLA_FRUIT.get(), props));
    public static final DeferredHolder<Item, Item> TOMATO_SEEDS = ITEMS.registerItem("tomato_seeds",
            props -> new BlockItem(ModBlocks.TOMATO_BLOCK.get(), props));
    public static final DeferredHolder<Item, Item> CORN_SEEDS = ITEMS.registerItem("corn_seeds",
            props -> new BlockItem(ModBlocks.CORN_BLOCK.get(), props));
    public static final DeferredHolder<Item, Item> ONION_SEEDS = ITEMS.registerItem("onion_seeds",
            props -> new BlockItem(ModBlocks.ONION_BLOCK.get(), props));
    public static final DeferredHolder<Item, Item> GINGER_SEEDS = ITEMS.registerItem("ginger_seeds",
            props -> new BlockItem(ModBlocks.GINGER_BLOCK.get(), props));
    public static final DeferredHolder<Item, Item> GREEN_PEPPER_SEEDS = ITEMS.registerItem("green_pepper_seeds",
            props -> new BlockItem(ModBlocks.GREEN_PEPPER_BLOCK.get(), props));
    public static final DeferredHolder<Item, Item> PAPRIKA_SEEDS = ITEMS.registerItem("paprika_seeds",
            props -> new BlockItem(ModBlocks.PAPRIKA_BLOCK.get(), props));
    public static final DeferredHolder<Item, Item> EGGPLANT_SEEDS = ITEMS.registerItem("eggplant_seeds",
            props -> new BlockItem(ModBlocks.EGGPLANT_BLOCK.get(), props));
    public static final DeferredHolder<Item, Item> WHITE_RADISH_SEEDS = ITEMS.registerItem("white_radish_seeds",
            props -> new BlockItem(ModBlocks.WHITE_RADISH_BLOCK.get(), props));

    public static final DeferredHolder<Item, Item> CHILI_PEPPER_SEEDS = ITEMS.registerItem("chili_pepper_seeds",
            props -> new BlockItem(ModBlocks.CHILI_PEPPER_BLOCK.get(), props));

    public static final DeferredHolder<Item, Item> BASIL_SEEDS = ITEMS.registerItem("basil_seeds",
            props -> new BlockItem(ModBlocks.BASIL_BLOCK.get(), props));

    public static final DeferredHolder<Item, Item> LOTUS_ROOT_SEEDS = ITEMS.registerItem("lotus_root_seeds",
            props -> new BlockItem(ModBlocks.LOTUS_ROOT_BLOCK.get(), props));

    //飲み物バケツ
    public static final DeferredHolder<Item, Item> FILTERED_WATER_BUCKET = ITEMS.registerItem("filtered_water_bucket",
            props -> new BucketItem(ModFluids.SOURCE_CLEAN.get(), props),
            () -> new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1));

    public static final DeferredHolder<Item, Item> WHISKEY_BUCKET = ITEMS.registerItem("whiskey_bucket",
            props -> new BucketItem(ModFluids.SOURCE_WHISKEY.get(), props),
            () -> new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1));

    public static final DeferredHolder<Item, Item> MAPLE_BUCKET = ITEMS.registerItem("maple_bucket",
            props -> new BucketItem(ModFluids.SOURCE_MAPLE.get(), props),
            () -> new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1));

    public static final DeferredHolder<Item, Item> SAKE_BUCKET = ITEMS.registerItem("sake_bucket",
            props -> new BucketItem(ModFluids.SOURCE_SAKE.get(), props),
            () -> new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1));

    public static final DeferredHolder<Item, Item> WINE_BUCKET = ITEMS.registerItem("wine_bucket",
            props -> new BucketItem(ModFluids.SOURCE_WINE.get(), props),
            () -> new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1));

    public static final DeferredHolder<Item, Item> WHITE_WINE_BUCKET = ITEMS.registerItem("white_wine_bucket",
            props -> new BucketItem(ModFluids.SOURCE_WHITE_WINE.get(), props),
            () -> new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1));

    public static final DeferredHolder<Item, Item> J_MALT_BUCKET = ITEMS.registerItem("j_malt_bucket",
            props -> new SolidBucketItem(ModBlocks.JAPANESE_MALT_P.get(), SoundEvents.BUCKET_EMPTY_POWDER_SNOW, props),
            () -> new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1));

    public static final DeferredHolder<Item, Item> RICE_BUCKET = ITEMS.registerItem("rice_bucket",
            props -> new SolidBucketItem(ModBlocks.BOILED_RICE_BLOCK.get(), SoundEvents.BUCKET_EMPTY_POWDER_SNOW, props),
            () -> new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1));

    public static final DeferredHolder<Item, Item> MASH_BUCKET = ITEMS.registerItem("mash_bucket",
            props -> new BucketItem(ModFluids.SOURCE_MASH.get(), props),
            () -> new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1));

    public static final DeferredHolder<Item, Item> YEAST_BUCKET = ITEMS.registerItem("yeast_bucket",
            props -> new BucketItem(ModFluids.SOURCE_YEAST.get(), props),
            () -> new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1));

    //卵
    public static final DeferredHolder<Item, Item> SPARROW_SPAWN_EGG = ITEMS.registerItem("sparrow_spawn_egg",
            SpawnEggItem::new);

    public static final DeferredHolder<Item, Item> DEER_SPAWN_EGG = ITEMS.registerItem("deer_spawn_egg",
            SpawnEggItem::new);

    public static final DeferredHolder<Item, Item> DOE_SPAWN_EGG = ITEMS.registerItem("doe_spawn_egg",
            SpawnEggItem::new);

    public static final DeferredHolder<Item, Item> SAKABAN_SPAWN_EGG = ITEMS.registerItem("sakaban_spawn_egg",
            SpawnEggItem::new);

    public static final DeferredHolder<Item, Item> CICADA_SPAWN_EGG = ITEMS.registerItem("cicada_spawn_egg",
            SpawnEggItem::new);

    public static final DeferredHolder<Item, Item> DRAGONFLY_SPAWN_EGG = ITEMS.registerItem("dragonfly_spawn_egg",
            SpawnEggItem::new);

    public static final DeferredHolder<Item, Item> BUTTERFLY_SPAWN_EGG = ITEMS.registerItem("butterfly_spawn_egg",
            SpawnEggItem::new);

    public static final DeferredHolder<Item, Item> LONG_TIT_SPAWN_EGG = ITEMS.registerItem("long_tit_spawn_egg",
            SpawnEggItem::new);

    public static final DeferredHolder<Item, Item> SEAL_SPAWN_EGG = ITEMS.registerItem("seal_spawn_egg",
            SpawnEggItem::new);

    public static final DeferredHolder<Item, Item> HERMIT_CRAB_SPAWN_EGG = ITEMS.registerItem("hermit_crab_spawn_egg",
            SpawnEggItem::new);

    public static final DeferredHolder<Item, Item> MINI_HIPO_SPAWN_EGG = ITEMS.registerItem("mini_hipo_spawn_egg",
            SpawnEggItem::new);

    public static final DeferredHolder<Item, Item> MONGOOSE_SPAWN_EGG = ITEMS.registerItem("mongoose_spawn_egg",
            SpawnEggItem::new);

    public static final DeferredHolder<Item, Item> ANT_SPAWN_EGG = ITEMS.registerItem("ant_spawn_egg",
            SpawnEggItem::new);

    public static final DeferredHolder<Item, Item> ETUPIRKA_SPAWN_EGG = ITEMS.registerItem("etupirka_spawn_egg",
            SpawnEggItem::new);

    public static final DeferredHolder<Item, Item> SNAKE_SPAWN_EGG = ITEMS.registerItem("snake_spawn_egg",
            SpawnEggItem::new);

    public static final DeferredHolder<Item, Item> PEACOCK_SPAWN_EGG = ITEMS.registerItem("peacock_spawn_egg",
            SpawnEggItem::new);

    public static final DeferredHolder<Item, Item> BURROWING_OWL_SPAWN_EGG = ITEMS.registerItem("burrowing_spawn_egg",
            SpawnEggItem::new);

    public static final DeferredHolder<Item, Item> FOLIVORE_SPAWN_EGG = ITEMS.registerItem("folivore_spawn_egg",
            SpawnEggItem::new);

    public static final DeferredHolder<Item, Item> GIANT_OTTER_SPAWN_EGG = ITEMS.registerItem("giant_otter_spawn_egg",
            SpawnEggItem::new);

    public static final DeferredHolder<Item, Item> GUYANA_RUPICOLA_SPAWN_EGG = ITEMS.registerItem("guyana_rupicola_spawn_egg",
            SpawnEggItem::new);

    public static final DeferredHolder<Item, Item> HARPY_EAGLE_SPAWN_EGG = ITEMS.registerItem("harpy_eagle_spawn_egg",
            SpawnEggItem::new);

    public static final DeferredHolder<Item, Item> MUSK_CAT_SPAWN_EGG = ITEMS.registerItem("musk_cat_spawn_egg",
            SpawnEggItem::new);

    public static final DeferredHolder<Item, Item> PERISSO_SPAWN_EGG = ITEMS.registerItem("perisso_spawn_egg",
            SpawnEggItem::new);

    public static final DeferredHolder<Item, Item> RATEL_SPAWN_EGG = ITEMS.registerItem("ratel_spawn_egg",
            SpawnEggItem::new);

    public static final DeferredHolder<Item, Item> WOMBAT_SPAWN_EGG = ITEMS.registerItem("wombat_spawn_egg",
            SpawnEggItem::new);

    public static final DeferredHolder<Item, Item> BEAVER_SPAWN_EGG = ITEMS.registerItem("beaver_spawn_egg",
            SpawnEggItem::new);

    public static final DeferredHolder<Item, Item> HAMMER_HEAD_SPAWN_EGG = ITEMS.registerItem("hammer_head_spawn_egg",
            SpawnEggItem::new);

    public static final DeferredHolder<Item, Item> LEAFY_SEA_SPAWN_EGG = ITEMS.registerItem("leafy_sea_spawn_egg",
            SpawnEggItem::new);

    public static final DeferredHolder<Item, Item> KIWI_SPAWN_EGG = ITEMS.registerItem("kiwi_spawn_egg",
            SpawnEggItem::new);

    public static final DeferredHolder<Item, Item> ROCK_PENGUIN_SPAWN_EGG = ITEMS.registerItem("rock_penguin_spawn_egg",
            SpawnEggItem::new);

    public static final DeferredHolder<Item, Item> SKUNK_SPAWN_EGG = ITEMS.registerItem("skunk_spawn_egg",
            SpawnEggItem::new);

    public static final DeferredHolder<Item, Item> STURGEON_SPAWN_EGG = ITEMS.registerItem("sturgeon_spawn_egg",
            SpawnEggItem::new);

    public static final DeferredHolder<Item, Item> QUOKKA_SPAWN_EGG = ITEMS.registerItem("quokka_spawn_egg",
            SpawnEggItem::new);

    public static final DeferredHolder<Item, Item> WOOD_PECKER_SPAWN_EGG = ITEMS.registerItem("wood_pecker_spawn_egg",
            SpawnEggItem::new);

    public static final DeferredHolder<Item, Item> FELIS_SPAWN_EGG = ITEMS.registerItem("felis_spawn_egg",
            SpawnEggItem::new);

    public static final DeferredHolder<Item, Item> FRUIT_FLY_SPAWN_EGG = ITEMS.registerItem("fruit_fly_spawn_egg",
            SpawnEggItem::new);

    public static final DeferredHolder<Item, Item> INDICATOR_IDAE_SPAWN_EGG = ITEMS.registerItem("indicate_idae_spawn_egg",
            SpawnEggItem::new);

    public static final DeferredHolder<Item, Item> MANTIS_SHRIMP_SPAWN_EGG = ITEMS.registerItem("mantis_shrimp_spawn_egg",
            SpawnEggItem::new);

    public static final DeferredHolder<Item, Item> MEERKAT_SPAWN_EGG = ITEMS.registerItem("meerkat_spawn_egg",
            SpawnEggItem::new);

    public static final DeferredHolder<Item, Item> PALLAS_CAT_SPAWN_EGG = ITEMS.registerItem("pallas_cat_spawn_egg",
            SpawnEggItem::new);

    public static final DeferredHolder<Item, Item> PANGOLIN_SPAWN_EGG = ITEMS.registerItem("pangolin_spawn_egg",
            SpawnEggItem::new);

    public static final DeferredHolder<Item, Item> PORCUPINE_SPAWN_EGG = ITEMS.registerItem("porcupine_spawn_egg",
            SpawnEggItem::new);

    public static final DeferredHolder<Item, Item> TAPIR_SPAWN_EGG = ITEMS.registerItem("tapir_spawn_egg",
            SpawnEggItem::new);

    public static final DeferredHolder<Item, Item> EVERY_EGG = ITEMS.registerItem("every_egg",
            EveryEgg::new);

    public static final DeferredHolder<Item, Item> POTTERS_WHEEL_ITEM = ITEMS.registerItem("potters_wheel",
            props -> new BlockItem(ModBlocks.POTTERS_WHEEL.get(), props));

    // Items
    public static final DeferredHolder<Item, Item> UNFIRED_POTTERY = ITEMS.registerItem("unfired_pottery",
            UnfiredPotteryItem::new);

    public static final DeferredHolder<Item, Item> FIRED_POTTERY = ITEMS.registerItem("fired_pottery",
            FiredPotteryItem::new);

    // Glazes
    public static final DeferredHolder<Item, Item> GLAZE_WHITE = ITEMS.registerItem("glaze_white",
            props -> new GlazeItem(props, 0xFFFFFF));
    public static final DeferredHolder<Item, Item> GLAZE_BLACK = ITEMS.registerItem("glaze_black",
            props -> new GlazeItem(props, 0x000000));
    public static final DeferredHolder<Item, Item> GLAZE_RED = ITEMS.registerItem("glaze_red",
            props -> new GlazeItem(props, 0xFF0000));
    public static final DeferredHolder<Item, Item> GLAZE_BLUE = ITEMS.registerItem("glaze_blue",
            props -> new GlazeItem(props, 0x0000FF));
    public static final DeferredHolder<Item, Item> GLAZE_GREEN = ITEMS.registerItem("glaze_green",
            props -> new GlazeItem(props, 0x00FF00));
    public static final DeferredHolder<Item, Item> GLAZE_YELLOW = ITEMS.registerItem("glaze_yellow",
            props -> new GlazeItem(props, 0xFFFF00));
    public static final DeferredHolder<Item, Item> GLAZE_ORANGE = ITEMS.registerItem("glaze_orange",
            props -> new GlazeItem(props, 0xFFA500));
    public static final DeferredHolder<Item, Item> GLAZE_PURPLE = ITEMS.registerItem("glaze_purple",
            props -> new GlazeItem(props, 0x800080));
    public static final DeferredHolder<Item, Item> GLAZE_PINK = ITEMS.registerItem("glaze_pink",
            props -> new GlazeItem(props, 0xFFC0CB));
    public static final DeferredHolder<Item, Item> GLAZE_BROWN = ITEMS.registerItem("glaze_brown",
            props -> new GlazeItem(props, 0x8B4513));
    public static final DeferredHolder<Item, Item> GLAZE_GRAY = ITEMS.registerItem("glaze_gray",
            props -> new GlazeItem(props, 0x808080));
    public static final DeferredHolder<Item, Item> GLAZE_CYAN = ITEMS.registerItem("glaze_cyan",
            props -> new GlazeItem(props, 0x00FFFF));

    // Pattern Stamps
    public static final DeferredHolder<Item, Item> STAMP_STRIPES = ITEMS.registerItem("stamp_stripes",
            props -> new PotteryStampItem(props, PotteryPattern.STRIPES));
    public static final DeferredHolder<Item, Item> STAMP_DOTS = ITEMS.registerItem("stamp_dots",
            props -> new PotteryStampItem(props, PotteryPattern.DOTS));
    public static final DeferredHolder<Item, Item> STAMP_WAVES = ITEMS.registerItem("stamp_waves",
            props -> new PotteryStampItem(props, PotteryPattern.WAVES));
    public static final DeferredHolder<Item, Item> STAMP_FLOWERS = ITEMS.registerItem("stamp_flowers",
            props -> new PotteryStampItem(props, PotteryPattern.FLOWERS));
    public static final DeferredHolder<Item, Item> STAMP_GEOMETRIC = ITEMS.registerItem("stamp_geometric",
            props -> new PotteryStampItem(props, PotteryPattern.GEOMETRIC));

    // バイタルチェックマシン
    public static final DeferredHolder<Item, Item> VITAL_CHECK = ITEMS.registerItem("vital_check",
            VitalCheckItem::new,
            () -> new Item.Properties().stacksTo(1)); // スタック不可

    // 動物図鑑（オフハンドに持って望遠鏡で動物を見ると載る）
    public static final DeferredHolder<Item, Item> BESTIARY = ITEMS.registerItem("bestiary",
            net.pochi.pochimod.bestiary.BestiaryItem::new,
            () -> new Item.Properties().stacksTo(1));

    public static final DeferredHolder<Item, Item> FLAMINGO_FEATHER = ITEMS.registerSimpleItem("flamingo_feather");

    public static final DeferredHolder<Item, Item> GECKO_GRIP_BOOTS = ITEMS.registerItem("gecko_grip_boots",
            GeckoGripBoots::new);

    /**
     * 栄養を持つ食べ物
     * @param nutrition  バニラの満腹度
     * @param saturation 隠し満腹度の倍率
     * @param data       栄養素と水分
     */
    private static DeferredHolder<Item, Item> food(String name, int nutrition, float saturation, UnaryOperator<FoodNutritionData.Builder> data) {
        return ITEMS.registerItem(name, props -> withNutrition(new Item(props.food(
                new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).build())), data));
    }

    /** 書いた値に掛ける倍率。実際の栄養はこれを掛けた値になる */
    private static final float FOOD_NUTRITION = 0.5f, FOOD_HYDRATION = 1.0f, DRINK_NUTRITION = 0.5f, DRINK_HYDRATION = 0.5f;

    private static Item withNutrition(Item item, UnaryOperator<FoodNutritionData.Builder> data) {
        return withNutrition(item, data, FOOD_NUTRITION, FOOD_HYDRATION);
    }

    private static Item withNutrition(Item item, UnaryOperator<FoodNutritionData.Builder> data, float nutrition, float hydration) {
        FoodNutritionRegistry.register(item, data.apply(FoodNutritionData.builder()).build().scaled(nutrition, hydration));
        return item;
    }

    /** 栄養を持つ飲み物。満腹でも飲める */
    private static DeferredHolder<Item, Item> drink(String name, UnaryOperator<FoodNutritionData.Builder> data) {
        return ITEMS.registerItem(name, props -> withNutrition(new PotionItem(props.food(
                new FoodProperties.Builder().alwaysEdible().build())), data, DRINK_NUTRITION, DRINK_HYDRATION));
    }

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
