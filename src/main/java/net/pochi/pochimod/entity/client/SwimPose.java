package net.pochi.pochimod.entity.client;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;

/** 泳いでいるとき、進む方（上下）へ体ごと傾ける */
final class SwimPose {
    private SwimPose() {}

    /**
     * @param body   体全体の部品（足元が回転の中心になっているもの）
     * @param head   頭。体が傾くので、頭だけの上下の向きは戻す
     * @param middle 足元から体の真ん中までの高さ（1/16 ブロック）。ここを中心に傾ける
     * @param base   もとの傾き（度）。立って歩く動物が腹ばいで泳ぐとき
     */
    static void apply(ModelPart body, ModelPart head, LivingEntityRenderState state, float middle, float base) {
        if (!state.isInWater) {
            return;
        }
        float angle = (base + Math.clamp(state.xRot, -50.0F, 50.0F)) * Mth.DEG_TO_RAD;
        body.xRot += angle;
        body.y -= middle * (1.0F - Mth.cos(angle));
        body.z += middle * Mth.sin(angle);
        head.xRot = 0.0F;
    }
}
