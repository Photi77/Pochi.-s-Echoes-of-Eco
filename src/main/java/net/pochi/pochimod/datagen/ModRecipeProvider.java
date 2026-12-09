package net.pochi.pochimod.datagen;
import net.minecraft.core.registries.MultiRegistryBootstrap;
import net.minecraft.world.item.DyeColor;


import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.*;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CampfireCookingRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.pochi.pochimod.PochiMod;
import net.pochi.pochimod.block.ModBlocks;
import net.pochi.pochimod.block.WoodSet;
import net.pochi.pochimod.item.ArmorSet;
import net.pochi.pochimod.item.ModItems;
import net.pochi.pochimod.item.ToolSet;

import java.util.List;
import java.util.Set;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Recipe;

public class ModRecipeProvider extends RecipeProvider {
    // 26.3 からレシピと進捗はデータパックレジストリ。RecipeProvider は両方の BootstrapContext を受け取る
    public ModRecipeProvider(BootstrapContext<Recipe<?>> recipeOutput, BootstrapContext<Advancement> advancementOutput) {
        super(recipeOutput, advancementOutput, PochiMod.MOD_ID);
    }

    @Override
    protected void buildRecipes() {
        RecipeOutput consumer = this.output;

        WoodSet.all().forEach(this::woodRecipes);
        ToolSet.all().forEach(this::toolRecipes);
        ArmorSet.all().forEach(this::armorRecipes);

        //食事
        simpleCookingRecipe("campfire_cooking", CampfireCookingRecipe::new, 600, ModItems.CORN.get(), ModItems.BAKED_CORN.get(), 0.35F);
        simpleCookingRecipe("campfire_cooking", CampfireCookingRecipe::new, 600, ModItems.EGGPLANT.get(), ModItems.FRIED_EGGPLANT.get(), 0.35F);
        simpleCookingRecipe("campfire_cooking", CampfireCookingRecipe::new, 600, ModItems.ALMOND.get(), ModItems.FRIED_ALMOND.get(), 0.35F);
        simpleCookingRecipe("campfire_cooking", CampfireCookingRecipe::new, 600, ModItems.LOTUS_ROOT.get(), ModItems.FRIED_LOTUS_ROOT.get(), 0.35F);
        simpleCookingRecipe("campfire_cooking", CampfireCookingRecipe::new, 600, ModItems.ROW_COFFEE_BEANS.get(), ModItems.COFFEE_BEANS.get(), 0.35F);

        ShapelessRecipeBuilder.shapeless(this.items, RecipeCategory.MISC, ModItems.ASPARAGUS_BACON.get(),3)
                .requires(Items.COOKED_PORKCHOP,3)
                .requires(ModItems.ASPARAGUS.get(),3)
                .unlockedBy("has_asparagus", has(ModItems.ASPARAGUS.get()))
                .save(consumer);

        ShapelessRecipeBuilder.shapeless(this.items, RecipeCategory.MISC, ModItems.GINGER_PORK.get(),3)
                .requires(Items.COOKED_PORKCHOP,3)
                .requires(ModItems.GINGER.get(),1)
                .unlockedBy("has_asparagus", has(ModItems.ASPARAGUS.get()))
                .save(consumer);

        ShapelessRecipeBuilder.shapeless(this.items, RecipeCategory.MISC, ModItems.CHINJAOLOSE.get(),5)
                .requires(Items.COOKED_BEEF,1)
                .requires(Items.BAMBOO,2)
                .requires(ModItems.GREEN_PEPPER.get(),2)
                .unlockedBy("has_asparagus", has(ModItems.ASPARAGUS.get()))
                .save(consumer);

        ShapelessRecipeBuilder.shapeless(this.items, RecipeCategory.MISC, ModItems.PIZZA_BRED.get(),3)
                .requires(Items.BREAD,1)
                .requires(ModItems.TOMATO.get(),1)
                .requires(ModItems.GREEN_PEPPER.get(),1)
                .unlockedBy("has_asparagus", has(ModItems.ASPARAGUS.get()))
                .save(consumer);

        ShapelessRecipeBuilder.shapeless(this.items, RecipeCategory.MISC, ModItems.BOILED_FISH.get(),3)
                .requires(Items.COOKED_COD,1)
                .requires(ModItems.GINGER.get(),1)
                .unlockedBy("has_asparagus", has(ModItems.ASPARAGUS.get()))
                .save(consumer);

        ShapelessRecipeBuilder.shapeless(this.items, RecipeCategory.MISC, ModItems.HAMBURGER.get(),5)
                .requires(Items.BREAD,2)
                .requires(ModItems.GREEN_PEPPER.get(),1)
                .requires(ModItems.TOMATO.get(),1)
                .requires(ModItems.CABBAGE_LEAF.get(),1)
                .requires(Items.COOKED_BEEF,1)
                .unlockedBy("has_asparagus", has(ModItems.ASPARAGUS.get()))
                .save(consumer);

        ShapelessRecipeBuilder.shapeless(this.items, RecipeCategory.MISC, ModItems.PEPERONCINO.get(),3)
                .requires(Items.WHEAT,3)
                .requires(ModItems.CHILI_PEPPER.get(),1)
                .requires(ModItems.ONION.get(),1)
                .unlockedBy("has_asparagus", has(ModItems.ASPARAGUS.get()))
                .save(consumer);

        ShapelessRecipeBuilder.shapeless(this.items, RecipeCategory.MISC, ModItems.MABO_NASU.get(),3)
                .requires(ModItems.EGGPLANT.get(),3)
                .requires(Items.COOKED_PORKCHOP,1)
                .requires(ModItems.CHILI_PEPPER.get(),1)
                .unlockedBy("has_asparagus", has(ModItems.ASPARAGUS.get()))
                .save(consumer);

        ShapelessRecipeBuilder.shapeless(this.items, RecipeCategory.MISC, ModItems.RADISH_MINCED_MEAT.get(),3)
                .requires(Items.COOKED_PORKCHOP,1)
                .requires(ModItems.FRIED_LOTUS_ROOT.get(),3)
                .unlockedBy("has_asparagus", has(ModItems.ASPARAGUS.get()))
                .save(consumer);

        ShapelessRecipeBuilder.shapeless(this.items, RecipeCategory.MISC, ModItems.CHICKEN_EGG.get(),3)
                .requires(Items.COOKED_CHICKEN,1)
                .requires(Items.EGG,1)
                .requires(ModItems.RICE.get(),1)
                .requires(ModItems.ONION.get(),1)
                .unlockedBy("has_asparagus", has(ModItems.ASPARAGUS.get()))
                .save(consumer);

        ShapelessRecipeBuilder.shapeless(this.items, RecipeCategory.MISC, ModItems.GENOVESE.get(),3)
                .requires(Items.WHEAT,3)
                .requires(ModItems.BASIL.get(),1)
                .unlockedBy("has_asparagus", has(ModItems.ASPARAGUS.get()))
                .save(consumer);

        ShapelessRecipeBuilder.shapeless(this.items, RecipeCategory.MISC, ModItems.GREEN_CARRY.get(),5)
                .requires(Items.COOKED_CHICKEN,1)
                .requires(ModItems.BASIL.get(),1)
                .requires(ModItems.CINNAMON.get(),1)
                .requires(ModItems.TOMATO.get(),1)
                .requires(ModItems.ONION.get(),1)
                .requires(ModItems.RICE.get(),1)
                .unlockedBy("has_asparagus", has(ModItems.ASPARAGUS.get()))
                .save(consumer);

        ShapelessRecipeBuilder.shapeless(this.items, RecipeCategory.MISC, ModItems.GREEN_PEPPER_MINCED_MEAT.get(),3)
                .requires(Items.COOKED_BEEF,1)
                .requires(ModItems.GREEN_PEPPER.get(),3)
                .unlockedBy("has_asparagus", has(ModItems.ASPARAGUS.get()))
                .save(consumer);

        ShapelessRecipeBuilder.shapeless(this.items, RecipeCategory.MISC, ModItems.PEPE_CABBAGE.get(),6)
                .requires(ModItems.CHILI_PEPPER.get(),1)
                .requires(ModItems.CABBAGE_LEAF.get(),3)
                .unlockedBy("has_asparagus", has(ModItems.ASPARAGUS.get()))
                .save(consumer);

        ShapelessRecipeBuilder.shapeless(this.items, RecipeCategory.MISC, ModItems.LOTUS_ROOT_MINCED_MEAT.get(),3)
                .requires(Items.COOKED_PORKCHOP,1)
                .requires(ModItems.FRIED_LOTUS_ROOT.get(),3)
                .unlockedBy("has_asparagus", has(ModItems.ASPARAGUS.get()))
                .save(consumer);

        ShapelessRecipeBuilder.shapeless(this.items, RecipeCategory.MISC, ModItems.GAPRAO.get(),5)
                .requires(ModItems.RICE.get(),1)
                .requires(Items.COOKED_BEEF,1)
                .requires(ModItems.TOMATO.get(),1)
                .requires(ModItems.PAPRIKA.get(),1)
                .requires(ModItems.ONION.get(),1)
                .unlockedBy("has_asparagus", has(ModItems.ASPARAGUS.get()))
                .save(consumer);

        ShapelessRecipeBuilder.shapeless(this.items, RecipeCategory.MISC, ModItems.TACOS.get(),5)
                .requires(Items.BREAD,1)
                .requires(Items.COOKED_BEEF,1)
                .requires(ModItems.TOMATO.get(),1)
                .requires(ModItems.PAPRIKA.get(),1)
                .requires(ModItems.CHILI_PEPPER.get(),1)
                .unlockedBy("has_asparagus", has(ModItems.ASPARAGUS.get()))
                .save(consumer);

        //鉱石かまど
        oreSmelting(List.of(ModItems.ROW_CHROMITE.get()), RecipeCategory.MISC, CookingBookCategory.MISC,
                ModItems.CHROMITE_INGOT.get(), 0.7f, 200, "chromite");

        oreSmelting(List.of(ModItems.ROW_ALUNITE.get()), RecipeCategory.MISC, CookingBookCategory.MISC,
                ModItems.BAKED_ALUM.get(), 0.7f, 200, "alunite");

        oreSmelting(List.of(ModItems.ROW_BAUXITE.get()), RecipeCategory.MISC, CookingBookCategory.MISC,
                ModItems.ALUMINIUM_INGOT.get(), 0.7f, 200, "bauxite");

        oreSmelting(List.of(ModItems.ROW_TITANIUM.get()), RecipeCategory.MISC, CookingBookCategory.MISC,
                ModItems.TITANIUM_INGOT.get(), 0.7f, 200, "titanium");

        oreSmelting(List.of(ModItems.ROW_MAGUNESIUM.get()), RecipeCategory.MISC, CookingBookCategory.MISC,
                ModItems.MAGUNESIUM_INGOT.get(), 0.7f, 200, "magunesium");

        oreSmelting(List.of(ModItems.ROW_VANADIUM.get()), RecipeCategory.MISC, CookingBookCategory.MISC,
                ModItems.VANADIUM_INGOT.get(), 0.7f, 200, "vanadium");

        //鉱石ブロック
        ShapelessRecipeBuilder.shapeless(this.items, RecipeCategory.MISC, ModItems.CHROMITE_INGOT.get(),9)
                 .requires(ModBlocks.CHROMITE_BLOCK.get())
                 .unlockedBy("has_chromite_block", has(ModBlocks.CHROMITE_BLOCK.get()))
                 .save(consumer);

        ShapelessRecipeBuilder.shapeless(this.items, RecipeCategory.MISC, ModItems.STAINLESS.get(),9)
                .requires(ModBlocks.STAINLESS_BLOCK.get())
                .unlockedBy("has_stainless", has(ModBlocks.STAINLESS_BLOCK.get()))
                .save(consumer);

        ShapelessRecipeBuilder.shapeless(this.items, RecipeCategory.MISC, ModItems.ROW_FLUORITE.get(),9)
                .requires(ModBlocks.FLUORITE_BLOCK.get())
                .unlockedBy("has_fluorite", has(ModBlocks.FLUORITE_BLOCK.get()))
                .save(consumer);

        ShapelessRecipeBuilder.shapeless(this.items, RecipeCategory.MISC, ModItems.ROW_ALUNITE.get(),9)
                .requires(ModBlocks.ALUNITE_BLOCK.get())
                .unlockedBy("has_alunite", has(ModBlocks.ALUNITE_BLOCK.get()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.CHROMITE_BLOCK.get())
                 .define('B', ModItems.CHROMITE_INGOT.get())
                 .pattern("BBB")
                 .pattern("BBB")
                 .pattern("BBB")
                 .unlockedBy("has_chromite_ingot", has(ModItems.CHROMITE_INGOT.get()))
                 .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.STAINLESS_BLOCK.get())
                .define('B', ModItems.STAINLESS.get())
                .pattern("BBB")
                .pattern("BBB")
                .pattern("BBB")
                .unlockedBy("has_stainless", has(ModItems.STAINLESS.get()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.ALUNITE_BLOCK.get())
                .define('B', ModItems.ROW_ALUNITE.get())
                .pattern("BBB")
                .pattern("BBB")
                .pattern("BBB")
                .unlockedBy("has_alunite", has(ModItems.ROW_ALUNITE.get()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.FLUORITE_BLOCK.get())
                .define('B', ModItems.ROW_FLUORITE.get())
                .pattern("BBB")
                .pattern("BBB")
                .pattern("BBB")
                .unlockedBy("has_fluorite", has(ModItems.ROW_FLUORITE.get()))
                .save(consumer);

        //ツール

        //ここまでで一種類

        //ここまでで一種類

        //ここまでで一種類

        //ここまでで一種類

        //ここまでで一種類

        //ここまでで一種類

        //ここまでで一種類

        //ここまでで一種類

        //ここまでで一種類

        //ここまでで一種類

        //ここまでで一種類

        //ここまでで一種類

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.HAMMER_HEAD_PICKAXE.get())
                .define('B', ModItems.HAMMER_HEAD.get())
                .define('E', Items.STICK)
                .pattern("B")
                .pattern("E")
                .pattern("E")
                .unlockedBy("has_hammer_head", has(ModItems.HAMMER_HEAD.get()))
                .save(consumer);

        //防具

        //ここまでで一種類

        //ここまでで一種類

        //ここまでで一種類

        //ここまでで一種類

        //ここまでで一種類

        //ここまでで一種類

        //ここまでで一種類

        //ここまでで一種類

        //ここまでで一種類

        //ここまでで一種類

        //網
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.WOODEN_NET.get())
                .define('B', Items.STRING)
                .define('C', Items.OAK_PLANKS)
                .define('E', Items.STICK)
                .pattern("BB")
                .pattern("C ")
                .pattern("E ")
                .unlockedBy("has_stick", has(Items.STICK))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.IRON_NET.get())
                .define('B', Items.STRING)
                .define('C', Items.IRON_INGOT)
                .define('E', Items.STICK)
                .pattern("BB")
                .pattern("C ")
                .pattern("E ")
                .unlockedBy("has_stick", has(Items.STICK))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.DIAMOND_NET.get())
                .define('B', Items.STRING)
                .define('C', Items.DIAMOND)
                .define('E', Items.STICK)
                .pattern("BB")
                .pattern("C ")
                .pattern("E ")
                .unlockedBy("has_stick", has(Items.STICK))
                .save(consumer);
        //ここまでで一種類

        //木材

        //ここまでで一種類

        //ここまでで一種類

        //ここまでで一種類

        //ここまでで一種類

        //ここまでで一種類

        //ここまでで一種類

        //ここまでで一種類

        //ここまでで一種類

        //ここまでで一種類

        //ここまでで一種類

        //ここまでで一種類

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.RAW_COFFEE_BLOCK.get())
                .define('B', ModItems.ROW_COFFEE_BEANS.get())
                .pattern("BBB")
                .pattern("BBB")
                .pattern("BBB")
                .unlockedBy("has_raw_coffee_beans", has(ModItems.ROW_COFFEE_BEANS.get()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.COFFEE_BLOCK.get())
                .define('B', ModItems.COFFEE_BEANS.get())
                .pattern("BBB")
                .pattern("BBB")
                .pattern("BBB")
                .unlockedBy("has_raw_coffee_beans", has(ModItems.ROW_COFFEE_BEANS.get()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.MUSK_COFFEE_BLOCK.get())
                .define('B', ModItems.MUSK_COFFEE_BEANS.get())
                .pattern("BBB")
                .pattern("BBB")
                .pattern("BBB")
                .unlockedBy("has_raw_coffee_beans", has(ModItems.ROW_COFFEE_BEANS.get()))
                .save(consumer);

        //サンドウィッチ
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.TOMATO_SAND.get())
                .define('B', Items.BREAD)
                .define('E', ModItems.TOMATO.get())
                .pattern("B")
                .pattern("E")
                .pattern("B")
                .unlockedBy("has_bread", has(Items.BREAD))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.BANANA_SAND.get())
                .define('B', Items.BREAD)
                .define('E', ModItems.BANANA.get())
                .pattern("B")
                .pattern("E")
                .pattern("B")
                .unlockedBy("has_bread", has(Items.BREAD))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.PEACH_SAND.get())
                .define('B', Items.BREAD)
                .define('E', ModItems.PEACH.get())
                .pattern("B")
                .pattern("E")
                .pattern("B")
                .unlockedBy("has_bread", has(Items.BREAD))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.APPLE_SAND.get())
                .define('B', Items.BREAD)
                .define('E', Items.APPLE)
                .pattern("B")
                .pattern("E")
                .pattern("B")
                .unlockedBy("has_bread", has(Items.BREAD))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.GRAPE_SAND.get())
                .define('B', Items.BREAD)
                .define('E', ModItems.GRAPE.get())
                .pattern("B")
                .pattern("E")
                .pattern("B")
                .unlockedBy("has_bread", has(Items.BREAD))
                .save(consumer);

        //特殊アイテム
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.REVERSAL.get())
                .define('B', Items.ARROW)
                .define('E', Items.BOOK)
                .pattern(" B ")
                .pattern("BEB")
                .pattern(" B ")
                .unlockedBy("has_bread", has(Items.BOOK))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.GOLEM_SUMMON.get())
                .define('B', Items.DIRT)
                .define('E', Items.BOOK)
                .pattern(" B ")
                .pattern("BEB")
                .pattern(" B ")
                .unlockedBy("has_bread", has(Items.BOOK))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.ENDER_SPELL.get())
                .define('B', Items.ENDER_PEARL)
                .define('E', Items.BOOK)
                .pattern("B")
                .pattern("E")
                .pattern("B")
                .unlockedBy("has_bread", has(Items.BOOK))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.SOUL_SPELL.get())
                .define('B', Items.SOUL_SAND)
                .define('E', Items.BOOK)
                .pattern(" B ")
                .pattern("BEB")
                .pattern(" B ")
                .unlockedBy("has_bread", has(Items.BOOK))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.SHIELD_CAST.get())
                .define('B', Items.SHIELD)
                .define('E', Items.BOOK)
                .pattern("B")
                .pattern("E")
                .pattern("B")
                .unlockedBy("has_bread", has(Items.BOOK))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.WEB_SHOOTER.get())
                .define('B', Items.IRON_PICKAXE)
                .define('E', Items.STRING)
                .define('C', Items.CROSSBOW)
                .pattern("B")
                .pattern("E")
                .pattern("C")
                .unlockedBy("has_iron_ingot", has(Items.IRON_INGOT))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.TONBOKIRI.get())
                .define('B', ModItems.STAINLESS.get())
                .define('E', Items.STICK)
                .define('D', ModItems.DRAGONFLY_WINGS.get())
                .pattern(" DB")
                .pattern(" ED")
                .pattern("E  ")
                .unlockedBy("has_stainless_ingot", has(ModItems.STAINLESS.get()))
                .save(consumer);

       //ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.HOOK_SHOT.get())
       //        .define('B', ModItems.CHROMITE_INGOT.get())
       //        .define('E', Items.STRING)
       //        .define('C', Items.CROSSBOW)
       //        .pattern("B")
       //        .pattern("E")
       //        .pattern("C")
       //        .unlockedBy("has_bread", inventoryTrigger(ItemPredicate.Builder.item()
       //                .of(this.items, Items.IRON_INGOT).build()))
       //        .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.FLY_BOAT.get())
                .define('B', Blocks.WOOL.pick(DyeColor.WHITE))
                .define('E', Blocks.CAMPFIRE)
                .define('D', Items.OAK_BOAT)
                .pattern("B")
                .pattern("E")
                .pattern("D")
                .unlockedBy("has_boat", has(Items.OAK_BOAT))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.FLY_CHEST_BOAT.get())
                .define('B', Blocks.WOOL.pick(DyeColor.WHITE))
                .define('E', Blocks.CAMPFIRE)
                .define('D', Items.OAK_CHEST_BOAT)
                .pattern("B")
                .pattern("E")
                .pattern("D")
                .unlockedBy("has_boat", has(Items.OAK_CHEST_BOAT))
                .save(consumer);

    }

    /** 木1種類の、原木と板材と建材のレシピ */
    private void woodRecipes(WoodSet wood) {
        Block planks = wood.planks().get();
        planksFromLog(planks, wood.logsTag(), 4);
        woodFromLogs(wood.wood().get(), wood.log().get());
        woodFromLogs(wood.strippedWood().get(), wood.strippedLog().get());

        shaped(wood.door().get(), 3, planks, "BB", "BB", "BB").save(this.output);
        shaped(wood.trapdoor().get(), 2, planks, "BBB", "BBB").save(this.output);
        shaped(wood.stairs().get(), 4, planks, "B  ", "BB ", "BBB").save(this.output);
        shaped(wood.slab().get(), 6, planks, "BBB").save(this.output);
        shaped(wood.pressurePlate().get(), 1, planks, "BB").save(this.output);
        shaped(wood.fence().get(), 3, planks, "BEB", "BEB").define('E', Items.STICK).save(this.output);
        shaped(wood.fenceGate().get(), 1, planks, "EBE", "EBE").define('E', Items.STICK).save(this.output);
    }

    private void toolRecipes(ToolSet tools) {
        ItemLike material = tools.ingredient();
        shaped(tools.sword().get(), 1, material, "B", "B", "E").define('E', Items.STICK).save(this.output);
        shaped(tools.pickaxe().get(), 1, material, "BBB", " E ", " E ").define('E', Items.STICK).save(this.output);
        shaped(tools.shovel().get(), 1, material, "B", "E", "E").define('E', Items.STICK).save(this.output);
        shaped(tools.axe().get(), 1, material, "BB", "BE", " E").define('E', Items.STICK).save(this.output);
        shaped(tools.hoe().get(), 1, material, "BB", " E", " E").define('E', Items.STICK).save(this.output);
    }

    private void armorRecipes(ArmorSet armor) {
        ItemLike material = armor.ingredient();
        shaped(armor.helmet().get(), 1, material, "BBB", "B B").save(this.output);
        shaped(armor.chestplate().get(), 1, material, "B B", "BBB", "BBB").save(this.output);
        shaped(armor.leggings().get(), 1, material, "BBB", "B B", "B B").save(this.output);
        shaped(armor.boots().get(), 1, material, "B B", "B B").save(this.output);
    }

    /** 主な材料を B とする定形レシピ。材料を手に入れると解放される */
    private ShapedRecipeBuilder shaped(ItemLike result, int count, ItemLike material, String... pattern) {
        ShapedRecipeBuilder builder = ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, result, count).define('B', material);
        for (String row : pattern) {
            builder.pattern(row);
        }
        return builder.unlockedBy(getHasName(material), has(material));
    }

    /** データ生成での実行用（26.3 から RecipeProvider.Runner の代わりに MultiRegistryBootstrap） */
    public static MultiRegistryBootstrap create() {
        return new MultiRegistryBootstrap() {
            @Override
            public Set<ResourceKey<? extends Registry<?>>> requestedRegistries() {
                return Set.of(Registries.RECIPE, Registries.ADVANCEMENT);
            }

            @Override
            public void run(MultiRegistryBootstrap.BootstrapGetter registries) {
                new ModRecipeProvider(registries.get(Registries.RECIPE), registries.get(Registries.ADVANCEMENT)).buildRecipes();
            }
        };
    }
}
