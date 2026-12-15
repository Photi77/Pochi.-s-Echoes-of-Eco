package net.pochi.pochimod.entity.client;

import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;

/** 鳥の見た目。地面にいなければ羽ばたきのアニメーションを使う（歩く速さでは、飛んでいるか見分けられない） */
public final class FlyPose {
    private FlyPose() {}

    /** {@link SimpleMobRenderer} の描画の状態。空中にいるかを足したもの */
    public static class State extends LivingEntityRenderState {
        public boolean airborne;

        void extract(LivingEntity entity) {
            this.airborne = !entity.onGround() && !entity.isInWater() && !entity.isPassenger();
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
