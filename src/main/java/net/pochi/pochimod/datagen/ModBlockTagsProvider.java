package net.pochi.pochimod.datagen;
import net.minecraft.tags.BlockItemTags;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.resources.ResourceKey;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.pochi.pochimod.PochiMod;
import net.pochi.pochimod.block.ModBlocks;
import net.pochi.pochimod.tags.ModBlockTags;

import java.util.concurrent.CompletableFuture;

public class ModBlockTagsProvider extends BlockTagsProvider {
    public ModBlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, PochiMod.MOD_ID);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        // Custom pochimod block tags
        tag(ModBlockTags.STONE_ONLY)
                .add(keys(Blocks.STONE));

        tag(ModBlockTags.VOLCANO_BARRIER)
                .add(keys(Blocks.GRAVEL, Blocks.BLACKSTONE, Blocks.BASALT, Blocks.SMOOTH_BASALT))
                .addTag(BlockTags.BASE_STONE_OVERWORLD);

        tag(ModBlockTags.VOLCANO_BLOCKS)
                .addTag(BlockTags.BASE_STONE_OVERWORLD)
                .add(keys(Blocks.DIRT, Blocks.GRASS_BLOCK, Blocks.SAND, Blocks.BASALT,
                        Blocks.BLACKSTONE, Blocks.GRAVEL, Blocks.SMOOTH_BASALT, Blocks.WATER));

        // minecraft:mineable/pickaxe
        tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .add(keys(
                        ModBlocks.BFURNACE_BLOCK.get(),
                        ModBlocks.CHROMITE_ORE.get(), ModBlocks.DEEPSLATE_CHROMITE_ORE.get(), ModBlocks.NETHERRACK_CHROMITE_ORE.get(),
                        ModBlocks.FLUORITE_ORE.get(), ModBlocks.DEEPSLATE_FLUORITE_ORE.get(), ModBlocks.NETHERRACK_FLUORITE_ORE.get(),
                        ModBlocks.ALUNITE_ORE.get(), ModBlocks.DEEPSLATE_ALUNITE_ORE.get(), ModBlocks.NETHERRACK_ALUNITE_ORE.get(),
                        ModBlocks.BAUXITE_ORE.get(), ModBlocks.DEEPSLATE_BAUXITE_ORE.get(), ModBlocks.NETHERRACK_BAUXITE_ORE.get(),
                        ModBlocks.MAGUNESIUM_ORE.get(), ModBlocks.DEEPSLATE_MAGUNESIUM_ORE.get(), ModBlocks.NETHERRACK_MAGUNESIUM_ORE.get(),
                        ModBlocks.VANADIUM_ORE.get(), ModBlocks.DEEPSLATE_VANADIUM_ORE.get(), ModBlocks.NETHERRACK_VANADIUM_ORE.get(),
                        ModBlocks.CHROMITE_BLOCK.get(), ModBlocks.STAINLESS_BLOCK.get(), ModBlocks.FLUORITE_BLOCK.get(),
                        ModBlocks.ALUNITE_BLOCK.get(),
                        ModBlocks.SANITARY_BLOCK.get(),
                        ModBlocks.TITANIUM_ORE.get(), ModBlocks.DEEPSLATE_TITANIUM_ORE.get(), ModBlocks.NETHERRACK_TITANIUM_ORE.get(),
                        ModBlocks.PAMMUKALE_BLOCK.get(), ModBlocks.PETRIFIED_LOG.get(), ModBlocks.SELENITE.get(),
                        ModBlocks.CINNABAR.block().get(), ModBlocks.BLACK_DIAMOND.block().get(), ModBlocks.YELLOW_DIAMOND.block().get(),
                        ModBlocks.GOSHENITE.block().get(), ModBlocks.RUTILE.block().get(), ModBlocks.JADE.block().get(),
                        ModBlocks.EUCLASE.block().get(), ModBlocks.ALEXANDRITE.block().get(), ModBlocks.PHOSPHOPHYLITE.block().get(),
                        ModBlocks.MORGANITE.block().get(),
                        ModBlocks.CINNABAR.budding().get(), ModBlocks.BLACK_DIAMOND.budding().get(), ModBlocks.YELLOW_DIAMOND.budding().get(),
                        ModBlocks.MORGANITE.budding().get(), ModBlocks.GOSHENITE.budding().get(), ModBlocks.RUTILE.budding().get(),
                        ModBlocks.JADE.budding().get(), ModBlocks.EUCLASE.budding().get(), ModBlocks.ALEXANDRITE.budding().get(),
                        ModBlocks.PHOSPHOPHYLITE.budding().get(),
                        ModBlocks.CINNABAR.cluster().get(), ModBlocks.BLACK_DIAMOND.cluster().get(), ModBlocks.YELLOW_DIAMOND.cluster().get(),
                        ModBlocks.MORGANITE.cluster().get(), ModBlocks.GOSHENITE.cluster().get(), ModBlocks.RUTILE.cluster().get(),
                        ModBlocks.JADE.cluster().get(), ModBlocks.EUCLASE.cluster().get(), ModBlocks.ALEXANDRITE.cluster().get(),
                        ModBlocks.PHOSPHOPHYLITE.cluster().get(),
                        ModBlocks.CINNABAR.largeBud().get(), ModBlocks.BLACK_DIAMOND.largeBud().get(), ModBlocks.YELLOW_DIAMOND.largeBud().get(),
                        ModBlocks.MORGANITE.largeBud().get(), ModBlocks.GOSHENITE.largeBud().get(), ModBlocks.RUTILE.largeBud().get(),
                        ModBlocks.JADE.largeBud().get(), ModBlocks.EUCLASE.largeBud().get(), ModBlocks.ALEXANDRITE.largeBud().get(),
                        ModBlocks.PHOSPHOPHYLITE.largeBud().get(),
                        ModBlocks.CINNABAR.mediumBud().get(), ModBlocks.BLACK_DIAMOND.mediumBud().get(), ModBlocks.YELLOW_DIAMOND.mediumBud().get(),
                        ModBlocks.MORGANITE.mediumBud().get(), ModBlocks.GOSHENITE.mediumBud().get(), ModBlocks.RUTILE.mediumBud().get(),
                        ModBlocks.JADE.mediumBud().get(), ModBlocks.EUCLASE.mediumBud().get(), ModBlocks.ALEXANDRITE.mediumBud().get(),
                        ModBlocks.PHOSPHOPHYLITE.mediumBud().get(),
                        ModBlocks.CINNABAR.smallBud().get(), ModBlocks.BLACK_DIAMOND.smallBud().get(), ModBlocks.YELLOW_DIAMOND.smallBud().get(),
                        ModBlocks.MORGANITE.smallBud().get(), ModBlocks.GOSHENITE.smallBud().get(), ModBlocks.RUTILE.smallBud().get(),
                        ModBlocks.JADE.smallBud().get(), ModBlocks.EUCLASE.smallBud().get(), ModBlocks.ALEXANDRITE.smallBud().get(),
                        ModBlocks.PHOSPHOPHYLITE.smallBud().get()
                ));

        // minecraft:needs_stone_tool
        tag(BlockTags.NEEDS_STONE_TOOL)
                .add(keys(
                        ModBlocks.BFURNACE_BLOCK.get(),
                        ModBlocks.CHROMITE_ORE.get(), ModBlocks.DEEPSLATE_CHROMITE_ORE.get(), ModBlocks.NETHERRACK_CHROMITE_ORE.get(),
                        ModBlocks.FLUORITE_ORE.get(), ModBlocks.DEEPSLATE_FLUORITE_ORE.get(), ModBlocks.NETHERRACK_FLUORITE_ORE.get(),
                        ModBlocks.ALUNITE_ORE.get(), ModBlocks.DEEPSLATE_ALUNITE_ORE.get(), ModBlocks.NETHERRACK_ALUNITE_ORE.get(),
                        ModBlocks.BAUXITE_ORE.get(), ModBlocks.DEEPSLATE_BAUXITE_ORE.get(), ModBlocks.NETHERRACK_BAUXITE_ORE.get(),
                        ModBlocks.MAGUNESIUM_ORE.get(), ModBlocks.DEEPSLATE_MAGUNESIUM_ORE.get(), ModBlocks.NETHERRACK_MAGUNESIUM_ORE.get(),
                        ModBlocks.VANADIUM_ORE.get(), ModBlocks.DEEPSLATE_VANADIUM_ORE.get(), ModBlocks.NETHERRACK_VANADIUM_ORE.get(),
                        ModBlocks.CHROMITE_BLOCK.get(), ModBlocks.STAINLESS_BLOCK.get(), ModBlocks.FLUORITE_BLOCK.get(),
                        ModBlocks.ALUNITE_BLOCK.get(),
                        ModBlocks.SANITARY_BLOCK.get(),
                        ModBlocks.PAMMUKALE_BLOCK.get()
                ));

        // minecraft:needs_iron_tool
        tag(BlockTags.NEEDS_IRON_TOOL)
                .add(keys(
                        ModBlocks.TITANIUM_ORE.get(), ModBlocks.DEEPSLATE_TITANIUM_ORE.get(), ModBlocks.NETHERRACK_TITANIUM_ORE.get()
                ));

        // minecraft:needs_diamond_tool
        tag(BlockTags.NEEDS_DIAMOND_TOOL)
                .add(keys(ModBlocks.STAINLESS_BLOCK.get()));

        // minecraft:logs
        tag(BlockTags.LOGS)
                .add(keys(
                        ModBlocks.CABERNET_SAUVIGNON.log().get(), ModBlocks.CABERNET_SAUVIGNON.wood().get(),
                        ModBlocks.CABERNET_SAUVIGNON.strippedLog().get(), ModBlocks.CABERNET_SAUVIGNON.strippedWood().get(),
                        ModBlocks.MAPLE.log().get(), ModBlocks.MAPLE.wood().get(),
                        ModBlocks.MAPLE.strippedLog().get(), ModBlocks.MAPLE.strippedWood().get(),
                        ModBlocks.CINNAMON.log().get(), ModBlocks.CINNAMON.wood().get(),
                        ModBlocks.CINNAMON.strippedLog().get(), ModBlocks.CINNAMON.strippedWood().get(),
                        ModBlocks.COLA.log().get(), ModBlocks.COLA.wood().get(),
                        ModBlocks.COLA.strippedLog().get(), ModBlocks.COLA.strippedWood().get(),
                        ModBlocks.LEMON.log().get(), ModBlocks.LEMON.wood().get(),
                        ModBlocks.LEMON.strippedLog().get(), ModBlocks.LEMON.strippedWood().get(),
                        ModBlocks.PLUM.log().get(), ModBlocks.PLUM.wood().get(),
                        ModBlocks.PLUM.strippedLog().get(), ModBlocks.PLUM.strippedWood().get(),
                        ModBlocks.CHERRY.log().get(), ModBlocks.CHERRY.wood().get(),
                        ModBlocks.CHERRY.strippedLog().get(), ModBlocks.CHERRY.strippedWood().get(),
                        ModBlocks.BANANA.log().get(), ModBlocks.BANANA.wood().get(),
                        ModBlocks.BANANA.strippedLog().get(), ModBlocks.BANANA.strippedWood().get(),
                        ModBlocks.COCONUT.log().get(), ModBlocks.COCONUT.wood().get(),
                        ModBlocks.COCONUT.strippedLog().get(), ModBlocks.COCONUT.strippedWood().get(),
                        ModBlocks.PEACH.log().get(), ModBlocks.PEACH.wood().get(),
                        ModBlocks.PEACH.strippedLog().get(), ModBlocks.PEACH.strippedWood().get(),
                        ModBlocks.ALMOND.log().get(), ModBlocks.ALMOND.wood().get(),
                        ModBlocks.ALMOND.strippedLog().get(), ModBlocks.ALMOND.strippedWood().get(),
                        ModBlocks.DURIAN.log().get(), ModBlocks.DURIAN.wood().get(),
                        ModBlocks.DURIAN.strippedLog().get(), ModBlocks.DURIAN.strippedWood().get(),
                        ModBlocks.COFFEE.log().get(), ModBlocks.COFFEE.wood().get(),
                        ModBlocks.COFFEE.strippedLog().get(), ModBlocks.COFFEE.strippedWood().get(),
                        ModBlocks.KIWI.log().get(), ModBlocks.KIWI.wood().get(),
                        ModBlocks.KIWI.strippedLog().get(), ModBlocks.KIWI.strippedWood().get()
                ));

        // minecraft:logs_that_burn (same as logs for our mod)
        tag(BlockItemTags.LOGS_THAT_BURN.block())
                .add(keys(
                        ModBlocks.CABERNET_SAUVIGNON.log().get(), ModBlocks.CABERNET_SAUVIGNON.wood().get(),
                        ModBlocks.CABERNET_SAUVIGNON.strippedLog().get(), ModBlocks.CABERNET_SAUVIGNON.strippedWood().get(),
                        ModBlocks.MAPLE.log().get(), ModBlocks.MAPLE.wood().get(),
                        ModBlocks.MAPLE.strippedLog().get(), ModBlocks.MAPLE.strippedWood().get(),
                        ModBlocks.CINNAMON.log().get(), ModBlocks.CINNAMON.wood().get(),
                        ModBlocks.CINNAMON.strippedLog().get(), ModBlocks.CINNAMON.strippedWood().get(),
                        ModBlocks.COLA.log().get(), ModBlocks.COLA.wood().get(),
                        ModBlocks.COLA.strippedLog().get(), ModBlocks.COLA.strippedWood().get(),
                        ModBlocks.LEMON.log().get(), ModBlocks.LEMON.wood().get(),
                        ModBlocks.LEMON.strippedLog().get(), ModBlocks.LEMON.strippedWood().get(),
                        ModBlocks.PLUM.log().get(), ModBlocks.PLUM.wood().get(),
                        ModBlocks.PLUM.strippedLog().get(), ModBlocks.PLUM.strippedWood().get(),
                        ModBlocks.CHERRY.log().get(), ModBlocks.CHERRY.wood().get(),
                        ModBlocks.CHERRY.strippedLog().get(), ModBlocks.CHERRY.strippedWood().get(),
                        ModBlocks.BANANA.log().get(), ModBlocks.BANANA.wood().get(),
                        ModBlocks.BANANA.strippedLog().get(), ModBlocks.BANANA.strippedWood().get(),
                        ModBlocks.COCONUT.log().get(), ModBlocks.COCONUT.wood().get(),
                        ModBlocks.COCONUT.strippedLog().get(), ModBlocks.COCONUT.strippedWood().get(),
                        ModBlocks.PEACH.log().get(), ModBlocks.PEACH.wood().get(),
                        ModBlocks.PEACH.strippedLog().get(), ModBlocks.PEACH.strippedWood().get(),
                        ModBlocks.ALMOND.log().get(), ModBlocks.ALMOND.wood().get(),
                        ModBlocks.ALMOND.strippedLog().get(), ModBlocks.ALMOND.strippedWood().get(),
                        ModBlocks.DURIAN.log().get(), ModBlocks.DURIAN.wood().get(),
                        ModBlocks.DURIAN.strippedLog().get(), ModBlocks.DURIAN.strippedWood().get(),
                        ModBlocks.COFFEE.log().get(), ModBlocks.COFFEE.wood().get(),
                        ModBlocks.COFFEE.strippedLog().get(), ModBlocks.COFFEE.strippedWood().get(),
                        ModBlocks.KIWI.log().get(), ModBlocks.KIWI.wood().get(),
                        ModBlocks.KIWI.strippedLog().get(), ModBlocks.KIWI.strippedWood().get()
                ));

        // minecraft:planks
        tag(BlockTags.PLANKS)
                .add(keys(
                        ModBlocks.CABERNET_SAUVIGNON.planks().get(),
                        ModBlocks.MAPLE.planks().get(),
                        ModBlocks.CINNAMON.planks().get(),
                        ModBlocks.COLA.planks().get(),
                        ModBlocks.LEMON.planks().get(),
                        ModBlocks.PLUM.planks().get(),
                        ModBlocks.CHERRY.planks().get(),
                        ModBlocks.BANANA.planks().get(),
                        ModBlocks.COCONUT.planks().get(),
                        ModBlocks.PEACH.planks().get(),
                        ModBlocks.ALMOND.planks().get(),
                        ModBlocks.DURIAN.planks().get(),
                        ModBlocks.COFFEE.planks().get(),
                        ModBlocks.KIWI.planks().get()
                ));

        // minecraft:fences
        tag(BlockTags.FENCES)
                .add(keys(
                        ModBlocks.CABERNET_SAUVIGNON.fence().get(),
                        ModBlocks.MAPLE.fence().get(),
                        ModBlocks.CINNAMON.fence().get(),
                        ModBlocks.COLA.fence().get(),
                        ModBlocks.LEMON.fence().get(),
                        ModBlocks.PLUM.fence().get(),
                        ModBlocks.CHERRY.fence().get(),
                        ModBlocks.BANANA.fence().get(),
                        ModBlocks.COCONUT.fence().get(),
                        ModBlocks.PEACH.fence().get(),
                        ModBlocks.ALMOND.fence().get(),
                        ModBlocks.DURIAN.fence().get(),
                        ModBlocks.COFFEE.fence().get(),
                        ModBlocks.KIWI.fence().get()
                ));
    }

    /** 26.x の TagAppender はブロックではなく ResourceKey を取る */
    @SuppressWarnings("unchecked")
    private static ResourceKey<Block>[] keys(Block... blocks) {
        return java.util.Arrays.stream(blocks).map(b -> BuiltInRegistries.BLOCK.getResourceKey(b).orElseThrow()).toArray(ResourceKey[]::new);
    }
}
