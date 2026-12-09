package net.pochi.pochimod.item.custom.armor;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.pochi.pochimod.PochiMod;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** 装備している {@link ArmorEffect} を、毎 tick 働かせる（サーバー側） */
@EventBusSubscriber(modid = PochiMod.MOD_ID)
public final class ArmorEffectHandler {
    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private static final Map<UUID, ArmorEffect.State> STATES = new HashMap<>();

    private ArmorEffectHandler() {}

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.isSpectator()) return;

        ArmorEffect.State state = STATES.computeIfAbsent(player.getUUID(), id -> new ArmorEffect.State());
        state.updateInput(player);
        for (EquipmentSlot slot : SLOTS) {
            if (player.getItemBySlot(slot).getItem() instanceof ArmorEffect effect && effect.isActive(player, slot)) {
                effect.tick(player, state);
            }
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        STATES.remove(event.getEntity().getUUID());
    }
}
