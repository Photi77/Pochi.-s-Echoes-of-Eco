package net.pochi.pochimod.entity.custom.base;

import net.pochi.pochimod.sound.VanillaSounds;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;

/** 立っているときだけ、歩くアニメーションをする動物。鳴き声と足音は既定でブタ */
public abstract class WalkingAnimal extends IdleAnimal {

    protected WalkingAnimal(EntityType<? extends Animal> type, Level level) {
        super(type, level);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return VanillaSounds.PIG_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return VanillaSounds.PIG_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return VanillaSounds.PIG_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(VanillaSounds.PIG_STEP, 0.15F, 1.0F);
    }

    @Override
    protected void updateWalkAnimation(float v) {
        float f;
        if (this.getPose() == Pose.STANDING) {
            f = Math.min(v * 6.0F, 1.0F);
        } else {
            f = 0.0F;
        }

        this.walkAnimation.update(f, 0.2F, this.isBaby() ? 3.0F : 1.0F);
    }
}
