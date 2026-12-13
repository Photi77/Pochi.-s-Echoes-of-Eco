package net.pochi.pochimod.entity.ai;

/** 攻撃のアニメーションを持つ動物。新しい AI（eco）が、戦っている間だけ true にする */
public interface AttackPose {
    void setAttacking(boolean attacking);
}
