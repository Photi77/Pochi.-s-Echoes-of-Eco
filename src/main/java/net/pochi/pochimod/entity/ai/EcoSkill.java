package net.pochi.pochimod.entity.ai;

/**
 * その動物ならではの特技の Goal に付ける目印（苗木を植える、蜂の巣を荒らす、作物を育てる など）。
 * 新しい AI（eco）で動いている間は、ふつうの Goal は止まるが、これが付いた Goal だけは
 * 「特技」という行動として、元のまま使われる。新しい特技の Goal を作ったら、これを付ける。
 */
public interface EcoSkill {
    /** 終わりの無い特技（プレイヤーについて行く など）を、どれだけ続けたら一度やめるか（tick） */
    default int maxSkillTicks() {
        return 3600;
    }

    /** 食事でもある特技か（シカが木の皮を食べる など）。true なら、お腹がすいたときだけ行い、終わると満たされる */
    default boolean isMeal() {
        return false;
    }

    /** お腹がすいたので、次の canUse ですぐ探す（探す間隔を待たない）。食事の特技だけ */
    default void searchNow() {
    }

    /** これまでに特技をやり終えた回数（食事の特技で、食べ終わったかを知るのに使う） */
    default int timesDone() {
        return 0;
    }
}
