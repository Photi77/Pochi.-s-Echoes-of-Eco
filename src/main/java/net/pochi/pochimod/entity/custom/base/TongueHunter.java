package net.pochi.pochimod.entity.custom.base;

/**
 * 舌を伸ばして獲物を捕まえる動物（カメレオン）。新しい AI（eco）の狩りで、近くではゆっくり忍び寄り、
 * {@link #tongueReach()} の距離まで来たら舌を伸ばして捕まえる。
 */
public interface TongueHunter {
    /** 舌の届く距離（ブロック） */
    double tongueReach();

    /** 舌を distance ブロック伸ばす（見た目だけ。捕まえる処理は AI の側） */
    void shootTongue(double distance);
}
