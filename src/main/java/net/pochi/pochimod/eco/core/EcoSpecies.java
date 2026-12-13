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
 *               └─→ スナネコ
 * </pre>
 * ヤクシマジカ・ヤクシマネズミは描画がまだ無いので、描画のある小型の動物で試す。
 * 空腹の増え方は「何日で空っぽになるか」で決める（1 日 = 24000 tick）。
 */
public final class EcoSpecies {
    /** 草をひと口食べたときに減る空腹 */
    public static final double GRAZE_MEAL = 0.25;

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
        add("felis",     SOLITARY, false, Set.of("quokka", "squirrel"),       true,  ANY,   1.0,  16, 8,  0, 0.7, 3.0, 0.4, 2.5, 3,  4,
                Personality.of(0.7, 0.1, 0.5, 0.7));
    }

    /** 子を食べたときに減る空腹の割合（大人を 1 として） */
    public static final double BABY_MEAL = 0.7;

    private EcoSpecies() {}

    private static void add(String id, Species.GroupStyle group, boolean grazer, Set<String> prey, boolean fearsPlayer,
                            Species.ActiveTime time, double daysToStarve, double sense, double flee, double groupRadius,
                            double mealValue, double strength, double stealth,
                            double daysToBreed, int crowd, double preyNeed, Personality temper) {
        TABLE.put(id, new Species(id, group, grazer, prey, fearsPlayer, time,
                1.0 / (daysToStarve * DAY_TICKS), sense, flee, groupRadius, mealValue, strength, stealth,
                1.0 / (daysToBreed * DAY_TICKS), crowd, preyNeed, temper));
    }

    public static Species get(String id) {
        return TABLE.get(id);
    }

    public static Collection<Species> all() {
        return TABLE.values();
    }

    /** other が me を食べるか（me にとって other は天敵か） */
    public static boolean isPredatorOf(String other, String me) {
        Species s = TABLE.get(other);
        return s != null && s.eats(me);
    }
}
