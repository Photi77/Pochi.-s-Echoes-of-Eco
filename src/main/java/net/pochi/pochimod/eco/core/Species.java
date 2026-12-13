package net.pochi.pochimod.eco.core;

import java.util.Set;

/**
 * 種の性質（生態系の AI が使う）。Minecraft に依存しない。
 *
 * @param id            種の名前（"quokka" など。エンティティの登録名と同じにする）
 * @param group         群れの作り方（群れで狩るか、獲物を分けるか。群れでまとまるかは個体の社交性で決まる）
 * @param grazer        草を食べるか
 * @param prey          食べる動物の id
 * @param fearsPlayer   プレイヤーを怖がるか
 * @param activeTime    起きている時間
 * @param hungerPerTick 1 tick で増える空腹（0〜1）。1 / 24000 なら 1 日で空っぽになる
 * @param senseRadius   周りを見る距離（ブロック）
 * @param fleeRadius    天敵がこの距離より近いと怖くなる
 * @param groupRadius   仲間とこのくらいの距離にいたい
 * @param mealValue     この動物を食べたときに減る空腹（0〜1）
 * @param strength      けんかの強さ（大人で体力が満タンのとき。比べるだけなので単位は無い）
 * @param stealth       忍び寄りのうまさ。0 なら普通、1 なら獲物は半分の距離に来るまで気づかない
 * @param breedPerTick  1 tick でたまる、子を作りたい気持ち（0〜1）
 * @param crowd         近くに同じ種がこの数いたら、自然には増えない
 * @param preyNeed      1 匹が暮らすのに、近くにいてほしい獲物の数（草食は 0）。足りないと旅立ち、子も作らない
 * @param traits        一部の種だけの特別な性質（針・水浴び・子だけをねらう など）
 * @param temper        性格の真ん中の値。個体ごとにこの前後でばらつく
 */
public record Species(
        String id,
        GroupStyle group,
        boolean grazer,
        Set<String> prey,
        boolean fearsPlayer,
        ActiveTime activeTime,
        double hungerPerTick,
        double senseRadius,
        double fleeRadius,
        double groupRadius,
        double mealValue,
        double strength,
        double stealth,
        double breedPerTick,
        int crowd,
        double preyNeed,
        Traits traits,
        Personality temper) {

    /** 群れの作り方 */
    public enum GroupStyle {
        /** ふだんは単独 */
        SOLITARY,
        /** 群れで暮らす草食（一緒に逃げ、子を守る） */
        HERD,
        /** 群れで狩り、獲物を分ける */
        PACK
    }

    /** 起きている時間。起きていない時間は眠くなりやすい */
    public enum ActiveTime { DAY, NIGHT, ANY }

    /** その動物（子か大人か）を食べるか */
    public boolean eats(String other, boolean baby) {
        return this.prey.contains(other) || (baby && this.traits.youngPrey().contains(other));
    }

    /** 子だけでも食べる種か（子がねらわれる大人にとっても、気になる相手） */
    public boolean huntsAny(String other) {
        return this.eats(other, true);
    }

    public boolean isHunter() {
        return !this.prey.isEmpty();
    }

    public boolean isAwake(boolean day) {
        return switch (this.activeTime) {
            case DAY -> day;
            case NIGHT -> !day;
            case ANY -> true;
        };
    }
}
