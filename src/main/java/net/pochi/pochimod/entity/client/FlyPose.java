package net.pochi.pochimod.entity.client;

import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.LivingEntity;
import net.pochi.pochimod.entity.custom.base.AttackAnimated;

/**
 * {@link SimpleMobRenderer} の動物の、動きに合わせた見た目。
 * 鳥は地面にいなければ羽ばたきのアニメーションを使う（歩く速さでは、飛んでいるか見分けられない）。
 * 攻撃のモーションを持つ動物は、攻撃したときにそれを重ねる。
 */
public final class FlyPose {
    private FlyPose() {}

    /** {@link SimpleMobRenderer} の描画の状態。空中にいるかを足したもの */
    public static class State extends LivingEntityRenderState {
        public boolean airborne;
        /** 攻撃のモーション（{@link AttackAnimated} の動物だけ動く） */
        public final AnimationState attack = new AnimationState();

        void extract(LivingEntity entity) {
            this.airborne = !entity.onGround() && !entity.isInWater() && !entity.isPassenger();
            if (entity instanceof AttackAnimated a) {
                this.attack.copyFrom(a.attackAnimationState());
            }
        }
    }

    /** 攻撃のモーション。歩く・待機のあとに重ねる */
    public static void attack(AnimationDefinition attack, ModelPart root, LivingEntityRenderState state) {
        if (state instanceof State s) {
            attack.bake(root).apply(s.attack, state.ageInTicks);
        }
    }

    public static boolean flying(LivingEntityRenderState state) {
        return state instanceof State s && s.airborne;
    }

    /** 羽ばたき。止まって浮いているときも動くように、時間で進める */
    public static void flap(AnimationDefinition fly, ModelPart root, LivingEntityRenderState state) {
        fly.bake(root).apply((long) (state.ageInTicks * 50.0F), 1.0F);
    }
}
