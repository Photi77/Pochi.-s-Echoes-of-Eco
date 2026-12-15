package net.pochi.pochimod.eco.core;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static net.pochi.pochimod.eco.core.Species.ActiveTime.ANY;
import static net.pochi.pochimod.eco.core.Species.ActiveTime.DAY;
import static net.pochi.pochimod.eco.core.Species.ActiveTime.NIGHT;
import static net.pochi.pochimod.eco.core.Species.GroupStyle.HERD;
import static net.pochi.pochimod.eco.core.Species.GroupStyle.PACK;
import static net.pochi.pochimod.eco.core.Species.GroupStyle.SOLITARY;

/**
 * 生態系の AI を試す種の表（試作、2026-12-12）。Minecraft に依存しない。
 *
 * <pre>
 *  草 ─→ クオッカ（群れ・子を守る）─→ スナネコ（単独）
 *   └─→ リス（単独）─→ ヘビ（単独）─→ マングース（単独）
 *               ├─→ ミーアキャット（群れで狩る）
 *               ├─→ マングース
 *               ├─→ スナネコ
 *               └─→ ラーテル（ヘビ・ヤマアラシも。クオッカとカピバラは子だけ）
 *   ├─→ カピバラ（群れ・水浴び）─→ ワニ（水で待ち伏せ。クオッカも）
 *   ├─→ シカ・メスジカ（1 つの群れ）、ビーバー（家族・水浴び）─→ ワニ・ラーテル（子だけ）
 *   ├─→ ウォンバット（単独・頑丈）─→ ラーテル（子だけ）
 *   └─→ ヤマアラシ（単独・針）─→ スナネコ・ラーテル（痛い目を見ると避けるようになる）
 *  魚（この AI では動かない）─→ アザラシ・オオカワウソ（群れで狩る）・イワトビペンギン（潜ってとる）
 * </pre>
 * 昆虫（蜜・樹液）─→ トンボ・ハナカマキリ・トカゲの仲間・小鳥 ─→ フクロウ・マヌルネコ ほか
 * 草食と小型の肉食 ─→ オオギワシ（空から）／ 魚 ─→ ハイイロミズナギドリ・エトピリカ（空から飛び込む）、シュモクザメ
 * 描画の無い動物（フラミンゴ・タコ・オオセ・ヤクシマの 3 種）はまだ入れていない。
 * ヤクシマジカ・ヤクシマネズミは描画がまだ無いので、描画のある小型の動物で試す。
 * 空腹の増え方は「何日で空っぽになるか」で決める（1 日 = 24000 tick）。
 */
public final class EcoSpecies {
    /** 草をひと口食べたときに減る空腹 */
    public static final double GRAZE_MEAL = 0.25;

    /** 食事でもある特技（木の皮など）を 1 回終えたときに減る空腹 */
    public static final double SKILL_MEAL = 0.6;

    private static final double DAY_TICKS = 24000.0;
    private static final Map<String, Species> TABLE = new LinkedHashMap<>();

    /** 小さな虫。鳥やトカゲなどの獲物になる */
    private static final String[] BUGS = {"cicada", "butterfly", "dragonfly", "fruit_fly"};

