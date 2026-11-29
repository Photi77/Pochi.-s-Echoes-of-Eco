package net.pochi.pochimod.entity.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.pochi.pochimod.PochiMod;
import net.pochi.pochimod.entity.custom.YakushimaAkakokko;
import net.pochi.pochimod.entity.layer.ModModelLayers;

public class YakushimaAkakokkoRenderer extends MobRenderer<YakushimaAkakokko, LivingEntityRenderState, YakushimaAkakokkoModel> {

    private static final Identifier TEXTURE_LOCATION =
            Identifier.fromNamespaceAndPath(PochiMod.MOD_ID, "textures/entity/yakushima_akakokko.png");

    public YakushimaAkakokkoRenderer(EntityRendererProvider.Context pContext) {
        super(pContext, new YakushimaAkakokkoModel(pContext.bakeLayer(ModModelLayers.YAKUSHIMA_AKAKOKKO_LAYER)), 0.25F);
        this.shadowRadius = 0.25F;
    }

    @Override
    public LivingEntityRenderState createRenderState() {
        return new LivingEntityRenderState();
    }

    @Override
    public Identifier getTextureLocation(LivingEntityRenderState pState) {
        return TEXTURE_LOCATION;
    }
}
