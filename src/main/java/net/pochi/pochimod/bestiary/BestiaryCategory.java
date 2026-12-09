package net.pochi.pochimod.bestiary;

import net.minecraft.network.chat.Component;

import java.util.Locale;

/**
 * 図鑑の分類。実績「〇〇をすべて見つける」の単位にもなる。
 * 名前（{@link #id()}）は実績の JSON から参照するので、変えないこと。
 */
public enum BestiaryCategory {
    MAMMAL(0xFF8B5A2B),
    BIRD(0xFF2E7D32),
    AQUATIC(0xFF1565C0),
    REPTILE(0xFF6D7F1E),
    INSECT(0xFF8E44AD);

    private final int color;

    BestiaryCategory(int color) {
        this.color = color;
    }

    /** 実績の JSON で使う名前（小文字） */
    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    /** 図鑑で分類名を描く色（ARGB） */
    public int color() {
        return color;
    }

    public Component displayName() {
        return Component.translatable("bestiary.pochimod.category." + id());
    }

    public static BestiaryCategory byId(String id) {
        for (BestiaryCategory category : values()) {
            if (category.id().equals(id)) return category;
        }
        return null;
    }
}