    static {
        //   id          group     草     食べる動物                         人を怖がる 起きている 空腹（日）見る 逃げる 群れ 食べられたとき 強さ 忍び寄り 繁殖（日） 上限の数 要る獲物
        //   性格の真ん中：大胆さ 社交性 親の愛情 攻撃性
        add("quokka",    HERD,     true,  Set.of(),                           true,  DAY,   1.0,  14, 10, 5, 1.0, 1.0, 0,   1.0, 12, 0,
                Personality.of(0.45, 0.8, 0.7, 0.35));
        add("squirrel",  SOLITARY, true,  Set.of(),                           true,  DAY,   0.5,  12, 8,  0, 0.4, 0.4, 0,   0.8, 8,  0,
                Personality.of(0.3, 0.25, 0.5, 0.2));
        add("snake",     SOLITARY, false, Set.of("squirrel", "mole", "leopard_gecko", "sparrow"), false, NIGHT, 2.0,  12, 8,  0, 0.6, 2.5, 1.5, 3.0, 3,  2,
                Personality.of(0.7, 0.05, 0.1, 0.6));
        add("meerkat",   PACK,     false, Set.of("squirrel", "leopard_gecko"), true,  DAY,   0.7,  14, 8,  5, 0.5, 1.0, 0,   1.2, 8,  1.5,
                Personality.of(0.6, 0.9, 0.7, 0.5));
        add("mongoose",  SOLITARY, false, Set.of("snake", "squirrel"),        false, DAY,   0.8,  16, 8,  0, 0.6, 3.0, 0.2, 2.5, 3,  2.5,
                Personality.of(0.9, 0.1, 0.4, 0.8));
        add("felis",     SOLITARY, false, Set.of("quokka", "squirrel", "porcupine", "mole", "leopard_gecko", "sparrow"), true,  ANY,   1.0,  16, 8,  0, 0.7, 3.0, 0.4, 2.5, 3,  4,
                Personality.of(0.7, 0.1, 0.5, 0.7));
        add("capybara",  HERD,     true,  Set.of(),                           true,  DAY,   1.2,  14, 9,  5, 1.0, 2.8, 0,   1.5, 10, 0,
                Traits.bather(), Personality.of(0.5, 0.9, 0.7, 0.25));
        add("ratel",     SOLITARY, false, Set.of("snake", "squirrel", "porcupine"), false, ANY, 1.0, 16, 8, 0, 0.8, 4.5, 0.2, 2.5, 3, 3,
                Traits.youngHunter(0.35, "capybara", "quokka", "deer", "doe", "wombat", "beaver"), Personality.of(0.97, 0.05, 0.5, 0.9));
        add("crocodile", SOLITARY, false, Set.of("capybara", "quokka", "deer", "doe", "beaver", "iberian_pig", "emu"), false, ANY, 3.0,  16, 8,  0, 1.0, 6.0, 1.0, 3.0, 3,  3,
                Traits.ambusher("tapir", "mini_hipo", "giraffe"), Personality.of(0.85, 0.05, 0.5, 0.75));
        add("deer",      HERD,     true,  Set.of(),                           true,  DAY,   1.2,  16, 11, 6, 1.0, 2.5, 0,   1.5, 10, 0,
                Personality.of(0.4, 0.75, 0.5, 0.45));
        add("doe",       HERD,     true,  Set.of(),                           true,  DAY,   1.2,  16, 11, 6, 1.0, 2.0, 0,   1.5, 10, 0,
                Personality.of(0.35, 0.85, 0.8, 0.2));
        add("wombat",    SOLITARY, true,  Set.of(),                           true,  NIGHT, 1.5,  10, 6,  0, 0.8, 3.0, 0,   1.5, 6,  0,
                Personality.of(0.65, 0.2, 0.65, 0.45));
        add("beaver",    HERD,     true,  Set.of(),                           true,  NIGHT, 1.2,  12, 8,  5, 0.7, 1.5, 0,   1.5, 6,  0,
                Traits.bather(), Personality.of(0.45, 0.7, 0.75, 0.3));
        add("porcupine", SOLITARY, true,  Set.of(),                           true,  NIGHT, 1.2,  12, 7,  0, 0.8, 2.5, 0,   1.2, 6,  0,
                Traits.spiny(3), Personality.of(0.7, 0.2, 0.6, 0.4));
        // 潜る動物。獲物の魚は表に無く、数も出入りが激しいので、要る獲物は 0（魚がいなくても旅立たない）
        add("seal",      HERD,     false, Set.of("cod", "salmon", "squid", "sakaban"), false, ANY,   1.5,  18, 8,  8, 1.0, 4.0, 0.3, 2.5, 8,  0,
                Traits.diver(90), Personality.of(0.6, 0.5, 0.6, 0.35));
        add("giant_otter", PACK,   false, Set.of("cod", "salmon", "tropical_fish", "betta", "sakaban"), false, DAY, 1.0, 16, 8, 6, 0.8, 3.5, 0.2, 2.0, 8, 0,
                Traits.diver(30), Personality.of(0.75, 0.85, 0.8, 0.6));
        add("rock_penguin", HERD,  false, Set.of("cod", "salmon", "tropical_fish", "sakaban"), false, DAY, 1.0, 16, 8, 5, 0.5, 1.2, 0.2, 1.5, 12, 0,
                Traits.diver(45), Personality.of(0.55, 0.85, 0.75, 0.5));
        insects();
        birds();
        walkers();
        fishes();
    }

    private static Set<String> bugs(String... more) {
        Set<String> out = new LinkedHashSet<>(List.of(BUGS));
        out.addAll(List.of(more));
        return Set.copyOf(out);
    }

