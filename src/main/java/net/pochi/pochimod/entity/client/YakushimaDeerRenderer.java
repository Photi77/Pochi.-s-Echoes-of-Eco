package net.pochi.pochimod.entity.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.pochi.pochimod.PochiMod;
import net.pochi.pochimod.entity.custom.YakushimaDeer;
import net.pochi.pochimod.entity.layer.ModModelLayers;

public class YakushimaDeerRenderer extends MobRenderer<YakushimaDeer, LivingEntityRenderState, YakushimaDeerModel> {

    private static final Identifier TEXTURE_LOCATION =
            Identifier.fromNamespaceAndPath(PochiMod.MOD_ID, "textures/entity/yakushima_deer.png");

    public YakushimaDeerRenderer(EntityRendererProvider.Context pContext) {
        super(pContext, new YakushimaDeerModel(pContext.bakeLayer(ModModelLayers.YAKUSHIMA_DEER_LAYER)), 0.4F);
        this.shadowRadius = 0.4F;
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
