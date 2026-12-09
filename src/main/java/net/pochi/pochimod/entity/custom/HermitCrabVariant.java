package net.pochi.pochimod.entity.custom;
import net.minecraft.tags.BlockItemTags;

import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Predicate;

/**
 * ヤドカリの種類。種類ごとに背負える（増やせる）ブロックと、殻の色（テクスチャ）が決まっている。
 * 色で何を増やせるか見分けられるようにしてある。
 */
public enum HermitCrabVariant {
    /** 砂色（元の色）：砂・砂利・土・粘土・砂岩 */
    SAND("sand", "hermit_crab_textures", 50, false, s -> s.is(BlockTags.SAND) || s.is(BlockTags.DIRT)
            || s.is(Blocks.GRAVEL) || s.is(Blocks.CLAY) || s.is(Blocks.SANDSTONE) || s.is(Blocks.RED_SANDSTONE)),
    /** 灰色：石・丸石・深層岩など */
    STONE("stone", "hermit_crab_stone", 28, false, s -> s.is(BlockTags.BASE_STONE_OVERWORLD)
            || s.is(Blocks.COBBLESTONE) || s.is(Blocks.COBBLED_DEEPSLATE)),
    /** 赤茶：石炭・銅・鉄の鉱石 */
    IRON("iron", "hermit_crab_iron", 14, false, s -> s.is(BlockItemTags.COAL_ORES.block())
            || s.is(BlockTags.COPPER_ORES) || s.is(BlockTags.IRON_ORES)),
    /** 紫：金・レッドストーン・ラピスラズリの鉱石 */
    GOLD("gold", "hermit_crab_gold", 6, false, s -> s.is(BlockTags.GOLD_ORES)
            || s.is(BlockItemTags.REDSTONE_ORES.block()) || s.is(BlockItemTags.LAPIS_ORES.block())),
    /** 水色（レア）：ダイヤモンド・エメラルドの鉱石 */
    DIAMOND("diamond", "hermit_crab_diamond", 2, true, s -> s.is(BlockItemTags.DIAMOND_ORES.block())
            || s.is(BlockItemTags.EMERALD_ORES.block()));

    /** レアな種類が繁殖で子に受け継がれる確率 */
    private static final float RARE_INHERIT_CHANCE = 0.1F;

    private final String id;
    private final String texture;
    private final int weight;
    private final boolean rare;
    private final Predicate<BlockState> carriable;

    HermitCrabVariant(String id, String texture, int weight, boolean rare, Predicate<BlockState> carriable) {
        this.id = id;
        this.texture = texture;
        this.weight = weight;
        this.rare = rare;
        this.carriable = carriable;
    }

    public String id() { return id; }

    /** textures/entity/ 以下のファイル名（拡張子なし） */
    public String texture() { return texture; }

    public boolean isRare() { return rare; }

    /** この種類が背負える（増やせる）ブロックか */
    public boolean canCarry(BlockState state) { return carriable.test(state); }

    public static HermitCrabVariant byId(String id) {
        for (HermitCrabVariant v : values()) {
            if (v.id.equals(id)) return v;
        }
        return SAND;
    }

    /** 自然に湧くときの種類。重み（SAND 50 : STONE 28 : IRON 14 : GOLD 6 : DIAMOND 2）で決める */
    public static HermitCrabVariant random(RandomSource random) {
        int total = 0;
        for (HermitCrabVariant v : values()) total += v.weight;
        int r = random.nextInt(total);
        for (HermitCrabVariant v : values()) {
            r -= v.weight;
            if (r < 0) return v;
        }
        return SAND;
    }

    /** 繁殖で生まれる子の種類。親のどちらかを継ぐ。レアは 10% しか継がず、継がないときは自然に湧くときと同じ割合 */
    public static HermitCrabVariant inherit(HermitCrabVariant a, HermitCrabVariant b, RandomSource random) {
        HermitCrabVariant parent = random.nextBoolean() ? a : b;
        if (parent.rare && random.nextFloat() >= RARE_INHERIT_CHANCE) {
            return random(random);
        }
        return parent;
    }
}