    // 飛ぶ種の性質：Traits.flyer(飛び続けられる秒, 速さ, 歩いて行く距離)。距離 0 は地面を歩かない虫

    private static void insects() {
        add("butterfly",  SOLITARY, true,  Set.of(),            true,  DAY,   0.8, 8,  3, 0, 0.15, 0.1, 0,   0.8, 10, 0,
                Traits.flyer(25, 0.14, 0).eating(Forage.NECTAR), Personality.of(0.4, 0.2, 0.1, 0.1));
        add("cicada",     SOLITARY, true,  Set.of(),            true,  DAY,   1.0, 8,  2, 0, 0.2,  0.1, 0,   1.0, 10, 0,
                Traits.flyer(12, 0.28, 0).eating(Forage.BARK), Personality.of(0.4, 0.15, 0.1, 0.1));
        add("fruit_fly",  HERD,     true,  Set.of(),            false, DAY,   0.5, 8,  3, 3, 0.1,  0.1, 0,   0.5, 12, 0,
                Traits.flyer(20, 0.18, 0).eating(Forage.NECTAR), Personality.of(0.5, 0.6, 0.1, 0.3));
        add("dragonfly",  SOLITARY, true,  Set.of("butterfly", "cicada", "fruit_fly"), false, DAY, 1.0, 12, 4, 0, 0.2, 0.4, 0.3, 1.5, 6, 0,
                Traits.flyer(30, 0.34, 0), Personality.of(0.7, 0.1, 0.1, 0.7));
        add("flower_mantis", SOLITARY, true, bugs("ant"),       false, DAY,   2.0, 10, 5, 0, 0.3,  0.6, 1.5, 2.0, 4,  0,
                Traits.eats(Forage.GROUND), Personality.of(0.8, 0.05, 0.1, 0.8));
        add("ant",        HERD,     true,  Set.of(),            false, ANY,   1.0, 10, 4, 4, 0.15, 0.2, 0,   0.8, 14, 0,
                Traits.eats(Forage.GROUND), Personality.of(0.7, 0.9, 0.6, 0.4));
    }

    private static void birds() {
        add("sparrow",    HERD,     true,  Set.of(),            true,  DAY,   0.6, 12, 6, 4, 0.35, 0.3, 0,   1.0, 12, 0,
                Traits.flyer(20, 0.33, 5), Personality.of(0.35, 0.85, 0.6, 0.3));
        add("long_tit",   HERD,     true,  Set.of(),            true,  DAY,   0.6, 12, 5, 3, 0.3,  0.3, 0,   1.0, 10, 0,
                Traits.flyer(20, 0.3, 3).eating(Forage.LEAVES), Personality.of(0.45, 0.95, 0.7, 0.2));
        add("peacock",    SOLITARY, true,  Set.of(),            true,  DAY,   1.2, 14, 7, 0, 0.8,  1.6, 0,   1.5, 6,  0,
                Traits.flyer(8, 0.28, 16), Personality.of(0.5, 0.35, 0.6, 0.5));
        add("burrowing_owl", SOLITARY, true, bugs("leopard_gecko", "mole"), true, ANY, 1.0, 16, 6, 0, 0.5, 0.8, 0.6, 1.5, 6, 0,
                Traits.flyer(20, 0.35, 6), Personality.of(0.6, 0.35, 0.7, 0.5));
        add("folivore",   HERD,     true,  Set.of(),            true,  DAY,   0.8, 12, 6, 4, 0.6,  0.7, 0,   1.5, 8,  0,
                Traits.flyer(7, 0.22, 5).eating(Forage.LEAVES), Personality.of(0.45, 0.85, 0.75, 0.3));
        add("guyana_rupicola", HERD, true, Set.of(),            true,  DAY,   0.8, 12, 6, 5, 0.5,  0.5, 0,   1.5, 8,  0,
                Traits.flyer(20, 0.33, 4).eating(Forage.LEAVES), Personality.of(0.4, 0.6, 0.6, 0.55));
        add("perisso",    HERD,     true,  Set.of(),            true,  DAY,   0.8, 12, 6, 5, 0.5,  0.5, 0,   1.5, 8,  0,
                Traits.flyer(20, 0.3, 4).eating(Forage.LEAVES), Personality.of(0.4, 0.7, 0.6, 0.35));
        add("indicator_idae", SOLITARY, true, bugs(),           false, DAY,   0.7, 14, 5, 0, 0.35, 0.3, 0.3, 1.5, 5,  0,
                Traits.flyer(25, 0.35, 3), Personality.of(0.7, 0.25, 0.2, 0.4));
        add("wood_pecker", SOLITARY, true, Set.of(),            true,  DAY,   0.7, 12, 6, 0, 0.4,  0.4, 0,   1.5, 5,  0,
                Traits.flyer(20, 0.35, 2).eating(Forage.BARK), Personality.of(0.4, 0.2, 0.65, 0.45));
        add("ural_owl",   SOLITARY, false, Set.of("squirrel", "mole", "sparrow", "long_tit", "wood_pecker", "leopard_gecko"),
                                                                false, NIGHT, 1.5, 20, 7, 0, 0.6,  2.5, 1.6, 3.0, 3,  1,
                Traits.flyer(40, 0.4, 2), Personality.of(0.75, 0.1, 0.8, 0.65));
        add("harpy_eagle", SOLITARY, false, Set.of("quokka", "squirrel", "mongoose", "musk_cat", "snake", "folivore", "peacock"),
                                                                false, DAY,   2.0, 24, 8, 0, 0.8,  5.0, 1.0, 4.0, 2,  2,
                Traits.flyer(60, 0.5, 2).hunting("capybara", "deer", "doe", "iberian_pig"), Personality.of(0.9, 0.05, 0.8, 0.85));
        // 海の鳥。空から飛び込んで魚をとる
        add("sooty_shearwater", HERD, false, Set.of("cod", "salmon", "tropical_fish", "sakaban"), false, DAY, 1.0, 20, 7, 6, 0.5, 1.0, 0.8, 2.0, 12, 0,
                Traits.flyer(90, 0.45, 2).plunging(), Personality.of(0.6, 0.8, 0.6, 0.45));
        add("etupirka",   HERD,     false, Set.of("cod", "salmon", "tropical_fish", "sakaban"), false, DAY, 1.0, 18, 7, 5, 0.5, 1.0, 0.6, 2.0, 10, 0,
                Traits.flyer(40, 0.36, 5).plunging(), Personality.of(0.55, 0.8, 0.75, 0.4));
    }

