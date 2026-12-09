package net.pochi.pochimod.screen.slot;

import net.minecraft.world.item.ItemStack;
import net.pochi.pochimod.util.inventory.ItemStackHandler;
import net.pochi.pochimod.util.inventory.SlotItemHandler;
import org.jetbrains.annotations.NotNull;

public class ModResultSlot extends SlotItemHandler {
    public ModResultSlot(ItemStackHandler itemHandler, int index, int x, int y) {
        super(itemHandler, index, x, y);
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        return false;
    }
}
