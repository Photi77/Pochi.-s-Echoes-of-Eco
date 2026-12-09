package net.pochi.pochimod.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.*;
import net.pochi.pochimod.ferm.CropNutrientRegistry;
import net.pochi.pochimod.item.food.FoodQualityHelper;
import net.pochi.pochimod.nutrition.FoodNutritionData;
import net.pochi.pochimod.nutrition.FoodNutritionHelper;
import net.pochi.pochimod.nutrition.FoodNutritionRegistry;

import java.util.List;

public class QualityShapelessRecipe extends ShapelessRecipe {

    // Store locally so the serializer codec can access them
    private final ItemStackTemplate result;
    private final List<Ingredient> ingredients;

    public QualityShapelessRecipe(Recipe.CommonInfo commonInfo, CraftingRecipe.CraftingBookInfo bookInfo,
                                  ItemStackTemplate result, List<Ingredient> ingredients) {
        super(commonInfo, bookInfo, result, ingredients);
        this.result = result;
        this.ingredients = ingredients;
    }

    @Override
    public ItemStack assemble(CraftingInput container) {
        ItemStack result = super.assemble(container);

        float totalQuality = 0f;
        int foodCount = 0;

        FoodNutritionData.Builder total = FoodNutritionData.builder();     // 栄養素は合計

        for (int i = 0; i < container.size(); i++) {
            ItemStack ingredient = container.getItem(i);
            FoodProperties food = ingredient.get(DataComponents.FOOD);
            if (ingredient.isEmpty()) continue;

            // isEdible だけでなく Registry・ホワイトリストも対象に
            boolean isFoodIngredient =
                    food != null ||
                            FoodNutritionRegistry.getNutritionData(ingredient.getItem()).isPresent() ||
                            CropNutrientRegistry.shouldApplyQuality(ingredient.getItem());

            if (!isFoodIngredient) continue;

            totalQuality += FoodQualityHelper.getQuality(ingredient);
            foodCount++;


            // NBT栄養値優先、なければRegistry固定値
            FoodNutritionData data = FoodNutritionHelper.getNutrition(ingredient)
                    .orElseGet(() ->
                            FoodNutritionRegistry.getNutritionData(ingredient.getItem())
                                    .orElse(null)
                    );

            if (data != null) total.plus(data);
        }

        if (foodCount > 0) {
            // 品質係数：平均
            float avgQuality = totalQuality / foodCount;
            FoodQualityHelper.setQuality(result, avgQuality);

            FoodNutritionHelper.setNutrition(result, total.dividedBy(result.getCount()).build());
        }

        return result;
    }

    @Override
    @SuppressWarnings("unchecked")
    public RecipeSerializer<ShapelessRecipe> getSerializer() {
        return (RecipeSerializer<ShapelessRecipe>)(RecipeSerializer<?>) ModRecipes.QUALITY_SHAPELESS.get();
    }


    // --- Serializer ---（26.1 から RecipeSerializer は MapCodec と StreamCodec の record。JSON はバニラの shapeless と同じ）
    public static final MapCodec<QualityShapelessRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
            Recipe.CommonInfo.MAP_CODEC.forGetter(r -> r.commonInfo),
            CraftingRecipe.CraftingBookInfo.MAP_CODEC.forGetter(r -> r.bookInfo),
            ItemStackTemplate.CODEC.fieldOf("result").forGetter(r -> r.result),
            Ingredient.CODEC.listOf().fieldOf("ingredients").forGetter(r -> r.ingredients)
    ).apply(inst, QualityShapelessRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, QualityShapelessRecipe> STREAM_CODEC = StreamCodec.composite(
            Recipe.CommonInfo.STREAM_CODEC, r -> r.commonInfo,
            CraftingRecipe.CraftingBookInfo.STREAM_CODEC, r -> r.bookInfo,
            ItemStackTemplate.STREAM_CODEC, r -> r.result,
            Ingredient.CONTENTS_STREAM_CODEC.apply(ByteBufCodecs.list()), r -> r.ingredients,
            QualityShapelessRecipe::new);

    public static final RecipeSerializer<QualityShapelessRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);
}