    private static void walkers() {
        add("mini_hipo",  SOLITARY, true,  Set.of(),            true,  NIGHT, 1.5, 12, 6, 0, 1.0,  4.0, 0,   2.5, 4,  0,
                Traits.bather(), Personality.of(0.55, 0.15, 0.7, 0.5));
        add("musk_cat",   SOLITARY, true,  Set.of("squirrel", "mole", "leopard_gecko", "ant"), true, NIGHT, 1.2, 14, 7, 0, 0.6, 1.5, 0.5, 2.0, 4, 0,
                Traits.eats(Forage.LEAVES), Personality.of(0.5, 0.1, 0.5, 0.45));
        add("kiwi",       SOLITARY, true,  Set.of(),            true,  NIGHT, 0.8, 10, 6, 0, 0.5,  0.7, 0,   2.0, 6,  0,
                Traits.eats(Forage.GROUND), Personality.of(0.4, 0.2, 0.7, 0.5));
        add("skunk",      SOLITARY, true,  bugs("ant"),         false, NIGHT, 1.0, 12, 5, 0, 0.5,  1.6, 0,   1.5, 5,  0,
                Traits.eats(Forage.GROUND), Personality.of(0.85, 0.2, 0.65, 0.4));
        add("pangolin",   SOLITARY, true,  Set.of("ant"),       true,  NIGHT, 1.2, 10, 6, 0, 0.6,  2.2, 0,   2.5, 4,  0,
                Traits.eats(Forage.GROUND), Personality.of(0.45, 0.1, 0.75, 0.1));
        add("tapir",      SOLITARY, true,  Set.of(),            true,  NIGHT, 1.3, 14, 8, 0, 1.0,  3.8, 0,   2.5, 5,  0,
                Traits.bather().eating(Forage.LEAVES), Personality.of(0.45, 0.2, 0.75, 0.3));
        add("iberian_pig", HERD,    true,  Set.of(),            false, DAY,   1.0, 12, 7, 5, 1.0,  2.2, 0,   1.2, 10, 0,
                Traits.eats(Forage.GROUND), Personality.of(0.6, 0.75, 0.65, 0.4));
        add("emu",        HERD,     true,  Set.of(),            true,  DAY,   1.2, 18, 9, 6, 1.0,  2.6, 0,   2.0, 8,  0,
                Traits.eats(Forage.GROUND), Personality.of(0.5, 0.5, 0.7, 0.45));
        add("cassowary",  SOLITARY, true,  Set.of(),            false, DAY,   1.2, 16, 7, 0, 1.0,  4.5, 0,   2.5, 4,  0,
                Traits.eats(Forage.LEAVES), Personality.of(0.9, 0.05, 0.9, 0.85));
        add("giraffe",    HERD,     true,  Set.of(),            true,  DAY,   1.5, 22, 8, 7, 1.0,  5.5, 0,   2.5, 8,  0,
                Traits.eats(Forage.LEAVES), Personality.of(0.55, 0.7, 0.7, 0.35));
        add("rhino",      SOLITARY, true,  Set.of(),            false, DAY,   1.5, 12, 6, 0, 1.0,  9.0, 0,   3.0, 4,  0,
                Traits.bather(), Personality.of(0.9, 0.2, 0.85, 0.75));
        add("asian_bear", SOLITARY, true,  bugs("ant"),         false, DAY,   1.5, 16, 7, 0, 1.0,  6.0, 0.2, 3.0, 3,  0,
                Traits.eats(Forage.LEAVES).hunting("deer", "doe", "iberian_pig"), Personality.of(0.75, 0.05, 0.9, 0.6));
        add("pallas_cat", SOLITARY, false, Set.of("mole", "squirrel", "sparrow", "kiwi", "leopard_gecko"), true, ANY, 1.2, 16, 8, 0, 0.7, 2.6, 1.2, 2.5, 3, 2,
                Personality.of(0.45, 0.05, 0.6, 0.6));
        add("mole",       SOLITARY, true,  Set.of("ant"),       true,  ANY,   0.6, 6,  5, 0, 0.35, 0.4, 0,   1.2, 8,  0,
                Traits.eats(Forage.GROUND), Personality.of(0.3, 0.1, 0.5, 0.5));
        add("leopard_gecko", SOLITARY, true, bugs("ant"),       true,  NIGHT, 1.5, 10, 6, 0, 0.3,  0.4, 0.5, 1.2, 8,  0,
                Traits.eats(Forage.GROUND), Personality.of(0.4, 0.2, 0.1, 0.3));
        add("ancient_lizard", SOLITARY, true, bugs("ant"),      true,  NIGHT, 2.5, 10, 6, 0, 0.5,  0.8, 0.5, 4.0, 5,  0,
                Traits.eats(Forage.GROUND), Personality.of(0.4, 0.1, 0.1, 0.5));
        add("chameleon",  SOLITARY, true,  bugs("flower_mantis"), true, DAY,  1.8, 12, 5, 0, 0.4,  0.6, 1.5, 2.0, 5,  0,
                Traits.eats(Forage.GROUND), Personality.of(0.4, 0.05, 0.1, 0.5));
        add("platypus",   SOLITARY, true,  Set.of(),            true,  NIGHT, 1.0, 10, 6, 0, 0.5,  1.0, 0,   2.0, 5,  0,
                Traits.bather().eating(Forage.GROUND), Personality.of(0.4, 0.15, 0.6, 0.4));
        add("hermit_crab", HERD,    true,  Set.of(),            true,  NIGHT, 1.5, 8,  4, 4, 0.2,  0.4, 0,   1.0, 10, 0,
                Traits.eats(Forage.GROUND), Personality.of(0.3, 0.5, 0.1, 0.3));
    }

