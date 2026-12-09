package net.pochi.pochimod.entity.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.level.block.Blocks;
import net.pochi.pochimod.entity.client.HermitCrabModel;
import net.pochi.pochimod.entity.client.HermitCrabRenderState;

/** ヤドカリが背負っているブロック（26.1 からはバニラのムーシュルームのキノコと同じ描き方） */
public class HermitCrabBlockLayer extends RenderLayer<HermitCrabRenderState, HermitCrabModel> {
    public static final BlockDisplayContext DISPLAY_CONTEXT = BlockDisplayContext.create();

    // モデルの座標は y が下向き、目のある前が -z、後ろが +z（1.0 = 1 ブロック）
    /** ブロックの中心の高さ（以前と同じ） */
    private static final float CENTER_Y = 0.75F;
    /** 後ろへずらす量（3 ピクセル） */
    private static final float BACK = 0.1875F;
    /** 後ろ側を上げる角度 */
    private static final float TILT_DEGREES = 30.0F;
    /** 少しひねる角度（上から見て） */
    private static final float YAW_DEGREES = 15.0F;

    public HermitCrabBlockLayer(RenderLayerParent<HermitCrabRenderState, HermitCrabModel> parent) {
        super(parent);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int packedLight, HermitCrabRenderState state, float yRot, float xRot) {
        if (state.carriedBlock == null || state.carriedBlock.is(Blocks.AIR) || state.carriedModel.isEmpty()) return;
        poseStack.pushPose();
        // ブロックの中心を背中（貝殻の位置）の少し後ろに置き、中心まわりに回す
        poseStack.translate(0.0F, CENTER_Y, BACK);
        poseStack.rotateDegrees(Axis.YP, YAW_DEGREES);
        poseStack.rotateDegrees(Axis.XP, TILT_DEGREES);   // +z（後ろ）側が上（-y）へ
        poseStack.translate(-0.5F, -0.5F, -0.5F);           // 1x1 のブロックの角から中心へ
        state.carriedModel.submit(poseStack, collector, packedLight, LivingEntityRenderer.getOverlayCoords(state, 0.0F), state.outlineColor);
        poseStack.popPose();
    }
}
