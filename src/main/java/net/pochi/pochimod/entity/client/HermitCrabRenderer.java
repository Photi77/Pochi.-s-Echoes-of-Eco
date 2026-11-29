package net.pochi.pochimod.entity.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.pochi.pochimod.PochiMod;
import net.pochi.pochimod.entity.custom.HermitCrab;
import net.pochi.pochimod.entity.layer.HermitCrabBlockLayer;
import net.pochi.pochimod.entity.layer.ModModelLayers;

public class HermitCrabRenderer extends MobRenderer<HermitCrab, HermitCrabRenderState, HermitCrabModel> {
    private static final Identifier HERMIT_CRAB_LOCATION = Identifier.fromNamespaceAndPath(PochiMod.MOD_ID, "textures/entity/hermit_crab_textures.png");

    public HermitCrabRenderer(EntityRendererProvider.Context pContext) {
        super(pContext, new HermitCrabModel(pContext.bakeLayer(ModModelLayers.HERMIT_CRAB_LAYER)), 2f);
        this.addLayer(new HermitCrabBlockLayer(this, pContext.getBlockRenderDispatcher()));
        this.shadowRadius = 0.5F;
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
