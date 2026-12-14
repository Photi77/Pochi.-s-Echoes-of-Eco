package net.pochi.pochimod.entity.ai;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

/**
 * カメ（Turtle）をもとにした動物が、水から岸へ上がる動き。
 * カメの泳ぎには岸へ上がる動きが無く、岸が水面より 1 段高い川やダムから出られない。
 */
public final class BankClimb {
    /** 泳いでいるときに、水面のブロックから上がれる段の数 */
    private static final float CLIMB = 2.0F;

    private BankClimb() {}

    /** {@code maxUpStep} の値。道を探すときに使われる。実際に歩いて登る高さは、地面にいるときの値 */
    public static float upStep(PathfinderMob mob, float normal) {
        return mob.isInWater() && !mob.onGround() ? Math.max(CLIMB, normal) : normal;
    }

    /** 真上の水面（一番上の水のブロック）。水の中でないか、途中がふさがっていれば null */
    @Nullable
    public static BlockPos surfaceAbove(Level level, BlockPos from) {
        BlockPos.MutableBlockPos pos = from.mutable();
        while (level.isLoaded(pos) && level.getFluidState(pos).is(FluidTags.WATER)) {
            pos.move(0, 1, 0);
        }
        return pos.getY() > from.getY() && level.getBlockState(pos).isAir() ? pos.below() : null;
    }

    /** {@code travelInWater} の後に呼ぶ。ぶつかった岸が登れる高さならよじ登る */
    public static void tick(PathfinderMob mob) {
        Vec3 v = mob.getDeltaMovement();
        if (mob.horizontalCollision && !mob.getNavigation().isDone()) {
            Vec3 forward = Vec3.directionFromRotation(0.0F, mob.getYRot()).scale(0.3);
            for (double up = 0.6; up <= CLIMB; up += 0.35) {
                if (mob.level().noCollision(mob, mob.getBoundingBox().move(forward.x, up, forward.z))) {
                    mob.setDeltaMovement(v.x, up > 0.6 ? 0.42 : 0.3, v.z);
                    return;
                }
            }
        }
        // 息が半分を切ったら、水面へ上がる（氷や洞窟の天井の下では、押しつけられて動けなくなるので上がらない）
        if (!mob.canBreatheUnderwater() && mob.getAirSupply() < mob.getMaxAirSupply() / 2 && surfaceAbove(mob.level(), mob.blockPosition()) != null) {
            mob.setDeltaMovement(v.x, Math.max(v.y, 0.2), v.z);
        }
    }
}
