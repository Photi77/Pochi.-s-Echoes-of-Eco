package net.pochi.pochimod.nutrition.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.AbstractFurnaceMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.pochi.pochimod.event.SmeltingNutritionHandler;
import net.pochi.pochimod.nutrition.FoodNutritionHelper;
import org.spongepowered.asm.mixin.Mixin;

/** 精錬品を Shift クリックで取り出すときも、栄養を書き込む */
@Mixin(AbstractFurnaceMenu.class)
public abstract class AbstractFurnaceMenuMixin extends AbstractContainerMenu {

    private AbstractFurnaceMenuMixin(MenuType<?> type, int id) {
        super(type, id);
    }

    @WrapMethod(method = "quickMoveStack")
    private ItemStack pochimod$inheritNutrition(Player player, int index, Operation<ItemStack> original) {
        if (index != AbstractFurnaceMenu.RESULT_SLOT || !(player.level() instanceof ServerLevel level)) {
            return original.call(player, index);
        }
        ItemStack stack = getSlot(index).getItem();
        boolean had = FoodNutritionHelper.hasNutrition(stack);
        SmeltingNutritionHandler.inherit(level, stack);
        ItemStack moved = original.call(player, index);
        // 入りきらずに残った分は元に戻す。違うデータが付いたままだと、次の精錬品と重ならず、かまどが止まる
        if (!had) FoodNutritionHelper.clearNutrition(getSlot(index).getItem());
        return moved;
    }
}
