package net.pochi.pochimod.entity.custom;

import net.minecraft.core.BlockPos;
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
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import net.pochi.pochimod.entity.custom.base.AgeableaterAnimal;

import javax.annotation.Nullable;

/**
 * オオセ（Wobbegong） - 海底待ち伏せ型カーペットシャーク
 * Animal継承によりデスポーンしない設計。
 * カモフラージュ対象: 砂・砂利・粘土
 * 発見時: 噛みつき攻撃（逃走なし）
 */
public class Wobbegong extends AgeableaterAnimal {

    private static final EntityDataAccessor<Boolean> IS_CAMOUFLAGED =
            SynchedEntityData.defineId(Wobbegong.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> CAMOUFLAGE_ALPHA =
            SynchedEntityData.defineId(Wobbegong.class, EntityDataSerializers.FLOAT);

    private static final java.util.Set<Block> CAMOUFLAGE_BLOCKS = java.util.Set.of(
            Blocks.SAND, Blocks.RED_SAND, Blocks.SUSPICIOUS_SAND,
            Blocks.GRAVEL, Blocks.SUSPICIOUS_GRAVEL,
            Blocks.CLAY
    );

    private int stillTicks = 0;
    private int attackCooldown = 0;

    public Wobbegong(EntityType<? extends AgeableaterAnimal> entityType, Level level) {
        super(entityType, level);
        this.moveControl = new SmoothSwimmingMoveControl(this, 85, 10, 0.02F, 0.1F, true);
        this.lookControl = new SmoothSwimmingLookControl(this, 10);
        this.setPathfindingMalus(PathType.WATER, 0.0F);
    }

    public static boolean checkWaterSpawnRules(EntityType<Wobbegong> type, LevelAccessor level,
                                                EntitySpawnReason spawnType, BlockPos pos, RandomSource random) {
        return level.getFluidState(pos.below()).is(FluidTags.WATER)
                && level.getBlockState(pos.above()).is(Blocks.WATER);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(IS_CAMOUFLAGED, false);
        builder.define(CAMOUFLAGE_ALPHA, 1.0f);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new BreathAirGoal(this));
        this.goalSelector.addGoal(0, new TryFindWaterGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.2D, true));
        // 擬態中は静止（RandomSwimmingGoalを無効化）。interval=100で十分な静止時間を確保
        this.goalSelector.addGoal(3, new RandomSwimmingGoal(this, 0.5D, 100) {
            @Override
            public boolean canUse() {
                return !Wobbegong.this.isCamouflaged() && super.canUse();
            }
        });
        this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));
        // 定義書: 発見半径=3ブロック（擬態中に近づいた時のみ攻撃）
        this.targetSelector.addGoal(1, new net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal<Player>(
                this, Player.class, 5, true, false,
                new TargetingConditions.Selector() {
                    @Override
                    public boolean test(LivingEntity livingEntity, ServerLevel serverLevel) {
                        return Wobbegong.this.distanceToSqr(livingEntity) < 9.0D;
                    }
                }  // 3ブロック = 3²=9
        ));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.8D)
                .add(Attributes.ATTACK_DAMAGE, 4.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 0.1D)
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
            if (attackCooldown > 0) attackCooldown--;
            updateCamouflageState();
        }
    }

    private void updateCamouflageState() {
        BlockPos below = this.blockPosition().below();
        BlockState blockState = this.level().getBlockState(below);
        boolean onCamouflageBlock = CAMOUFLAGE_BLOCKS.contains(blockState.getBlock());

        boolean isMoving = this.getDeltaMovement().horizontalDistanceSqr() > 0.002;
        if (!isMoving) {
            stillTicks++;
        } else {
            stillTicks = 0;
        }

        boolean shouldCamouflage = onCamouflageBlock && stillTicks >= 60 && this.isInWater();

        if (shouldCamouflage != this.entityData.get(IS_CAMOUFLAGED)) {
            this.entityData.set(IS_CAMOUFLAGED, shouldCamouflage);
        }

        float currentAlpha = this.entityData.get(CAMOUFLAGE_ALPHA);
        float targetAlpha = shouldCamouflage ? 0.2f : 1.0f;
        this.entityData.set(CAMOUFLAGE_ALPHA, currentAlpha + (targetAlpha - currentAlpha) * 0.05f);
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        if (attackCooldown > 0) return false;
        target.hurt(this.damageSources().mobAttack(this),
                (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE));
        attackCooldown = 40;
        stillTicks = 0;
        this.entityData.set(IS_CAMOUFLAGED, false);
        // 定義書: 砂埃パーティクル（SandParticle）を噛みつき位置に大量生成
        level.sendParticles(
                new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SAND.defaultBlockState()),
                target.getX(), target.getY() + 0.3, target.getZ(),
                25, 0.5, 0.4, 0.5, 0.08
        );
        return true;
    }

    public boolean isCamouflaged() {
        return this.entityData.get(IS_CAMOUFLAGED);
    }

    public float getCamouflageAlpha() {
        return this.entityData.get(CAMOUFLAGE_ALPHA);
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
        return SoundEvents.SALMON_HURT;
    }

    @Nullable
    protected SoundEvent getDeathSound() {
        return SoundEvents.SALMON_DEATH;
    }

    @Override
    public void travel(Vec3 travelVector) {
        if (this.isEffectiveAi() && this.isInWater()) {
            this.moveRelative(this.getSpeed(), travelVector);
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.9D));
            // 定義書: 海底に張り付く。浮力に対抗する下向き重力を常時適用
            this.setDeltaMovement(this.getDeltaMovement().add(0.0D, -0.03D, 0.0D));
        } else {
            super.travel(travelVector);
        }
    }
}
