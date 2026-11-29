package net.pochi.pochimod.item;

import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.pochi.pochimod.PochiMod;
import net.pochi.pochimod.block.GemSet;
import net.pochi.pochimod.block.ModBlocks;
import net.pochi.pochimod.block.WoodSet;

import java.util.Map;
import java.util.function.Consumer;

/** クリエイティブタブの中身。タブそのものの登録は {@link ModCreativeModeTabs} */
@EventBusSubscriber(modid = PochiMod.MOD_ID)
public final class CreativeTabContents {

    private static final Map<DeferredHolder<CreativeModeTab, CreativeModeTab>, Consumer<BuildCreativeModeTabContentsEvent>> CONTENTS = Map.ofEntries(
            Map.entry(ModCreativeModeTabs.POCHI_PLANT, CreativeTabContents::plants),
            Map.entry(ModCreativeModeTabs.POCHI_ORE, CreativeTabContents::ores),
            Map.entry(ModCreativeModeTabs.POCHI_FOOD, CreativeTabContents::foods),
            Map.entry(ModCreativeModeTabs.POCHI_DRINK, CreativeTabContents::drinks),
            Map.entry(ModCreativeModeTabs.POCHI_BUCKET, CreativeTabContents::buckets),
            Map.entry(ModCreativeModeTabs.POCHI_TOOL, CreativeTabContents::tools),
            Map.entry(ModCreativeModeTabs.POCHI_ARMOR, CreativeTabContents::armors),
            Map.entry(ModCreativeModeTabs.POCHI_CRAFT, CreativeTabContents::crafts),
            Map.entry(ModCreativeModeTabs.POCHI_ENTITY, CreativeTabContents::entities),
            Map.entry(ModCreativeModeTabs.POCHI_SPELL, CreativeTabContents::spells)
    );

    private CreativeTabContents() {}

    @SubscribeEvent
    public static void buildContents(BuildCreativeModeTabContentsEvent event) {
        CONTENTS.forEach((tab, contents) -> {
            if (event.getTab() == tab.get()) {
                contents.accept(event);
            }
        });
    }

    private static void plants(BuildCreativeModeTabContentsEvent event) {
        WoodSet.all().forEach(wood -> wood.treeBlocks().forEach(block -> event.accept(block.get())));
        event.accept(ModBlocks.TEA_BUSH.get());
        event.accept(ModBlocks.OLIVE_BUSH.get());
        event.accept(ModBlocks.BLUE_BERRY_BUSH.get());
        event.accept(ModBlocks.HOP_BUSH.get());
        event.accept(ModBlocks.PEPPER_BUSH.get());
        WoodSet.all().forEach(wood -> wood.buildingBlocks().forEach(block -> event.accept(block.get())));
        event.accept(ModBlocks.QUEEN_OF_NIGHT.get());
        event.accept(ModBlocks.ROSE.get());
        event.accept(ModBlocks.CAMOMILE.get());
        event.accept(ModBlocks.THYME.get());
        event.accept(ModBlocks.OREGANO.get());
        //event.accept(ModBlocks.CHAIR.get());
    }