    private static void fishes() {
        add("hammer_head", SOLITARY, false, Set.of("cod", "salmon", "tropical_fish", "squid", "sakaban", "sturgeon", "rock_penguin", "mantis_shrimp"),
                                                                false, ANY,   2.0, 24, 8, 0, 1.0,  7.0, 0.3, 3.0, 3,  0,
                Traits.fish().hunting("seal"), Personality.of(0.9, 0.3, 0.1, 0.7));
        add("sturgeon",   SOLITARY, true,  Set.of(),            false, ANY,   1.5, 14, 8, 0, 0.9,  3.0, 0,   2.5, 5,  0,
                Traits.fish(), Personality.of(0.5, 0.3, 0.1, 0.2));
        add("electric_catfish", SOLITARY, true, Set.of("betta", "sakaban", "tropical_fish"), false, NIGHT, 1.5, 12, 6, 0, 0.6, 3.0, 0.8, 2.0, 4, 0,
                Traits.fish(), Personality.of(0.75, 0.05, 0.3, 0.6));
        add("leafy_sea",  SOLITARY, true,  Set.of(),            true,  DAY,   1.0, 10, 5, 0, 0.2,  0.3, 0,   1.5, 6,  0,
                Traits.fish(), Personality.of(0.3, 0.3, 0.6, 0.1));
        add("clione",     HERD,     true,  Set.of(),            false, ANY,   1.5, 10, 4, 4, 0.1,  0.1, 0,   1.0, 12, 0,
                Traits.fish(), Personality.of(0.5, 0.6, 0.1, 0.2));
        add("betta",      SOLITARY, true,  Set.of(),            true,  DAY,   0.8, 10, 4, 0, 0.2,  0.2, 0,   1.0, 8,  0,
                Traits.smallFish(0.07), Personality.of(0.6, 0.1, 0.6, 0.95));
        add("sakaban",    HERD,     true,  Set.of(),            true,  DAY,   0.8, 12, 5, 3, 0.25, 0.2, 0,   1.0, 14, 0,
                Traits.smallFish(0.11), Personality.of(0.35, 0.95, 0.1, 0.1));
        add("mantis_shrimp", SOLITARY, true, Set.of("hermit_crab", "betta", "sakaban", "clione"), false, DAY, 1.2, 10, 5, 0, 0.4, 2.0, 0.5, 2.0, 4, 0,
                Traits.fish(), Personality.of(0.85, 0.05, 0.3, 0.9));
    }

