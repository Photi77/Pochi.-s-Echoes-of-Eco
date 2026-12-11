package net.pochi.pochimod.entity.custom;

import net.pochi.pochimod.entity.custom.base.FlappingBird;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.illager.AbstractIllager;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.pochi.pochimod.entity.ModEntityTypes;

import javax.annotation.Nullable;
import net.pochi.pochimod.entity.ai.TreePerchWanderGoal;

public class HarpyEagle extends FlappingBird {

    public HarpyEagle(EntityType<? extends Animal> entityType, Level level) {
        super(entityType, level);
        // 獲物を追って素早く向きを変えられるように、上下の向きの変え方を大きめにする
        this.moveControl = new FlyingMoveControl(this, 20, false);
        this.setPathfindingMalus(PathType.FIRE_IN_NEIGHBOR, -1.0F);
        this.setPathfindingMalus(PathType.FIRE, -1.0F);
        this.setPathfindingMalus(PathType.COCOA, -1.0F);
    }

    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 2.0D, true));
        //this.goalSelector.addGoal(2,new HarpyEagle.HarpyEagleAttackPlayerTargetGoal());
        this.goalSelector.addGoal(2, new TreePerchWanderGoal(this, 1.5D));
        this.goalSelector.addGoal(4, new BreedGoal(this, 1.0D));
        this.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.targetSelector.addGoal(5, new NearestAttackableTargetGoal<>(this, Monster.class, false));
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, AbstractIllager.class, false));
        this.targetSelector.addGoal(3, (new HurtByTargetGoal(this)).setAlertOthers());
    }

    protected float getStandingEyeHeight(Pose pPose, EntityDimensions pSize) {
        return pSize.height() * 0.6F;
    }

    /**
     * 空中での加速。バニラは空中だと FLYING_SPEED を見ずに 0.02 で固定なので、ワシが人より遅く飛んでいた。
     * getSpeed()（＝ゴールの速さの倍率 × FLYING_SPEED）に合わせて加速する。
     * 空気抵抗（×0.91）とつり合う速さはおよそ「加速 × 11」：うろつき（1.5倍）で約 0.5、攻撃（2.0倍）で約 0.67 ブロック/tick
     */
    @Override
    protected float getFlyingSpeed() {
        if (this.onGround() || this.isVehicle()) {
            return super.getFlyingSpeed();
        }
        return Math.max(0.02F, this.getSpeed() * 0.02F);
    }

    /** 獲物がいるあいだはゆっくり降りずに急降下する */
    @Override
    protected boolean glidesWhenFalling() {
        return this.getTarget() == null;
    }

    public boolean causeFallDamage(float pFallDistance, float pMultiplier, DamageSource pSource) {
        return false;
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel p_146743_, AgeableMob p_146744_) {
        return ModEntityTypes.HARPY_EAGLE.get().create(p_146743_, net.minecraft.world.entity.EntitySpawnReason.MOB_SUMMONED);
    }

    protected SoundEvent getAmbientSound() {
        return SoundEvents.PARROT_AMBIENT;
    }

    protected SoundEvent getHurtSound(DamageSource pDamageSource) {
        return SoundEvents.PARROT_HURT;
    }

    protected SoundEvent getDeathSound() {
        return SoundEvents.PARROT_DEATH;
    }

    protected void playStepSound(BlockPos pPos, BlockState pBlock) {
        this.playSound(SoundEvents.PARROT_STEP, 0.15F, 1.0F);
    }

    protected float getSoundVolume() {
        return 0.2F;
    }

    @Override
    public boolean isFood(ItemStack p_27600_) {
        return p_27600_.is(Items.CHICKEN);
    }

}
