package net.pochi.pochimod.recipe;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.pochi.pochimod.PochiMod;
import net.pochi.pochimod.mineral.tools.MineralCraftingRecipe;

public class ModRecipes {
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, PochiMod.MOD_ID);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<QualityShapelessRecipe>> QUALITY_SHAPELESS =
            SERIALIZERS.register("quality_shapeless",
                    () -> QualityShapelessRecipe.SERIALIZER);



    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<MineralCraftingRecipe>> MINERAL_SHAPED =
            SERIALIZERS.register("mineral_shaped",
                    () -> MineralCraftingRecipe.SERIALIZER);



    public static void register(IEventBus eventBus) {
        SERIALIZERS.register(eventBus);
    }


}