    private static void ores(BuildCreativeModeTabContentsEvent event) {
        event.accept(ModBlocks.CHROMITE_ORE.get());
        event.accept(ModBlocks.DEEPSLATE_CHROMITE_ORE.get());
        event.accept(ModBlocks.NETHERRACK_CHROMITE_ORE.get());
        event.accept(ModBlocks.FLUORITE_ORE.get());
        event.accept(ModBlocks.DEEPSLATE_FLUORITE_ORE.get());
        event.accept(ModBlocks.NETHERRACK_FLUORITE_ORE.get());
        event.accept(ModBlocks.ALUNITE_ORE.get());
        event.accept(ModBlocks.DEEPSLATE_ALUNITE_ORE.get());
        event.accept(ModBlocks.NETHERRACK_ALUNITE_ORE.get());
        event.accept(ModBlocks.BAUXITE_ORE.get());
        event.accept(ModBlocks.DEEPSLATE_BAUXITE_ORE.get());
        event.accept(ModBlocks.NETHERRACK_BAUXITE_ORE.get());
        event.accept(ModBlocks.TITANIUM_ORE.get());
        event.accept(ModBlocks.DEEPSLATE_TITANIUM_ORE.get());
        event.accept(ModBlocks.NETHERRACK_TITANIUM_ORE.get());
        event.accept(ModBlocks.MAGUNESIUM_ORE.get());
        event.accept(ModBlocks.DEEPSLATE_MAGUNESIUM_ORE.get());
        event.accept(ModBlocks.NETHERRACK_MAGUNESIUM_ORE.get());
        event.accept(ModBlocks.VANADIUM_ORE.get());
        event.accept(ModBlocks.DEEPSLATE_VANADIUM_ORE.get());
        event.accept(ModBlocks.NETHERRACK_VANADIUM_ORE.get());
        event.accept(ModBlocks.CHROMITE_BLOCK.get());
        event.accept(ModBlocks.STAINLESS_BLOCK.get());
        event.accept(ModBlocks.FLUORITE_BLOCK.get());
        event.accept(ModBlocks.ALUNITE_BLOCK.get());
        event.accept(ModBlocks.SANITARY_BLOCK.get());

        event.accept(ModItems.BAKED_ALUM.get());
        event.accept(ModItems.STAINLESS.get());
        event.accept(ModItems.DURALUMIN.get());
        event.accept(ModItems.TITAN_ALLOY.get());
        event.accept(ModItems.ELECTRON.get());
        event.accept(ModItems.VANADIUM_ALLOY.get());
        event.accept(ModItems.CHROMITE_INGOT.get());
        event.accept(ModItems.ALUMINIUM_INGOT.get());
        event.accept(ModItems.TITANIUM_INGOT.get());
        event.accept(ModItems.MAGUNESIUM_INGOT.get());
        event.accept(ModItems.VANADIUM_INGOT.get());
        event.accept(ModItems.ROW_CHROMITE.get());
        event.accept(ModItems.ROW_FLUORITE.get());
        event.accept(ModItems.ROW_ALUNITE.get());
        event.accept(ModItems.ROW_BAUXITE.get());
        event.accept(ModItems.ROW_TITANIUM.get());
        event.accept(ModItems.ROW_MAGUNESIUM.get());
        event.accept(ModItems.ROW_VANADIUM.get());
        event.accept(ModBlocks.PAMMUKALE_BLOCK.get());

        GemSet.all().forEach(gem -> event.accept(gem.block().get()));

        event.accept(ModItems.HAMMER_HEAD.get());
    }

