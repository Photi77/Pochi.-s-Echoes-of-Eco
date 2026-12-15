package net.pochi.pochimod.entity.ai;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.phys.Vec3;
import net.pochi.pochimod.entity.custom.base.RestingFlyer;

/**
 * 新しい AI（eco）の飛ぶ動きと、小さな魚の泳ぎ。バニラの FlyingMoveControl は、空中だと速さの指定がほとんど効かないので、
 * 目当ての方へ速さを直接寄せていく。近くて同じ高さの場所へは、地面を歩いて行く（鳥だけ）。
 */
public class EcoFlyControl extends MoveControl<Mob> {
    /** 速さを目当ての向きへ寄せる割合。小さいほど大回りに曲がる */
    private static final double STEER = 0.22;
    /** 空気抵抗で減った分（バニラの 0.91）を戻す */
    private static final double DRAG = 0.91;

    private final double airSpeed;
    private final double walkRange;
    /** 羽虫のように、ふらふら飛ぶか */
    private final boolean flutters;
    private final float phase;
    /** 水の中を泳ぐ魚か */
    private final boolean swims;
    private double power = 1;
    /** この tick までは、近くへ行くときも飛ぶ */
    private int flyUntil;

    public EcoFlyControl(Mob mob, double airSpeed, double walkRange) {
        this(mob, airSpeed, walkRange, false);
    }

    private EcoFlyControl(Mob mob, double airSpeed, double walkRange, boolean swims) {
        super(mob);
        this.swims = swims;
        this.airSpeed = airSpeed;
        this.walkRange = walkRange;
        this.flutters = walkRange <= 0;
        this.phase = mob.getRandom().nextFloat() * Mth.TWO_PI;
    }

    /** 小さな魚用。速さを直接寄せて泳ぐ */
    public static EcoFlyControl swimming(Mob mob, double speed) {
        return new EcoFlyControl(mob, speed, 1, true);
    }

    /** 弱っているときに、飛ぶ速さを落とす */
    public void setPower(double power) {
        this.power = power;
    }

    /** しばらく歩かずに飛ぶ（逃げるときなど） */
    public void takeOff(int ticks) {
        this.flyUntil = Math.max(this.flyUntil, this.mob.tickCount + ticks);
    }

    @Override
    public void tick() {
        if (this.operation == Operation.JUMPING) {
            super.tick();
            return;
        }
        if (this.operation != Operation.MOVE_TO) {
            this.mob.setNoGravity(this.swims && this.mob.isInWater());
            this.mob.setYya(0.0F);
            this.mob.setZza(0.0F);
            return;
        }
        if (this.swims && !this.mob.isInWater()) {
            this.operation = Operation.WAIT; // 陸では泳げない
            this.mob.setNoGravity(false);
            return;
        }
        if (!this.swims && this.walks()) {
            this.mob.setNoGravity(false);
            super.tick();
            return;
        }
        this.operation = Operation.WAIT;
        this.fly();
    }

    private boolean walks() {
        if (!this.mob.onGround() || this.walkRange <= 0 || this.mob.tickCount < this.flyUntil || this.mob.isInWater()) {
            return false;
        }
        BlockPos to = this.mob.getNavigation().getTargetPos();
        if (to == null || this.mob.getNavigation().isDone() || Math.abs(to.getY() - this.mob.getY()) > 1.3) {
            return false;
        }
        double dx = to.getX() + 0.5 - this.mob.getX(), dz = to.getZ() + 0.5 - this.mob.getZ();
        if (dx * dx + dz * dz > this.walkRange * this.walkRange) {
            return false;
        }
        if (this.mob.horizontalCollision) {
            this.takeOff(30); // 歩いていて壁につかえたので、飛び越える
            return false;
        }
        // 飛ぶための道は地面から浮いていることがあるので、歩くときは行き先へまっすぐ向かう
        this.wantedX = to.getX() + 0.5;
        this.wantedY = this.mob.getY();
        this.wantedZ = to.getZ() + 0.5;
        if (dx * dx + dz * dz < 0.3) {
            this.mob.getNavigation().stop();
        }
        return true;
    }

    private void fly() {
        if (this.mob instanceof RestingFlyer f && f.isResting()) {
            f.setResting(false);
        }
        this.mob.setNoGravity(true);
        this.mob.setSpeed((float) this.airSpeed); // 道の途中でつかえたかを、移動の速さから判断するのに使われる
        this.mob.setYya(0.0F);
        this.mob.setZza(0.0F);
        Vec3 way = new Vec3(this.wantedX - this.mob.getX(), this.wantedY - this.mob.getY(), this.wantedZ - this.mob.getZ());
        double dist = way.length();
        if (dist < 1.0E-3) {
            return;
        }
        double speed = this.airSpeed * this.speedModifier * this.power * (this.mob.isBaby() ? 0.8 : 1);
        BlockPos end = this.mob.getNavigation().getTargetPos();
        double left = end != null && !this.mob.getNavigation().isDone() ? Math.max(dist, Math.sqrt(end.distToCenterSqr(this.mob.position()))) : dist;
        if (this.speedModifier < 1.3) {
            speed = Math.min(speed, 0.06 + 0.2 * left); // 着く前に速さを落とす（襲うとき・逃げるときは落とさない）
        }
        Vec3 want = way.scale(speed / dist);
        if (this.mob.onGround() && !this.swims) {
            want = new Vec3(want.x * 0.6, Math.max(want.y, 0.22), want.z * 0.6); // 飛び立つ
        } else if (this.mob.horizontalCollision) {
            want = want.add(0, 0.15, 0);
        }
        if (this.flutters && left > 1) {
            float t = this.mob.tickCount * 0.35F + this.phase;
            want = want.add(Mth.sin(t * 0.7F) * speed * 0.5, Mth.sin(t * 1.9F) * speed * 0.6, Mth.cos(t * 0.9F) * speed * 0.5);
        }
        Vec3 now = this.mob.getDeltaMovement().scale(1 / DRAG);
        Vec3 v = now.add(want.subtract(now).scale(STEER));
        this.mob.setDeltaMovement(v);
        if (v.horizontalDistanceSqr() > 1.0E-4) {
            float yaw = (float) (Mth.atan2(v.z, v.x) * Mth.RAD_TO_DEG) - 90.0F;
            this.mob.setYRot(this.rotlerp(this.mob.getYRot(), yaw, 25.0F));
            this.mob.setYBodyRot(this.mob.getYRot());
            float pitch = (float) -(Mth.atan2(v.y, v.horizontalDistance()) * Mth.RAD_TO_DEG);
            this.mob.setXRot(this.rotlerp(this.mob.getXRot(), Math.clamp(pitch, -50, 50), 10.0F));
        }
    }
}
