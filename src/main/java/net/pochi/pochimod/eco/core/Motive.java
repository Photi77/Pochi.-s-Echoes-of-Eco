package net.pochi.pochimod.eco.core;

/**
 * 欲求の種類。どれも 0（満ちている）〜 1（とても足りない）。
 * 行動は「どの欲求をどれだけ満たすか」で点が付く（{@link Mind}）。
 */
public enum Motive {
    /** 空腹。時間で増え、食べると減る */
    HUNGER("空腹"),
    /** 眠気。起きていると増え、休むと減る。起きていない時間は速く増える */
    ENERGY("眠気"),
    /** 怖さ。たまるものではなく、そのときの天敵・攻撃してくる相手から決まる */
    SAFETY("怖さ"),
    /** さみしさ。仲間から離れていると増え（社交性しだい）、近くにいると減る */
    SOCIAL("さみしさ"),
    /** 退屈。じっとしていると増え、歩き回ると減る */
    CURIOSITY("退屈"),
    /** 順位を上げたい気持ち。攻撃性しだいで増え、順位を争うと減る */
    STATUS("順位欲"),
    /** 子を作りたい気持ち。大人だけ、種ごとの日数でたまり、子が生まれると 0 に戻る */
    MATING("繁殖"),
    /** 水に入りたい気持ち。水浴びをする種だけたまり、水の中で減る */
    BATHING("水浴び"),
    /** 子を守りたい気持ち。たまるものではなく、親の愛情そのもの */
    FAMILY("子を守る");

    private final String label;

    Motive(String label) {
        this.label = label;
    }

    public String label() {
        return this.label;
    }
}
