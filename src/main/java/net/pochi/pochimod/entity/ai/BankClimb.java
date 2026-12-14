package net.pochi.pochimod.entity.ai;

import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.phys.Vec3;

/**
 * カメ（Turtle）をもとにした動物が、水から岸へ上がる動き。
 * カメの泳ぎには岸へ上がる動きが無く、岸が水面より 1 段高い川やダムから出られない。
 */
public final class BankClimb {
    /** 泳いでいるときに、水面のブロックから上がれる段の数 */
    private static final float CLIMB = 2.0F;
    /** 残りの息がこれより少なければ、水面へ上がる（全部で 300） */
    private static final int LOW_AIR = 150;

    private BankClimb() {}

    /** {@code maxUpStep} の値。道を探すときに使われる。実際に歩いて登る高さは、地面にいるときの値 */
    public static float upStep(PathfinderMob mob, float normal) {
        return mob.isInWater() && !mob.onGround() ? Math.max(CLIMB, normal) : normal;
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
        if (!mob.canBreatheUnderwater() && mob.getAirSupply() < LOW_AIR) {
            mob.setDeltaMovement(v.x, Math.max(v.y, 0.2), v.z);
        }
    }
}
