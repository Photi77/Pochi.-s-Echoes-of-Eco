package net.pochi.pochimod.entity.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.pochi.pochimod.PochiMod;
import net.pochi.pochimod.entity.custom.Flamingo;
import net.pochi.pochimod.entity.layer.ModModelLayers;

public class FlamingoRenderer extends MobRenderer<Flamingo, LivingEntityRenderState, FlamingoModel> {

    private static final Identifier TEXTURE_LOCATION = Identifier.fromNamespaceAndPath(PochiMod.MOD_ID, "textures/entity/flamingo.png");

    public FlamingoRenderer(EntityRendererProvider.Context pContext) {
        super(pContext, new FlamingoModel(pContext.bakeLayer(ModModelLayers.FLAMINGO_LAYER)), 0.8F);
        this.shadowRadius = 0.8F;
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
