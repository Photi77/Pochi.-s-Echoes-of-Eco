package net.pochi.pochimod.entity.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.pochi.pochimod.PochiMod;
import net.pochi.pochimod.entity.custom.HermitCrab;
import net.pochi.pochimod.entity.custom.HermitCrabVariant;
import net.pochi.pochimod.entity.layer.HermitCrabBlockLayer;
import net.pochi.pochimod.entity.layer.ModModelLayers;

public class HermitCrabRenderer extends MobRenderer<HermitCrab, HermitCrabRenderState, HermitCrabModel> {
    private final net.minecraft.client.renderer.block.BlockModelResolver blockModelResolver;

    private static final float SCALE = 0.35F;
    /** 種類ごとのテクスチャ（殻の色で背負えるブロックが分かる） */
    private static final java.util.Map<HermitCrabVariant, Identifier> TEXTURES = new java.util.EnumMap<>(HermitCrabVariant.class);
    static {
        for (HermitCrabVariant v : HermitCrabVariant.values()) {
            TEXTURES.put(v, Identifier.fromNamespaceAndPath(PochiMod.MOD_ID, "textures/entity/" + v.texture() + ".png"));
        }
    }

    public HermitCrabRenderer(EntityRendererProvider.Context pContext) {
        super(pContext, new HermitCrabModel(pContext.bakeLayer(ModModelLayers.HERMIT_CRAB_LAYER)), 0.2F);
        this.blockModelResolver = pContext.getBlockModelResolver();
        this.addLayer(new HermitCrabBlockLayer(this));
    }

    /** モデルが大きく作ってあるので、バニラの小動物に合わせて縮める。背負ったブロックも一緒に縮む。子供はさらに半分 */
    @Override
    protected void scale(HermitCrabRenderState state, PoseStack poseStack) {
        float s = SCALE * state.ageScale;
        poseStack.scale(s, s, s);
    }

    @Override
    public HermitCrabRenderState createRenderState() {
        return new HermitCrabRenderState();
    }

    @Override
    public void extractRenderState(HermitCrab entity, HermitCrabRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.carriedBlock = entity.getCarriedBlock();
        if (state.carriedBlock != null) this.blockModelResolver.update(state.carriedModel, state.carriedBlock, HermitCrabBlockLayer.DISPLAY_CONTEXT);
        else state.carriedModel.clear();
        state.variant = entity.getVariant();
    }

    @Override
    public Identifier getTextureLocation(HermitCrabRenderState pState) {
        return TEXTURES.get(pState.variant);
    }
}
