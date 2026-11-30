package net.pochi.pochimod.item.custom.armor;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;

/** ジャンプを押している間、電気をまとって向いている方向へ飛び、触れた生き物を傷つける */
public class CassowaryArmorItem extends Item implements ArmorEffect {

    public CassowaryArmorItem(Properties properties) {
        super(properties);
    }

    @Override
    public void tick(ServerPlayer player, State state) {
        if (state.isJumpHeld()) {
            ElectricDash.tick(player);
        }
    }
}
