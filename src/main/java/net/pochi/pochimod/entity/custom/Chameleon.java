package net.pochi.pochimod.entity.custom;

import net.pochi.pochimod.entity.custom.base.TongueHunter;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.LivingEntity;
import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;

public class Chameleon extends PathfinderMob implements GeoEntity, TongueHunter {
    /** 舌を伸ばしている長さ（ブロック。0 なら引っ込めている） */
    private static final EntityDataAccessor<Float> TONGUE_REACH =
        SynchedEntityData.defineId(Chameleon.class, EntityDataSerializers.FLOAT);
    private static final double TONGUE_REACH_BLOCKS = 2.5;
    private int tongueTimer;
    /** 最後に伸ばした舌の長さ（引っ込める間も、この長さで縮める。クライアント） */
    public float tongueLength;
    private static final EntityDataAccessor<Boolean> IS_CAMOUFLAGED = 
        SynchedEntityData.defineId(Chameleon.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> CAMOUFLAGE_ALPHA = 
        SynchedEntityData.defineId(Chameleon.class, EntityDataSerializers.FLOAT);
    
    // 体に重ねる直下のブロックの模様（クライアントだけで使う。ChameleonRenderer が 1 tick に 1 回更新する）
    public @org.jspecify.annotations.Nullable BlockState camoBlock;
    public @org.jspecify.annotations.Nullable Identifier camoTexture, camoNextTexture;
    public int camoColor = 0xFFFFFF, camoNextColor = 0xFFFFFF, camoTick = -1;
    public float camoAmount;
    private int camouflageTimer = 0;
    
    // アニメーション用
    public float eyeRotationY = 0.0f;
    public float prevEyeRotationY = 0.0f;
    public float eyeRotationX = 0.0f; 
    public float prevEyeRotationX = 0.0f;
    public float tongueExtension = 0.0f;
    public float prevTongueExtension = 0.0f;
    
    public Chameleon(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
    }
    
    @Override
    protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(TONGUE_REACH, 0.0f);
        builder.define(IS_CAMOUFLAGED, false);
        builder.define(CAMOUFLAGE_ALPHA, 1.0f);
    }
    
    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FloatGoal(this));
    }
    
    @Override
    public void tick() {
        super.tick();
        
        // アニメーション更新
        updateAnimations();
        
        if (!this.level().isClientSide()) {
            updateCamouflageState();
        }
    }
    
    private void updateAnimations() {
        this.prevEyeRotationY = this.eyeRotationY;
        this.prevEyeRotationX = this.eyeRotationX;
        this.prevTongueExtension = this.tongueExtension;
        
        // 目の動き（独立して動く）
        if (this.getTarget() != null) {
            LivingEntity target = this.getTarget();
            Vec3 eyePos = this.getEyePosition();
            Vec3 targetPos = target.getEyePosition();
            Vec3 diff = targetPos.subtract(eyePos).normalize();
            
            this.eyeRotationY = (float) Math.atan2(diff.x, diff.z);
            this.eyeRotationX = (float) Math.asin(-diff.y);
        } else {
            // ランダムな目の動き
            if (this.random.nextFloat() < 0.02f) {
                this.eyeRotationY += (this.random.nextFloat() - 0.5f) * 0.5f;
                this.eyeRotationX += (this.random.nextFloat() - 0.5f) * 0.3f;
            }
        }
        
        // 舌の動き：伸ばすときは速く（3 tick）、引っ込めるときは少しゆっくり
        float reach = this.entityData.get(TONGUE_REACH);
        if (reach > 0) {
            this.tongueLength = reach;
            this.tongueExtension = Math.min(this.tongueExtension + 0.35f, 1.0f);
        } else {
            this.tongueExtension = Math.max(this.tongueExtension - 0.2f, 0.0f);
        }
        if (!this.level().isClientSide() && this.tongueTimer > 0 && --this.tongueTimer == 0) {
            this.entityData.set(TONGUE_REACH, 0.0f);
        }
    }
    
    private void updateCamouflageState() {
        boolean shouldCamouflage = shouldActivateCamouflage();
        boolean isCamouflaged = this.entityData.get(IS_CAMOUFLAGED);
        
        if (shouldCamouflage && !isCamouflaged) {
            // カモフラージュ開始
            this.entityData.set(IS_CAMOUFLAGED, true);
            this.camouflageTimer = 0;
        } else if (!shouldCamouflage && isCamouflaged) {
            // カモフラージュ終了
            this.entityData.set(IS_CAMOUFLAGED, false);
            this.camouflageTimer = 0;
        }
        
        // カモフラージュのアルファ値を更新
        if (isCamouflaged) {
            this.camouflageTimer++;
            float alpha = Math.max(0.3f, 1.0f - (this.camouflageTimer / 60.0f)); // 3秒でほぼ透明
            this.entityData.set(CAMOUFLAGE_ALPHA, alpha);
        } else {
            this.camouflageTimer++;
            float alpha = Math.min(1.0f, 0.3f + (this.camouflageTimer / 40.0f)); // 2秒で完全表示
            this.entityData.set(CAMOUFLAGE_ALPHA, alpha);
        }
    }
    
    private boolean shouldActivateCamouflage() {
        // プレイヤーが近くにいない、かつ動いていない場合にカモフラージュ
        Player nearestPlayer = this.level().getNearestPlayer(this, 8.0);
        boolean playerNearby = nearestPlayer != null;
        boolean isMoving = this.getDeltaMovement().horizontalDistanceSqr() > 0.001;
        
        return !playerNearby && !isMoving && this.onGround();
    }
    
    @Override
    public void addAdditionalSaveData(net.minecraft.world.level.storage.ValueOutput compound) {
        super.addAdditionalSaveData(compound);
        compound.putBoolean("IsCamouflaged", this.entityData.get(IS_CAMOUFLAGED));
        compound.putFloat("CamouflageAlpha", this.entityData.get(CAMOUFLAGE_ALPHA));
        compound.putInt("CamouflageTimer", this.camouflageTimer);
    }
    
    @Override
    public void readAdditionalSaveData(net.minecraft.world.level.storage.ValueInput compound) {
        super.readAdditionalSaveData(compound);
        this.entityData.set(IS_CAMOUFLAGED, compound.getBooleanOr("IsCamouflaged", false));
        this.entityData.set(CAMOUFLAGE_ALPHA, compound.getFloatOr("CamouflageAlpha", 0.0f));
        this.camouflageTimer = compound.getIntOr("CamouflageTimer", 0);
    }
    
    // 公開メソッド
    public boolean isCamouflaged() {
        return this.entityData.get(IS_CAMOUFLAGED);
    }
    
    public float getCamouflageAlpha() {
        return this.entityData.get(CAMOUFLAGE_ALPHA);
    }
    
    public float getEyeRotationY(float partialTick) {
        return Mth.lerp(partialTick, this.prevEyeRotationY, this.eyeRotationY);
    }
    
    public float getEyeRotationX(float partialTick) {
        return Mth.lerp(partialTick, this.prevEyeRotationX, this.eyeRotationX);
    }
    
    @Override
    public double tongueReach() {
        return TONGUE_REACH_BLOCKS;
    }

    @Override
    public void shootTongue(double distance) {
        this.entityData.set(TONGUE_REACH, (float) distance);
        this.tongueTimer = 6;
    }

    public float getTongueExtension(float partialTick) {
        return Mth.lerp(partialTick, this.prevTongueExtension, this.tongueExtension);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {

    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return null;
    }

    // カスタムAIゴール
}