package net.pochi.pochimod.eco.core;

/** 動かない食べ物の種類（{@link Species#grazer} の種が食べる）。Minecraft に依存しない */
public enum Forage {
    /** 草。食べると草ブロックは土に、草は無くなる */
    GRASS,
    /** 地面に落ちた種や小さな虫をついばむ（地面は変わらない） */
    GROUND,
    /** 花の蜜（花は無くならない） */
    NECTAR,
    /** 木の葉や実（葉は無くならない） */
    LEAVES,
    /** 幹の樹液や、幹の中の虫（木は変わらない） */
    BARK,
    /** 水の中の小さな生き物や藻 */
    WATER
}
