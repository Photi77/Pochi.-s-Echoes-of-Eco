package net.pochi.pochimod.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

public class FrypanRecipe implements Recipe<SimpleContainerRecipeInput> {
    final ItemStackTemplate result;   // 26.1 からレシピの結果はテンプレート（読み込み時にはアイテムのコンポーネントがまだ無い）
    final NonNullList<Ingredient> ingredients;

    public FrypanRecipe(ItemStackTemplate pResult, NonNullList<Ingredient> pIngredients) {
        this.result = pResult;
        this.ingredients = pIngredients;
    }

    @Override
    public RecipeSerializer<FrypanRecipe> getSerializer() {
        return FrypanRecipe.Serializer.INSTANCE;
    }

    @Override
    public RecipeType<FrypanRecipe> getType() {
        return FrypanRecipe.Type.INSTANCE;
    }

    public static class Type implements RecipeType<FrypanRecipe> {
        private Type() { }
        public static final FrypanRecipe.Type INSTANCE = new FrypanRecipe.Type();
        public static final String ID = "frypan";
    }

    public NonNullList<Ingredient> getIngredients() {
        return this.ingredients;
    }

    @Override
    public boolean matches(SimpleContainerRecipeInput input, Level pLevel) {
        java.util.List<ItemStack> inputs = new java.util.ArrayList<>();
        for (int j = 0; j < input.size(); ++j) {
            ItemStack itemstack = input.getItem(j);
            if (!itemstack.isEmpty()) {
                inputs.add(itemstack);
            }
        }
        return inputs.size() == this.ingredients.size() &&
               net.neoforged.neoforge.common.util.RecipeMatcher.findMatches(inputs, this.ingredients) != null;
    }

    @Override
    public ItemStack assemble(SimpleContainerRecipeInput input) {
        return this.result.create();
    }

    public boolean canCraftInDimensions(int pWidth, int pHeight) {
        return pWidth * pHeight >= this.ingredients.size();
    }

    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return this.result.create();
    }

    @Override
    public boolean showNotification() {
        return true;
    }

    @Override
    public String group() {
        return "";
    }

    @Override
    public PlacementInfo placementInfo() {
        return PlacementInfo.NOT_PLACEABLE;
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return FrypanRecipe.CATEGORY;
    }

    private static final RecipeBookCategory CATEGORY = new RecipeBookCategory();

    public static final class Serializer {

        public static final MapCodec<FrypanRecipe> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
                ItemStackTemplate.CODEC.fieldOf("output").forGetter(r -> r.result),
                Ingredient.CODEC.listOf().xmap(
                        list -> {
                            NonNullList<Ingredient> nl = NonNullList.create();
                            nl.addAll(list);
                            return nl;
                        },
                        nl -> nl
                ).fieldOf("ingredients").forGetter(r -> r.ingredients)
        ).apply(inst, FrypanRecipe::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, FrypanRecipe> STREAM_CODEC =
                StreamCodec.of(
                        (buf, recipe) -> {
                            buf.writeVarInt(recipe.ingredients.size());

                            for (Ingredient ing : recipe.ingredients) {
                                Ingredient.CONTENTS_STREAM_CODEC.encode(buf, ing);
                            }
                            ItemStackTemplate.STREAM_CODEC.encode(buf, recipe.result);
                        },
                        buf -> {
                            int size = buf.readVarInt();
                            NonNullList<Ingredient> inputs = NonNullList.create();
                            for (int i = 0; i < size; i++) {
                                inputs.add(Ingredient.CONTENTS_STREAM_CODEC.decode(buf));
                            }
                            ItemStackTemplate result = ItemStackTemplate.STREAM_CODEC.decode(buf);
                            return new FrypanRecipe(result, inputs);
                        }
                );
        public static final RecipeSerializer<FrypanRecipe> INSTANCE = new RecipeSerializer<>(CODEC, STREAM_CODEC);
    }
}
