package net.pochi.pochimod.entity.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.pochi.pochimod.PochiMod;
import net.pochi.pochimod.entity.custom.HermitCrab;
import net.pochi.pochimod.entity.layer.HermitCrabBlockLayer;
import net.pochi.pochimod.entity.layer.ModModelLayers;

public class HermitCrabRenderer extends MobRenderer<HermitCrab, HermitCrabRenderState, HermitCrabModel> {
    private static final float SCALE = 0.35F;
    private static final Identifier HERMIT_CRAB_LOCATION = Identifier.fromNamespaceAndPath(PochiMod.MOD_ID, "textures/entity/hermit_crab_textures.png");

    public HermitCrabRenderer(EntityRendererProvider.Context pContext) {
        super(pContext, new HermitCrabModel(pContext.bakeLayer(ModModelLayers.HERMIT_CRAB_LAYER)), 0.2F);
        this.addLayer(new HermitCrabBlockLayer(this, pContext.getBlockRenderDispatcher()));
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
    }

    @Override
    public Identifier getTextureLocation(HermitCrabRenderState pState) {
        return HERMIT_CRAB_LOCATION;
    }
}