    private static void foods(BuildCreativeModeTabContentsEvent event) {
        event.accept(ModItems.CABBAGE_LEAF.get());
        event.accept(ModItems.ASPARAGUS.get());
        event.accept(ModItems.GRAPE.get());
        event.accept(ModItems.LEMON.get());
        event.accept(ModItems.PLUM.get());
        event.accept(ModItems.CHERRY.get());
        event.accept(ModItems.BANANA.get());
        event.accept(ModItems.COCONUT.get());
        event.accept(ModItems.PEACH.get());
        event.accept(ModItems.ALMOND.get());
        event.accept(ModItems.DURIAN.get());
        event.accept(ModItems.CINNAMON.get());
        event.accept(ModItems.ROW_RICE.get());
        event.accept(ModItems.RICE.get());
        event.accept(ModItems.MINT.get());
        event.accept(ModItems.COLA.get());
        event.accept(ModItems.TOMATO.get());
        event.accept(ModItems.CORN.get());
        event.accept(ModItems.ONION.get());
        event.accept(ModItems.GINGER.get());
        event.accept(ModItems.GREEN_PEPPER.get());
        event.accept(ModItems.PAPRIKA.get());
        event.accept(ModItems.EGGPLANT.get());
        event.accept(ModItems.WHITE_RADISH.get());
        event.accept(ModItems.CHILI_PEPPER.get());
        event.accept(ModItems.BASIL.get());
        event.accept(ModItems.LOTUS_ROOT.get());
        event.accept(ModItems.ASPARAGUS_BACON.get());
        event.accept(ModItems.GINGER_PORK.get());
        event.accept(ModItems.FRIED_EGGPLANT.get());
        event.accept(ModItems.CHINJAOLOSE.get());
        event.accept(ModItems.POPCORN.get());
        event.accept(ModItems.PIZZA_BRED.get());
        event.accept(ModItems.BOILED_FISH.get());
        event.accept(ModItems.CORN_SOUP.get());
        event.accept(ModItems.HAMBURGER.get());
        event.accept(ModItems.PEPERONCINO.get());
        event.accept(ModItems.MABO_NASU.get());
        event.accept(ModItems.BAKED_CORN.get());
        event.accept(ModItems.RADISH_MINCED_MEAT.get());
        event.accept(ModItems.CHICKEN_EGG.get());
        event.accept(ModItems.GENOVESE.get());
        event.accept(ModItems.FRIED_ALMOND.get());
        event.accept(ModItems.GREEN_CARRY.get());
        event.accept(ModItems.GREEN_PEPPER_MINCED_MEAT.get());
        event.accept(ModItems.PEPE_CABBAGE.get());
        event.accept(ModItems.FRIED_LOTUS_ROOT.get());
        event.accept(ModItems.LOTUS_ROOT_MINCED_MEAT.get());
        event.accept(ModItems.GAPRAO.get());
        event.accept(ModItems.TACOS.get());
        event.accept(ModItems.TOMATO_SAND.get());
        event.accept(ModItems.BANANA_SAND.get());
        event.accept(ModItems.PEACH_SAND.get());
        event.accept(ModItems.APPLE_SAND.get());
        event.accept(ModItems.GRAPE_SAND.get());
        event.accept(ModItems.TEA.get());
        event.accept(ModItems.OLIVE.get());
        event.accept(ModItems.BLUE_BERRY.get());
        event.accept(ModItems.HOP.get());
        event.accept(ModItems.PEPPER.get());
        event.accept(ModItems.ASPARAGUS_SEEDS.get());
        event.accept(ModItems.CABBAGE_SEEDS.get());
        event.accept(ModItems.RICE_SEEDS.get());
        event.accept(ModItems.MINT_SEEDS.get());
        event.accept(ModItems.COLA_SEEDS.get());
        event.accept(ModItems.TOMATO_SEEDS.get());
        event.accept(ModItems.CORN_SEEDS.get());
        event.accept(ModItems.ONION_SEEDS.get());
        event.accept(ModItems.GINGER_SEEDS.get());
        event.accept(ModItems.GREEN_PEPPER_SEEDS.get());
        event.accept(ModItems.PAPRIKA_SEEDS.get());
        event.accept(ModItems.EGGPLANT_SEEDS.get());
        event.accept(ModItems.WHITE_RADISH_SEEDS.get());
        event.accept(ModItems.CHILI_PEPPER_SEEDS.get());
        event.accept(ModItems.BASIL_SEEDS.get());
        event.accept(ModItems.LOTUS_ROOT_SEEDS.get());
        event.accept(ModItems.COFFEE_BEANS.get());
        event.accept(ModItems.ROW_COFFEE_BEANS.get());
        event.accept(ModItems.MUSK_COFFEE_BEANS.get());
    }

