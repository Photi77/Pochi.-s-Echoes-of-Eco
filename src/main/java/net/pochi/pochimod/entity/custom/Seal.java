package net.pochi.pochimod.entity.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.animal.turtle.Turtle;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.pochi.pochimod.entity.ModEntityTypes;
import net.pochi.pochimod.entity.ai.BankClimb;

import javax.annotation.Nullable;

public class Seal extends Turtle implements PlayerRideableJumping {

    // 乗ったときの動きは、バニラのオウムガイ（AbstractNautilus）と同じ値・同じ計算。
    // オウムガイは移動速度の属性が 1.0 なので、ここでは属性を掛けずにそのまま使う。
    private static final float RIDDEN_SPEED_IN_WATER = 0.0325F;
    private static final float RIDDEN_SPEED_ON_LAND = 0.02F;
    private static final float DASH_IN_WATER = 1.2F;
    private static final float DASH_ON_LAND = 0.5F;
    private static final int DASH_COOLDOWN = 40;
    private static final int DASH_TICKS = 5;
    private static final EntityDataAccessor<Boolean> DASH = SynchedEntityData.defineId(Seal.class, EntityDataSerializers.BOOLEAN);
    private int dashCooldown = 0;
    private float pendingDash = 0.0F;

    public final net.minecraft.world.entity.AnimationState idleAnimationState = new net.minecraft.world.entity.AnimationState();
    private int idleAnimationTimeout = 0;

    public Seal(EntityType<? extends Turtle> p_28316_, Level p_28317_) {
        super(p_28316_, p_28317_);
        this.moveControl = new GiantOtter.TurtleMoveControl(this);
    }

    /** 誰かを乗せているときは、乗り心地を変えないよう元の高さのまま */
    @Override
    public float maxUpStep() {
        return this.isVehicle() ? super.maxUpStep() : BankClimb.upStep(this, super.maxUpStep());
    }

