package net.pochi.pochimod.entity.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.SmoothSwimmingLookControl;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import net.pochi.pochimod.entity.custom.base.AgeableaterAnimal;

import javax.annotation.Nullable;

/**
 * タコ（Octopus） - 海底カモフラージュ型
 * Animal継承によりデスポーンしない設計。
 * カモフラージュ対象: 石系・砂・粘土・サンゴ系
 * 発見時: 墨噴射パーティクル + 高速逃走
 */
public class Octopus extends AgeableaterAnimal {

    private static final EntityDataAccessor<Boolean> IS_CAMOUFLAGED =
            SynchedEntityData.defineId(Octopus.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> CAMOUFLAGE_ALPHA =
            SynchedEntityData.defineId(Octopus.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> IS_PANICKING =
            SynchedEntityData.defineId(Octopus.class, EntityDataSerializers.BOOLEAN);

    private static final java.util.Set<Block> CAMOUFLAGE_BLOCKS = buildCamouflageBlocks();

    private static java.util.Set<Block> buildCamouflageBlocks() {
        java.util.Set<Block> blocks = new java.util.HashSet<>();
        blocks.add(Blocks.STONE);
        blocks.add(Blocks.COBBLESTONE);
        blocks.add(Blocks.ANDESITE);
        blocks.add(Blocks.DIORITE);
        blocks.add(Blocks.GRANITE);
        blocks.add(Blocks.DEEPSLATE);
        blocks.add(Blocks.COBBLED_DEEPSLATE);
        blocks.add(Blocks.SAND);
        blocks.add(Blocks.RED_SAND);
        blocks.add(Blocks.SUSPICIOUS_SAND);
        blocks.add(Blocks.CLAY);
        blocks.add(Blocks.TERRACOTTA);
        blocks.add(Blocks.TUBE_CORAL_BLOCK);
        blocks.add(Blocks.BRAIN_CORAL_BLOCK);
        blocks.add(Blocks.BUBBLE_CORAL_BLOCK);
        blocks.add(Blocks.FIRE_CORAL_BLOCK);
        blocks.add(Blocks.HORN_CORAL_BLOCK);
        blocks.add(Blocks.TUBE_CORAL_FAN);
        blocks.add(Blocks.BRAIN_CORAL_FAN);
        blocks.add(Blocks.BUBBLE_CORAL_FAN);
        blocks.add(Blocks.FIRE_CORAL_FAN);
        blocks.add(Blocks.HORN_CORAL_FAN);
        return java.util.Collections.unmodifiableSet(blocks);
    }

    private int stillTicks = 0;
    private int panicCooldown = 0;

    public Octopus(EntityType<? extends AgeableaterAnimal> entityType, Level level) {
        super(entityType, level);
        this.moveControl = new SmoothSwimmingMoveControl(this, 85, 10, 0.02F, 0.1F, true);
        this.lookControl = new SmoothSwimmingLookControl(this, 10);
        this.setPathfindingMalus(PathType.WATER, 0.0F);
    }

    public static boolean checkWaterSpawnRules(EntityType<Octopus> type, LevelAccessor level,
                                                EntitySpawnReason spawnType, BlockPos pos, RandomSource random) {
        return level.getFluidState(pos.below()).is(FluidTags.WATER)
                && level.getBlockState(pos.above()).is(Blocks.WATER);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(IS_CAMOUFLAGED, false);
        builder.define(CAMOUFLAGE_ALPHA, 1.0f);
        builder.define(IS_PANICKING, false);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new BreathAirGoal(this));
        this.goalSelector.addGoal(0, new TryFindWaterGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.8D));
        // 定義書: 擬態中は静止、発見時（isPanicking）または非擬態時のみ逃走
        this.goalSelector.addGoal(2, new AvoidEntityGoal<>(this, Player.class, 6.0F, 1.2D, 1.8D) {
            @Override
            public boolean canUse() {
                return (Octopus.this.isPanicking() || !Octopus.this.isCamouflaged()) && super.canUse();
            }
            @Override
            public boolean canContinueToUse() {
                return (Octopus.this.isPanicking() || !Octopus.this.isCamouflaged()) && super.canContinueToUse();
            }
        });
        // 擬態中は静止（RandomSwimmingGoalを無効化）。interval=100で十分な静止時間を確保
        this.goalSelector.addGoal(3, new RandomSwimmingGoal(this, 0.6D, 100) {
            @Override
            public boolean canUse() {
                return !Octopus.this.isCamouflaged() && super.canUse();
            }
        });
        this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 12.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.8D)
                .add(Attributes.WATER_MOVEMENT_EFFICIENCY, 0.5D);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new WaterBoundPathNavigation(this, level);
    }

    @Override
    public void tick() {
        super.tick();

        if (!this.level().isClientSide()) {
            if (panicCooldown > 0) panicCooldown--;
            updateCamouflageState();
        }

        // 逃走中の墨パーティクル（クライアント側）
        if (this.level().isClientSide() && this.entityData.get(IS_PANICKING) && this.isInWater()) {
            if (this.random.nextFloat() < 0.3f) {
                this.level().addParticle(ParticleTypes.SQUID_INK,
                        this.getX(), this.getY() + 0.2, this.getZ(),
                        (this.random.nextDouble() - 0.5) * 0.1,
                        (this.random.nextDouble() - 0.5) * 0.1,
                        (this.random.nextDouble() - 0.5) * 0.1);
            }
        }
    }

    private void updateCamouflageState() {
        if (panicCooldown > 0) {
            this.entityData.set(IS_CAMOUFLAGED, false);
            this.entityData.set(IS_PANICKING, true);
            stillTicks = 0;
            float alpha = this.entityData.get(CAMOUFLAGE_ALPHA);
            this.entityData.set(CAMOUFLAGE_ALPHA, Math.min(1.0f, alpha + 0.05f));
            return;
        }

        this.entityData.set(IS_PANICKING, false);

        BlockPos below = this.blockPosition().below();
        BlockState blockState = this.level().getBlockState(below);
        boolean onCamouflageBlock = CAMOUFLAGE_BLOCKS.contains(blockState.getBlock());

        boolean isMoving = this.getDeltaMovement().horizontalDistanceSqr() > 0.002;
        if (!isMoving) {
            stillTicks++;
        } else {
            stillTicks = 0;
        }

        // 発見半径: プレイヤーが6ブロック以内
        Player nearestPlayer = this.level().getNearestPlayer(this, 6.0);
        if (nearestPlayer != null && this.entityData.get(IS_CAMOUFLAGED)) {
            triggerPanic();
            return;
        }

        boolean shouldCamouflage = onCamouflageBlock && stillTicks >= 60 && this.isInWater()
                && nearestPlayer == null;

        if (shouldCamouflage != this.entityData.get(IS_CAMOUFLAGED)) {
            this.entityData.set(IS_CAMOUFLAGED, shouldCamouflage);
        }

        float currentAlpha = this.entityData.get(CAMOUFLAGE_ALPHA);
        float targetAlpha = shouldCamouflage ? 0.15f : 1.0f;
        this.entityData.set(CAMOUFLAGE_ALPHA, currentAlpha + (targetAlpha - currentAlpha) * 0.05f);
    }

    private void triggerPanic() {
        this.entityData.set(IS_CAMOUFLAGED, false);
        this.entityData.set(IS_PANICKING, true);
        panicCooldown = 60;
        stillTicks = 0;
    }

    public boolean isCamouflaged() {
        return this.entityData.get(IS_CAMOUFLAGED);
    }

    public float getCamouflageAlpha() {
        return this.entityData.get(CAMOUFLAGE_ALPHA);
    }

    public boolean isPanicking() {
        return this.entityData.get(IS_PANICKING);
    }

    @Override
    public void addAdditionalSaveData(net.minecraft.world.level.storage.ValueOutput compound) {
        super.addAdditionalSaveData(compound);
        compound.putBoolean("IsCamouflaged", this.isCamouflaged());
        compound.putFloat("CamouflageAlpha", this.getCamouflageAlpha());
        compound.putInt("StillTicks", this.stillTicks);
    }

    @Override
    public void readAdditionalSaveData(net.minecraft.world.level.storage.ValueInput compound) {
        super.readAdditionalSaveData(compound);
        this.entityData.set(IS_CAMOUFLAGED, compound.getBooleanOr("IsCamouflaged", false));
        this.entityData.set(CAMOUFLAGE_ALPHA, compound.getFloatOr("CamouflageAlpha", 1.0f));
        this.stillTicks = compound.getIntOr("StillTicks", 0);
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                        EntitySpawnReason spawnType, @Nullable SpawnGroupData spawnGroupData) {
        this.setAirSupply(this.getMaxAirSupply());
        this.setXRot(0.0F);
        return super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        return null;
    }

    @Nullable
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.SQUID_HURT;
    }

    @Nullable
    protected SoundEvent getDeathSound() {
        return SoundEvents.SQUID_DEATH;
    }

    @Nullable
    protected SoundEvent getAmbientSound() {
        return SoundEvents.SQUID_AMBIENT;
    }

    @Override
    public void travel(Vec3 travelVector) {
        if (this.isEffectiveAi() && this.isInWater()) {
            this.moveRelative(this.getSpeed(), travelVector);
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.9D));
            // 海底に留まる。浮力に対抗する下向き重力を適用
            this.setDeltaMovement(this.getDeltaMovement().add(0.0D, -0.02D, 0.0D));
        } else {
            super.travel(travelVector);
        }
    }
}