    private static void drinks(BuildCreativeModeTabContentsEvent event) {
        event.accept(ModItems.FILTERED_WATER.get());
        event.accept(ModItems.BOTTLE_OF_MILK.get());
        event.accept(ModItems.BOTTLE_OF_WHISKEY.get());
        event.accept(ModItems.BOTTLE_OF_RED_WINE.get());
        event.accept(ModItems.BOTTLE_OF_WHITE_WINE.get());
        event.accept(ModItems.BOTTLE_OF_WHITE_LIQUOR.get());
        event.accept(ModItems.PEACH_LIQUEUR.get());
        event.accept(ModItems.PLUM_LIQUEUR.get());
        event.accept(ModItems.LEMON_LIQUEUR.get());
        event.accept(ModItems.MINT_LIQUEUR.get());
        event.accept(ModItems.APPLE_LIQUEUR.get());
        event.accept(ModItems.MAPLE_WATER.get());
        event.accept(ModItems.MAPLE_SYRUP.get());
        event.accept(ModItems.BOTTLE_OF_COLA.get());
        event.accept(ModItems.GRAPE_JUICE.get());
        event.accept(ModItems.APPLE_JUICE.get());
        event.accept(ModItems.LEMON_JUICE.get());
        event.accept(ModItems.PEACH_JUICE.get());
        event.accept(ModItems.PLUM_JUICE.get());
        event.accept(ModItems.BANANA_JUICE.get());
        event.accept(ModItems.ALMOND_MILK.get());
        event.accept(ModItems.COCONUT_MILK.get());
        event.accept(ModItems.SMOOTHIE.get());
        event.accept(ModItems.MIX_JUICE.get());
        event.accept(ModItems.MIX_AU_LAIT.get());
        event.accept(ModItems.CHOCOLATE.get());
        event.accept(ModItems.CHOCO_MINT.get());
        event.accept(ModItems.COFFEE.get());
        event.accept(ModItems.MUSK_COFFEE.get());
    }

    private static void buckets(BuildCreativeModeTabContentsEvent event) {
        event.accept(ModItems.WHISKEY_BUCKET.get());
        event.accept(ModItems.MAPLE_BUCKET.get());
        event.accept(ModItems.SAKE_BUCKET.get());
        event.accept(ModItems.WINE_BUCKET.get());
        event.accept(ModItems.WHITE_WINE_BUCKET.get());
        event.accept(ModItems.J_MALT_BUCKET.get());
        event.accept(ModItems.RICE_BUCKET.get());
        event.accept(ModItems.MASH_BUCKET.get());
        event.accept(ModItems.YEAST_BUCKET.get());
        event.accept(ModItems.FILTERED_WATER_BUCKET.get());
        event.accept(ModItems.JAPANESE_YEAST.get());
    }

