package net.pochi.pochimod.entity.custom;

import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.phys.Vec3;
import net.pochi.pochimod.entity.ai.EcoSwimmer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.pochi.pochimod.entity.ModEntityTypes;
import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.instance.SingletonAnimatableInstanceCache;
import com.geckolib.animation.*;
import com.geckolib.animation.object.LoopType;
import com.geckolib.animation.object.PlayState;
import com.geckolib.animation.state.AnimationTest;
import com.geckolib.animatable.manager.AnimatableManager;

public class Crocodile extends Animal implements GeoEntity, EcoSwimmer {

    private AnimatableInstanceCache factory = new SingletonAnimatableInstanceCache(this);

    public Crocodile(EntityType<? extends Crocodile> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
    }

    /** 泳ぐ移動に切り替えている間だけ、元の移動をしまっておく */
    private PathNavigation landNavigation;
    private MoveControl<?> landMoveControl;

    @Override
    public void setEcoSwimming(boolean swimming) {
        if (swimming == (this.landNavigation != null)) {
            return;
        }
        this.navigation.stop();
        if (swimming) {
            this.landNavigation = this.navigation;
            this.landMoveControl = this.moveControl;
            this.navigation = new AmphibiousPathNavigation(this, this.level());
            this.moveControl = new SmoothSwimmingMoveControl<>(this, 30, 10, 0.2F, 0.75F, false);
        } else {
            this.navigation = this.landNavigation;
            this.moveControl = this.landMoveControl;
            this.landNavigation = null;
            this.landMoveControl = null;
        }
    }

    /** 泳いでいるときは速く、目と鼻だけを水の上に出して浮く。岸に当たったらはい上がる */
    @Override
    protected void travelInWater(Vec3 input, double baseGravity, boolean isFalling, double oldY) {
        if (this.landNavigation == null) {
            super.travelInWater(input, baseGravity, isFalling, oldY);
            return;
        }
        this.moveRelative(this.getSpeed(), input);
        this.move(MoverType.SELF, this.getDeltaMovement());
        Vec3 v = this.getDeltaMovement().scale(0.9);
        double depth = this.getFluidHeight(FluidTags.WATER);
        double eye = this.getEyeHeight();
        if (this.isEyeInFluid(FluidTags.WATER)) {
            v = v.add(0, 0.012, 0);
        } else if (depth < eye - 0.08) {
            v = v.add(0, -0.012, 0);
        } else {
            v = v.multiply(1, 0.6, 1);
        }
        if (this.horizontalCollision && this.isFree(v.x, v.y + 0.6 - this.getY() + oldY, v.z)) {
            v = new Vec3(v.x, 0.3, v.z);
        }
        this.setDeltaMovement(v);
    }

    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(5, new MeleeAttackGoal(this, 1.0D, true));
        this.goalSelector.addGoal(7, new BreedGoal(this, 1.0D));
        this.goalSelector.addGoal(8, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(10, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(7, new NearestAttackableTargetGoal<>(this, Zombie.class, false));
        this.targetSelector.addGoal(8, new NearestAttackableTargetGoal<>(this, Player.class, false));
        this.targetSelector.addGoal(3, (new HurtByTargetGoal(this)).setAlertOthers());
    }

    @Override
    public AgeableMob getBreedOffspring(ServerLevel p_146743_, AgeableMob p_146744_) {
        return ModEntityTypes.CROCODILE.get().create(p_146743_, net.minecraft.world.entity.EntitySpawnReason.MOB_SUMMONED);
    }


    private PlayState predicate(AnimationTest animationState) {
        if (animationState.isMoving()) {
            animationState.controller().setAnimation(RawAnimation.begin().then("animation.model.new", LoopType.LOOP));
            return PlayState.CONTINUE;
        }

        return PlayState.STOP;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController("controller",
                0, this::predicate));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return factory;
    }

    @Override
    public boolean isFood(ItemStack p_27600_) {
        return p_27600_.is(Items.EGG);
    }
}