    @Override
    protected void travelInWater(Vec3 input, double baseGravity, boolean isFalling, double oldY) {
        if (this.getControllingPassenger() instanceof Player) {
            this.moveRelative(this.getSpeed(), input);
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.9));
            return;
        }
        super.travelInWater(input, baseGravity, isFalling, oldY);
        if (!this.isVehicle()) BankClimb.tick(this);
    }

    @Override
    public InteractionResult mobInteract(Player pPlayer, InteractionHand pHand) {
        if(pHand == InteractionHand.MAIN_HAND) {

            if(pPlayer.isShiftKeyDown()){
                for(int i = 0; i<20; i++) {
                    this.level().addParticle(ParticleTypes.TOTEM_OF_UNDYING, this.getX() - 1 + this.random.triangle(1,1), this.getY() + 1 + this.random.triangle(1,1),
                            this.getZ() - 1 + this.random.triangle(1,1), 0, 0, 0);
                }
            }

            if(!pPlayer.isCrouching()) {
                setRiding(pPlayer);
            } else {
                // TOGGLES SITTING FOR OUR ENTITY

            }
            return InteractionResult.SUCCESS;
        }

        return super.mobInteract(pPlayer, pHand);
    }

    private void setRiding(Player pPlayer) {
        pPlayer.setYRot(this.getYRot());
        pPlayer.setXRot(this.getXRot());
        pPlayer.startRiding(this);
    }

    @Override
    public void tick() {
        super.tick();
        if(this.getControllingPassenger() instanceof Player player){
            player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING,200,3));
        }
        if (this.isDashing() && this.dashCooldown < DASH_COOLDOWN - DASH_TICKS) {
            this.setDashing(false);
        }
        if (this.dashCooldown > 0) {
            this.dashCooldown--;
        }
        if (this.level().isClientSide()) {
            this.setupAnimationStates();
        }
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel p_146743_, AgeableMob p_146744_) {
        return ModEntityTypes.SEAL.get().create(p_146743_, net.minecraft.world.entity.EntitySpawnReason.MOB_SUMMONED);
    }

    @Nullable
    @Override
    public LivingEntity getControllingPassenger() {
        return this.getFirstPassenger() instanceof Player player ? player : super.getControllingPassenger();
    }

    /** 見ている方向へ泳ぐ。上下も視線で決まる。後ろへは半分の速さ */
    @Override
    protected Vec3 getRiddenInput(Player controller, Vec3 selfInput) {
        float forward = 0.0F;
        float up = 0.0F;
        if (controller.zza != 0.0F) {
            forward = Mth.cos(controller.getXRot() * Mth.DEG_TO_RAD);
            up = -Mth.sin(controller.getXRot() * Mth.DEG_TO_RAD);
            if (controller.zza < 0.0F) {
                forward *= -0.5F;
                up *= -0.5F;
            }
        }
        return new Vec3(controller.xxa, up, forward);
    }

    @Override
    protected float getRiddenSpeed(Player controller) {
        return this.isInWater() ? RIDDEN_SPEED_IN_WATER : RIDDEN_SPEED_ON_LAND;
    }

    @Override
    protected void tickRidden(Player controller, Vec3 riddenInput) {
        super.tickRidden(controller, riddenInput);
        float yRot = this.getYRot();
        yRot += Mth.wrapDegrees(controller.getYRot() - yRot) * 0.5F;
        this.setRot(yRot, controller.getXRot() * 0.5F);
        this.yRotO = this.yBodyRot = this.yHeadRot = yRot;
        if (this.isLocalInstanceAuthoritative()) {
            if (this.pendingDash > 0.0F && !this.isJumping()) {
                this.dash(this.pendingDash, controller);
            }
            this.pendingDash = 0.0F;
        }
    }

    /** ジャンプキーをためて離すと、見ている方向へ突進する */
    private void dash(float amount, Player controller) {
        this.addDeltaMovement(controller.getLookAngle()
                .scale((this.isInWater() ? DASH_IN_WATER : DASH_ON_LAND) * amount * this.getBlockSpeedFactor()));
        this.dashCooldown = DASH_COOLDOWN;
        this.setDashing(true);
        this.needsSync = true;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DASH, false);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
        if (!this.firstTick && DASH.equals(accessor) && this.dashCooldown == 0) {
            this.dashCooldown = DASH_COOLDOWN;
        }
        super.onSyncedDataUpdated(accessor);
    }

    public boolean isDashing() {
        return this.entityData.get(DASH);
    }

    private void setDashing(boolean dashing) {
        this.entityData.set(DASH, dashing);
    }

    @Override
    public boolean canJump() {
        return this.getControllingPassenger() instanceof Player;
    }

    @Override
    public void onPlayerJump(int jumpAmount) {
        if (this.dashCooldown <= 0) {
            this.pendingDash = this.getPlayerJumpPendingScale(jumpAmount);
        }
    }

    @Override
    public void handleStartJump(int jumpScale) {
        this.gameEvent(GameEvent.ENTITY_ACTION);
        this.setDashing(true);
    }

    @Override
    public void handleStopJump() {
    }

    @Override
    public int getJumpCooldown() {
        return this.dashCooldown;
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity pLivingEntity) {
        Direction direction = this.getMotionDirection();
        if (direction.getAxis() != Direction.Axis.Y) {
            int[][] offsets = DismountHelper.offsetsForDirection(direction);
            BlockPos blockpos = this.blockPosition();
            BlockPos.MutableBlockPos blockpos$mutableblockpos = new BlockPos.MutableBlockPos();

            for (Pose pose : pLivingEntity.getDismountPoses()) {
                AABB aabb = pLivingEntity.getLocalBoundsForPose(pose);

                for (int[] offset : offsets) {
                    blockpos$mutableblockpos.set(blockpos.getX() + offset[0], blockpos.getY(), blockpos.getZ() + offset[1]);
                    double d0 = this.level().getBlockFloorHeight(blockpos$mutableblockpos);
                    if (DismountHelper.isBlockFloorValid(d0)) {
                        Vec3 vec3 = Vec3.upFromBottomCenterOf(blockpos$mutableblockpos, d0);
                        if (DismountHelper.canDismountTo(this.level(), pLivingEntity, aabb.move(vec3))) {
                            pLivingEntity.setPose(pose);
                            return vec3;
                        }
                    }
                }
            }
        }

        return super.getDismountLocationForPassenger(pLivingEntity);
    }

    public static boolean checkSealSpawnRules(EntityType<Seal> p_218277_, LevelAccessor p_218278_, EntitySpawnReason p_218279_, BlockPos p_218280_, RandomSource p_218281_) {
        return p_218278_.getFluidState(p_218280_.below()).is(FluidTags.WATER) && p_218278_.getBlockState(p_218280_.above()).is(Blocks.WATER);

    }

    private void setupAnimationStates() {
        if (this.idleAnimationTimeout <= 0) {
            this.idleAnimationTimeout = this.random.nextInt(40) + 80;
            this.idleAnimationState.start(this.tickCount);
        } else {
            --this.idleAnimationTimeout;
        }
    }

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