    private static void tools(BuildCreativeModeTabContentsEvent event) {
        event.accept(ModItems.CHROMITE_AXE.get());
        event.accept(ModItems.CHROMITE_HOE.get());
        event.accept(ModItems.CHROMITE_PICKAXE.get());
        event.accept(ModItems.CHROMITE_SHOVEL.get());
        event.accept(ModItems.CHROMITE_SWORD.get());
        event.accept(ModItems.FLUORITE_AXE.get());
        event.accept(ModItems.FLUORITE_HOE.get());
        event.accept(ModItems.FLUORITE_PICKAXE.get());
        event.accept(ModItems.FLUORITE_SHOVEL.get());
        event.accept(ModItems.FLUORITE_SWORD.get());
        event.accept(ModItems.ALUNITE_AXE.get());
        event.accept(ModItems.ALUNITE_HOE.get());
        event.accept(ModItems.ALUNITE_PICKAXE.get());
        event.accept(ModItems.ALUNITE_SHOVEL.get());
        event.accept(ModItems.ALUNITE_SWORD.get());
        event.accept(ModItems.STAINLESS_AXE.get());
        event.accept(ModItems.STAINLESS_HOE.get());
        event.accept(ModItems.STAINLESS_PICKAXE.get());
        event.accept(ModItems.STAINLESS_SHOVEL.get());
        event.accept(ModItems.STAINLESS_SWORD.get());
        event.accept(ModItems.ALUMINIUM_AXE.get());
        event.accept(ModItems.ALUMINIUM_HOE.get());
        event.accept(ModItems.ALUMINIUM_PICKAXE.get());
        event.accept(ModItems.ALUMINIUM_SHOVEL.get());
        event.accept(ModItems.ALUMINIUM_SWORD.get());
        event.accept(ModItems.TITANIUM_AXE.get());
        event.accept(ModItems.TITANIUM_HOE.get());
        event.accept(ModItems.TITANIUM_PICKAXE.get());
        event.accept(ModItems.TITANIUM_SHOVEL.get());
        event.accept(ModItems.TITANIUM_SWORD.get());
        event.accept(ModItems.MAGUNESIUM_AXE.get());
        event.accept(ModItems.MAGUNESIUM_HOE.get());
        event.accept(ModItems.MAGUNESIUM_PICKAXE.get());
        event.accept(ModItems.MAGUNESIUM_SHOVEL.get());
        event.accept(ModItems.MAGUNESIUM_SWORD.get());
        event.accept(ModItems.VANADIUM_AXE.get());
        event.accept(ModItems.VANADIUM_HOE.get());
        event.accept(ModItems.VANADIUM_PICKAXE.get());
        event.accept(ModItems.VANADIUM_SHOVEL.get());
        event.accept(ModItems.VANADIUM_SWORD.get());
        event.accept(ModItems.DURALUMIN_AXE.get());
        event.accept(ModItems.DURALUMIN_HOE.get());
        event.accept(ModItems.DURALUMIN_PICKAXE.get());
        event.accept(ModItems.DURALUMIN_SHOVEL.get());
        event.accept(ModItems.DURALUMIN_SWORD.get());
        event.accept(ModItems.TITAN_ALLOY_AXE.get());
        event.accept(ModItems.TITAN_ALLOY_HOE.get());
        event.accept(ModItems.TITAN_ALLOY_PICKAXE.get());
        event.accept(ModItems.TITAN_ALLOY_SHOVEL.get());
        event.accept(ModItems.TITAN_ALLOY_SWORD.get());
        event.accept(ModItems.ELECTRON_AXE.get());
        event.accept(ModItems.ELECTRON_HOE.get());
        event.accept(ModItems.ELECTRON_PICKAXE.get());
        event.accept(ModItems.ELECTRON_SHOVEL.get());
        event.accept(ModItems.ELECTRON_SWORD.get());
        event.accept(ModItems.VANADIUM_ALLOY_AXE.get());
        event.accept(ModItems.VANADIUM_ALLOY_HOE.get());
        event.accept(ModItems.VANADIUM_ALLOY_PICKAXE.get());
        event.accept(ModItems.VANADIUM_ALLOY_SHOVEL.get());
        event.accept(ModItems.VANADIUM_ALLOY_SWORD.get());
        event.accept(ModItems.WEB_SHOOTER.get());
        //event.accept(ModBlocks.CREATE_TNT.get());
        event.accept(ModItems.TONBOKIRI.get());
        event.accept(ModItems.PICKAXE_ROD.get());
        event.accept(ModItems.PICKAXE_STICK.get());
        event.accept(ModItems.FLY_BOAT.get());
        event.accept(ModItems.FLY_CHEST_BOAT.get());
        event.accept(ModItems.WOODEN_NET.get());
        event.accept(ModItems.IRON_NET.get());
        event.accept(ModItems.DIAMOND_NET.get());
        event.accept(ModItems.HAMMER_HEAD_PICKAXE.get());
        event.accept(ModItems.MANTIS_GRAB.get());
    }

