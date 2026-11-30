package net.pochi.pochimod.datagen;

import net.minecraft.advancements.criterion.ItemPredicate;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.*;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.CampfireCookingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.pochi.pochimod.PochiMod;
import net.pochi.pochimod.block.ModBlocks;
import net.pochi.pochimod.item.ModItems;
import net.pochi.pochimod.tags.ModItemTags;

import java.util.List;

public class ModRecipeProvider extends RecipeProvider {
    public ModRecipeProvider(net.minecraft.core.HolderLookup.Provider registries, net.minecraft.data.recipes.RecipeOutput output) {
        super(registries, output);
    }

    @Override
    protected void buildRecipes() {
        RecipeOutput consumer = this.output;

        //食事
        simpleCookingRecipe("campfire_cooking", RecipeSerializer.CAMPFIRE_COOKING_RECIPE, CampfireCookingRecipe::new, 600, ModItems.CORN.get(), ModItems.BAKED_CORN.get(), 0.35F);
        simpleCookingRecipe("campfire_cooking", RecipeSerializer.CAMPFIRE_COOKING_RECIPE, CampfireCookingRecipe::new, 600, ModItems.EGGPLANT.get(), ModItems.FRIED_EGGPLANT.get(), 0.35F);
        simpleCookingRecipe("campfire_cooking", RecipeSerializer.CAMPFIRE_COOKING_RECIPE, CampfireCookingRecipe::new, 600, ModItems.ALMOND.get(), ModItems.FRIED_ALMOND.get(), 0.35F);
        simpleCookingRecipe("campfire_cooking", RecipeSerializer.CAMPFIRE_COOKING_RECIPE, CampfireCookingRecipe::new, 600, ModItems.LOTUS_ROOT.get(), ModItems.FRIED_LOTUS_ROOT.get(), 0.35F);
        simpleCookingRecipe("campfire_cooking", RecipeSerializer.CAMPFIRE_COOKING_RECIPE, CampfireCookingRecipe::new, 600, ModItems.ROW_COFFEE_BEANS.get(), ModItems.COFFEE_BEANS.get(), 0.35F);

        ShapelessRecipeBuilder.shapeless(this.items, RecipeCategory.MISC, ModItems.ASPARAGUS_BACON.get(),3)
                .requires(Items.COOKED_PORKCHOP,3)
                .requires(ModItems.ASPARAGUS.get(),3)
                .unlockedBy("has_asparagus", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.ASPARAGUS.get()).build()))
                .save(consumer);

        ShapelessRecipeBuilder.shapeless(this.items, RecipeCategory.MISC, ModItems.GINGER_PORK.get(),3)
                .requires(Items.COOKED_PORKCHOP,3)
                .requires(ModItems.GINGER.get(),1)
                .unlockedBy("has_asparagus", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.ASPARAGUS.get()).build()))
                .save(consumer);

        ShapelessRecipeBuilder.shapeless(this.items, RecipeCategory.MISC, ModItems.CHINJAOLOSE.get(),5)
                .requires(Items.COOKED_BEEF,1)
                .requires(Items.BAMBOO,2)
                .requires(ModItems.GREEN_PEPPER.get(),2)
                .unlockedBy("has_asparagus", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.ASPARAGUS.get()).build()))
                .save(consumer);

        ShapelessRecipeBuilder.shapeless(this.items, RecipeCategory.MISC, ModItems.PIZZA_BRED.get(),3)
                .requires(Items.BREAD,1)
                .requires(ModItems.TOMATO.get(),1)
                .requires(ModItems.GREEN_PEPPER.get(),1)
                .unlockedBy("has_asparagus", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.ASPARAGUS.get()).build()))
                .save(consumer);

        ShapelessRecipeBuilder.shapeless(this.items, RecipeCategory.MISC, ModItems.BOILED_FISH.get(),3)
                .requires(Items.COOKED_COD,1)
                .requires(ModItems.GINGER.get(),1)
                .unlockedBy("has_asparagus", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.ASPARAGUS.get()).build()))
                .save(consumer);

        ShapelessRecipeBuilder.shapeless(this.items, RecipeCategory.MISC, ModItems.HAMBURGER.get(),5)
                .requires(Items.BREAD,2)
                .requires(ModItems.GREEN_PEPPER.get(),1)
                .requires(ModItems.TOMATO.get(),1)
                .requires(ModItems.CABBAGE_LEAF.get(),1)
                .requires(Items.COOKED_BEEF,1)
                .unlockedBy("has_asparagus", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.ASPARAGUS.get()).build()))
                .save(consumer);

        ShapelessRecipeBuilder.shapeless(this.items, RecipeCategory.MISC, ModItems.PEPERONCINO.get(),3)
                .requires(Items.WHEAT,3)
                .requires(ModItems.CHILI_PEPPER.get(),1)
                .requires(ModItems.ONION.get(),1)
                .unlockedBy("has_asparagus", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.ASPARAGUS.get()).build()))
                .save(consumer);

        ShapelessRecipeBuilder.shapeless(this.items, RecipeCategory.MISC, ModItems.MABO_NASU.get(),3)
                .requires(ModItems.EGGPLANT.get(),3)
                .requires(Items.COOKED_PORKCHOP,1)
                .requires(ModItems.CHILI_PEPPER.get(),1)
                .unlockedBy("has_asparagus", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.ASPARAGUS.get()).build()))
                .save(consumer);

        ShapelessRecipeBuilder.shapeless(this.items, RecipeCategory.MISC, ModItems.RADISH_MINCED_MEAT.get(),3)
                .requires(Items.COOKED_PORKCHOP,1)
                .requires(ModItems.FRIED_LOTUS_ROOT.get(),3)
                .unlockedBy("has_asparagus", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.ASPARAGUS.get()).build()))
                .save(consumer);

        ShapelessRecipeBuilder.shapeless(this.items, RecipeCategory.MISC, ModItems.CHICKEN_EGG.get(),3)
                .requires(Items.COOKED_CHICKEN,1)
                .requires(Items.EGG,1)
                .requires(ModItems.RICE.get(),1)
                .requires(ModItems.ONION.get(),1)
                .unlockedBy("has_asparagus", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.ASPARAGUS.get()).build()))
                .save(consumer);

        ShapelessRecipeBuilder.shapeless(this.items, RecipeCategory.MISC, ModItems.GENOVESE.get(),3)
                .requires(Items.WHEAT,3)
                .requires(ModItems.BASIL.get(),1)
                .unlockedBy("has_asparagus", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.ASPARAGUS.get()).build()))
                .save(consumer);


        ShapelessRecipeBuilder.shapeless(this.items, RecipeCategory.MISC, ModItems.GREEN_CARRY.get(),5)
                .requires(Items.COOKED_CHICKEN,1)
                .requires(ModItems.BASIL.get(),1)
                .requires(ModItems.CINNAMON.get(),1)
                .requires(ModItems.TOMATO.get(),1)
                .requires(ModItems.ONION.get(),1)
                .requires(ModItems.RICE.get(),1)
                .unlockedBy("has_asparagus", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.ASPARAGUS.get()).build()))
                .save(consumer);

        ShapelessRecipeBuilder.shapeless(this.items, RecipeCategory.MISC, ModItems.GREEN_PEPPER_MINCED_MEAT.get(),3)
                .requires(Items.COOKED_BEEF,1)
                .requires(ModItems.GREEN_PEPPER.get(),3)
                .unlockedBy("has_asparagus", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.ASPARAGUS.get()).build()))
                .save(consumer);

        ShapelessRecipeBuilder.shapeless(this.items, RecipeCategory.MISC, ModItems.PEPE_CABBAGE.get(),6)
                .requires(ModItems.CHILI_PEPPER.get(),1)
                .requires(ModItems.CABBAGE_LEAF.get(),3)
                .unlockedBy("has_asparagus", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.ASPARAGUS.get()).build()))
                .save(consumer);

        ShapelessRecipeBuilder.shapeless(this.items, RecipeCategory.MISC, ModItems.LOTUS_ROOT_MINCED_MEAT.get(),3)
                .requires(Items.COOKED_PORKCHOP,1)
                .requires(ModItems.FRIED_LOTUS_ROOT.get(),3)
                .unlockedBy("has_asparagus", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.ASPARAGUS.get()).build()))
                .save(consumer);

        ShapelessRecipeBuilder.shapeless(this.items, RecipeCategory.MISC, ModItems.GAPRAO.get(),5)
                .requires(ModItems.RICE.get(),1)
                .requires(Items.COOKED_BEEF,1)
                .requires(ModItems.TOMATO.get(),1)
                .requires(ModItems.PAPRIKA.get(),1)
                .requires(ModItems.ONION.get(),1)
                .unlockedBy("has_asparagus", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.ASPARAGUS.get()).build()))
                .save(consumer);

        ShapelessRecipeBuilder.shapeless(this.items, RecipeCategory.MISC, ModItems.TACOS.get(),5)
                .requires(Items.BREAD,1)
                .requires(Items.COOKED_BEEF,1)
                .requires(ModItems.TOMATO.get(),1)
                .requires(ModItems.PAPRIKA.get(),1)
                .requires(ModItems.CHILI_PEPPER.get(),1)
                .unlockedBy("has_asparagus", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.ASPARAGUS.get()).build()))
                .save(consumer);

        //鉱石かまど
        oreSmelting(List.of(ModItems.ROW_CHROMITE.get()), RecipeCategory.MISC,
                ModItems.CHROMITE_INGOT.get(), 0.7f, 200, "chromite");

        oreSmelting(List.of(ModItems.ROW_ALUNITE.get()), RecipeCategory.MISC,
                ModItems.BAKED_ALUM.get(), 0.7f, 200, "alunite");

        oreSmelting(List.of(ModItems.ROW_BAUXITE.get()), RecipeCategory.MISC,
                ModItems.ALUMINIUM_INGOT.get(), 0.7f, 200, "bauxite");

        oreSmelting(List.of(ModItems.ROW_TITANIUM.get()), RecipeCategory.MISC,
                ModItems.TITANIUM_INGOT.get(), 0.7f, 200, "titanium");

        oreSmelting(List.of(ModItems.ROW_MAGUNESIUM.get()), RecipeCategory.MISC,
                ModItems.MAGUNESIUM_INGOT.get(), 0.7f, 200, "magunesium");

        oreSmelting(List.of(ModItems.ROW_VANADIUM.get()), RecipeCategory.MISC,
                ModItems.VANADIUM_INGOT.get(), 0.7f, 200, "vanadium");

        //鉱石ブロック
        ShapelessRecipeBuilder.shapeless(this.items, RecipeCategory.MISC, ModItems.CHROMITE_INGOT.get(),9)
                 .requires(ModBlocks.CHROMITE_BLOCK.get())
                 .unlockedBy("has_chromite_block", inventoryTrigger(ItemPredicate.Builder.item()
                         .of(this.items, ModBlocks.CHROMITE_BLOCK.get()).build()))
                 .save(consumer);

        ShapelessRecipeBuilder.shapeless(this.items, RecipeCategory.MISC, ModItems.STAINLESS.get(),9)
                .requires(ModBlocks.STAINLESS_BLOCK.get())
                .unlockedBy("has_stainless", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.STAINLESS_BLOCK.get()).build()))
                .save(consumer);

        ShapelessRecipeBuilder.shapeless(this.items, RecipeCategory.MISC, ModItems.ROW_FLUORITE.get(),9)
                .requires(ModBlocks.FLUORITE_BLOCK.get())
                .unlockedBy("has_fluorite", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.FLUORITE_BLOCK.get()).build()))
                .save(consumer);

        ShapelessRecipeBuilder.shapeless(this.items, RecipeCategory.MISC, ModItems.ROW_ALUNITE.get(),9)
                .requires(ModBlocks.ALUNITE_BLOCK.get())
                .unlockedBy("has_alunite", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.ALUNITE_BLOCK.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.CHROMITE_BLOCK.get())
                 .define('B', ModItems.CHROMITE_INGOT.get())
                 .pattern("BBB")
                 .pattern("BBB")
                 .pattern("BBB")
                 .unlockedBy("has_chromite_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                         .of(this.items, ModItems.CHROMITE_INGOT.get()).build()))
                 .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.STAINLESS_BLOCK.get())
                .define('B', ModItems.STAINLESS.get())
                .pattern("BBB")
                .pattern("BBB")
                .pattern("BBB")
                .unlockedBy("has_stainless", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.STAINLESS.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.ALUNITE_BLOCK.get())
                .define('B', ModItems.ROW_ALUNITE.get())
                .pattern("BBB")
                .pattern("BBB")
                .pattern("BBB")
                .unlockedBy("has_alunite", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.ROW_ALUNITE.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.FLUORITE_BLOCK.get())
                .define('B', ModItems.ROW_FLUORITE.get())
                .pattern("BBB")
                .pattern("BBB")
                .pattern("BBB")
                .unlockedBy("has_fluorite", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.ROW_FLUORITE.get()).build()))
                .save(consumer);

        //ツール
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.CHROMITE_TOOLS.sword().get())
                .define('B', ModItems.CHROMITE_INGOT.get())
                .define('E', Items.STICK)
                .pattern("B")
                .pattern("B")
                .pattern("E")
                .unlockedBy("has_chromite_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.CHROMITE_INGOT.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.CHROMITE_TOOLS.pickaxe().get())
                .define('B', ModItems.CHROMITE_INGOT.get())
                .define('E', Items.STICK)
                .pattern("BBB")
                .pattern(" E ")
                .pattern(" E ")
                .unlockedBy("has_chromite_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.CHROMITE_INGOT.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.CHROMITE_TOOLS.shovel().get())
                .define('B', ModItems.CHROMITE_INGOT.get())
                .define('E', Items.STICK)
                .pattern("B")
                .pattern("E")
                .pattern("E")
                .unlockedBy("has_chromite_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.CHROMITE_INGOT.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.CHROMITE_TOOLS.axe().get())
                .define('B', ModItems.CHROMITE_INGOT.get())
                .define('E', Items.STICK)
                .pattern("BB")
                .pattern("BE")
                .pattern(" E")
                .unlockedBy("has_chromite_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.CHROMITE_INGOT.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.CHROMITE_TOOLS.hoe().get())
                .define('B', ModItems.CHROMITE_INGOT.get())
                .define('E', Items.STICK)
                .pattern("BB")
                .pattern(" E")
                .pattern(" E")
                .unlockedBy("has_chromite_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.CHROMITE_INGOT.get()).build()))
                .save(consumer);
        //ここまでで一種類

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.FLUORITE_TOOLS.sword().get())
                .define('B', ModItems.ROW_FLUORITE.get())
                .define('E', Items.STICK)
                .pattern("B")
                .pattern("B")
                .pattern("E")
                .unlockedBy("has_fluorite_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.ROW_FLUORITE.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.FLUORITE_TOOLS.pickaxe().get())
                .define('B', ModItems.ROW_FLUORITE.get())
                .define('E', Items.STICK)
                .pattern("BBB")
                .pattern(" E ")
                .pattern(" E ")
                .unlockedBy("has_fluorite_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.ROW_FLUORITE.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.FLUORITE_TOOLS.shovel().get())
                .define('B', ModItems.ROW_FLUORITE.get())
                .define('E', Items.STICK)
                .pattern("B")
                .pattern("E")
                .pattern("E")
                .unlockedBy("has_fluorite_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.ROW_FLUORITE.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.FLUORITE_TOOLS.axe().get())
                .define('B', ModItems.ROW_FLUORITE.get())
                .define('E', Items.STICK)
                .pattern("BB")
                .pattern("BE")
                .pattern(" E")
                .unlockedBy("has_fluorite_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.ROW_FLUORITE.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.FLUORITE_TOOLS.hoe().get())
                .define('B', ModItems.ROW_FLUORITE.get())
                .define('E', Items.STICK)
                .pattern("BB")
                .pattern(" E")
                .pattern(" E")
                .unlockedBy("has_fluorite_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.ROW_FLUORITE.get()).build()))
                .save(consumer);
        //ここまでで一種類
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.ALUNITE_TOOLS.sword().get())
                .define('B', ModItems.ROW_ALUNITE.get())
                .define('E', Items.STICK)
                .pattern("B")
                .pattern("B")
                .pattern("E")
                .unlockedBy("has_alunite_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.ROW_ALUNITE.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.ALUNITE_TOOLS.pickaxe().get())
                .define('B', ModItems.ROW_ALUNITE.get())
                .define('E', Items.STICK)
                .pattern("BBB")
                .pattern(" E ")
                .pattern(" E ")
                .unlockedBy("has_alunite_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.ROW_ALUNITE.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.ALUNITE_TOOLS.shovel().get())
                .define('B', ModItems.ROW_ALUNITE.get())
                .define('E', Items.STICK)
                .pattern("B")
                .pattern("E")
                .pattern("E")
                .unlockedBy("has_alunite_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.ROW_ALUNITE.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.ALUNITE_TOOLS.axe().get())
                .define('B', ModItems.ROW_ALUNITE.get())
                .define('E', Items.STICK)
                .pattern("BB")
                .pattern("BE")
                .pattern(" E")
                .unlockedBy("has_alunite_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.ROW_ALUNITE.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.ALUNITE_TOOLS.hoe().get())
                .define('B', ModItems.ROW_ALUNITE.get())
                .define('E', Items.STICK)
                .pattern("BB")
                .pattern(" E")
                .pattern(" E")
                .unlockedBy("has_alunite_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.ROW_ALUNITE.get()).build()))
                .save(consumer);
        //ここまでで一種類
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.STAINLESS_TOOLS.sword().get())
                .define('B', ModItems.STAINLESS.get())
                .define('E', Items.STICK)
                .pattern("B")
                .pattern("B")
                .pattern("E")
                .unlockedBy("has_stainless_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.STAINLESS.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.STAINLESS_TOOLS.pickaxe().get())
                .define('B', ModItems.STAINLESS.get())
                .define('E', Items.STICK)
                .pattern("BBB")
                .pattern(" E ")
                .pattern(" E ")
                .unlockedBy("has_stainless_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.STAINLESS.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.STAINLESS_TOOLS.shovel().get())
                .define('B', ModItems.STAINLESS.get())
                .define('E', Items.STICK)
                .pattern("B")
                .pattern("E")
                .pattern("E")
                .unlockedBy("has_stainless_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.STAINLESS.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.STAINLESS_TOOLS.axe().get())
                .define('B', ModItems.STAINLESS.get())
                .define('E', Items.STICK)
                .pattern("BB")
                .pattern("BE")
                .pattern(" E")
                .unlockedBy("has_stainless_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.STAINLESS.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.STAINLESS_TOOLS.hoe().get())
                .define('B', ModItems.STAINLESS.get())
                .define('E', Items.STICK)
                .pattern("BB")
                .pattern(" E")
                .pattern(" E")
                .unlockedBy("has_stainless_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.STAINLESS.get()).build()))
                .save(consumer);
        //ここまでで一種類
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.ALUMINIUM_TOOLS.sword().get())
                .define('B', ModItems.ALUMINIUM_INGOT.get())
                .define('E', Items.STICK)
                .pattern("B")
                .pattern("B")
                .pattern("E")
                .unlockedBy("has_aluminium_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.ALUMINIUM_INGOT.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.ALUMINIUM_TOOLS.pickaxe().get())
                .define('B', ModItems.ALUMINIUM_INGOT.get())
                .define('E', Items.STICK)
                .pattern("BBB")
                .pattern(" E ")
                .pattern(" E ")
                .unlockedBy("has_aluminium_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.ALUMINIUM_INGOT.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.ALUMINIUM_TOOLS.shovel().get())
                .define('B', ModItems.ALUMINIUM_INGOT.get())
                .define('E', Items.STICK)
                .pattern("B")
                .pattern("E")
                .pattern("E")
                .unlockedBy("has_aluminium_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.ALUMINIUM_INGOT.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.ALUMINIUM_TOOLS.axe().get())
                .define('B', ModItems.ALUMINIUM_INGOT.get())
                .define('E', Items.STICK)
                .pattern("BB")
                .pattern("BE")
                .pattern(" E")
                .unlockedBy("has_aluminium_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.ALUMINIUM_INGOT.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.ALUMINIUM_TOOLS.hoe().get())
                .define('B', ModItems.ALUMINIUM_INGOT.get())
                .define('E', Items.STICK)
                .pattern("BB")
                .pattern(" E")
                .pattern(" E")
                .unlockedBy("has_aluminium_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.ALUMINIUM_INGOT.get()).build()))
                .save(consumer);
        //ここまでで一種類
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.TITANIUM_TOOLS.sword().get())
                .define('B', ModItems.TITANIUM_INGOT.get())
                .define('E', Items.STICK)
                .pattern("B")
                .pattern("B")
                .pattern("E")
                .unlockedBy("has_titanium_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.TITANIUM_INGOT.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.TITANIUM_TOOLS.pickaxe().get())
                .define('B', ModItems.TITANIUM_INGOT.get())
                .define('E', Items.STICK)
                .pattern("BBB")
                .pattern(" E ")
                .pattern(" E ")
                .unlockedBy("has_titanium_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.TITANIUM_INGOT.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.TITANIUM_TOOLS.shovel().get())
                .define('B', ModItems.TITANIUM_INGOT.get())
                .define('E', Items.STICK)
                .pattern("B")
                .pattern("E")
                .pattern("E")
                .unlockedBy("has_titanium_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.TITANIUM_INGOT.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.TITANIUM_TOOLS.axe().get())
                .define('B', ModItems.TITANIUM_INGOT.get())
                .define('E', Items.STICK)
                .pattern("BB")
                .pattern("BE")
                .pattern(" E")
                .unlockedBy("has_titanium_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.TITANIUM_INGOT.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.TITANIUM_TOOLS.hoe().get())
                .define('B', ModItems.TITANIUM_INGOT.get())
                .define('E', Items.STICK)
                .pattern("BB")
                .pattern(" E")
                .pattern(" E")
                .unlockedBy("has_titanium_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.TITANIUM_INGOT.get()).build()))
                .save(consumer);
        //ここまでで一種類
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.MAGUNESIUM_TOOLS.sword().get())
                .define('B', ModItems.MAGUNESIUM_INGOT.get())
                .define('E', Items.STICK)
                .pattern("B")
                .pattern("B")
                .pattern("E")
                .unlockedBy("has_magunesium_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.MAGUNESIUM_INGOT.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.MAGUNESIUM_TOOLS.pickaxe().get())
                .define('B', ModItems.MAGUNESIUM_INGOT.get())
                .define('E', Items.STICK)
                .pattern("BBB")
                .pattern(" E ")
                .pattern(" E ")
                .unlockedBy("has_magunesium_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.MAGUNESIUM_INGOT.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.MAGUNESIUM_TOOLS.shovel().get())
                .define('B', ModItems.MAGUNESIUM_INGOT.get())
                .define('E', Items.STICK)
                .pattern("B")
                .pattern("E")
                .pattern("E")
                .unlockedBy("has_magunesium_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.MAGUNESIUM_INGOT.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.MAGUNESIUM_TOOLS.axe().get())
                .define('B', ModItems.MAGUNESIUM_INGOT.get())
                .define('E', Items.STICK)
                .pattern("BB")
                .pattern("BE")
                .pattern(" E")
                .unlockedBy("has_magunesium_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.MAGUNESIUM_INGOT.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.MAGUNESIUM_TOOLS.hoe().get())
                .define('B', ModItems.MAGUNESIUM_INGOT.get())
                .define('E', Items.STICK)
                .pattern("BB")
                .pattern(" E")
                .pattern(" E")
                .unlockedBy("has_magunesium_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.MAGUNESIUM_INGOT.get()).build()))
                .save(consumer);
        //ここまでで一種類
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.VANADIUM_TOOLS.sword().get())
                .define('B', ModItems.VANADIUM_INGOT.get())
                .define('E', Items.STICK)
                .pattern("B")
                .pattern("B")
                .pattern("E")
                .unlockedBy("has_vanadium_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.VANADIUM_INGOT.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.VANADIUM_TOOLS.pickaxe().get())
                .define('B', ModItems.VANADIUM_INGOT.get())
                .define('E', Items.STICK)
                .pattern("BBB")
                .pattern(" E ")
                .pattern(" E ")
                .unlockedBy("has_vanadium_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.VANADIUM_INGOT.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.VANADIUM_TOOLS.shovel().get())
                .define('B', ModItems.VANADIUM_INGOT.get())
                .define('E', Items.STICK)
                .pattern("B")
                .pattern("E")
                .pattern("E")
                .unlockedBy("has_vanadium_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.VANADIUM_INGOT.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.VANADIUM_TOOLS.axe().get())
                .define('B', ModItems.VANADIUM_INGOT.get())
                .define('E', Items.STICK)
                .pattern("BB")
                .pattern("BE")
                .pattern(" E")
                .unlockedBy("has_vanadium_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.VANADIUM_INGOT.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.VANADIUM_TOOLS.hoe().get())
                .define('B', ModItems.VANADIUM_INGOT.get())
                .define('E', Items.STICK)
                .pattern("BB")
                .pattern(" E")
                .pattern(" E")
                .unlockedBy("has_vanadium_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.VANADIUM_INGOT.get()).build()))
                .save(consumer);
        //ここまでで一種類
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.DURALUMIN_TOOLS.sword().get())
                .define('B', ModItems.DURALUMIN.get())
                .define('E', Items.STICK)
                .pattern("B")
                .pattern("B")
                .pattern("E")
                .unlockedBy("has_duralumin", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.DURALUMIN.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.DURALUMIN_TOOLS.pickaxe().get())
                .define('B', ModItems.DURALUMIN.get())
                .define('E', Items.STICK)
                .pattern("BBB")
                .pattern(" E ")
                .pattern(" E ")
                .unlockedBy("has_duralumin", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.DURALUMIN.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.DURALUMIN_TOOLS.shovel().get())
                .define('B', ModItems.DURALUMIN.get())
                .define('E', Items.STICK)
                .pattern("B")
                .pattern("E")
                .pattern("E")
                .unlockedBy("has_duralumin", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.DURALUMIN.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.DURALUMIN_TOOLS.axe().get())
                .define('B', ModItems.DURALUMIN.get())
                .define('E', Items.STICK)
                .pattern("BB")
                .pattern("BE")
                .pattern(" E")
                .unlockedBy("has_duralumin", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.DURALUMIN.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.DURALUMIN_TOOLS.hoe().get())
                .define('B', ModItems.DURALUMIN.get())
                .define('E', Items.STICK)
                .pattern("BB")
                .pattern(" E")
                .pattern(" E")
                .unlockedBy("has_duralumin", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.DURALUMIN.get()).build()))
                .save(consumer);
        //ここまでで一種類
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.TITAN_ALLOY_TOOLS.sword().get())
                .define('B', ModItems.TITAN_ALLOY.get())
                .define('E', Items.STICK)
                .pattern("B")
                .pattern("B")
                .pattern("E")
                .unlockedBy("has_titan_alloy", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.TITAN_ALLOY.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.TITAN_ALLOY_TOOLS.pickaxe().get())
                .define('B', ModItems.TITAN_ALLOY.get())
                .define('E', Items.STICK)
                .pattern("BBB")
                .pattern(" E ")
                .pattern(" E ")
                .unlockedBy("has_titan_alloy", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.TITAN_ALLOY.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.TITAN_ALLOY_TOOLS.shovel().get())
                .define('B', ModItems.TITAN_ALLOY.get())
                .define('E', Items.STICK)
                .pattern("B")
                .pattern("E")
                .pattern("E")
                .unlockedBy("has_titan_alloy", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.TITAN_ALLOY.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.TITAN_ALLOY_TOOLS.axe().get())
                .define('B', ModItems.TITAN_ALLOY.get())
                .define('E', Items.STICK)
                .pattern("BB")
                .pattern("BE")
                .pattern(" E")
                .unlockedBy("has_titan_alloy", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.TITAN_ALLOY.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.TITAN_ALLOY_TOOLS.hoe().get())
                .define('B', ModItems.TITAN_ALLOY.get())
                .define('E', Items.STICK)
                .pattern("BB")
                .pattern(" E")
                .pattern(" E")
                .unlockedBy("has_titan_alloy", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.TITAN_ALLOY.get()).build()))
                .save(consumer);
        //ここまでで一種類
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.ELECTRON_TOOLS.sword().get())
                .define('B', ModItems.ELECTRON.get())
                .define('E', Items.STICK)
                .pattern("B")
                .pattern("B")
                .pattern("E")
                .unlockedBy("has_electron", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.ELECTRON.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.ELECTRON_TOOLS.pickaxe().get())
                .define('B', ModItems.ELECTRON.get())
                .define('E', Items.STICK)
                .pattern("BBB")
                .pattern(" E ")
                .pattern(" E ")
                .unlockedBy("has_electron", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.ELECTRON.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.ELECTRON_TOOLS.shovel().get())
                .define('B', ModItems.ELECTRON.get())
                .define('E', Items.STICK)
                .pattern("B")
                .pattern("E")
                .pattern("E")
                .unlockedBy("has_electron", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.ELECTRON.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.ELECTRON_TOOLS.axe().get())
                .define('B', ModItems.ELECTRON.get())
                .define('E', Items.STICK)
                .pattern("BB")
                .pattern("BE")
                .pattern(" E")
                .unlockedBy("has_electron", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.ELECTRON.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.ELECTRON_TOOLS.hoe().get())
                .define('B', ModItems.ELECTRON.get())
                .define('E', Items.STICK)
                .pattern("BB")
                .pattern(" E")
                .pattern(" E")
                .unlockedBy("has_electron", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.ELECTRON.get()).build()))
                .save(consumer);
        //ここまでで一種類
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.VANADIUM_ALLOY_TOOLS.sword().get())
                .define('B', ModItems.VANADIUM_ALLOY.get())
                .define('E', Items.STICK)
                .pattern("B")
                .pattern("B")
                .pattern("E")
                .unlockedBy("has_vanadium_alloy", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.VANADIUM_ALLOY.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.VANADIUM_ALLOY_TOOLS.pickaxe().get())
                .define('B', ModItems.VANADIUM_ALLOY.get())
                .define('E', Items.STICK)
                .pattern("BBB")
                .pattern(" E ")
                .pattern(" E ")
                .unlockedBy("has_vanadium_alloy", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.VANADIUM_ALLOY.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.VANADIUM_ALLOY_TOOLS.shovel().get())
                .define('B', ModItems.VANADIUM_ALLOY.get())
                .define('E', Items.STICK)
                .pattern("B")
                .pattern("E")
                .pattern("E")
                .unlockedBy("has_vanadium_alloy", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.VANADIUM_ALLOY.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.VANADIUM_ALLOY_TOOLS.axe().get())
                .define('B', ModItems.VANADIUM_ALLOY.get())
                .define('E', Items.STICK)
                .pattern("BB")
                .pattern("BE")
                .pattern(" E")
                .unlockedBy("has_vanadium_alloy", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.VANADIUM_ALLOY.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.VANADIUM_ALLOY_TOOLS.hoe().get())
                .define('B', ModItems.VANADIUM_ALLOY.get())
                .define('E', Items.STICK)
                .pattern("BB")
                .pattern(" E")
                .pattern(" E")
                .unlockedBy("has_vanadium_alloy", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.VANADIUM_ALLOY.get()).build()))
                .save(consumer);
        //ここまでで一種類

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.HAMMER_HEAD_PICKAXE.get())
                .define('B', ModItems.HAMMER_HEAD.get())
                .define('E', Items.STICK)
                .pattern("B")
                .pattern("E")
                .pattern("E")
                .unlockedBy("has_hammer_head", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.HAMMER_HEAD.get()).build()))
                .save(consumer);


        //防具
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.CHROMITE_ARMOR.helmet().get())
                .define('B', ModItems.CHROMITE_INGOT.get())
                .pattern("BBB")
                .pattern("B B")
                .unlockedBy("has_chromite_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.CHROMITE_INGOT.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.CHROMITE_ARMOR.chestplate().get())
                .define('B', ModItems.CHROMITE_INGOT.get())
                .pattern("B B")
                .pattern("BBB")
                .pattern("BBB")
                .unlockedBy("has_chromite_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.CHROMITE_INGOT.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.CHROMITE_ARMOR.leggings().get())
                .define('B', ModItems.CHROMITE_INGOT.get())
                .pattern("BBB")
                .pattern("B B")
                .pattern("B B")
                .unlockedBy("has_chromite_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.CHROMITE_INGOT.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.CHROMITE_ARMOR.boots().get())
                .define('B', ModItems.CHROMITE_INGOT.get())
                .pattern("B B")
                .pattern("B B")
                .unlockedBy("has_chromite_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.CHROMITE_INGOT.get()).build()))
                .save(consumer);
        //ここまでで一種類
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.FLUORITE_ARMOR.helmet().get())
                .define('B', ModItems.ROW_FLUORITE.get())
                .pattern("BBB")
                .pattern("B B")
                .unlockedBy("has_fluorite_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.ROW_FLUORITE.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.FLUORITE_ARMOR.chestplate().get())
                .define('B', ModItems.ROW_FLUORITE.get())
                .pattern("B B")
                .pattern("BBB")
                .pattern("BBB")
                .unlockedBy("has_fluorite_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.ROW_FLUORITE.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.FLUORITE_ARMOR.leggings().get())
                .define('B', ModItems.ROW_FLUORITE.get())
                .pattern("BBB")
                .pattern("B B")
                .pattern("B B")
                .unlockedBy("has_fluorite_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.ROW_FLUORITE.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.FLUORITE_ARMOR.boots().get())
                .define('B', ModItems.ROW_FLUORITE.get())
                .pattern("B B")
                .pattern("B B")
                .unlockedBy("has_fluorite_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.ROW_FLUORITE.get()).build()))
                .save(consumer);
        //ここまでで一種類
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.STAINLESS_ARMOR.helmet().get())
                .define('B', ModItems.STAINLESS.get())
                .pattern("BBB")
                .pattern("B B")
                .unlockedBy("has_stainless_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.STAINLESS.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.STAINLESS_ARMOR.chestplate().get())
                .define('B', ModItems.STAINLESS.get())
                .pattern("B B")
                .pattern("BBB")
                .pattern("BBB")
                .unlockedBy("has_stainless_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.STAINLESS.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.STAINLESS_ARMOR.leggings().get())
                .define('B', ModItems.STAINLESS.get())
                .pattern("BBB")
                .pattern("B B")
                .pattern("B B")
                .unlockedBy("has_stainless_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.STAINLESS.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.STAINLESS_ARMOR.boots().get())
                .define('B', ModItems.STAINLESS.get())
                .pattern("B B")
                .pattern("B B")
                .unlockedBy("has_stainless_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.STAINLESS.get()).build()))
                .save(consumer);
        //ここまでで一種類
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.ALUMINIUM_ARMOR.helmet().get())
                .define('B', ModItems.ALUMINIUM_INGOT.get())
                .pattern("BBB")
                .pattern("B B")
                .unlockedBy("has_aluminium_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.ALUMINIUM_INGOT.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.ALUMINIUM_ARMOR.chestplate().get())
                .define('B', ModItems.ALUMINIUM_INGOT.get())
                .pattern("B B")
                .pattern("BBB")
                .pattern("BBB")
                .unlockedBy("has_aluminium_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.ALUMINIUM_INGOT.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.ALUMINIUM_ARMOR.leggings().get())
                .define('B', ModItems.ALUMINIUM_INGOT.get())
                .pattern("BBB")
                .pattern("B B")
                .pattern("B B")
                .unlockedBy("has_aluminium_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.ALUMINIUM_INGOT.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.ALUMINIUM_ARMOR.boots().get())
                .define('B', ModItems.ALUMINIUM_INGOT.get())
                .pattern("B B")
                .pattern("B B")
                .unlockedBy("has_aluminium_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.ALUMINIUM_INGOT.get()).build()))
                .save(consumer);
        //ここまでで一種類
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.TITANIUM_ARMOR.helmet().get())
                .define('B', ModItems.TITANIUM_INGOT.get())
                .pattern("BBB")
                .pattern("B B")
                .unlockedBy("has_titanium_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.TITANIUM_INGOT.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.TITANIUM_ARMOR.chestplate().get())
                .define('B', ModItems.TITANIUM_INGOT.get())
                .pattern("B B")
                .pattern("BBB")
                .pattern("BBB")
                .unlockedBy("has_titanium_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.TITANIUM_INGOT.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.TITANIUM_ARMOR.leggings().get())
                .define('B', ModItems.TITANIUM_INGOT.get())
                .pattern("BBB")
                .pattern("B B")
                .pattern("B B")
                .unlockedBy("has_titanium_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.TITANIUM_INGOT.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.TITANIUM_ARMOR.boots().get())
                .define('B', ModItems.TITANIUM_INGOT.get())
                .pattern("B B")
                .pattern("B B")
                .unlockedBy("has_titanium_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.TITANIUM_INGOT.get()).build()))
                .save(consumer);
        //ここまでで一種類
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.MAGUNESIUM_ARMOR.helmet().get())
                .define('B', ModItems.MAGUNESIUM_INGOT.get())
                .pattern("BBB")
                .pattern("B B")
                .unlockedBy("has_magunesium_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.MAGUNESIUM_INGOT.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.MAGUNESIUM_ARMOR.chestplate().get())
                .define('B', ModItems.MAGUNESIUM_INGOT.get())
                .pattern("B B")
                .pattern("BBB")
                .pattern("BBB")
                .unlockedBy("has_magunesium_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.MAGUNESIUM_INGOT.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.MAGUNESIUM_ARMOR.leggings().get())
                .define('B', ModItems.MAGUNESIUM_INGOT.get())
                .pattern("BBB")
                .pattern("B B")
                .pattern("B B")
                .unlockedBy("has_magunesium_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.MAGUNESIUM_INGOT.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.MAGUNESIUM_ARMOR.boots().get())
                .define('B', ModItems.MAGUNESIUM_INGOT.get())
                .pattern("B B")
                .pattern("B B")
                .unlockedBy("has_magunesium_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.MAGUNESIUM_INGOT.get()).build()))
                .save(consumer);
        //ここまでで一種類
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.VANADIUM_ARMOR.helmet().get())
                .define('B', ModItems.VANADIUM_INGOT.get())
                .pattern("BBB")
                .pattern("B B")
                .unlockedBy("has_vanadium_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.VANADIUM_INGOT.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.VANADIUM_ARMOR.chestplate().get())
                .define('B', ModItems.VANADIUM_INGOT.get())
                .pattern("B B")
                .pattern("BBB")
                .pattern("BBB")
                .unlockedBy("has_vanadium_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.VANADIUM_INGOT.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.VANADIUM_ARMOR.leggings().get())
                .define('B', ModItems.VANADIUM_INGOT.get())
                .pattern("BBB")
                .pattern("B B")
                .pattern("B B")
                .unlockedBy("has_vanadium_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.VANADIUM_INGOT.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.VANADIUM_ARMOR.boots().get())
                .define('B', ModItems.VANADIUM_INGOT.get())
                .pattern("B B")
                .pattern("B B")
                .unlockedBy("has_vanadium_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.VANADIUM_INGOT.get()).build()))
                .save(consumer);
        //ここまでで一種類
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.DURALUMIN_ARMOR.helmet().get())
                .define('B', ModItems.DURALUMIN.get())
                .pattern("BBB")
                .pattern("B B")
                .unlockedBy("has_duralumin_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.DURALUMIN.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.DURALUMIN_ARMOR.chestplate().get())
                .define('B', ModItems.DURALUMIN.get())
                .pattern("B B")
                .pattern("BBB")
                .pattern("BBB")
                .unlockedBy("has_duralumin_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.DURALUMIN.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.DURALUMIN_ARMOR.leggings().get())
                .define('B', ModItems.DURALUMIN.get())
                .pattern("BBB")
                .pattern("B B")
                .pattern("B B")
                .unlockedBy("has_duralumin_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.DURALUMIN.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.DURALUMIN_ARMOR.boots().get())
                .define('B', ModItems.DURALUMIN.get())
                .pattern("B B")
                .pattern("B B")
                .unlockedBy("has_duralumin_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.DURALUMIN.get()).build()))
                .save(consumer);
        //ここまでで一種類
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.TITAN_ALLOY_ARMOR.helmet().get())
                .define('B', ModItems.TITAN_ALLOY.get())
                .pattern("BBB")
                .pattern("B B")
                .unlockedBy("has_titan_alloy_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.TITAN_ALLOY.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.TITAN_ALLOY_ARMOR.chestplate().get())
                .define('B', ModItems.TITAN_ALLOY.get())
                .pattern("B B")
                .pattern("BBB")
                .pattern("BBB")
                .unlockedBy("has_titan_alloy_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.TITAN_ALLOY.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.TITAN_ALLOY_ARMOR.leggings().get())
                .define('B', ModItems.TITAN_ALLOY.get())
                .pattern("BBB")
                .pattern("B B")
                .pattern("B B")
                .unlockedBy("has_titan_alloy_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.TITAN_ALLOY.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.TITAN_ALLOY_ARMOR.boots().get())
                .define('B', ModItems.TITAN_ALLOY.get())
                .pattern("B B")
                .pattern("B B")
                .unlockedBy("has_titan_alloy_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.TITAN_ALLOY.get()).build()))
                .save(consumer);
        //ここまでで一種類
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.ELECTRON_ARMOR.helmet().get())
                .define('B', ModItems.ELECTRON.get())
                .pattern("BBB")
                .pattern("B B")
                .unlockedBy("has_electron_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.ELECTRON.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.ELECTRON_ARMOR.chestplate().get())
                .define('B', ModItems.ELECTRON.get())
                .pattern("B B")
                .pattern("BBB")
                .pattern("BBB")
                .unlockedBy("has_electron_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.ELECTRON.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.ELECTRON_ARMOR.leggings().get())
                .define('B', ModItems.ELECTRON.get())
                .pattern("BBB")
                .pattern("B B")
                .pattern("B B")
                .unlockedBy("has_electron_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.ELECTRON.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.ELECTRON_ARMOR.boots().get())
                .define('B', ModItems.ELECTRON.get())
                .pattern("B B")
                .pattern("B B")
                .unlockedBy("has_electron_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.ELECTRON.get()).build()))
                .save(consumer);
        //ここまでで一種類
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.VANADIUM_ALLOY_ARMOR.helmet().get())
                .define('B', ModItems.VANADIUM_ALLOY.get())
                .pattern("BBB")
                .pattern("B B")
                .unlockedBy("has_vanadium_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.VANADIUM_ALLOY.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.VANADIUM_ALLOY_ARMOR.chestplate().get())
                .define('B', ModItems.VANADIUM_ALLOY.get())
                .pattern("B B")
                .pattern("BBB")
                .pattern("BBB")
                .unlockedBy("has_vanadium_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.VANADIUM_ALLOY.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.VANADIUM_ALLOY_ARMOR.leggings().get())
                .define('B', ModItems.VANADIUM_ALLOY.get())
                .pattern("BBB")
                .pattern("B B")
                .pattern("B B")
                .unlockedBy("has_vanadium_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.VANADIUM_ALLOY.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.VANADIUM_ALLOY_ARMOR.boots().get())
                .define('B', ModItems.VANADIUM_ALLOY.get())
                .pattern("B B")
                .pattern("B B")
                .unlockedBy("has_vanadium_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.VANADIUM_ALLOY.get()).build()))
                .save(consumer);


        //網
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.WOODEN_NET.get())
                .define('B', Items.STRING)
                .define('C', Items.OAK_PLANKS)
                .define('E', Items.STICK)
                .pattern("BB")
                .pattern("C ")
                .pattern("E ")
                .unlockedBy("has_stick", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, Items.STICK).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.IRON_NET.get())
                .define('B', Items.STRING)
                .define('C', Items.IRON_INGOT)
                .define('E', Items.STICK)
                .pattern("BB")
                .pattern("C ")
                .pattern("E ")
                .unlockedBy("has_stick", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, Items.STICK).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.DIAMOND_NET.get())
                .define('B', Items.STRING)
                .define('C', Items.DIAMOND)
                .define('E', Items.STICK)
                .pattern("BB")
                .pattern("C ")
                .pattern("E ")
                .unlockedBy("has_stick", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, Items.STICK).build()))
                .save(consumer);
        //ここまでで一種類

        //木材
        planksFromLog(ModBlocks.CABERNET_SAUVIGNON.planks().get(), ModItemTags.Items.CABERNET_SAUVIGNON_LOGS,4);
        woodFromLogs(ModBlocks.CABERNET_SAUVIGNON.wood().get(), ModBlocks.CABERNET_SAUVIGNON.log().get());
        woodFromLogs(ModBlocks.CABERNET_SAUVIGNON.strippedWood().get(), ModBlocks.CABERNET_SAUVIGNON.strippedLog().get());

        //ShapelessRecipeBuilder.shapeless(this.items, RecipeCategory.MISC, ModBlocks.CABERNET_SAUVIGNON_BUTTON.get())
        //        .requires(ModBlocks.CABERNET_SAUVIGNON.planks().get())
        //        .unlockedBy("has_cabernet_sauvignon_planks", inventoryTrigger(ItemPredicate.Builder.item()
        //                .of(this.items, ModBlocks.CABERNET_SAUVIGNON.planks().get()).build()))
        //        .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.CABERNET_SAUVIGNON.door().get(),3)
                .define('B', ModBlocks.CABERNET_SAUVIGNON.planks().get())
                .pattern("BB")
                .pattern("BB")
                .pattern("BB")
                .unlockedBy("has_cabernet_sauvignon_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.CABERNET_SAUVIGNON.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.CABERNET_SAUVIGNON.fence().get(),3)
                .define('B', ModBlocks.CABERNET_SAUVIGNON.planks().get())
                .define('E', Items.STICK)
                .pattern("BEB")
                .pattern("BEB")
                .unlockedBy("has_cabernet_sauvignon_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.CABERNET_SAUVIGNON.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.CABERNET_SAUVIGNON.fenceGate().get())
                .define('E', ModBlocks.CABERNET_SAUVIGNON.planks().get())
                .define('B', Items.STICK)
                .pattern("BEB")
                .pattern("BEB")
                .unlockedBy("has_cabernet_sauvignon_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.CABERNET_SAUVIGNON.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.CABERNET_SAUVIGNON.pressurePlate().get())
                .define('E', ModBlocks.CABERNET_SAUVIGNON.planks().get())
                .pattern("EE")
                .unlockedBy("has_cabernet_sauvignon_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.CABERNET_SAUVIGNON.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.CABERNET_SAUVIGNON.slab().get(),6)
                .define('E', ModBlocks.CABERNET_SAUVIGNON.planks().get())
                .pattern("EEE")
                .unlockedBy("has_cabernet_sauvignon_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.CABERNET_SAUVIGNON.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.CABERNET_SAUVIGNON.stairs().get(),4)
                .define('E', ModBlocks.CABERNET_SAUVIGNON.planks().get())
                .pattern("E  ")
                .pattern("EE ")
                .pattern("EEE")
                .unlockedBy("has_cabernet_sauvignon_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.CABERNET_SAUVIGNON.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.CABERNET_SAUVIGNON.trapdoor().get(),2)
                .define('E', ModBlocks.CABERNET_SAUVIGNON.planks().get())
                .pattern("EEE")
                .pattern("EEE")
                .unlockedBy("has_cabernet_sauvignon_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.CABERNET_SAUVIGNON.planks().get()).build()))
                .save(consumer);
        //ここまでで一種類

        planksFromLog(ModBlocks.MAPLE.planks().get(), ModItemTags.Items.MAPLE_LOGS,4);
        woodFromLogs(ModBlocks.MAPLE.wood().get(), ModBlocks.MAPLE.log().get());
        woodFromLogs(ModBlocks.MAPLE.strippedWood().get(), ModBlocks.MAPLE.strippedLog().get());

        //ShapelessRecipeBuilder.shapeless(this.items, RecipeCategory.MISC, ModBlocks.MAPLE_BUTTON.get())
        //        .requires(ModBlocks.MAPLE.planks().get())
        //        .unlockedBy("has_maple_planks", inventoryTrigger(ItemPredicate.Builder.item()
        //                .of(this.items, ModBlocks.MAPLE.planks().get()).build()))
        //        .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.MAPLE.door().get(),3)
                .define('B', ModBlocks.MAPLE.planks().get())
                .pattern("BB")
                .pattern("BB")
                .pattern("BB")
                .unlockedBy("has_maple_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.MAPLE.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.MAPLE.fence().get(),3)
                .define('B', ModBlocks.MAPLE.planks().get())
                .define('E', Items.STICK)
                .pattern("BEB")
                .pattern("BEB")
                .unlockedBy("has_maple_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.MAPLE.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.MAPLE.fenceGate().get())
                .define('E', ModBlocks.MAPLE.planks().get())
                .define('B', Items.STICK)
                .pattern("BEB")
                .pattern("BEB")
                .unlockedBy("has_maple_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.MAPLE.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.MAPLE.pressurePlate().get())
                .define('E', ModBlocks.MAPLE.planks().get())
                .pattern("EE")
                .unlockedBy("has_maple_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.MAPLE.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.MAPLE.slab().get(),6)
                .define('E', ModBlocks.MAPLE.planks().get())
                .pattern("EEE")
                .unlockedBy("has_maple_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.MAPLE.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.MAPLE.stairs().get(),4)
                .define('E', ModBlocks.MAPLE.planks().get())
                .pattern("E  ")
                .pattern("EE ")
                .pattern("EEE")
                .unlockedBy("has_maple_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.MAPLE.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.MAPLE.trapdoor().get(),2)
                .define('E', ModBlocks.MAPLE.planks().get())
                .pattern("EEE")
                .pattern("EEE")
                .unlockedBy("has_maple_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.MAPLE.planks().get()).build()))
                .save(consumer);
        //ここまでで一種類

        planksFromLog(ModBlocks.CHERRY.planks().get(), ModItemTags.Items.CHERRY_LOGS,4);
        woodFromLogs(ModBlocks.CHERRY.wood().get(), ModBlocks.CHERRY.log().get());
        woodFromLogs(ModBlocks.CHERRY.strippedWood().get(), ModBlocks.CHERRY.strippedLog().get());

        //ShapelessRecipeBuilder.shapeless(this.items, RecipeCategory.MISC, ModBlocks.CHERRY_BUTTON.get())
        //        .requires(ModBlocks.CHERRY.planks().get())
        //        .unlockedBy("has_cherry_planks", inventoryTrigger(ItemPredicate.Builder.item()
        //                .of(this.items, ModBlocks.CHERRY.planks().get()).build()))
        //        .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.CHERRY.door().get(),3)
                .define('B', ModBlocks.CHERRY.planks().get())
                .pattern("BB")
                .pattern("BB")
                .pattern("BB")
                .unlockedBy("has_cherry_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.CHERRY.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.CHERRY.fence().get(),3)
                .define('B', ModBlocks.CHERRY.planks().get())
                .define('E', Items.STICK)
                .pattern("BEB")
                .pattern("BEB")
                .unlockedBy("has_cherry_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.CHERRY.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.CHERRY.fenceGate().get())
                .define('E', ModBlocks.CHERRY.planks().get())
                .define('B', Items.STICK)
                .pattern("BEB")
                .pattern("BEB")
                .unlockedBy("has_cherry_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.CHERRY.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.CHERRY.pressurePlate().get())
                .define('E', ModBlocks.CHERRY.planks().get())
                .pattern("EE")
                .unlockedBy("has_cherry_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.CHERRY.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.CHERRY.slab().get(),6)
                .define('E', ModBlocks.CHERRY.planks().get())
                .pattern("EEE")
                .unlockedBy("has_cherry_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.CHERRY.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.CHERRY.stairs().get(),4)
                .define('E', ModBlocks.CHERRY.planks().get())
                .pattern("E  ")
                .pattern("EE ")
                .pattern("EEE")
                .unlockedBy("has_cherry_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.CHERRY.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.CHERRY.trapdoor().get(),2)
                .define('E', ModBlocks.CHERRY.planks().get())
                .pattern("EEE")
                .pattern("EEE")
                .unlockedBy("has_cherry_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.CHERRY.planks().get()).build()))
                .save(consumer);
        //ここまでで一種類

        planksFromLog(ModBlocks.BANANA.planks().get(), ModItemTags.Items.BANANA_LOGS,4);
        woodFromLogs(ModBlocks.BANANA.wood().get(), ModBlocks.BANANA.log().get());
        woodFromLogs(ModBlocks.BANANA.strippedWood().get(), ModBlocks.BANANA.strippedLog().get());

        //ShapelessRecipeBuilder.shapeless(this.items, RecipeCategory.MISC, ModBlocks.BANANA_BUTTON.get())
        //        .requires(ModBlocks.BANANA.planks().get())
        //        .unlockedBy("has_banana_planks", inventoryTrigger(ItemPredicate.Builder.item()
        //                .of(this.items, ModBlocks.BANANA.planks().get()).build()))
        //        .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.BANANA.door().get(),3)
                .define('B', ModBlocks.BANANA.planks().get())
                .pattern("BB")
                .pattern("BB")
                .pattern("BB")
                .unlockedBy("has_banana_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.BANANA.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.BANANA.fence().get(),3)
                .define('B', ModBlocks.BANANA.planks().get())
                .define('E', Items.STICK)
                .pattern("BEB")
                .pattern("BEB")
                .unlockedBy("has_banana_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.BANANA.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.BANANA.fenceGate().get())
                .define('E', ModBlocks.BANANA.planks().get())
                .define('B', Items.STICK)
                .pattern("BEB")
                .pattern("BEB")
                .unlockedBy("has_banana_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.BANANA.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.BANANA.pressurePlate().get())
                .define('E', ModBlocks.BANANA.planks().get())
                .pattern("EE")
                .unlockedBy("has_banana_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.BANANA.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.BANANA.slab().get(),6)
                .define('E', ModBlocks.BANANA.planks().get())
                .pattern("EEE")
                .unlockedBy("has_banana_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.BANANA.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.BANANA.stairs().get(),4)
                .define('E', ModBlocks.BANANA.planks().get())
                .pattern("E  ")
                .pattern("EE ")
                .pattern("EEE")
                .unlockedBy("has_banana_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.BANANA.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.BANANA.trapdoor().get(),2)
                .define('E', ModBlocks.BANANA.planks().get())
                .pattern("EEE")
                .pattern("EEE")
                .unlockedBy("has_banana_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.BANANA.planks().get()).build()))
                .save(consumer);
        //ここまでで一種類

        planksFromLog(ModBlocks.COCONUT.planks().get(), ModItemTags.Items.COCONUT_LOGS,4);
        woodFromLogs(ModBlocks.COCONUT.wood().get(), ModBlocks.COCONUT.log().get());
        woodFromLogs(ModBlocks.COCONUT.strippedWood().get(), ModBlocks.COCONUT.strippedLog().get());

        //ShapelessRecipeBuilder.shapeless(this.items, RecipeCategory.MISC, ModBlocks.COCONUT_BUTTON.get())
        //        .requires(ModBlocks.COCONUT.planks().get())
        //        .unlockedBy("has_coconut_planks", inventoryTrigger(ItemPredicate.Builder.item()
        //                .of(this.items, ModBlocks.COCONUT.planks().get()).build()))
        //        .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.COCONUT.door().get(),3)
                .define('B', ModBlocks.COCONUT.planks().get())
                .pattern("BB")
                .pattern("BB")
                .pattern("BB")
                .unlockedBy("has_coconut_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.COCONUT.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.COCONUT.fence().get(),3)
                .define('B', ModBlocks.COCONUT.planks().get())
                .define('E', Items.STICK)
                .pattern("BEB")
                .pattern("BEB")
                .unlockedBy("has_coconut_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.COCONUT.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.COCONUT.fenceGate().get())
                .define('E', ModBlocks.COCONUT.planks().get())
                .define('B', Items.STICK)
                .pattern("BEB")
                .pattern("BEB")
                .unlockedBy("has_coconut_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.COCONUT.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.COCONUT.pressurePlate().get())
                .define('E', ModBlocks.COCONUT.planks().get())
                .pattern("EE")
                .unlockedBy("has_coconut_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.COCONUT.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.COCONUT.slab().get(),6)
                .define('E', ModBlocks.COCONUT.planks().get())
                .pattern("EEE")
                .unlockedBy("has_coconut_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.COCONUT.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.COCONUT.stairs().get(),4)
                .define('E', ModBlocks.COCONUT.planks().get())
                .pattern("E  ")
                .pattern("EE ")
                .pattern("EEE")
                .unlockedBy("has_coconut_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.COCONUT.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.COCONUT.trapdoor().get(),2)
                .define('E', ModBlocks.COCONUT.planks().get())
                .pattern("EEE")
                .pattern("EEE")
                .unlockedBy("has_coconut_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.COCONUT.planks().get()).build()))
                .save(consumer);
        //ここまでで一種類

        planksFromLog(ModBlocks.PEACH.planks().get(), ModItemTags.Items.PEACH_LOGS,4);
        woodFromLogs(ModBlocks.PEACH.wood().get(), ModBlocks.PEACH.log().get());
        woodFromLogs(ModBlocks.PEACH.strippedWood().get(), ModBlocks.PEACH.strippedLog().get());

        //ShapelessRecipeBuilder.shapeless(this.items, RecipeCategory.MISC, ModBlocks.PEACH_BUTTON.get())
        //        .requires(ModBlocks.PEACH.planks().get())
        //        .unlockedBy("has_peach_planks", inventoryTrigger(ItemPredicate.Builder.item()
        //                .of(this.items, ModBlocks.PEACH.planks().get()).build()))
        //        .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.PEACH.door().get(),3)
                .define('B', ModBlocks.PEACH.planks().get())
                .pattern("BB")
                .pattern("BB")
                .pattern("BB")
                .unlockedBy("has_peach_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.PEACH.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.PEACH.fence().get(),3)
                .define('B', ModBlocks.PEACH.planks().get())
                .define('E', Items.STICK)
                .pattern("BEB")
                .pattern("BEB")
                .unlockedBy("has_peach_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.PEACH.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.PEACH.fenceGate().get())
                .define('E', ModBlocks.PEACH.planks().get())
                .define('B', Items.STICK)
                .pattern("BEB")
                .pattern("BEB")
                .unlockedBy("has_peach_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.PEACH.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.PEACH.pressurePlate().get())
                .define('E', ModBlocks.PEACH.planks().get())
                .pattern("EE")
                .unlockedBy("has_peach_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.PEACH.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.PEACH.slab().get(),6)
                .define('E', ModBlocks.PEACH.planks().get())
                .pattern("EEE")
                .unlockedBy("has_peach_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.PEACH.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.PEACH.stairs().get(),4)
                .define('E', ModBlocks.PEACH.planks().get())
                .pattern("E  ")
                .pattern("EE ")
                .pattern("EEE")
                .unlockedBy("has_peach_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.PEACH.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.PEACH.trapdoor().get(),2)
                .define('E', ModBlocks.PEACH.planks().get())
                .pattern("EEE")
                .pattern("EEE")
                .unlockedBy("has_peach_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.PEACH.planks().get()).build()))
                .save(consumer);
        //ここまでで一種類

        planksFromLog(ModBlocks.ALMOND.planks().get(), ModItemTags.Items.ALMOND_LOGS,4);
        woodFromLogs(ModBlocks.ALMOND.wood().get(), ModBlocks.ALMOND.log().get());
        woodFromLogs(ModBlocks.ALMOND.strippedWood().get(), ModBlocks.ALMOND.strippedLog().get());

        //ShapelessRecipeBuilder.shapeless(this.items, RecipeCategory.MISC, ModBlocks.ALMOND_BUTTON.get())
        //        .requires(ModBlocks.ALMOND.planks().get())
        //        .unlockedBy("has_almond_planks", inventoryTrigger(ItemPredicate.Builder.item()
        //                .of(this.items, ModBlocks.ALMOND.planks().get()).build()))
        //        .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.ALMOND.door().get(),3)
                .define('B', ModBlocks.ALMOND.planks().get())
                .pattern("BB")
                .pattern("BB")
                .pattern("BB")
                .unlockedBy("has_almond_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.ALMOND.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.ALMOND.fence().get(),3)
                .define('B', ModBlocks.ALMOND.planks().get())
                .define('E', Items.STICK)
                .pattern("BEB")
                .pattern("BEB")
                .unlockedBy("has_almond_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.ALMOND.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.ALMOND.fenceGate().get())
                .define('E', ModBlocks.ALMOND.planks().get())
                .define('B', Items.STICK)
                .pattern("BEB")
                .pattern("BEB")
                .unlockedBy("has_almond_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.ALMOND.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.ALMOND.pressurePlate().get())
                .define('E', ModBlocks.ALMOND.planks().get())
                .pattern("EE")
                .unlockedBy("has_almond_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.ALMOND.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.ALMOND.slab().get(),6)
                .define('E', ModBlocks.ALMOND.planks().get())
                .pattern("EEE")
                .unlockedBy("has_almond_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.ALMOND.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.ALMOND.stairs().get(),4)
                .define('E', ModBlocks.ALMOND.planks().get())
                .pattern("E  ")
                .pattern("EE ")
                .pattern("EEE")
                .unlockedBy("has_almond_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.ALMOND.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.ALMOND.trapdoor().get(),2)
                .define('E', ModBlocks.ALMOND.planks().get())
                .pattern("EEE")
                .pattern("EEE")
                .unlockedBy("has_almond_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.ALMOND.planks().get()).build()))
                .save(consumer);
        //ここまでで一種類

        planksFromLog(ModBlocks.DURIAN.planks().get(), ModItemTags.Items.DURIAN_LOGS,4);
        woodFromLogs(ModBlocks.DURIAN.wood().get(), ModBlocks.DURIAN.log().get());
        woodFromLogs(ModBlocks.DURIAN.strippedWood().get(), ModBlocks.DURIAN.strippedLog().get());

        //ShapelessRecipeBuilder.shapeless(this.items, RecipeCategory.MISC, ModBlocks.DURIAN_BUTTON.get())
        //        .requires(ModBlocks.DURIAN.planks().get())
        //        .unlockedBy("has_durian_planks", inventoryTrigger(ItemPredicate.Builder.item()
        //                .of(this.items, ModBlocks.DURIAN.planks().get()).build()))
        //        .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.DURIAN.door().get(),3)
                .define('B', ModBlocks.DURIAN.planks().get())
                .pattern("BB")
                .pattern("BB")
                .pattern("BB")
                .unlockedBy("has_durian_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.DURIAN.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.DURIAN.fence().get(),3)
                .define('B', ModBlocks.DURIAN.planks().get())
                .define('E', Items.STICK)
                .pattern("BEB")
                .pattern("BEB")
                .unlockedBy("has_durian_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.DURIAN.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.DURIAN.fenceGate().get())
                .define('E', ModBlocks.DURIAN.planks().get())
                .define('B', Items.STICK)
                .pattern("BEB")
                .pattern("BEB")
                .unlockedBy("has_durian_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.DURIAN.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.DURIAN.pressurePlate().get())
                .define('E', ModBlocks.DURIAN.planks().get())
                .pattern("EE")
                .unlockedBy("has_durian_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.DURIAN.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.DURIAN.slab().get(),6)
                .define('E', ModBlocks.DURIAN.planks().get())
                .pattern("EEE")
                .unlockedBy("has_durian_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.DURIAN.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.DURIAN.stairs().get(),4)
                .define('E', ModBlocks.DURIAN.planks().get())
                .pattern("E  ")
                .pattern("EE ")
                .pattern("EEE")
                .unlockedBy("has_durian_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.DURIAN.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.DURIAN.trapdoor().get(),2)
                .define('E', ModBlocks.DURIAN.planks().get())
                .pattern("EEE")
                .pattern("EEE")
                .unlockedBy("has_durian_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.DURIAN.planks().get()).build()))
                .save(consumer);
        //ここまでで一種類

        planksFromLog(ModBlocks.PLUM.planks().get(), ModItemTags.Items.PLUM_LOGS,4);
        woodFromLogs(ModBlocks.PLUM.wood().get(), ModBlocks.PLUM.log().get());
        woodFromLogs(ModBlocks.PLUM.strippedWood().get(), ModBlocks.PLUM.strippedLog().get());

        //ShapelessRecipeBuilder.shapeless(this.items, RecipeCategory.MISC, ModBlocks.PLUM_BUTTON.get())
        //        .requires(ModBlocks.PLUM.planks().get())
        //        .unlockedBy("has_plum_planks", inventoryTrigger(ItemPredicate.Builder.item()
        //                .of(this.items, ModBlocks.PLUM.planks().get()).build()))
        //        .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.PLUM.door().get(),3)
                .define('B', ModBlocks.PLUM.planks().get())
                .pattern("BB")
                .pattern("BB")
                .pattern("BB")
                .unlockedBy("has_plum_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.PLUM.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.PLUM.fence().get(),3)
                .define('B', ModBlocks.PLUM.planks().get())
                .define('E', Items.STICK)
                .pattern("BEB")
                .pattern("BEB")
                .unlockedBy("has_plum_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.PLUM.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.PLUM.fenceGate().get())
                .define('E', ModBlocks.PLUM.planks().get())
                .define('B', Items.STICK)
                .pattern("BEB")
                .pattern("BEB")
                .unlockedBy("has_plum_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.PLUM.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.PLUM.pressurePlate().get())
                .define('E', ModBlocks.PLUM.planks().get())
                .pattern("EE")
                .unlockedBy("has_plum_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.PLUM.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.PLUM.slab().get(),6)
                .define('E', ModBlocks.PLUM.planks().get())
                .pattern("EEE")
                .unlockedBy("has_plum_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.PLUM.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.PLUM.stairs().get(),4)
                .define('E', ModBlocks.PLUM.planks().get())
                .pattern("E  ")
                .pattern("EE ")
                .pattern("EEE")
                .unlockedBy("has_plum_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.PLUM.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.PLUM.trapdoor().get(),2)
                .define('E', ModBlocks.PLUM.planks().get())
                .pattern("EEE")
                .pattern("EEE")
                .unlockedBy("has_plum_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.PLUM.planks().get()).build()))
                .save(consumer);
        //ここまでで一種類

        planksFromLog(ModBlocks.COLA.planks().get(), ModItemTags.Items.COLA_LOGS,4);
        woodFromLogs(ModBlocks.COLA.wood().get(), ModBlocks.COLA.log().get());
        woodFromLogs(ModBlocks.COLA.strippedWood().get(), ModBlocks.COLA.strippedLog().get());

        //ShapelessRecipeBuilder.shapeless(this.items, RecipeCategory.MISC, ModBlocks.COLA_BUTTON.get())
        //        .requires(ModBlocks.COLA.planks().get())
        //        .unlockedBy("has_cola_planks", inventoryTrigger(ItemPredicate.Builder.item()
        //                .of(this.items, ModBlocks.COLA.planks().get()).build()))
        //        .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.COLA.door().get(),3)
                .define('B', ModBlocks.COLA.planks().get())
                .pattern("BB")
                .pattern("BB")
                .pattern("BB")
                .unlockedBy("has_cola_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.COLA.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.COLA.fence().get(),3)
                .define('B', ModBlocks.COLA.planks().get())
                .define('E', Items.STICK)
                .pattern("BEB")
                .pattern("BEB")
                .unlockedBy("has_cola_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.COLA.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.COLA.fenceGate().get())
                .define('E', ModBlocks.COLA.planks().get())
                .define('B', Items.STICK)
                .pattern("BEB")
                .pattern("BEB")
                .unlockedBy("has_cola_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.COLA.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.COLA.pressurePlate().get())
                .define('E', ModBlocks.COLA.planks().get())
                .pattern("EE")
                .unlockedBy("has_cola_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.COLA.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.COLA.slab().get(),6)
                .define('E', ModBlocks.COLA.planks().get())
                .pattern("EEE")
                .unlockedBy("has_cola_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.COLA.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.COLA.stairs().get(),4)
                .define('E', ModBlocks.COLA.planks().get())
                .pattern("E  ")
                .pattern("EE ")
                .pattern("EEE")
                .unlockedBy("has_cola_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.COLA.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.COLA.trapdoor().get(),2)
                .define('E', ModBlocks.COLA.planks().get())
                .pattern("EEE")
                .pattern("EEE")
                .unlockedBy("has_cola_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.COLA.planks().get()).build()))
                .save(consumer);
        //ここまでで一種類

        planksFromLog(ModBlocks.LEMON.planks().get(), ModItemTags.Items.LEMON_LOGS,4);
        woodFromLogs(ModBlocks.LEMON.wood().get(), ModBlocks.LEMON.log().get());
        woodFromLogs(ModBlocks.LEMON.strippedWood().get(), ModBlocks.LEMON.strippedLog().get());

        //ShapelessRecipeBuilder.shapeless(this.items, RecipeCategory.MISC, ModBlocks.LEMON_BUTTON.get())
        //        .requires(ModBlocks.LEMON.planks().get())
        //        .unlockedBy("has_lemon_planks", inventoryTrigger(ItemPredicate.Builder.item()
        //                .of(this.items, ModBlocks.LEMON.planks().get()).build()))
        //        .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.LEMON.door().get(),3)
                .define('B', ModBlocks.LEMON.planks().get())
                .pattern("BB")
                .pattern("BB")
                .pattern("BB")
                .unlockedBy("has_lemon_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.LEMON.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.LEMON.fence().get(),3)
                .define('B', ModBlocks.LEMON.planks().get())
                .define('E', Items.STICK)
                .pattern("BEB")
                .pattern("BEB")
                .unlockedBy("has_lemon_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.LEMON.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.LEMON.fenceGate().get())
                .define('E', ModBlocks.LEMON.planks().get())
                .define('B', Items.STICK)
                .pattern("BEB")
                .pattern("BEB")
                .unlockedBy("has_lemon_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.LEMON.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.LEMON.pressurePlate().get())
                .define('E', ModBlocks.LEMON.planks().get())
                .pattern("EE")
                .unlockedBy("has_lemon_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.LEMON.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.LEMON.slab().get(),6)
                .define('E', ModBlocks.LEMON.planks().get())
                .pattern("EEE")
                .unlockedBy("has_lemon_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.LEMON.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.LEMON.stairs().get(),4)
                .define('E', ModBlocks.LEMON.planks().get())
                .pattern("E  ")
                .pattern("EE ")
                .pattern("EEE")
                .unlockedBy("has_lemon_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.LEMON.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.LEMON.trapdoor().get(),2)
                .define('E', ModBlocks.LEMON.planks().get())
                .pattern("EEE")
                .pattern("EEE")
                .unlockedBy("has_lemon_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.LEMON.planks().get()).build()))
                .save(consumer);
        //ここまでで一種類

        planksFromLog(ModBlocks.CINNAMON.planks().get(), ModItemTags.Items.CINNAMON_LOGS,4);
        woodFromLogs(ModBlocks.CINNAMON.wood().get(), ModBlocks.CINNAMON.log().get());
        woodFromLogs(ModBlocks.CINNAMON.strippedWood().get(), ModBlocks.CINNAMON.strippedLog().get());

        //ShapelessRecipeBuilder.shapeless(this.items, RecipeCategory.MISC, ModBlocks.CINNAMON_BUTTON.get())
        //        .requires(ModBlocks.CINNAMON.planks().get())
        //        .unlockedBy("has_cinnamon_planks", inventoryTrigger(ItemPredicate.Builder.item()
        //                .of(this.items, ModBlocks.CINNAMON.planks().get()).build()))
        //        .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.CINNAMON.door().get(),3)
                .define('B', ModBlocks.CINNAMON.planks().get())
                .pattern("BB")
                .pattern("BB")
                .pattern("BB")
                .unlockedBy("has_cinnamon_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.CINNAMON.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.CINNAMON.fence().get(),3)
                .define('B', ModBlocks.CINNAMON.planks().get())
                .define('E', Items.STICK)
                .pattern("BEB")
                .pattern("BEB")
                .unlockedBy("has_cinnamon_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.CINNAMON.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.CINNAMON.fenceGate().get())
                .define('E', ModBlocks.CINNAMON.planks().get())
                .define('B', Items.STICK)
                .pattern("BEB")
                .pattern("BEB")
                .unlockedBy("has_cinnamon_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.CINNAMON.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.CINNAMON.pressurePlate().get())
                .define('E', ModBlocks.CINNAMON.planks().get())
                .pattern("EE")
                .unlockedBy("has_cinnamon_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.CINNAMON.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.CINNAMON.slab().get(),6)
                .define('E', ModBlocks.CINNAMON.planks().get())
                .pattern("EEE")
                .unlockedBy("has_cinnamon_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.CINNAMON.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.CINNAMON.stairs().get(),4)
                .define('E', ModBlocks.CINNAMON.planks().get())
                .pattern("E  ")
                .pattern("EE ")
                .pattern("EEE")
                .unlockedBy("has_cinnamon_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.CINNAMON.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.CINNAMON.trapdoor().get(),2)
                .define('E', ModBlocks.CINNAMON.planks().get())
                .pattern("EEE")
                .pattern("EEE")
                .unlockedBy("has_cinnamon_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.CINNAMON.planks().get()).build()))
                .save(consumer);



        planksFromLog(ModBlocks.COFFEE.planks().get(), ModItemTags.Items.COFFEE_LOGS,4);
        woodFromLogs(ModBlocks.COFFEE.wood().get(), ModBlocks.COFFEE.log().get());
        woodFromLogs(ModBlocks.COFFEE.strippedWood().get(), ModBlocks.COFFEE.strippedLog().get());

        //ShapelessRecipeBuilder.shapeless(this.items, RecipeCategory.MISC, ModBlocks.COFFEE_BUTTON.get())
        //        .requires(ModBlocks.COFFEE.planks().get())
        //        .unlockedBy("has_COFFEE_planks", inventoryTrigger(ItemPredicate.Builder.item()
        //                .of(this.items, ModBlocks.COFFEE.planks().get()).build()))
        //        .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.COFFEE.door().get(),3)
                .define('B', ModBlocks.COFFEE.planks().get())
                .pattern("BB")
                .pattern("BB")
                .pattern("BB")
                .unlockedBy("has_coffee_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.COFFEE.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.COFFEE.fence().get(),3)
                .define('B', ModBlocks.COFFEE.planks().get())
                .define('E', Items.STICK)
                .pattern("BEB")
                .pattern("BEB")
                .unlockedBy("has_coffee_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.COFFEE.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.COFFEE.fenceGate().get())
                .define('E', ModBlocks.COFFEE.planks().get())
                .define('B', Items.STICK)
                .pattern("BEB")
                .pattern("BEB")
                .unlockedBy("has_coffee_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.COFFEE.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.COFFEE.pressurePlate().get())
                .define('E', ModBlocks.COFFEE.planks().get())
                .pattern("EE")
                .unlockedBy("has_coffee_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.COFFEE.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.COFFEE.slab().get(),6)
                .define('E', ModBlocks.COFFEE.planks().get())
                .pattern("EEE")
                .unlockedBy("has_coffee_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.COFFEE.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.COFFEE.stairs().get(),4)
                .define('E', ModBlocks.COFFEE.planks().get())
                .pattern("E  ")
                .pattern("EE ")
                .pattern("EEE")
                .unlockedBy("has_coffee_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.COFFEE.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.COFFEE.trapdoor().get(),2)
                .define('E', ModBlocks.COFFEE.planks().get())
                .pattern("EEE")
                .pattern("EEE")
                .unlockedBy("has_coffee_planks", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModBlocks.COFFEE.planks().get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.RAW_COFFEE_BLOCK.get())
                .define('B', ModItems.ROW_COFFEE_BEANS.get())
                .pattern("BBB")
                .pattern("BBB")
                .pattern("BBB")
                .unlockedBy("has_raw_coffee_beans", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.ROW_COFFEE_BEANS.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.COFFEE_BLOCK.get())
                .define('B', ModItems.COFFEE_BEANS.get())
                .pattern("BBB")
                .pattern("BBB")
                .pattern("BBB")
                .unlockedBy("has_raw_coffee_beans", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.ROW_COFFEE_BEANS.get()).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModBlocks.MUSK_COFFEE_BLOCK.get())
                .define('B', ModItems.MUSK_COFFEE_BEANS.get())
                .pattern("BBB")
                .pattern("BBB")
                .pattern("BBB")
                .unlockedBy("has_raw_coffee_beans", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.ROW_COFFEE_BEANS.get()).build()))
                .save(consumer);


        //サンドウィッチ
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.TOMATO_SAND.get())
                .define('B', Items.BREAD)
                .define('E', ModItems.TOMATO.get())
                .pattern("B")
                .pattern("E")
                .pattern("B")
                .unlockedBy("has_bread", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, Items.BREAD).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.BANANA_SAND.get())
                .define('B', Items.BREAD)
                .define('E', ModItems.BANANA.get())
                .pattern("B")
                .pattern("E")
                .pattern("B")
                .unlockedBy("has_bread", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, Items.BREAD).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.PEACH_SAND.get())
                .define('B', Items.BREAD)
                .define('E', ModItems.PEACH.get())
                .pattern("B")
                .pattern("E")
                .pattern("B")
                .unlockedBy("has_bread", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, Items.BREAD).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.APPLE_SAND.get())
                .define('B', Items.BREAD)
                .define('E', Items.APPLE)
                .pattern("B")
                .pattern("E")
                .pattern("B")
                .unlockedBy("has_bread", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, Items.BREAD).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.GRAPE_SAND.get())
                .define('B', Items.BREAD)
                .define('E', ModItems.GRAPE.get())
                .pattern("B")
                .pattern("E")
                .pattern("B")
                .unlockedBy("has_bread", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, Items.BREAD).build()))
                .save(consumer);

        //特殊アイテム
        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.REVERSAL.get())
                .define('B', Items.ARROW)
                .define('E', Items.BOOK)
                .pattern(" B ")
                .pattern("BEB")
                .pattern(" B ")
                .unlockedBy("has_bread", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, Items.BOOK).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.GOLEM_SUMMON.get())
                .define('B', Items.DIRT)
                .define('E', Items.BOOK)
                .pattern(" B ")
                .pattern("BEB")
                .pattern(" B ")
                .unlockedBy("has_bread", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, Items.BOOK).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.ENDER_SPELL.get())
                .define('B', Items.ENDER_PEARL)
                .define('E', Items.BOOK)
                .pattern("B")
                .pattern("E")
                .pattern("B")
                .unlockedBy("has_bread", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, Items.BOOK).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.SOUL_SPELL.get())
                .define('B', Items.SOUL_SAND)
                .define('E', Items.BOOK)
                .pattern(" B ")
                .pattern("BEB")
                .pattern(" B ")
                .unlockedBy("has_bread", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, Items.BOOK).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.SHIELD_CAST.get())
                .define('B', Items.SHIELD)
                .define('E', Items.BOOK)
                .pattern("B")
                .pattern("E")
                .pattern("B")
                .unlockedBy("has_bread", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, Items.BOOK).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.WEB_SHOOTER.get())
                .define('B', Items.IRON_PICKAXE)
                .define('E', Items.STRING)
                .define('C', Items.CROSSBOW)
                .pattern("B")
                .pattern("E")
                .pattern("C")
                .unlockedBy("has_iron_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, Items.IRON_INGOT).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.TONBOKIRI.get())
                .define('B', ModItems.STAINLESS.get())
                .define('E', Items.STICK)
                .define('D', ModItems.DRAGONFLY_WINGS.get())
                .pattern(" DB")
                .pattern(" ED")
                .pattern("E  ")
                .unlockedBy("has_stainless_ingot", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, ModItems.STAINLESS.get()).build()))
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
                .define('B', Blocks.WHITE_WOOL)
                .define('E', Blocks.CAMPFIRE)
                .define('D', Items.OAK_BOAT)
                .pattern("B")
                .pattern("E")
                .pattern("D")
                .unlockedBy("has_boat", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, Items.OAK_BOAT).build()))
                .save(consumer);

        ShapedRecipeBuilder.shaped(this.items, RecipeCategory.MISC, ModItems.FLY_CHEST_BOAT.get())
                .define('B', Blocks.WHITE_WOOL)
                .define('E', Blocks.CAMPFIRE)
                .define('D', Items.OAK_CHEST_BOAT)
                .pattern("B")
                .pattern("E")
                .pattern("D")
                .unlockedBy("has_boat", inventoryTrigger(ItemPredicate.Builder.item()
                        .of(this.items, Items.OAK_CHEST_BOAT).build()))
                .save(consumer);


    }

    /** データ生成での実行用 */
    public static class Runner extends RecipeProvider.Runner {
        public Runner(net.minecraft.data.PackOutput output, java.util.concurrent.CompletableFuture<net.minecraft.core.HolderLookup.Provider> registries) {
            super(output, registries);
        }

        @Override
        protected RecipeProvider createRecipeProvider(net.minecraft.core.HolderLookup.Provider registries, RecipeOutput output) {
            return new ModRecipeProvider(registries, output);
        }

        @Override
        public String getName() {
            return "PochiMod Recipes";
        }
    }
}
