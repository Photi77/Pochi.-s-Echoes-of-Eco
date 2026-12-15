package net.pochi.pochimod.entity.ai;

/** Goal 以外（脳や毎 tick の処理）でも自分で動く動物。新しい AI（eco）が動かしている間、その動きを止める */
public interface EcoDriven {
    void setEcoDriven(boolean driven);

    /** プレイヤーの用事（アイテムを預かっている など）の間は、新しい AI は動かず、もとの動きにまかせる */
    default boolean busyWithPlayer() {
        return false;
    }
}