    private static void armors(BuildCreativeModeTabContentsEvent event) {
        event.accept(ModItems.CHROMITE_HELMET.get());
        event.accept(ModItems.CHROMITE_CHESTPLATE.get());
        event.accept(ModItems.CHROMITE_LEGGINGS.get());
        event.accept(ModItems.CHROMITE_BOOTS.get());
        event.accept(ModItems.FLUORITE_HELMET.get());
        event.accept(ModItems.FLUORITE_CHESTPLATE.get());
        event.accept(ModItems.FLUORITE_LEGGINGS.get());
        event.accept(ModItems.FLUORITE_BOOTS.get());
        event.accept(ModItems.STAINLESS_HELMET.get());
        event.accept(ModItems.STAINLESS_CHESTPLATE.get());
        event.accept(ModItems.STAINLESS_LEGGINGS.get());
        event.accept(ModItems.STAINLESS_BOOTS.get());
        event.accept(ModItems.ALUMINIUM_HELMET.get());
        event.accept(ModItems.ALUMINIUM_CHESTPLATE.get());
        event.accept(ModItems.ALUMINIUM_LEGGINGS.get());
        event.accept(ModItems.ALUMINIUM_BOOTS.get());
        event.accept(ModItems.TITANIUM_HELMET.get());
        event.accept(ModItems.TITANIUM_CHESTPLATE.get());
        event.accept(ModItems.TITANIUM_LEGGINGS.get());
        event.accept(ModItems.TITANIUM_BOOTS.get());
        event.accept(ModItems.MAGUNESIUM_HELMET.get());
        event.accept(ModItems.MAGUNESIUM_CHESTPLATE.get());
        event.accept(ModItems.MAGUNESIUM_LEGGINGS.get());
        event.accept(ModItems.MAGUNESIUM_BOOTS.get());
        event.accept(ModItems.VANADIUM_HELMET.get());
        event.accept(ModItems.VANADIUM_CHESTPLATE.get());
        event.accept(ModItems.VANADIUM_LEGGINGS.get());
        event.accept(ModItems.VANADIUM_BOOTS.get());
        event.accept(ModItems.DURALUMIN_HELMET.get());
        event.accept(ModItems.DURALUMIN_CHESTPLATE.get());
        event.accept(ModItems.DURALUMIN_LEGGINGS.get());
        event.accept(ModItems.DURALUMIN_BOOTS.get());
        event.accept(ModItems.TITAN_ALLOY_HELMET.get());
        event.accept(ModItems.TITAN_ALLOY_CHESTPLATE.get());
        event.accept(ModItems.TITAN_ALLOY_LEGGINGS.get());
        event.accept(ModItems.TITAN_ALLOY_BOOTS.get());
        event.accept(ModItems.ELECTRON_HELMET.get());
        event.accept(ModItems.ELECTRON_CHESTPLATE.get());
        event.accept(ModItems.ELECTRON_LEGGINGS.get());
        event.accept(ModItems.ELECTRON_BOOTS.get());
        event.accept(ModItems.VANADIUM_ALLOY_HELMET.get());
        event.accept(ModItems.VANADIUM_ALLOY_CHESTPLATE.get());
        event.accept(ModItems.VANADIUM_ALLOY_LEGGINGS.get());
        event.accept(ModItems.VANADIUM_ALLOY_BOOTS.get());
        event.accept(ModItems.PERISO_HELMET.get());
        event.accept(ModItems.ROCK_PENGUIN_BOOTS.get());
        event.accept(ModItems.ANCIENT_LIZARD_HELMET.get());
        event.accept(ModItems.LEOPARD_GECKO_TAIL_BELT.get());
        event.accept(ModItems.EMU_BOOTS.get());
    }

    private static void crafts(BuildCreativeModeTabContentsEvent event) {
        event.accept(ModBlocks.BFURNACE_BLOCK.get());
        event.accept(ModBlocks.DISTILLER_BLOCK.get());
        event.accept(ModBlocks.SAKE_DARU_BLOCK.get());
        event.accept(ModBlocks.MIXER_BLOCK.get());
        event.accept(ModBlocks.FRYPAN_BLOCK.get());
    }

