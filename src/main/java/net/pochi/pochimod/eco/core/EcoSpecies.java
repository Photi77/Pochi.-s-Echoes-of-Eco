package net.pochi.pochimod.eco.core;

import java.util.Collection;
import java.util.LinkedHashMap;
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

    static {
        //   id          group     草     食べる動物                         人を怖がる 起きている 空腹（日）見る 逃げる 群れ 食べられたとき 強さ 忍び寄り 繁殖（日） 上限の数 要る獲物
        //   性格の真ん中：大胆さ 社交性 親の愛情 攻撃性
        add("quokka",    HERD,     true,  Set.of(),                           true,  DAY,   1.0,  14, 10, 5, 1.0, 1.0, 0,   1.0, 12, 0,
                Personality.of(0.45, 0.8, 0.7, 0.35));
        add("squirrel",  SOLITARY, true,  Set.of(),                           true,  DAY,   0.5,  12, 8,  0, 0.4, 0.4, 0,   0.8, 8,  0,
                Personality.of(0.3, 0.25, 0.5, 0.2));
        add("snake",     SOLITARY, false, Set.of("squirrel"),                 false, NIGHT, 2.0,  12, 8,  0, 0.6, 2.5, 1.5, 3.0, 3,  2,
                Personality.of(0.7, 0.05, 0.1, 0.6));
        add("meerkat",   PACK,     false, Set.of("squirrel"),                 true,  DAY,   0.7,  14, 8,  5, 0.5, 1.0, 0,   1.2, 8,  1.5,
                Personality.of(0.6, 0.9, 0.7, 0.5));
        add("mongoose",  SOLITARY, false, Set.of("snake", "squirrel"),        false, DAY,   0.8,  16, 8,  0, 0.6, 3.0, 0.2, 2.5, 3,  2.5,
                Personality.of(0.9, 0.1, 0.4, 0.8));
        add("felis",     SOLITARY, false, Set.of("quokka", "squirrel", "porcupine"), true,  ANY,   1.0,  16, 8,  0, 0.7, 3.0, 0.4, 2.5, 3,  4,
                Personality.of(0.7, 0.1, 0.5, 0.7));
        add("capybara",  HERD,     true,  Set.of(),                           true,  DAY,   1.2,  14, 9,  5, 1.0, 2.8, 0,   1.5, 10, 0,
                Traits.bather(), Personality.of(0.5, 0.9, 0.7, 0.25));
        add("ratel",     SOLITARY, false, Set.of("snake", "squirrel", "porcupine"), false, ANY, 1.0, 16, 8, 0, 0.8, 4.5, 0.2, 2.5, 3, 3,
                Traits.youngHunter(0.35, "capybara", "quokka", "deer", "doe", "wombat", "beaver"), Personality.of(0.97, 0.05, 0.5, 0.9));
        add("crocodile", SOLITARY, false, Set.of("capybara", "quokka", "deer", "doe", "beaver"), false, ANY, 3.0,  16, 8,  0, 1.0, 6.0, 1.0, 3.0, 3,  3,
                Traits.ambusher(), Personality.of(0.85, 0.05, 0.5, 0.75));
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
        add("seal",      HERD,     false, Set.of("cod", "salmon", "squid"),   false, ANY,   1.5,  18, 8,  8, 1.0, 4.0, 0.3, 2.5, 8,  0,
                Traits.diver(90), Personality.of(0.6, 0.5, 0.6, 0.35));
        add("giant_otter", PACK,   false, Set.of("cod", "salmon", "tropical_fish", "betta"), false, DAY, 1.0, 16, 8, 6, 0.8, 3.5, 0.2, 2.0, 8, 0,
                Traits.diver(30), Personality.of(0.75, 0.85, 0.8, 0.6));
        add("rock_penguin", HERD,  false, Set.of("cod", "salmon", "tropical_fish"), false, DAY, 1.0, 16, 8, 5, 0.5, 1.2, 0.2, 1.5, 12, 0,
                Traits.diver(45), Personality.of(0.55, 0.85, 0.75, 0.5));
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
