package net.pochi.pochimod.entity.custom.base;

import net.minecraft.world.entity.AnimationState;

/**
 * 攻撃のモーションを持つ動物。攻撃が当たる前に {@link #ATTACK_EVENT} を送り、
 * 見る側（クライアント）でこの AnimationState を始める。どの AI から攻撃しても出る。
 */
public interface AttackAnimated {
    /** アイアンゴーレムの攻撃と同じ番号（動物の親クラスでは使われていない） */
    byte ATTACK_EVENT = 4;

    AnimationState attackAnimationState();
}
