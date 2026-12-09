package net.pochi.pochimod.entity.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.pochi.pochimod.entity.client.HermitCrabModel;
import net.pochi.pochimod.entity.client.HermitCrabRenderState;

public class HermitCrabBlockLayer extends RenderLayer<HermitCrabRenderState, HermitCrabModel> {
    private final BlockRenderDispatcher blockRenderer;

    public HermitCrabBlockLayer(RenderLayerParent<HermitCrabRenderState, HermitCrabModel> parent, BlockRenderDispatcher blockRenderer) {
        super(parent);
        this.blockRenderer = blockRenderer;
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int packedLight, HermitCrabRenderState state, float yRot, float xRot) {
        BlockState carriedBlock = state.carriedBlock;
        if (carriedBlock == null || carriedBlock.is(Blocks.AIR)) return;

        // RenderLayer.submit() では MultiBufferSource が使えないため
        // Minecraft の共有バッファを直接利用してブロックを描画する
        MultiBufferSource.BufferSource bufferSource = Minecraft.getInstance().renderBuffers().bufferSource();

        poseStack.pushPose();
        // ブロックをヤドカリの背中（貝殻の位置）に配置する
        // x: -0.5 でブロックを横方向に中央寄せ（ブロックは 1x1 なので）
        // y: 0.25 で背中の上に乗せる
        // z: -0.5 でブロックを横方向に中央寄せ（奥行き）
        poseStack.translate(-0.5, 0.25, -0.5);
        blockRenderer.renderSingleBlock(carriedBlock, poseStack, bufferSource, packedLight, OverlayTexture.NO_OVERLAY);
        bufferSource.endBatch();
        poseStack.popPose();
    }
}
