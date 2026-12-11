package net.pochi.pochimod.entity.custom.base;

import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;

/** 待機アニメーションを、4〜6秒ごとに繰り返す動物 */
public abstract class IdleAnimal extends Animal {
    public final AnimationState idleAnimationState = new AnimationState();
    protected int idleAnimationTimeout = 0;

    protected IdleAnimal(EntityType<? extends Animal> type, Level level) {
        super(type, level);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            this.setupAnimationStates();
        }
    }

    protected void setupAnimationStates() {
        if (this.idleAnimationTimeout <= 0) {
            this.idleAnimationTimeout = this.random.nextInt(40) + 80;
            this.idleAnimationState.start(this.tickCount);
        } else {
            --this.idleAnimationTimeout;
        }
    }
}
