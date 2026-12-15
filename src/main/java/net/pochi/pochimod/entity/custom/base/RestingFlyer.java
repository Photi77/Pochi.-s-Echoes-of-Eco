package net.pochi.pochimod.entity.custom.base;

import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.instance.SingletonAnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animation.object.LoopType;
import com.geckolib.animation.object.PlayState;
import com.geckolib.animation.state.AnimationTest;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.pochi.pochimod.entity.ai.EcoDriven;

import javax.annotation.Nullable;

/**
 * コウモリのように、とまって休み、飛び立つとふらふら飛び回る小さな生き物（チョウ・セミ・トンボ）。
 * バニラのコウモリの動きを写したもの。休んでいる間は動かず、殴られると飛び立つ。
 * アニメーションは GeckoLib で、{@link #animationPrefix()} + ".idle"（休む）／".fly"（飛ぶ）。
 */
public abstract class RestingFlyer extends Animal implements GeoEntity, EcoDriven {
    public static final float FLAP_DEGREES_PER_TICK = 74.48451F;
    public static final int TICKS_PER_FLAP = Mth.ceil(2.4166098F);
    private static final EntityDataAccessor<Byte> DATA_ID_FLAGS = SynchedEntityData.defineId(RestingFlyer.class, EntityDataSerializers.BYTE);
    protected static final TargetingConditions BAT_RESTING_TARGETING = TargetingConditions.forNonCombat().range(1.0D);

    private final AnimatableInstanceCache factory = new SingletonAnimatableInstanceCache(this);
    @Nullable
    protected BlockPos targetPosition;
    /** 新しい AI が動かしている間は、自分では飛び立ったりとまったりしない */
    private boolean ecoDriven;

    protected RestingFlyer(EntityType<? extends Animal> type, Level level) {
        super(type, level);
        if (!level.isClientSide()) {
            this.setResting(true);
        }
    }

    /** GeckoLib のアニメーションの名前の頭（"animation.butterfly" など） */
    protected abstract String animationPrefix();

    /** 休んでいるときの高さ。既定は今の高さのまま */
    protected double restingY() {
        return this.getY();
    }

    /** 飛んでいるときの上下の速さの減り方 */
    protected double verticalDrag() {
        return 0.6D;
    }

    @Override
    public boolean isFlapping() {
        return !this.isResting() && this.tickCount % TICKS_PER_FLAP == 0;
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        return null;
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return false;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ID_FLAGS, (byte) 0);
    }

    @Override
    protected float getSoundVolume() {
        return 0.1F;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.95F;
    }

    /** 既定は鳴かない（休んでいるときに乱数を 1 つ使うのはもとのコウモリの写しのまま） */
    @Nullable
    @Override
    public SoundEvent getAmbientSound() {
        if (this.isResting()) {
            this.random.nextInt(4);
        }
        return null;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return null;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return null;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void doPush(Entity entity) {
    }

    @Override
    protected void pushEntities() {
    }

    public boolean isResting() {
        return (this.entityData.get(DATA_ID_FLAGS) & 1) != 0;
    }

    public void setResting(boolean resting) {
        byte b0 = this.entityData.get(DATA_ID_FLAGS);
        if (resting) {
            this.entityData.set(DATA_ID_FLAGS, (byte) (b0 | 1));
        } else {
            this.entityData.set(DATA_ID_FLAGS, (byte) (b0 & -2));
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.isResting()) {
            this.setDeltaMovement(Vec3.ZERO);
            this.setPosRaw(this.getX(), this.restingY(), this.getZ());
        } else {
            this.setDeltaMovement(this.getDeltaMovement().multiply(1.0D, this.verticalDrag(), 1.0D));
        }
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (!this.ecoDriven) {
            this.restOrFly(level);
        }
    }

    @Override
    public void setEcoDriven(boolean driven) {
        this.ecoDriven = driven;
    }

    /** 下が固いブロックなら休み、ときどき飛び立つ。飛んでいるときは近くの点へふらふら向かう */
    protected void restOrFly(ServerLevel level) {
        BlockPos blockpos = this.blockPosition();
        BlockPos below = blockpos.below();
        if (this.isResting()) {
            boolean silent = this.isSilent();
            if (this.level().getBlockState(below).isRedstoneConductor(this.level(), blockpos)) {
                if (this.level().getRandom().nextInt(400) == 0) {
                    this.setResting(false);
                    if (silent) {
                        this.level().levelEvent((Player) null, 1025, blockpos, 0);
                    }
                }
            } else {
                this.setResting(false);
                if (silent) {
                    this.level().levelEvent((Player) null, 1025, blockpos, 0);
                }
            }
        } else {
            this.flyAround();
            if (this.random.nextInt(100) == 0 && this.level().getBlockState(below).isRedstoneConductor(this.level(), below)) {
                this.setResting(true);
            }
        }
    }

    /** 飛んでいるとき：目当ての点を選び直しながら、そちらへ向きと速さを寄せる */
    protected void flyAround() {
        if (this.targetPosition != null && (!this.level().isEmptyBlock(this.targetPosition) || this.targetPosition.getY() <= this.level().getMinY())) {
            this.targetPosition = null;
        }
        if (this.targetPosition == null || this.random.nextInt(30) == 0 || this.targetPosition.closerToCenterThan(this.position(), 2.0D)) {
            this.targetPosition = BlockPos.containing(this.getX() + (double) this.random.nextInt(7) - (double) this.random.nextInt(7), this.getY() + (double) this.random.nextInt(6) - 2.0D, this.getZ() + (double) this.random.nextInt(7) - (double) this.random.nextInt(7));
        }
        double d2 = (double) this.targetPosition.getX() + 0.5D - this.getX();
        double d0 = (double) this.targetPosition.getY() + 0.1D - this.getY();
        double d1 = (double) this.targetPosition.getZ() + 0.5D - this.getZ();
        Vec3 vec3 = this.getDeltaMovement();
        Vec3 vec31 = vec3.add((Math.signum(d2) * 0.5D - vec3.x) * (double) 0.1F, (Math.signum(d0) * (double) 0.7F - vec3.y) * (double) 0.1F, (Math.signum(d1) * 0.5D - vec3.z) * (double) 0.1F);
        this.setDeltaMovement(vec31);
        float f = (float) (Mth.atan2(vec31.z, vec31.x) * (double) (180F / (float) Math.PI)) - 90.0F;
        float f1 = Mth.wrapDegrees(f - this.getYRot());
        this.zza = 0.5F;
        this.setYRot(this.getYRot() + f1);
    }

    @Override
    protected Entity.MovementEmission getMovementEmission() {
        return Entity.MovementEmission.EVENTS;
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
    }

    @Override
    public boolean isIgnoringBlockTriggers() {
        return true;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (this.isInvulnerableToBase(source)) {
            return false;
        }
        if (this.isResting()) {
            this.setResting(false);
        }
        return super.hurtServer(level, source, amount);
    }

    @Override
    public void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.entityData.set(DATA_ID_FLAGS, input.getByteOr("BatFlags", (byte) 0));
    }

    @Override
    public void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putByte("BatFlags", this.entityData.get(DATA_ID_FLAGS));
    }

    private PlayState predicate(AnimationTest<?> state) {
        state.controller().setAnimation(RawAnimation.begin().then(this.animationPrefix() + (this.isResting() ? ".idle" : ".fly"), LoopType.LOOP));
        return PlayState.CONTINUE;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController("controller", 0, this::predicate));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.factory;
    }
}
