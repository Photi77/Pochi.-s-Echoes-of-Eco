package net.pochi.pochimod.bestiary.client;

import net.minecraft.client.Minecraft;

/**
 * 図鑑のクライアント専用処理。
 * Minecraft / Screen を参照するので、クライアントで実行するときだけ呼ぶこと。
 */
public final class BestiaryClient {

    /** 閉じたときのページ。開き直すと同じページから */
    static int lastPage = 0;

    private BestiaryClient() {}

    public static void openScreen() {
        Minecraft.getInstance().gui.setScreen(new BestiaryScreen(lastPage));
    }
}
