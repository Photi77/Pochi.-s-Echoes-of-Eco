package net.pochi.pochimod.effect;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

public class PetrificationEffect extends MobEffect {

    public PetrificationEffect() {
        super(MobEffectCategory.HARMFUL, 0xA0A0A0);
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
        entity.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 20, amplifier + 1, false, false));
        entity.addEffect(new MobEffectInstance(MobEffects.MINING_FATIGUE, 20, amplifier, false, false));
        return true;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }
}
