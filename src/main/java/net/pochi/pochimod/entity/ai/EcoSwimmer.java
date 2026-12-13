package net.pochi.pochimod.entity.ai;

/** 水の中も陸も動ける動物。新しい AI（eco）で動いている間だけ、泳ぐ移動に切り替える（それ以外は元の移動のまま） */
public interface EcoSwimmer {
    void setEcoSwimming(boolean swimming);
}
