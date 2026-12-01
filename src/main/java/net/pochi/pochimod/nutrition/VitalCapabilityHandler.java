package net.pochi.pochimod.nutrition;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.pochi.pochimod.PochiMod;

/**
 * バイタルデータの同期イベント処理
 * データ保持はAttachment APIで行うため、AttachCapabilitiesEvent等は不要
 */
@EventBusSubscriber(modid = PochiMod.MOD_ID)
public class VitalCapabilityHandler {

    /**
     * プレイヤーログイン時にクライアントへ同期
     */
    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            SyncVitalDataPacket.send(serverPlayer);
        }
    }

    /**
     * ディメンション変更時にクライアントへ同期
     */
    @SubscribeEvent
    public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            SyncVitalDataPacket.send(serverPlayer);
        }
    }

    /**
     * リスポーン時にクライアントへ同期
     */
    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            SyncVitalDataPacket.send(serverPlayer);
        }
    }
}
