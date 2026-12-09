package net.pochi.pochimod.item.custom.armor;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.pochi.pochimod.item.ModItems;

/** 4部位そろえてジャンプを押している間、電気をまとって向いている方向へ飛び、触れた生き物を傷つける */
public class ElectronArmorItem extends Item implements ArmorEffect {

    public ElectronArmorItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean isActive(ServerPlayer player, EquipmentSlot slot) {
        return slot == EquipmentSlot.HEAD && ModItems.ELECTRON_ARMOR.isFullyWornBy(player);
    }

    @Override
    public void tick(ServerPlayer player, State state) {
        if (state.isJumpHeld()) {
            ElectricDash.tick(player);
        }
    }
}