    private static void entities(BuildCreativeModeTabContentsEvent event) {
        event.accept(ModItems.SPARROW_SPAWN_EGG.get());
        event.accept(ModItems.DEER_SPAWN_EGG.get());
        event.accept(ModItems.DOE_SPAWN_EGG.get());
        event.accept(ModItems.SAKABAN_SPAWN_EGG.get());
        event.accept(ModItems.CICADA_SPAWN_EGG.get());
        event.accept(ModItems.DRAGONFLY_SPAWN_EGG.get());
        event.accept(ModItems.BUTTERFLY_SPAWN_EGG.get());
        event.accept(ModItems.LONG_TIT_SPAWN_EGG.get());
        event.accept(ModItems.SEAL_SPAWN_EGG.get());
        event.accept(ModItems.HERMIT_CRAB_SPAWN_EGG.get());
        event.accept(ModItems.MINI_HIPO_SPAWN_EGG.get());
        event.accept(ModItems.MONGOOSE_SPAWN_EGG.get());
        event.accept(ModItems.ANT_SPAWN_EGG.get());
        event.accept(ModItems.ETUPIRKA_SPAWN_EGG.get());
        event.accept(ModItems.SNAKE_SPAWN_EGG.get());
        event.accept(ModItems.PEACOCK_SPAWN_EGG.get());
        event.accept(ModItems.BURROWING_OWL_SPAWN_EGG.get());
        event.accept(ModItems.FOLIVORE_SPAWN_EGG.get());
        event.accept(ModItems.GIANT_OTTER_SPAWN_EGG.get());
        event.accept(ModItems.GUYANA_RUPICOLA_SPAWN_EGG.get());
        event.accept(ModItems.HARPY_EAGLE_SPAWN_EGG.get());
        event.accept(ModItems.MUSK_CAT_SPAWN_EGG.get());
        event.accept(ModItems.PERISSO_SPAWN_EGG.get());
        event.accept(ModItems.RATEL_SPAWN_EGG.get());
        event.accept(ModItems.WOMBAT_SPAWN_EGG.get());
        event.accept(ModItems.BEAVER_SPAWN_EGG.get());
        event.accept(ModItems.HAMMER_HEAD_SPAWN_EGG.get());
        event.accept(ModItems.LEAFY_SEA_SPAWN_EGG.get());
        event.accept(ModItems.KIWI_SPAWN_EGG.get());
        event.accept(ModItems.ROCK_PENGUIN_SPAWN_EGG.get());
        event.accept(ModItems.SKUNK_SPAWN_EGG.get());
        event.accept(ModItems.STURGEON_SPAWN_EGG.get());
        event.accept(ModItems.QUOKKA_SPAWN_EGG.get());
        event.accept(ModItems.WOOD_PECKER_SPAWN_EGG.get());
        event.accept(ModItems.FELIS_SPAWN_EGG.get());
        event.accept(ModItems.FRUIT_FLY_SPAWN_EGG.get());
        event.accept(ModItems.INDICATOR_IDAE_SPAWN_EGG.get());
        event.accept(ModItems.MANTIS_SHRIMP_SPAWN_EGG.get());
        event.accept(ModItems.MEERKAT_SPAWN_EGG.get());
        event.accept(ModItems.PALLAS_CAT_SPAWN_EGG.get());
        event.accept(ModItems.PANGOLIN_SPAWN_EGG.get());
        event.accept(ModItems.PORCUPINE_SPAWN_EGG.get());
        event.accept(ModItems.TAPIR_SPAWN_EGG.get());
    }

    private static void spells(BuildCreativeModeTabContentsEvent event) {
        event.accept(ModItems.REVERSAL.get());
        event.accept(ModItems.SHIELD_CAST.get());
        event.accept(ModItems.GOLEM_SUMMON.get());
        event.accept(ModItems.ENDER_SPELL.get());
        event.accept(ModItems.SOUL_SPELL.get());
        event.accept(ModItems.CLIONE_STAFF.get());
        event.accept(ModItems.FLOWER_MANTIS_STAFF.get());
        event.accept(ModItems.CROCODILE_JAW_CHAIN.get());
        event.accept(ModItems.LUNAR_CLAW_BLADE.get());
        event.accept(ModItems.VITAL_CHECK.get());
    }
}
