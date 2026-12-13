package net.pochi.pochimod.eco.core;

/**
 * 保存する頭の中身（性格・順位・たまる欲求）。Minecraft に依存しない。
 * 怖さ・今の行動・息切れなどは、そのときの周りで決まるので保存しない。
 */
public record MindState(Personality personality, double rank,
                        double hunger, double energy, double social, double curiosity, double status) {
}
