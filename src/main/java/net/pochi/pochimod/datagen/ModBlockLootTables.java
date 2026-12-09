package net.pochi.pochimod.datagen;

import net.minecraft.advancements.criterion.ItemPredicate;
import net.minecraft.advancements.criterion.StatePropertiesPredicate;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.MatchTool;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.pochi.pochimod.block.GemSet;
import net.pochi.pochimod.block.ModBlocks;
import net.pochi.pochimod.block.WoodSet;
import net.pochi.pochimod.block.custom.fruits.WallFruitBlock;
import net.pochi.pochimod.block.custom.fruits.HangingFruitBlock;
import net.pochi.pochimod.block.custom.crops.*;
import net.pochi.pochimod.item.ModItems;

import java.util.Set;

import net.minecraft.core.HolderLookup;
import net.pochi.pochimod.PochiMod;
import net.minecraft.core.registries.BuiltInRegistries;

public class ModBlockLootTables extends BlockLootSubProvider {
    public ModBlockLootTables(HolderLookup.Provider registries) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
    }

    @Override
    protected void generate() {
        WoodSet.all().forEach(this::wood);
        GemSet.all().forEach(this::gem);

        add(ModBlocks.RAINBOW_WOOD.get(),
                (block) -> createOreDrop(ModBlocks.CHROMITE_ORE.get(), ModItems.ROW_CHROMITE.get()));

        add(ModBlocks.BUBBLE.get(), noDrop());
        add(ModBlocks.SOLIDIFIED_LAVA.get(), noDrop());
        add(ModBlocks.POTTERY_ON_WHEEL.get(), noDrop());
        dropSelf(ModBlocks.POTTERS_WHEEL.get());
        dropSelf(ModBlocks.SALT_BLOCK.get());
        dropSelf(ModBlocks.PETRIFIED_LOG.get());
        dropSelf(ModBlocks.SELENITE.get());

        add(ModBlocks.CHROMITE_ORE.get(),
                (block) -> createOreDrop(ModBlocks.CHROMITE_ORE.get(), ModItems.ROW_CHROMITE.get()));
        add(ModBlocks.DEEPSLATE_CHROMITE_ORE.get(),
                (block) -> createOreDrop(ModBlocks.DEEPSLATE_CHROMITE_ORE.get(), ModItems.ROW_CHROMITE.get()));
        add(ModBlocks.NETHERRACK_CHROMITE_ORE.get(),
                (block) -> createOreDrop(ModBlocks.NETHERRACK_CHROMITE_ORE.get(), ModItems.ROW_CHROMITE.get()));

        add(ModBlocks.FLUORITE_ORE.get(),
                (block) -> createOreDrop(ModBlocks.FLUORITE_ORE.get(), ModItems.ROW_FLUORITE.get()));
        add(ModBlocks.DEEPSLATE_FLUORITE_ORE.get(),
                (block) -> createOreDrop(ModBlocks.DEEPSLATE_FLUORITE_ORE.get(), ModItems.ROW_FLUORITE.get()));
        add(ModBlocks.NETHERRACK_FLUORITE_ORE.get(),
                (block) -> createOreDrop(ModBlocks.NETHERRACK_FLUORITE_ORE.get(), ModItems.ROW_FLUORITE.get()));

        add(ModBlocks.ALUNITE_ORE.get(),
                (block) -> createOreDrop(ModBlocks.ALUNITE_ORE.get(), ModItems.ROW_ALUNITE.get()));
        add(ModBlocks.DEEPSLATE_ALUNITE_ORE.get(),
                (block) -> createOreDrop(ModBlocks.DEEPSLATE_ALUNITE_ORE.get(), ModItems.ROW_ALUNITE.get()));
        add(ModBlocks.NETHERRACK_ALUNITE_ORE.get(),
                (block) -> createOreDrop(ModBlocks.NETHERRACK_ALUNITE_ORE.get(), ModItems.ROW_ALUNITE.get()));

        add(ModBlocks.BAUXITE_ORE.get(),
                (block) -> createOreDrop(ModBlocks.BAUXITE_ORE.get(), ModItems.ROW_BAUXITE.get()));
        add(ModBlocks.DEEPSLATE_BAUXITE_ORE.get(),
                (block) -> createOreDrop(ModBlocks.DEEPSLATE_BAUXITE_ORE.get(), ModItems.ROW_BAUXITE.get()));
        add(ModBlocks.NETHERRACK_BAUXITE_ORE.get(),
                (block) -> createOreDrop(ModBlocks.NETHERRACK_BAUXITE_ORE.get(), ModItems.ROW_BAUXITE.get()));

        add(ModBlocks.TITANIUM_ORE.get(),
                (block) -> createOreDrop(ModBlocks.TITANIUM_ORE.get(), ModItems.ROW_TITANIUM.get()));
        add(ModBlocks.DEEPSLATE_TITANIUM_ORE.get(),
                (block) -> createOreDrop(ModBlocks.DEEPSLATE_TITANIUM_ORE.get(), ModItems.ROW_TITANIUM.get()));
        add(ModBlocks.NETHERRACK_TITANIUM_ORE.get(),
                (block) -> createOreDrop(ModBlocks.NETHERRACK_TITANIUM_ORE.get(), ModItems.ROW_TITANIUM.get()));

        add(ModBlocks.MAGUNESIUM_ORE.get(),
                (block) -> createOreDrop(ModBlocks.MAGUNESIUM_ORE.get(), ModItems.ROW_MAGUNESIUM.get()));
        add(ModBlocks.DEEPSLATE_MAGUNESIUM_ORE.get(),
                (block) -> createOreDrop(ModBlocks.DEEPSLATE_MAGUNESIUM_ORE.get(), ModItems.ROW_MAGUNESIUM.get()));
        add(ModBlocks.NETHERRACK_MAGUNESIUM_ORE.get(),
                (block) -> createOreDrop(ModBlocks.NETHERRACK_MAGUNESIUM_ORE.get(), ModItems.ROW_MAGUNESIUM.get()));

        add(ModBlocks.VANADIUM_ORE.get(),
                (block) -> createOreDrop(ModBlocks.VANADIUM_ORE.get(), ModItems.ROW_VANADIUM.get()));
        add(ModBlocks.DEEPSLATE_VANADIUM_ORE.get(),
                (block) -> createOreDrop(ModBlocks.DEEPSLATE_VANADIUM_ORE.get(), ModItems.ROW_VANADIUM.get()));
        add(ModBlocks.NETHERRACK_VANADIUM_ORE.get(),
                (block) -> createOreDrop(ModBlocks.NETHERRACK_VANADIUM_ORE.get(), ModItems.ROW_VANADIUM.get()));

        dropSelf(ModBlocks.CHROMITE_BLOCK.get());
        dropSelf(ModBlocks.STAINLESS_BLOCK.get());
        dropSelf(ModBlocks.FLUORITE_BLOCK.get());
        dropSelf(ModBlocks.ALUNITE_BLOCK.get());
        dropSelf(ModBlocks.SANITARY_BLOCK.get());
        dropSelf(ModBlocks.ALUMINUM_BLOCK.get());
        dropSelf(ModBlocks.TITANIUM_BLOCK.get());
        dropSelf(ModBlocks.MAGUNESIUM_BLOCK.get());
        dropSelf(ModBlocks.VANADIUM_BLOCK.get());
        dropSelf(ModBlocks.PAMMUKALE_BLOCK.get());

        crop(ModBlocks.ASPARAGUS.get(), ModItems.ASPARAGUS.get(), ModItems.ASPARAGUS_SEEDS.get());

        crop(ModBlocks.CABBAGE.get(), ModItems.CABBAGE_LEAF.get(), ModItems.CABBAGE_SEEDS.get());

        crop(ModBlocks.RICE_BLOCK.get(), ModItems.ROW_RICE.get(), ModItems.RICE_SEEDS.get());

        crop(ModBlocks.MINT_BLOCK.get(), ModItems.MINT.get(), ModItems.MINT_SEEDS.get());

        crop(ModBlocks.TOMATO_BLOCK.get(), ModItems.TOMATO.get(), ModItems.TOMATO_SEEDS.get());

        crop(ModBlocks.CORN_BLOCK.get(), ModItems.CORN.get(), ModItems.CORN_SEEDS.get());

        crop(ModBlocks.ONION_BLOCK.get(), ModItems.ONION.get(), ModItems.ONION_SEEDS.get());

        crop(ModBlocks.GINGER_BLOCK.get(), ModItems.GINGER.get(), ModItems.GINGER_SEEDS.get());

        crop(ModBlocks.GREEN_PEPPER_BLOCK.get(), ModItems.GREEN_PEPPER.get(), ModItems.GREEN_PEPPER_SEEDS.get());

        crop(ModBlocks.PAPRIKA_BLOCK.get(), ModItems.PAPRIKA.get(), ModItems.PAPRIKA_SEEDS.get());

        crop(ModBlocks.EGGPLANT_BLOCK.get(), ModItems.EGGPLANT.get(), ModItems.EGGPLANT_SEEDS.get());

        crop(ModBlocks.WHITE_RADISH_BLOCK.get(), ModItems.WHITE_RADISH.get(), ModItems.WHITE_RADISH_SEEDS.get());

        crop(ModBlocks.CHILI_PEPPER_BLOCK.get(), ModItems.CHILI_PEPPER.get(), ModItems.CHILI_PEPPER_SEEDS.get());

        crop(ModBlocks.BASIL_BLOCK.get(), ModItems.BASIL.get(), ModItems.BASIL_SEEDS.get());

        crop(ModBlocks.LOTUS_ROOT_BLOCK.get(), ModItems.LOTUS_ROOT.get(), ModItems.LOTUS_ROOT_SEEDS.get());

        crop(ModBlocks.CROP_DIAMOND.get(), Items.DIAMOND, Items.DIAMOND);

        crop(ModBlocks.CROP_COAL.get(), Items.COAL, Items.COAL);

        crop(ModBlocks.CROP_REDSTONE.get(), Items.REDSTONE, Items.REDSTONE);

        crop(ModBlocks.CROP_LAPIS.get(), Items.LAPIS_LAZULI, Items.LAPIS_LAZULI);

        crop(ModBlocks.CROP_GOLD.get(), Items.RAW_GOLD, Items.RAW_GOLD);

        crop(ModBlocks.CROP_IRON.get(), Items.RAW_IRON, Items.RAW_IRON);

        crop(ModBlocks.CROP_COPPER.get(), Items.RAW_COPPER, Items.RAW_COPPER);

        crop(ModBlocks.CROP_EMERALD.get(), Items.EMERALD, Items.EMERALD);

        this.add(ModBlocks.SEED_PLAIN.get(), this.applyExplosionDecay(ModBlocks.SEED_PLAIN.get(),
                LootTable.lootTable().withPool(LootPool.lootPool().add(LootItem.lootTableItem(ModItems.ASPARAGUS_SEEDS.get())))
                        .withPool(LootPool.lootPool().add(LootItem.lootTableItem(ModItems.MINT_SEEDS.get())))
                        .withPool(LootPool.lootPool().add(LootItem.lootTableItem(ModItems.CORN_SEEDS.get())))
                        .withPool(LootPool.lootPool().add(LootItem.lootTableItem(ModItems.BASIL_SEEDS.get())))));

        this.add(ModBlocks.SEED_JUNGLE.get(), this.applyExplosionDecay(ModBlocks.SEED_JUNGLE.get(),
                LootTable.lootTable().withPool(LootPool.lootPool().add(LootItem.lootTableItem(ModItems.RICE_SEEDS.get())))
                        .withPool(LootPool.lootPool().add(LootItem.lootTableItem(ModItems.GREEN_PEPPER_SEEDS.get())))
                        .withPool(LootPool.lootPool().add(LootItem.lootTableItem(ModItems.PAPRIKA_SEEDS.get())))
                        .withPool(LootPool.lootPool().add(LootItem.lootTableItem(ModItems.LOTUS_ROOT_SEEDS.get())))));

        this.add(ModBlocks.SEED_TAIGA.get(), this.applyExplosionDecay(ModBlocks.SEED_TAIGA.get(),
                LootTable.lootTable().withPool(LootPool.lootPool().add(LootItem.lootTableItem(ModItems.CABBAGE_SEEDS.get())))
                        .withPool(LootPool.lootPool().add(LootItem.lootTableItem(ModItems.ONION_SEEDS.get())))
                        .withPool(LootPool.lootPool().add(LootItem.lootTableItem(ModItems.GINGER_SEEDS.get())))
                        .withPool(LootPool.lootPool().add(LootItem.lootTableItem(ModItems.WHITE_RADISH_SEEDS.get())))));

        this.add(ModBlocks.SEED_SAVANNA.get(), this.applyExplosionDecay(ModBlocks.SEED_SAVANNA.get(),
                LootTable.lootTable().withPool(LootPool.lootPool().add(LootItem.lootTableItem(ModItems.TOMATO_SEEDS.get())))
                        .withPool(LootPool.lootPool().add(LootItem.lootTableItem(ModItems.EGGPLANT_SEEDS.get())))
                        .withPool(LootPool.lootPool().add(LootItem.lootTableItem(ModItems.CHILI_PEPPER_SEEDS.get())))));

        dropSelf(ModBlocks.BFURNACE_BLOCK.get());
        dropSelf(ModBlocks.DISTILLER_BLOCK.get());
        dropSelf(ModBlocks.SAKE_DARU_BLOCK.get());
        dropSelf(ModBlocks.MIXER_BLOCK.get());
        dropSelf(ModBlocks.FRYPAN_BLOCK.get());

        hangingFruit(ModBlocks.GRAPE_BLOCK.get(), ModItems.GRAPE.get());

        add(ModBlocks.COLA_FRUIT.get(), (p_250228_) -> {
            return LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1.0F)).add(this.applyExplosionDecay(p_250228_, LootItem.lootTableItem(ModItems.COLA.get()).apply(SetItemCountFunction.setCount(ConstantValue.exactly(3.0F)).when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(p_250228_).setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(WallFruitBlock.AGE, 2)))))));
        });

        hangingFruit(ModBlocks.LEMON_BLOCK.get(), ModItems.LEMON.get());

        hangingFruit(ModBlocks.PLUM_BLOCK.get(), ModItems.PLUM.get());

        hangingFruit(ModBlocks.CHERRY_BLOCK.get(), ModItems.CHERRY.get());

        hangingFruit(ModBlocks.BANANA_BLOCK.get(), ModItems.BANANA.get());

        hangingFruit(ModBlocks.COCONUT_BLOCK.get(), ModItems.COCONUT.get());

        hangingFruit(ModBlocks.PEACH_BLOCK.get(), ModItems.PEACH.get());

        add(ModBlocks.ALMOND_FRUIT.get(), (p_250228_) -> {
            return LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1.0F)).add(this.applyExplosionDecay(p_250228_, LootItem.lootTableItem(ModItems.ALMOND.get()).apply(SetItemCountFunction.setCount(ConstantValue.exactly(3.0F)).when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(p_250228_).setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(WallFruitBlock.AGE, 2)))))));
        });

        add(ModBlocks.DURIAN_FRUIT.get(), (p_250228_) -> {
            return LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1.0F)).add(this.applyExplosionDecay(p_250228_, LootItem.lootTableItem(ModItems.DURIAN.get()).apply(SetItemCountFunction.setCount(ConstantValue.exactly(3.0F)).when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(p_250228_).setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(WallFruitBlock.AGE, 2)))))));
        });

        add(ModBlocks.COFFEE_FRUIT.get(), (p_250228_) -> {
            return LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1.0F)).add(this.applyExplosionDecay(p_250228_, LootItem.lootTableItem(ModItems.ROW_COFFEE_BEANS.get()).apply(SetItemCountFunction.setCount(ConstantValue.exactly(3.0F)).when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(p_250228_).setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(WallFruitBlock.AGE, 2)))))));
        });

        hangingFruit(ModBlocks.KIWI_BLOCK.get(), ModItems.KIWI.get());

        dropSelf(ModBlocks.TEA_BUSH.get());
        dropSelf(ModBlocks.OLIVE_BUSH.get());
        dropSelf(ModBlocks.BLUE_BERRY_BUSH.get());
        dropSelf(ModBlocks.HOP_BUSH.get());
        dropSelf(ModBlocks.PEPPER_BUSH.get());

        dropSelf(ModBlocks.RAW_COFFEE_BLOCK.get());
        dropSelf(ModBlocks.MUSK_COFFEE_BLOCK.get());
        dropSelf(ModBlocks.COFFEE_BLOCK.get());

        dropSelf(ModBlocks.QUEEN_OF_NIGHT.get());
        dropSelf(ModBlocks.CAMOMILE.get());
        dropSelf(ModBlocks.ROSE.get());
        dropSelf(ModBlocks.THYME.get());
        dropSelf(ModBlocks.OREGANO.get());
        //dropSelf(ModBlocks.CREATE_TNT.get());

    }

    private void wood(WoodSet wood) {
        for (DeferredHolder<Block, Block> block : wood.treeBlocks()) {
            if (block != wood.leaves()) {
                dropSelf(block.get());
            }
        }
        wood.buildingBlocks().forEach(block -> dropSelf(block.get()));
        add(wood.leaves().get(), block -> createLeavesDrops(block, wood.sapling().get(), NORMAL_LEAVES_SAPLING_CHANCES));
    }

    private void gem(GemSet gem) {
        dropSelf(gem.block().get());
        add(gem.budding().get(), noDrop());
        dropWhenSilkTouch(gem.smallBud().get());
        dropWhenSilkTouch(gem.mediumBud().get());
        dropWhenSilkTouch(gem.largeBud().get());
        add(gem.cluster().get(), p_252201_ -> {
            return createSilkTouchDispatchTable(p_252201_, LootItem.lootTableItem(Items.AMETHYST_SHARD).apply(SetItemCountFunction.setCount(ConstantValue.exactly(4.0F))).apply(ApplyBonusCount.addOreBonusCount(this.registries.lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE))).when(MatchTool.toolMatches(ItemPredicate.Builder.item().of(this.registries.lookupOrThrow(net.minecraft.core.registries.Registries.ITEM), ItemTags.CLUSTER_MAX_HARVESTABLES))).otherwise(applyExplosionDecay(p_252201_, LootItem.lootTableItem(Items.AMETHYST_SHARD).apply(SetItemCountFunction.setCount(ConstantValue.exactly(2.0F))))));
        });
    }

    /** 育ちきると作物と種を落とす */
    private void crop(Block block, Item crop, Item seed) {
        LootItemCondition.Builder grown = LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(SeedCropBlock.AGE, 3));
        add(block, createCropDrops(block, crop, seed, grown));
    }

    /** 熟すと実を1つ落とす */
    private void hangingFruit(Block block, Item fruit) {
        LootItemCondition.Builder ripe = LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(HangingFruitBlock.AGE, 4));
        add(block, applyExplosionDecay(block, LootTable.lootTable()
                .withPool(LootPool.lootPool().when(ripe).add(LootItem.lootTableItem(fruit)))));
    }

    /** ルートテーブルを定義したブロックだけを対象にする。定義のないブロックは、壊しても何も落とさない */
    @Override
    protected Iterable<Block> getKnownBlocks() {
        return ModBlocks.BLOCKS.getEntries().stream()
                .map(holder -> (Block) holder.value())
                .filter(block -> {
                    boolean defined = block.getLootTable().map(this.map::containsKey).orElse(false);
                    if (!defined && block.getLootTable().isPresent()) {
                        PochiMod.LOGGER.warn("ルートテーブルが未定義: {}", BuiltInRegistries.BLOCK.getKey(block));
                    }
                    return defined;
                })::iterator;
    }
}