    /** 子を食べたときに減る空腹の割合（大人を 1 として） */
    public static final double BABY_MEAL = 0.7;

    private EcoSpecies() {}

    private static void add(String id, Species.GroupStyle group, boolean grazer, Set<String> prey, boolean fearsPlayer,
                            Species.ActiveTime time, double daysToStarve, double sense, double flee, double groupRadius,
                            double mealValue, double strength, double stealth,
                            double daysToBreed, int crowd, double preyNeed, Personality temper) {
        add(id, group, grazer, prey, fearsPlayer, time, daysToStarve, sense, flee, groupRadius, mealValue, strength, stealth,
                daysToBreed, crowd, preyNeed, Traits.NONE, temper);
    }

    private static void add(String id, Species.GroupStyle group, boolean grazer, Set<String> prey, boolean fearsPlayer,
                            Species.ActiveTime time, double daysToStarve, double sense, double flee, double groupRadius,
                            double mealValue, double strength, double stealth,
                            double daysToBreed, int crowd, double preyNeed, Traits traits, Personality temper) {
        TABLE.put(id, new Species(id, group, grazer, prey, fearsPlayer, time,
                1.0 / (daysToStarve * DAY_TICKS), sense, flee, groupRadius, mealValue, strength, stealth,
                1.0 / (daysToBreed * DAY_TICKS), crowd, preyNeed, traits, temper));
    }

    public static Species get(String id) {
        return TABLE.get(id);
    }

    /** オスとメスが別の種類として登録されている動物（メス → オス）。同じ群れの仲間として扱う */
    private static final Map<String, String> FEMALE_OF = Map.of("doe", "deer");

    /** 仲間の種類。オスとメスが別の id でも同じになる（土地の豊かさもこれで数える） */
    public static String kind(String id) {
        return FEMALE_OF.getOrDefault(id, id);
    }

    public static boolean sameKind(String a, String b) {
        return kind(a).equals(kind(b));
    }

    /** 仲間どうしで子を作れる組み合わせか（オスとメスが別の種類なら、ちがう方とだけ） */
    public static boolean canPair(String a, String b) {
        return sameKind(a, b) && (!FEMALE_OF.containsValue(kind(a)) || !a.equals(b));
    }

    /** 群れで来るときの i 匹目の id（オスは 1 匹、あとはメス） */
    public static String member(String kind, int i) {
        return i == 0 ? kind : FEMALE_OF.entrySet().stream().filter(e -> e.getValue().equals(kind))
                .map(Map.Entry::getKey).findFirst().orElse(kind);
    }

    public static Collection<Species> all() {
        return TABLE.values();
    }

    /** other が me（子だけの場合も含む）を食べるか（me にとって other は天敵か） */
    public static boolean isPredatorOf(String other, String me) {
        Species s = TABLE.get(other);
        return s != null && s.huntsAny(me);
    }
}
