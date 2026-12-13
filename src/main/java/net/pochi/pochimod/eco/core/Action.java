package net.pochi.pochimod.eco.core;

/** 生態系の AI が選ぶ行動。どの行動も、周りのもの（または自分）が出す「広告」から選ばれる */
public enum Action {
    /** ぶらぶら歩く（退屈を減らす。空腹なのに食べ物が見えないときは探しに歩く） */
    WANDER("散歩"),
    /** その場で休む（眠気を減らす） */
    REST("休む"),
    /** 草を食べる（上位の仲間が近くで食べていると、下位は待つ） */
    GRAZE("草を食べる"),
    /** 獲物を襲う（子や群れから離れた獲物ほどねらう） */
    HUNT("狩り"),
    /** 怖い相手から逃げる */
    FLEE("逃げる"),
    /** 立ち止まって怖い相手を見る（遠くに天敵がいる、逃げた直後） */
    WATCH("見張る"),
    /** 上位の仲間（子なら親）について行く */
    FOLLOW("ついて行く"),
    /** 仲間のそばで過ごす（さみしさを減らす） */
    GROOM("仲間と過ごす"),
    /** 少し上の順位の仲間に挑む */
    CHALLENGE("順位争い"),
    /** 襲われている子を守るため、天敵に立ち向かう */
    DEFEND("子を守る"),
    /** 攻撃してきた相手にやり返す */
    FIGHT("反撃");

    private final String label;

    Action(String label) {
        this.label = label;
    }

    /** 画面に出す名前 */
    public String label() {
        return this.label;
    }
}
