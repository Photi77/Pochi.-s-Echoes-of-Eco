package net.pochi.pochimod.entity.custom;
import net.minecraft.tags.BlockItemTags;

import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;
import java.util.function.Predicate;

/**
 * ヤドカリの殻の色（テクスチャ）。
 * 背負えるブロックは個体ごとに抽選で決まり（{@link HermitCrabBlocks}）、殻の色はその中で
 * いちばん価値の高いブロックで決まる。水色ならダイヤモンドかエメラルドの鉱石を背負える、という目安になる。
 */
public enum HermitCrabVariant {
    /** 砂色（元の色）：下のどれにも当てはまらないとき */
    SAND("sand", "hermit_crab_textures", s -> false),
    /** 灰色：石・丸石・深層岩など */
    STONE("stone", "hermit_crab_stone", s -> s.is(BlockTags.BASE_STONE_OVERWORLD)
            || s.is(Blocks.COBBLESTONE) || s.is(Blocks.COBBLED_DEEPSLATE)),
    /** 赤茶：石炭・銅・鉄の鉱石 */
    IRON("iron", "hermit_crab_iron", s -> s.is(BlockItemTags.COAL_ORES.block())
            || s.is(BlockTags.COPPER_ORES) || s.is(BlockTags.IRON_ORES)),
    /** 紫：金・レッドストーン・ラピスラズリの鉱石 */
    GOLD("gold", "hermit_crab_gold", s -> s.is(BlockTags.GOLD_ORES)
            || s.is(BlockItemTags.REDSTONE_ORES.block()) || s.is(BlockItemTags.LAPIS_ORES.block())),
    /** 水色（レア）：ダイヤモンド・エメラルドの鉱石 */
    DIAMOND("diamond", "hermit_crab_diamond", s -> s.is(BlockItemTags.DIAMOND_ORES.block())
            || s.is(BlockItemTags.EMERALD_ORES.block()));

    private final String id;
    private final String texture;
    private final Predicate<BlockState> marker;

    HermitCrabVariant(String id, String texture, Predicate<BlockState> marker) {
        this.id = id;
        this.texture = texture;
        this.marker = marker;
    }

    public String id() { return id; }

    /** textures/entity/ 以下のファイル名（拡張子なし） */
    public String texture() { return texture; }

    public static HermitCrabVariant byId(String id) {
        for (HermitCrabVariant v : values()) {
            if (v.id.equals(id)) return v;
        }
        return SAND;
    }

    /** 背負えるブロックから殻の色を決める。価値の高い色（並びの後ろ）から順に調べる */
    public static HermitCrabVariant forBlocks(List<Block> blocks) {
        HermitCrabVariant[] all = values();
        for (int i = all.length - 1; i > 0; i--) {
            for (Block b : blocks) {
                if (all[i].marker.test(b.defaultBlockState())) return all[i];
            }
        }
        return SAND;
    }
}
