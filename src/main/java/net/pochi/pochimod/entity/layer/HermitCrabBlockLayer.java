package net.pochi.pochimod.entity.layer;

import com.mojang.blaze3d.vertex.PoseStack;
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

    public HermitCrabBlockLayer(RenderLayerParent<HermitCrabRenderState, HermitCrabModel> parent) {
        super(parent);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int packedLight, HermitCrabRenderState state, float yRot, float xRot) {
        if (state.carriedBlock == null || state.carriedBlock.is(Blocks.AIR) || state.carriedModel.isEmpty()) return;
        poseStack.pushPose();
        // ブロックをヤドカリの背中（貝殻の位置）に配置する。x と z の -0.5 で 1x1 のブロックを中央に寄せる
        poseStack.translate(-0.5, 0.25, -0.5);
        state.carriedModel.submit(poseStack, collector, packedLight, LivingEntityRenderer.getOverlayCoords(state, 0.0F), state.outlineColor);
        poseStack.popPose();
    }
}
