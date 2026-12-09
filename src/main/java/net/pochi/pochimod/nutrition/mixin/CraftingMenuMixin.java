package net.pochi.pochimod.nutrition.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.item.ItemStack;
import net.pochi.pochimod.event.CraftingNutritionInheritanceHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * 完成品の欄に出すときに、材料の栄養を書き込む（作業台とインベントリ）。
 * ItemCraftedEvent に渡るのは、Shift クリックのときは移動後のコピーなので、そこで書いても残らない。
 */
@Mixin(CraftingMenu.class)
public abstract class CraftingMenuMixin {

    @ModifyExpressionValue(method = "slotChangedCraftingGrid", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/crafting/CraftingRecipe;assemble(Lnet/minecraft/world/item/crafting/RecipeInput;Lnet/minecraft/core/HolderLookup$Provider;)Lnet/minecraft/world/item/ItemStack;"))
    private static ItemStack pochimod$inheritNutrition(ItemStack result, @Local(argsOnly = true) CraftingContainer ingredients) {
        CraftingNutritionInheritanceHandler.inherit(ingredients, result);
        return result;
    }
}
