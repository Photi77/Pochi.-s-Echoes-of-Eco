package net.pochi.pochimod.effect;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

/**
 * GeckoGripBoots が装備されている間、プレイヤーに付与されるマーカーエフェクト。
 * 実際の物理処理は GeckoGripArmorEventHandler#onPlayerTick() が
 * PlayerTickEvent.Pre（クライアント＋サーバー両方）で行う。
 */
public class GeckoGripEffect extends MobEffect {

    public GeckoGripEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x55FF55);
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
        return true; // 物理は PlayerTickEvent.Pre で処理
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }
}
