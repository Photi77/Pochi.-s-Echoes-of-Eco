package net.pochi.pochimod.nutrition;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.pochi.pochimod.PochiMod;
import net.pochi.pochimod.attachment.ModAttachments;
import net.pochi.pochimod.config.VitalConfig;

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
     * リスポーン時にクライアントへ同期。死んだときは、低すぎる値を戻す
     */
    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            if (!event.isEndConquered()) {
                serverPlayer.getData(ModAttachments.PLAYER_VITAL).raiseTo(VitalConfig.RESPAWN_MINIMUM.get());
            }
            SyncVitalDataPacket.send(serverPlayer);
        }
    }
}
