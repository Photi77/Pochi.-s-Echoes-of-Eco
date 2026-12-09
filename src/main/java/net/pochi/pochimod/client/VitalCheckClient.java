package net.pochi.pochimod.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.pochi.pochimod.attachment.ModAttachments;
import net.pochi.pochimod.nutrition.NutritionDebug;
import net.pochi.pochimod.nutrition.PlayerVitalData;
import net.pochi.pochimod.nutrition.VitalCheckScreen;

/**
 * Vital Check のクライアント専用処理。
 * Minecraft / Screen を参照するので、クライアントで実行するときだけ呼ぶこと
 * （アイテムのクラスから直接 import すると、専用サーバーで読み込まれる恐れがある）。
 */
public final class VitalCheckClient {

    private VitalCheckClient() {}

    public static void openScreen(Player player) {
        PlayerVitalData vitalData = player.getData(ModAttachments.PLAYER_VITAL);
        NutritionDebug.log("[GUI 3/5] VitalCheckScreen を開く: {}", vitalData);
        Minecraft.getInstance().gui.setScreen(new VitalCheckScreen(vitalData));
    }
}
