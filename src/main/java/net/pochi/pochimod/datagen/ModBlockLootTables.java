package net.pochi.pochimod.datagen;

import net.minecraft.advancements.criterion.ItemPredicate;
import net.minecraft.advancements.criterion.StatePropertiesPredicate;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.flag.FeatureFlags;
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
import net.pochi.pochimod.block.ModBlocks;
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

        add(ModBlocks.RAINBOW_WOOD.get(),
                (block) -> createOreDrop(ModBlocks.CHROMITE_ORE.get(), ModItems.ROW_CHROMITE.get()));


        //宝石の国
        dropSelf(ModBlocks.CINNABAR.block().get());
        add(ModBlocks.CINNABAR.cluster().get(), (p_252201_) -> {
            return createSilkTouchDispatchTable(p_252201_, LootItem.lootTableItem(Items.AMETHYST_SHARD).apply(SetItemCountFunction.setCount(ConstantValue.exactly(4.0F))).apply(ApplyBonusCount.addOreBonusCount(this.registries.lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE))).when(MatchTool.toolMatches(ItemPredicate.Builder.item().of(this.registries.lookupOrThrow(net.minecraft.core.registries.Registries.ITEM), ItemTags.CLUSTER_MAX_HARVESTABLES))).otherwise(applyExplosionDecay(p_252201_, LootItem.lootTableItem(Items.AMETHYST_SHARD).apply(SetItemCountFunction.setCount(ConstantValue.exactly(2.0F))))));
        });
        dropWhenSilkTouch(ModBlocks.CINNABAR.largeBud().get());
        dropWhenSilkTouch(ModBlocks.CINNABAR.mediumBud().get());
        dropWhenSilkTouch(ModBlocks.CINNABAR.smallBud().get());
        add(ModBlocks.CINNABAR.budding().get(), noDrop());

        dropSelf(ModBlocks.BLACK_DIAMOND.block().get());
        add(ModBlocks.BLACK_DIAMOND.cluster().get(), (p_252201_) -> {
            return createSilkTouchDispatchTable(p_252201_, LootItem.lootTableItem(Items.AMETHYST_SHARD).apply(SetItemCountFunction.setCount(ConstantValue.exactly(4.0F))).apply(ApplyBonusCount.addOreBonusCount(this.registries.lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE))).when(MatchTool.toolMatches(ItemPredicate.Builder.item().of(this.registries.lookupOrThrow(net.minecraft.core.registries.Registries.ITEM), ItemTags.CLUSTER_MAX_HARVESTABLES))).otherwise(applyExplosionDecay(p_252201_, LootItem.lootTableItem(Items.AMETHYST_SHARD).apply(SetItemCountFunction.setCount(ConstantValue.exactly(2.0F))))));
        });
        dropWhenSilkTouch(ModBlocks.BLACK_DIAMOND.largeBud().get());
        dropWhenSilkTouch(ModBlocks.BLACK_DIAMOND.mediumBud().get());
        dropWhenSilkTouch(ModBlocks.BLACK_DIAMOND.smallBud().get());
        add(ModBlocks.BLACK_DIAMOND.budding().get(), noDrop());

        dropSelf(ModBlocks.YELLOW_DIAMOND.block().get());
        add(ModBlocks.YELLOW_DIAMOND.cluster().get(), (p_252201_) -> {
            return createSilkTouchDispatchTable(p_252201_, LootItem.lootTableItem(Items.AMETHYST_SHARD).apply(SetItemCountFunction.setCount(ConstantValue.exactly(4.0F))).apply(ApplyBonusCount.addOreBonusCount(this.registries.lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE))).when(MatchTool.toolMatches(ItemPredicate.Builder.item().of(this.registries.lookupOrThrow(net.minecraft.core.registries.Registries.ITEM), ItemTags.CLUSTER_MAX_HARVESTABLES))).otherwise(applyExplosionDecay(p_252201_, LootItem.lootTableItem(Items.AMETHYST_SHARD).apply(SetItemCountFunction.setCount(ConstantValue.exactly(2.0F))))));
        });
        dropWhenSilkTouch(ModBlocks.YELLOW_DIAMOND.largeBud().get());
        dropWhenSilkTouch(ModBlocks.YELLOW_DIAMOND.mediumBud().get());
        dropWhenSilkTouch(ModBlocks.YELLOW_DIAMOND.smallBud().get());
        add(ModBlocks.YELLOW_DIAMOND.budding().get(), noDrop());

        dropSelf(ModBlocks.MORGANITE.block().get());
        add(ModBlocks.MORGANITE.cluster().get(), (p_252201_) -> {
            return createSilkTouchDispatchTable(p_252201_, LootItem.lootTableItem(Items.AMETHYST_SHARD).apply(SetItemCountFunction.setCount(ConstantValue.exactly(4.0F))).apply(ApplyBonusCount.addOreBonusCount(this.registries.lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE))).when(MatchTool.toolMatches(ItemPredicate.Builder.item().of(this.registries.lookupOrThrow(net.minecraft.core.registries.Registries.ITEM), ItemTags.CLUSTER_MAX_HARVESTABLES))).otherwise(applyExplosionDecay(p_252201_, LootItem.lootTableItem(Items.AMETHYST_SHARD).apply(SetItemCountFunction.setCount(ConstantValue.exactly(2.0F))))));
        });
        dropWhenSilkTouch(ModBlocks.MORGANITE.largeBud().get());
        dropWhenSilkTouch(ModBlocks.MORGANITE.mediumBud().get());
        dropWhenSilkTouch(ModBlocks.MORGANITE.smallBud().get());
        add(ModBlocks.MORGANITE.budding().get(), noDrop());

        dropSelf(ModBlocks.GOSHENITE.block().get());
        add(ModBlocks.GOSHENITE.cluster().get(), (p_252201_) -> {
            return createSilkTouchDispatchTable(p_252201_, LootItem.lootTableItem(Items.AMETHYST_SHARD).apply(SetItemCountFunction.setCount(ConstantValue.exactly(4.0F))).apply(ApplyBonusCount.addOreBonusCount(this.registries.lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE))).when(MatchTool.toolMatches(ItemPredicate.Builder.item().of(this.registries.lookupOrThrow(net.minecraft.core.registries.Registries.ITEM), ItemTags.CLUSTER_MAX_HARVESTABLES))).otherwise(applyExplosionDecay(p_252201_, LootItem.lootTableItem(Items.AMETHYST_SHARD).apply(SetItemCountFunction.setCount(ConstantValue.exactly(2.0F))))));
        });
        dropWhenSilkTouch(ModBlocks.GOSHENITE.largeBud().get());
        dropWhenSilkTouch(ModBlocks.GOSHENITE.mediumBud().get());
        dropWhenSilkTouch(ModBlocks.GOSHENITE.smallBud().get());
        add(ModBlocks.GOSHENITE.budding().get(), noDrop());

        dropSelf(ModBlocks.RUTILE.block().get());
        add(ModBlocks.RUTILE.cluster().get(), (p_252201_) -> {
            return createSilkTouchDispatchTable(p_252201_, LootItem.lootTableItem(Items.AMETHYST_SHARD).apply(SetItemCountFunction.setCount(ConstantValue.exactly(4.0F))).apply(ApplyBonusCount.addOreBonusCount(this.registries.lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE))).when(MatchTool.toolMatches(ItemPredicate.Builder.item().of(this.registries.lookupOrThrow(net.minecraft.core.registries.Registries.ITEM), ItemTags.CLUSTER_MAX_HARVESTABLES))).otherwise(applyExplosionDecay(p_252201_, LootItem.lootTableItem(Items.AMETHYST_SHARD).apply(SetItemCountFunction.setCount(ConstantValue.exactly(2.0F))))));
        });
        dropWhenSilkTouch(ModBlocks.RUTILE.largeBud().get());
        dropWhenSilkTouch(ModBlocks.RUTILE.mediumBud().get());
        dropWhenSilkTouch(ModBlocks.RUTILE.smallBud().get());
        add(ModBlocks.RUTILE.budding().get(), noDrop());

        dropSelf(ModBlocks.JADE.block().get());
        add(ModBlocks.JADE.cluster().get(), (p_252201_) -> {
            return createSilkTouchDispatchTable(p_252201_, LootItem.lootTableItem(Items.AMETHYST_SHARD).apply(SetItemCountFunction.setCount(ConstantValue.exactly(4.0F))).apply(ApplyBonusCount.addOreBonusCount(this.registries.lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE))).when(MatchTool.toolMatches(ItemPredicate.Builder.item().of(this.registries.lookupOrThrow(net.minecraft.core.registries.Registries.ITEM), ItemTags.CLUSTER_MAX_HARVESTABLES))).otherwise(applyExplosionDecay(p_252201_, LootItem.lootTableItem(Items.AMETHYST_SHARD).apply(SetItemCountFunction.setCount(ConstantValue.exactly(2.0F))))));
        });
        dropWhenSilkTouch(ModBlocks.JADE.largeBud().get());
        dropWhenSilkTouch(ModBlocks.JADE.mediumBud().get());
        dropWhenSilkTouch(ModBlocks.JADE.smallBud().get());
        add(ModBlocks.JADE.budding().get(), noDrop());

        dropSelf(ModBlocks.EUCLASE.block().get());
        add(ModBlocks.EUCLASE.cluster().get(), (p_252201_) -> {
            return createSilkTouchDispatchTable(p_252201_, LootItem.lootTableItem(Items.AMETHYST_SHARD).apply(SetItemCountFunction.setCount(ConstantValue.exactly(4.0F))).apply(ApplyBonusCount.addOreBonusCount(this.registries.lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE))).when(MatchTool.toolMatches(ItemPredicate.Builder.item().of(this.registries.lookupOrThrow(net.minecraft.core.registries.Registries.ITEM), ItemTags.CLUSTER_MAX_HARVESTABLES))).otherwise(applyExplosionDecay(p_252201_, LootItem.lootTableItem(Items.AMETHYST_SHARD).apply(SetItemCountFunction.setCount(ConstantValue.exactly(2.0F))))));
        });
        dropWhenSilkTouch(ModBlocks.EUCLASE.largeBud().get());
        dropWhenSilkTouch(ModBlocks.EUCLASE.mediumBud().get());
        dropWhenSilkTouch(ModBlocks.EUCLASE.smallBud().get());
        add(ModBlocks.EUCLASE.budding().get(), noDrop());

        dropSelf(ModBlocks.ALEXANDRITE.block().get());
        add(ModBlocks.ALEXANDRITE.cluster().get(), (p_252201_) -> {
            return createSilkTouchDispatchTable(p_252201_, LootItem.lootTableItem(Items.AMETHYST_SHARD).apply(SetItemCountFunction.setCount(ConstantValue.exactly(4.0F))).apply(ApplyBonusCount.addOreBonusCount(this.registries.lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE))).when(MatchTool.toolMatches(ItemPredicate.Builder.item().of(this.registries.lookupOrThrow(net.minecraft.core.registries.Registries.ITEM), ItemTags.CLUSTER_MAX_HARVESTABLES))).otherwise(applyExplosionDecay(p_252201_, LootItem.lootTableItem(Items.AMETHYST_SHARD).apply(SetItemCountFunction.setCount(ConstantValue.exactly(2.0F))))));
        });
        dropWhenSilkTouch(ModBlocks.ALEXANDRITE.largeBud().get());
        dropWhenSilkTouch(ModBlocks.ALEXANDRITE.mediumBud().get());
        dropWhenSilkTouch(ModBlocks.ALEXANDRITE.smallBud().get());
        add(ModBlocks.ALEXANDRITE.budding().get(), noDrop());

        dropSelf(ModBlocks.PHOSPHOPHYLITE.block().get());
        add(ModBlocks.PHOSPHOPHYLITE.cluster().get(), (p_252201_) -> {
            return createSilkTouchDispatchTable(p_252201_, LootItem.lootTableItem(Items.AMETHYST_SHARD).apply(SetItemCountFunction.setCount(ConstantValue.exactly(4.0F))).apply(ApplyBonusCount.addOreBonusCount(this.registries.lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE))).when(MatchTool.toolMatches(ItemPredicate.Builder.item().of(this.registries.lookupOrThrow(net.minecraft.core.registries.Registries.ITEM), ItemTags.CLUSTER_MAX_HARVESTABLES))).otherwise(applyExplosionDecay(p_252201_, LootItem.lootTableItem(Items.AMETHYST_SHARD).apply(SetItemCountFunction.setCount(ConstantValue.exactly(2.0F))))));
        });
        dropWhenSilkTouch(ModBlocks.PHOSPHOPHYLITE.largeBud().get());
        dropWhenSilkTouch(ModBlocks.PHOSPHOPHYLITE.mediumBud().get());
        dropWhenSilkTouch(ModBlocks.PHOSPHOPHYLITE.smallBud().get());
        add(ModBlocks.PHOSPHOPHYLITE.budding().get(), noDrop());



        add(ModBlocks.BUBBLE.get(), noDrop());
        add(ModBlocks.SOLIDIFIED_LAVA.get(), noDrop());
        add(ModBlocks.POTTERY_ON_WHEEL.get(), noDrop());
        dropSelf(ModBlocks.POTTERS_WHEEL.get());
        dropSelf(ModBlocks.SALT_BLOCK.get());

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

        LootItemCondition.Builder lootitemcondition$builder = LootItemBlockStatePropertyCondition.hasBlockStateProperties(ModBlocks.ASPARAGUS.get())
                .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(SeedCropBlock.AGE, 3));
        this.add(ModBlocks.ASPARAGUS.get(), this.createCropDrops(ModBlocks.ASPARAGUS.get(), ModItems.ASPARAGUS.get(), ModItems.ASPARAGUS_SEEDS.get(), lootitemcondition$builder));

        LootItemCondition.Builder lootitemcondition$builder1 = LootItemBlockStatePropertyCondition.hasBlockStateProperties(ModBlocks.CABBAGE.get())
                .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(SeedCropBlock.AGE, 3));
        this.add(ModBlocks.CABBAGE.get(), this.createCropDrops(ModBlocks.CABBAGE.get(), ModItems.CABBAGE_LEAF.get(), ModItems.CABBAGE_SEEDS.get(), lootitemcondition$builder1));

        LootItemCondition.Builder lootitemcondition$builder2 = LootItemBlockStatePropertyCondition.hasBlockStateProperties(ModBlocks.RICE_BLOCK.get())
                .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(SeedCropBlock.AGE, 3));
        this.add(ModBlocks.RICE_BLOCK.get(), this.createCropDrops(ModBlocks.RICE_BLOCK.get(), ModItems.ROW_RICE.get(), ModItems.RICE_SEEDS.get(), lootitemcondition$builder2));

        LootItemCondition.Builder lootitemcondition$builder3 = LootItemBlockStatePropertyCondition.hasBlockStateProperties(ModBlocks.MINT_BLOCK.get())
                .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(SeedCropBlock.AGE, 3));
        this.add(ModBlocks.MINT_BLOCK.get(), this.createCropDrops(ModBlocks.MINT_BLOCK.get(), ModItems.MINT.get(), ModItems.MINT_SEEDS.get(), lootitemcondition$builder3));

        LootItemCondition.Builder lootitemcondition$builder4 = LootItemBlockStatePropertyCondition.hasBlockStateProperties(ModBlocks.TOMATO_BLOCK.get())
                .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(SeedCropBlock.AGE, 3));
        this.add(ModBlocks.TOMATO_BLOCK.get(), this.createCropDrops(ModBlocks.TOMATO_BLOCK.get(), ModItems.TOMATO.get(), ModItems.TOMATO_SEEDS.get(), lootitemcondition$builder4));

        LootItemCondition.Builder lootitemcondition$builder5 = LootItemBlockStatePropertyCondition.hasBlockStateProperties(ModBlocks.CORN_BLOCK.get())
                .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(SeedCropBlock.AGE, 3));
        this.add(ModBlocks.CORN_BLOCK.get(), this.createCropDrops(ModBlocks.CORN_BLOCK.get(), ModItems.CORN.get(), ModItems.CORN_SEEDS.get(), lootitemcondition$builder5));

        LootItemCondition.Builder lootitemcondition$builder6 = LootItemBlockStatePropertyCondition.hasBlockStateProperties(ModBlocks.ONION_BLOCK.get())
                .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(SeedCropBlock.AGE, 3));
        this.add(ModBlocks.ONION_BLOCK.get(), this.createCropDrops(ModBlocks.ONION_BLOCK.get(), ModItems.ONION.get(), ModItems.ONION_SEEDS.get(), lootitemcondition$builder6));

        LootItemCondition.Builder lootitemcondition$builder7 = LootItemBlockStatePropertyCondition.hasBlockStateProperties(ModBlocks.GINGER_BLOCK.get())
                .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(SeedCropBlock.AGE, 3));
        this.add(ModBlocks.GINGER_BLOCK.get(), this.createCropDrops(ModBlocks.GINGER_BLOCK.get(), ModItems.GINGER.get(), ModItems.GINGER_SEEDS.get(), lootitemcondition$builder7));

        LootItemCondition.Builder lootitemcondition$builder8 = LootItemBlockStatePropertyCondition.hasBlockStateProperties(ModBlocks.GREEN_PEPPER_BLOCK.get())
                .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(SeedCropBlock.AGE, 3));
        this.add(ModBlocks.GREEN_PEPPER_BLOCK.get(), this.createCropDrops(ModBlocks.GREEN_PEPPER_BLOCK.get(), ModItems.GREEN_PEPPER.get(), ModItems.GREEN_PEPPER_SEEDS.get(), lootitemcondition$builder8));

        LootItemCondition.Builder lootitemcondition$builder9 = LootItemBlockStatePropertyCondition.hasBlockStateProperties(ModBlocks.PAPRIKA_BLOCK.get())
                .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(SeedCropBlock.AGE, 3));
        this.add(ModBlocks.PAPRIKA_BLOCK.get(), this.createCropDrops(ModBlocks.PAPRIKA_BLOCK.get(), ModItems.PAPRIKA.get(), ModItems.PAPRIKA_SEEDS.get(), lootitemcondition$builder9));

        LootItemCondition.Builder lootitemcondition$builder10 = LootItemBlockStatePropertyCondition.hasBlockStateProperties(ModBlocks.EGGPLANT_BLOCK.get())
                .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(SeedCropBlock.AGE, 3));
        this.add(ModBlocks.EGGPLANT_BLOCK.get(), this.createCropDrops(ModBlocks.EGGPLANT_BLOCK.get(), ModItems.EGGPLANT.get(), ModItems.EGGPLANT_SEEDS.get(), lootitemcondition$builder10));

        LootItemCondition.Builder lootitemcondition$builder11 = LootItemBlockStatePropertyCondition.hasBlockStateProperties(ModBlocks.WHITE_RADISH_BLOCK.get())
                .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(SeedCropBlock.AGE, 3));
        this.add(ModBlocks.WHITE_RADISH_BLOCK.get(), this.createCropDrops(ModBlocks.WHITE_RADISH_BLOCK.get(), ModItems.WHITE_RADISH.get(), ModItems.WHITE_RADISH_SEEDS.get(), lootitemcondition$builder11));

        LootItemCondition.Builder lootitemcondition$builder12 = LootItemBlockStatePropertyCondition.hasBlockStateProperties(ModBlocks.CHILI_PEPPER_BLOCK.get())
                .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(SeedCropBlock.AGE, 3));
        this.add(ModBlocks.CHILI_PEPPER_BLOCK.get(), this.createCropDrops(ModBlocks.CHILI_PEPPER_BLOCK.get(), ModItems.CHILI_PEPPER.get(), ModItems.CHILI_PEPPER_SEEDS.get(), lootitemcondition$builder12));

        LootItemCondition.Builder lootitemcondition$builder13 = LootItemBlockStatePropertyCondition.hasBlockStateProperties(ModBlocks.BASIL_BLOCK.get())
                .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(SeedCropBlock.AGE, 3));
        this.add(ModBlocks.BASIL_BLOCK.get(), this.createCropDrops(ModBlocks.BASIL_BLOCK.get(), ModItems.BASIL.get(), ModItems.BASIL_SEEDS.get(), lootitemcondition$builder13));

        LootItemCondition.Builder lootitemcondition$builder14 = LootItemBlockStatePropertyCondition.hasBlockStateProperties(ModBlocks.LOTUS_ROOT_BLOCK.get())
                .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(SeedCropBlock.AGE, 3));
        this.add(ModBlocks.LOTUS_ROOT_BLOCK.get(), this.createCropDrops(ModBlocks.LOTUS_ROOT_BLOCK.get(), ModItems.LOTUS_ROOT.get(), ModItems.LOTUS_ROOT_SEEDS.get(), lootitemcondition$builder14));

        LootItemCondition.Builder lootitemcondition$builder15 = LootItemBlockStatePropertyCondition.hasBlockStateProperties(ModBlocks.CROP_DIAMOND.get())
                .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(SeedCropBlock.AGE, 3));
        this.add(ModBlocks.CROP_DIAMOND.get(), this.createCropDrops(ModBlocks.CROP_DIAMOND.get(), Items.DIAMOND, Items.DIAMOND, lootitemcondition$builder15));

        LootItemCondition.Builder lootitemcondition$builder16 = LootItemBlockStatePropertyCondition.hasBlockStateProperties(ModBlocks.CROP_COAL.get())
                .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(SeedCropBlock.AGE, 3));
        this.add(ModBlocks.CROP_COAL.get(), this.createCropDrops(ModBlocks.CROP_COAL.get(), Items.COAL, Items.COAL, lootitemcondition$builder16));

        LootItemCondition.Builder lootitemcondition$builder17 = LootItemBlockStatePropertyCondition.hasBlockStateProperties(ModBlocks.CROP_REDSTONE.get())
                .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(SeedCropBlock.AGE, 3));
        this.add(ModBlocks.CROP_REDSTONE.get(), this.createCropDrops(ModBlocks.CROP_REDSTONE.get(), Items.REDSTONE, Items.REDSTONE, lootitemcondition$builder17));

        LootItemCondition.Builder lootitemcondition$builder18 = LootItemBlockStatePropertyCondition.hasBlockStateProperties(ModBlocks.CROP_LAPIS.get())
                .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(SeedCropBlock.AGE, 3));
        this.add(ModBlocks.CROP_LAPIS.get(), this.createCropDrops(ModBlocks.CROP_LAPIS.get(), Items.LAPIS_LAZULI, Items.LAPIS_LAZULI, lootitemcondition$builder18));

        LootItemCondition.Builder lootitemcondition$builder19 = LootItemBlockStatePropertyCondition.hasBlockStateProperties(ModBlocks.CROP_GOLD.get())
                .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(SeedCropBlock.AGE, 3));
        this.add(ModBlocks.CROP_GOLD.get(), this.createCropDrops(ModBlocks.CROP_GOLD.get(), Items.RAW_GOLD, Items.RAW_GOLD, lootitemcondition$builder19));

        LootItemCondition.Builder lootitemcondition$builder20 = LootItemBlockStatePropertyCondition.hasBlockStateProperties(ModBlocks.CROP_IRON.get())
                .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(SeedCropBlock.AGE, 3));
        this.add(ModBlocks.CROP_IRON.get(), this.createCropDrops(ModBlocks.CROP_IRON.get(),Items.RAW_IRON, Items.RAW_IRON, lootitemcondition$builder20));

        LootItemCondition.Builder lootitemcondition$builder21 = LootItemBlockStatePropertyCondition.hasBlockStateProperties(ModBlocks.CROP_COPPER.get())
                .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(SeedCropBlock.AGE, 3));
        this.add(ModBlocks.CROP_COPPER.get(), this.createCropDrops(ModBlocks.CROP_COPPER.get(), Items.RAW_COPPER, Items.RAW_COPPER, lootitemcondition$builder21));

        LootItemCondition.Builder lootitemcondition$builder22 = LootItemBlockStatePropertyCondition.hasBlockStateProperties(ModBlocks.CROP_EMERALD.get())
                .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(SeedCropBlock.AGE, 3));
        this.add(ModBlocks.CROP_EMERALD.get(), this.createCropDrops(ModBlocks.CROP_EMERALD.get(), Items.EMERALD, Items.EMERALD, lootitemcondition$builder22));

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

        dropSelf(ModBlocks.CABERNET_SAUVIGNON.log().get());
        dropSelf(ModBlocks.CABERNET_SAUVIGNON.wood().get());
        dropSelf(ModBlocks.CABERNET_SAUVIGNON.planks().get());
        dropSelf(ModBlocks.CABERNET_SAUVIGNON.strippedLog().get());
        dropSelf(ModBlocks.CABERNET_SAUVIGNON.strippedWood().get());
        dropSelf(ModBlocks.CABERNET_SAUVIGNON.sapling().get());

        add(ModBlocks.CABERNET_SAUVIGNON.leaves().get(), (block) ->
                createLeavesDrops(block, ModBlocks.CABERNET_SAUVIGNON.sapling().get(), NORMAL_LEAVES_SAPLING_CHANCES));

        LootItemCondition.Builder lootitemcondition$builder100 = LootItemBlockStatePropertyCondition.hasBlockStateProperties(ModBlocks.GRAPE_BLOCK.get())
                .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(HangingFruitBlock.AGE, 4));
        this.add(ModBlocks.GRAPE_BLOCK.get(), this.applyExplosionDecay(ModBlocks.GRAPE_BLOCK.get(), LootTable.lootTable()
                .withPool(LootPool.lootPool().when(lootitemcondition$builder100).add(LootItem.lootTableItem(ModItems.GRAPE.get())))));

        dropSelf(ModBlocks.MAPLE.log().get());
        dropSelf(ModBlocks.MAPLE.wood().get());
        dropSelf(ModBlocks.MAPLE.planks().get());
        dropSelf(ModBlocks.MAPLE.strippedLog().get());
        dropSelf(ModBlocks.MAPLE.strippedWood().get());
        dropSelf(ModBlocks.MAPLE.sapling().get());

        add(ModBlocks.MAPLE.leaves().get(), (block) ->
                createLeavesDrops(block, ModBlocks.MAPLE.sapling().get(), NORMAL_LEAVES_SAPLING_CHANCES));

        dropSelf(ModBlocks.CINNAMON.log().get());
        dropSelf(ModBlocks.CINNAMON.wood().get());
        dropSelf(ModBlocks.CINNAMON.planks().get());
        dropSelf(ModBlocks.CINNAMON.strippedLog().get());
        dropSelf(ModBlocks.CINNAMON.strippedWood().get());
        dropSelf(ModBlocks.CINNAMON.sapling().get());

        add(ModBlocks.CINNAMON.leaves().get(), (block) ->
                createLeavesDrops(block, ModBlocks.CINNAMON.sapling().get(), NORMAL_LEAVES_SAPLING_CHANCES));

        dropSelf(ModBlocks.COLA.log().get());
        dropSelf(ModBlocks.COLA.wood().get());
        dropSelf(ModBlocks.COLA.planks().get());
        dropSelf(ModBlocks.COLA.strippedLog().get());
        dropSelf(ModBlocks.COLA.strippedWood().get());
        dropSelf(ModBlocks.COLA.sapling().get());

        add(ModBlocks.COLA.leaves().get(), (block) ->
                createLeavesDrops(block, ModBlocks.COLA.sapling().get(), NORMAL_LEAVES_SAPLING_CHANCES));

        add(ModBlocks.COLA_FRUIT.get(), (p_250228_) -> {
            return LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1.0F)).add(this.applyExplosionDecay(p_250228_, LootItem.lootTableItem(ModItems.COLA.get()).apply(SetItemCountFunction.setCount(ConstantValue.exactly(3.0F)).when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(p_250228_).setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(WallFruitBlock.AGE, 2)))))));
        });

        dropSelf(ModBlocks.LEMON.log().get());
        dropSelf(ModBlocks.LEMON.wood().get());
        dropSelf(ModBlocks.LEMON.planks().get());
        dropSelf(ModBlocks.LEMON.strippedLog().get());
        dropSelf(ModBlocks.LEMON.strippedWood().get());
        dropSelf(ModBlocks.LEMON.sapling().get());

        add(ModBlocks.LEMON.leaves().get(), (block) ->
                createLeavesDrops(block, ModBlocks.LEMON.sapling().get(), NORMAL_LEAVES_SAPLING_CHANCES));

        LootItemCondition.Builder lootitemcondition$builder101 = LootItemBlockStatePropertyCondition.hasBlockStateProperties(ModBlocks.LEMON_BLOCK.get())
                .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(HangingFruitBlock.AGE, 4));
        this.add(ModBlocks.LEMON_BLOCK.get(), this.applyExplosionDecay(ModBlocks.LEMON_BLOCK.get(), LootTable.lootTable()
                .withPool(LootPool.lootPool().when(lootitemcondition$builder101).add(LootItem.lootTableItem(ModItems.LEMON.get())))));

        dropSelf(ModBlocks.PLUM.log().get());
        dropSelf(ModBlocks.PLUM.wood().get());
        dropSelf(ModBlocks.PLUM.planks().get());
        dropSelf(ModBlocks.PLUM.strippedLog().get());
        dropSelf(ModBlocks.PLUM.strippedWood().get());
        dropSelf(ModBlocks.PLUM.sapling().get());

        add(ModBlocks.PLUM.leaves().get(), (block) ->
                createLeavesDrops(block, ModBlocks.PLUM.sapling().get(), NORMAL_LEAVES_SAPLING_CHANCES));

        LootItemCondition.Builder lootitemcondition$builder102 = LootItemBlockStatePropertyCondition.hasBlockStateProperties(ModBlocks.PLUM_BLOCK.get())
                .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(HangingFruitBlock.AGE, 4));
        this.add(ModBlocks.PLUM_BLOCK.get(), this.applyExplosionDecay(ModBlocks.PLUM_BLOCK.get(), LootTable.lootTable()
                .withPool(LootPool.lootPool().when(lootitemcondition$builder102).add(LootItem.lootTableItem(ModItems.PLUM.get())))));

        dropSelf(ModBlocks.CHERRY.log().get());
        dropSelf(ModBlocks.CHERRY.wood().get());
        dropSelf(ModBlocks.CHERRY.planks().get());
        dropSelf(ModBlocks.CHERRY.strippedLog().get());
        dropSelf(ModBlocks.CHERRY.strippedWood().get());
        dropSelf(ModBlocks.CHERRY.sapling().get());

        add(ModBlocks.CHERRY.leaves().get(), (block) ->
                createLeavesDrops(block, ModBlocks.CHERRY.sapling().get(), NORMAL_LEAVES_SAPLING_CHANCES));

        LootItemCondition.Builder lootitemcondition$builder103 = LootItemBlockStatePropertyCondition.hasBlockStateProperties(ModBlocks.CHERRY_BLOCK.get())
                .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(HangingFruitBlock.AGE, 4));
        this.add(ModBlocks.CHERRY_BLOCK.get(), this.applyExplosionDecay(ModBlocks.CHERRY_BLOCK.get(), LootTable.lootTable()
                .withPool(LootPool.lootPool().when(lootitemcondition$builder103).add(LootItem.lootTableItem(ModItems.CHERRY.get())))));

        dropSelf(ModBlocks.BANANA.log().get());
        dropSelf(ModBlocks.BANANA.wood().get());
        dropSelf(ModBlocks.BANANA.planks().get());
        dropSelf(ModBlocks.BANANA.strippedLog().get());
        dropSelf(ModBlocks.BANANA.strippedWood().get());
        dropSelf(ModBlocks.BANANA.sapling().get());

        add(ModBlocks.BANANA.leaves().get(), (block) ->
                createLeavesDrops(block, ModBlocks.BANANA.sapling().get(), NORMAL_LEAVES_SAPLING_CHANCES));

        LootItemCondition.Builder lootitemcondition$builder104 = LootItemBlockStatePropertyCondition.hasBlockStateProperties(ModBlocks.BANANA_BLOCK.get())
                .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(HangingFruitBlock.AGE, 4));
        this.add(ModBlocks.BANANA_BLOCK.get(), this.applyExplosionDecay(ModBlocks.BANANA_BLOCK.get(), LootTable.lootTable()
                .withPool(LootPool.lootPool().when(lootitemcondition$builder104).add(LootItem.lootTableItem(ModItems.BANANA.get())))));

        dropSelf(ModBlocks.COCONUT.log().get());
        dropSelf(ModBlocks.COCONUT.wood().get());
        dropSelf(ModBlocks.COCONUT.planks().get());
        dropSelf(ModBlocks.COCONUT.strippedLog().get());
        dropSelf(ModBlocks.COCONUT.strippedWood().get());
        dropSelf(ModBlocks.COCONUT.sapling().get());

        add(ModBlocks.COCONUT.leaves().get(), (block) ->
                createLeavesDrops(block, ModBlocks.COCONUT.sapling().get(), NORMAL_LEAVES_SAPLING_CHANCES));

        LootItemCondition.Builder lootitemcondition$builder105 = LootItemBlockStatePropertyCondition.hasBlockStateProperties(ModBlocks.COCONUT_BLOCK.get())
                .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(HangingFruitBlock.AGE, 4));
        this.add(ModBlocks.COCONUT_BLOCK.get(), this.applyExplosionDecay(ModBlocks.COCONUT_BLOCK.get(), LootTable.lootTable()
                .withPool(LootPool.lootPool().when(lootitemcondition$builder105).add(LootItem.lootTableItem(ModItems.COCONUT.get())))));

        dropSelf(ModBlocks.PEACH.log().get());
        dropSelf(ModBlocks.PEACH.wood().get());
        dropSelf(ModBlocks.PEACH.planks().get());
        dropSelf(ModBlocks.PEACH.strippedLog().get());
        dropSelf(ModBlocks.PEACH.strippedWood().get());
        dropSelf(ModBlocks.PEACH.sapling().get());

        add(ModBlocks.PEACH.leaves().get(), (block) ->
                createLeavesDrops(block, ModBlocks.PEACH.sapling().get(), NORMAL_LEAVES_SAPLING_CHANCES));

        LootItemCondition.Builder lootitemcondition$builder106 = LootItemBlockStatePropertyCondition.hasBlockStateProperties(ModBlocks.PEACH_BLOCK.get())
                .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(HangingFruitBlock.AGE, 4));
        this.add(ModBlocks.PEACH_BLOCK.get(), this.applyExplosionDecay(ModBlocks.PEACH_BLOCK.get(), LootTable.lootTable()
                .withPool(LootPool.lootPool().when(lootitemcondition$builder106).add(LootItem.lootTableItem(ModItems.PEACH.get())))));

        dropSelf(ModBlocks.ALMOND.log().get());
        dropSelf(ModBlocks.ALMOND.wood().get());
        dropSelf(ModBlocks.ALMOND.planks().get());
        dropSelf(ModBlocks.ALMOND.strippedLog().get());
        dropSelf(ModBlocks.ALMOND.strippedWood().get());
        dropSelf(ModBlocks.ALMOND.sapling().get());

        add(ModBlocks.ALMOND.leaves().get(), (block) ->
                createLeavesDrops(block, ModBlocks.ALMOND.sapling().get(), NORMAL_LEAVES_SAPLING_CHANCES));

        add(ModBlocks.ALMOND_FRUIT.get(), (p_250228_) -> {
            return LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1.0F)).add(this.applyExplosionDecay(p_250228_, LootItem.lootTableItem(ModItems.ALMOND.get()).apply(SetItemCountFunction.setCount(ConstantValue.exactly(3.0F)).when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(p_250228_).setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(WallFruitBlock.AGE, 2)))))));
        });

        dropSelf(ModBlocks.DURIAN.log().get());
        dropSelf(ModBlocks.DURIAN.wood().get());
        dropSelf(ModBlocks.DURIAN.planks().get());
        dropSelf(ModBlocks.DURIAN.strippedLog().get());
        dropSelf(ModBlocks.DURIAN.strippedWood().get());
        dropSelf(ModBlocks.DURIAN.sapling().get());

        add(ModBlocks.DURIAN.leaves().get(), (block) ->
                createLeavesDrops(block, ModBlocks.DURIAN.sapling().get(), NORMAL_LEAVES_SAPLING_CHANCES));

        add(ModBlocks.DURIAN_FRUIT.get(), (p_250228_) -> {
            return LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1.0F)).add(this.applyExplosionDecay(p_250228_, LootItem.lootTableItem(ModItems.DURIAN.get()).apply(SetItemCountFunction.setCount(ConstantValue.exactly(3.0F)).when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(p_250228_).setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(WallFruitBlock.AGE, 2)))))));
        });

        dropSelf(ModBlocks.COFFEE.log().get());
        dropSelf(ModBlocks.COFFEE.wood().get());
        dropSelf(ModBlocks.COFFEE.planks().get());
        dropSelf(ModBlocks.COFFEE.strippedLog().get());
        dropSelf(ModBlocks.COFFEE.strippedWood().get());
        dropSelf(ModBlocks.COFFEE.sapling().get());

        add(ModBlocks.COFFEE.leaves().get(), (block) ->
                createLeavesDrops(block, ModBlocks.COFFEE.sapling().get(), NORMAL_LEAVES_SAPLING_CHANCES));

        add(ModBlocks.COFFEE_FRUIT.get(), (p_250228_) -> {
            return LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1.0F)).add(this.applyExplosionDecay(p_250228_, LootItem.lootTableItem(ModItems.ROW_COFFEE_BEANS.get()).apply(SetItemCountFunction.setCount(ConstantValue.exactly(3.0F)).when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(p_250228_).setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(WallFruitBlock.AGE, 2)))))));
        });

        dropSelf(ModBlocks.KIWI.log().get());
        dropSelf(ModBlocks.KIWI.wood().get());
        dropSelf(ModBlocks.KIWI.planks().get());
        dropSelf(ModBlocks.KIWI.strippedLog().get());
        dropSelf(ModBlocks.KIWI.strippedWood().get());
        dropSelf(ModBlocks.KIWI.sapling().get());

        add(ModBlocks.KIWI.leaves().get(), (block) ->
                createLeavesDrops(block, ModBlocks.KIWI.sapling().get(), NORMAL_LEAVES_SAPLING_CHANCES));

        LootItemCondition.Builder lootitemcondition$builder107 = LootItemBlockStatePropertyCondition.hasBlockStateProperties(ModBlocks.KIWI_BLOCK.get())
                .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(HangingFruitBlock.AGE, 4));
        this.add(ModBlocks.KIWI_BLOCK.get(), this.applyExplosionDecay(ModBlocks.KIWI_BLOCK.get(), LootTable.lootTable()
                .withPool(LootPool.lootPool().when(lootitemcondition$builder107).add(LootItem.lootTableItem(ModItems.KIWI.get())))));

        dropSelf(ModBlocks.TEA_BUSH.get());
        dropSelf(ModBlocks.OLIVE_BUSH.get());
        dropSelf(ModBlocks.BLUE_BERRY_BUSH.get());
        dropSelf(ModBlocks.HOP_BUSH.get());
        dropSelf(ModBlocks.PEPPER_BUSH.get());

        dropSelf(ModBlocks.CABERNET_SAUVIGNON.stairs().get());
        dropSelf(ModBlocks.CABERNET_SAUVIGNON.slab().get());
        dropSelf(ModBlocks.CABERNET_SAUVIGNON.fence().get());
        dropSelf(ModBlocks.CABERNET_SAUVIGNON.fenceGate().get());
        //dropSelf(ModBlocks.CABERNET_SAUVIGNON_BUTTON.get());
        dropSelf(ModBlocks.CABERNET_SAUVIGNON.pressurePlate().get());
        dropSelf(ModBlocks.CABERNET_SAUVIGNON.door().get());
        dropSelf(ModBlocks.CABERNET_SAUVIGNON.trapdoor().get());

        dropSelf(ModBlocks.MAPLE.stairs().get());
        dropSelf(ModBlocks.MAPLE.slab().get());
        dropSelf(ModBlocks.MAPLE.fence().get());
        dropSelf(ModBlocks.MAPLE.fenceGate().get());
        //dropSelf(ModBlocks.MAPLE_BUTTON.get());
        dropSelf(ModBlocks.MAPLE.pressurePlate().get());
        dropSelf(ModBlocks.MAPLE.door().get());
        dropSelf(ModBlocks.MAPLE.trapdoor().get());

        dropSelf(ModBlocks.CINNAMON.stairs().get());
        dropSelf(ModBlocks.CINNAMON.slab().get());
        dropSelf(ModBlocks.CINNAMON.fence().get());
        dropSelf(ModBlocks.CINNAMON.fenceGate().get());
        //dropSelf(ModBlocks.CINNAMON_BUTTON.get());
        dropSelf(ModBlocks.CINNAMON.pressurePlate().get());
        dropSelf(ModBlocks.CINNAMON.door().get());
        dropSelf(ModBlocks.CINNAMON.trapdoor().get());

        dropSelf(ModBlocks.COLA.stairs().get());
        dropSelf(ModBlocks.COLA.slab().get());
        dropSelf(ModBlocks.COLA.fence().get());
        dropSelf(ModBlocks.COLA.fenceGate().get());
        //dropSelf(ModBlocks.COLA_BUTTON.get());
        dropSelf(ModBlocks.COLA.pressurePlate().get());
        dropSelf(ModBlocks.COLA.door().get());
        dropSelf(ModBlocks.COLA.trapdoor().get());

        dropSelf(ModBlocks.LEMON.stairs().get());
        dropSelf(ModBlocks.LEMON.slab().get());
        dropSelf(ModBlocks.LEMON.fence().get());
        dropSelf(ModBlocks.LEMON.fenceGate().get());
        //dropSelf(ModBlocks.LEMON_BUTTON.get());
        dropSelf(ModBlocks.LEMON.pressurePlate().get());
        dropSelf(ModBlocks.LEMON.door().get());
        dropSelf(ModBlocks.LEMON.trapdoor().get());

        dropSelf(ModBlocks.PLUM.stairs().get());
        dropSelf(ModBlocks.PLUM.slab().get());
        dropSelf(ModBlocks.PLUM.fence().get());
        dropSelf(ModBlocks.PLUM.fenceGate().get());
        //dropSelf(ModBlocks.PLUM_BUTTON.get());
        dropSelf(ModBlocks.PLUM.pressurePlate().get());
        dropSelf(ModBlocks.PLUM.door().get());
        dropSelf(ModBlocks.PLUM.trapdoor().get());

        dropSelf(ModBlocks.CHERRY.stairs().get());
        dropSelf(ModBlocks.CHERRY.slab().get());
        dropSelf(ModBlocks.CHERRY.fence().get());
        dropSelf(ModBlocks.CHERRY.fenceGate().get());
        //dropSelf(ModBlocks.CHERRY_BUTTON.get());
        dropSelf(ModBlocks.CHERRY.pressurePlate().get());
        dropSelf(ModBlocks.CHERRY.door().get());
        dropSelf(ModBlocks.CHERRY.trapdoor().get());

        dropSelf(ModBlocks.BANANA.stairs().get());
        dropSelf(ModBlocks.BANANA.slab().get());
        dropSelf(ModBlocks.BANANA.fence().get());
        dropSelf(ModBlocks.BANANA.fenceGate().get());
        //dropSelf(ModBlocks.BANANA_BUTTON.get());
        dropSelf(ModBlocks.BANANA.pressurePlate().get());
        dropSelf(ModBlocks.BANANA.door().get());
        dropSelf(ModBlocks.BANANA.trapdoor().get());

        dropSelf(ModBlocks.COCONUT.stairs().get());
        dropSelf(ModBlocks.COCONUT.slab().get());
        dropSelf(ModBlocks.COCONUT.fence().get());
        dropSelf(ModBlocks.COCONUT.fenceGate().get());
        //dropSelf(ModBlocks.COCONUT_BUTTON.get());
        dropSelf(ModBlocks.COCONUT.pressurePlate().get());
        dropSelf(ModBlocks.COCONUT.door().get());
        dropSelf(ModBlocks.COCONUT.trapdoor().get());

        dropSelf(ModBlocks.PEACH.stairs().get());
        dropSelf(ModBlocks.PEACH.slab().get());
        dropSelf(ModBlocks.PEACH.fence().get());
        dropSelf(ModBlocks.PEACH.fenceGate().get());
        //dropSelf(ModBlocks.PEACH_BUTTON.get());
        dropSelf(ModBlocks.PEACH.pressurePlate().get());
        dropSelf(ModBlocks.PEACH.door().get());
        dropSelf(ModBlocks.PEACH.trapdoor().get());

        dropSelf(ModBlocks.ALMOND.stairs().get());
        dropSelf(ModBlocks.ALMOND.slab().get());
        dropSelf(ModBlocks.ALMOND.fence().get());
        dropSelf(ModBlocks.ALMOND.fenceGate().get());
        //dropSelf(ModBlocks.ALMOND_BUTTON.get());
        dropSelf(ModBlocks.ALMOND.pressurePlate().get());
        dropSelf(ModBlocks.ALMOND.door().get());
        dropSelf(ModBlocks.ALMOND.trapdoor().get());

        dropSelf(ModBlocks.DURIAN.stairs().get());
        dropSelf(ModBlocks.DURIAN.slab().get());
        dropSelf(ModBlocks.DURIAN.fence().get());
        dropSelf(ModBlocks.DURIAN.fenceGate().get());
        //dropSelf(ModBlocks.DURIAN_BUTTON.get());
        dropSelf(ModBlocks.DURIAN.pressurePlate().get());
        dropSelf(ModBlocks.DURIAN.door().get());
        dropSelf(ModBlocks.DURIAN.trapdoor().get());

        dropSelf(ModBlocks.COFFEE.stairs().get());
        dropSelf(ModBlocks.COFFEE.slab().get());
        dropSelf(ModBlocks.COFFEE.fence().get());
        dropSelf(ModBlocks.COFFEE.fenceGate().get());
        //dropSelf(ModBlocks.DURIAN_BUTTON.get());
        dropSelf(ModBlocks.COFFEE.pressurePlate().get());
        dropSelf(ModBlocks.COFFEE.door().get());
        dropSelf(ModBlocks.COFFEE.trapdoor().get());
        dropSelf(ModBlocks.RAW_COFFEE_BLOCK.get());
        dropSelf(ModBlocks.MUSK_COFFEE_BLOCK.get());
        dropSelf(ModBlocks.COFFEE_BLOCK.get());

        dropSelf(ModBlocks.KIWI.stairs().get());
        dropSelf(ModBlocks.KIWI.slab().get());
        dropSelf(ModBlocks.KIWI.fence().get());
        dropSelf(ModBlocks.KIWI.fenceGate().get());
        //dropSelf(ModBlocks.CABERNET_SAUVIGNON_BUTTON.get());
        dropSelf(ModBlocks.KIWI.pressurePlate().get());
        dropSelf(ModBlocks.KIWI.door().get());
        dropSelf(ModBlocks.KIWI.trapdoor().get());

        dropSelf(ModBlocks.QUEEN_OF_NIGHT.get());
        dropSelf(ModBlocks.CAMOMILE.get());
        dropSelf(ModBlocks.ROSE.get());
        dropSelf(ModBlocks.THYME.get());
        dropSelf(ModBlocks.OREGANO.get());
        //dropSelf(ModBlocks.CREATE_TNT.get());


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
