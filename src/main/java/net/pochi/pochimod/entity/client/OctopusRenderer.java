package net.pochi.pochimod.entity.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.pochi.pochimod.PochiMod;
import net.pochi.pochimod.entity.custom.Octopus;
import net.pochi.pochimod.entity.layer.ModModelLayers;

public class OctopusRenderer extends MobRenderer<Octopus, CamouflageRenderState, OctopusModel> {

    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(PochiMod.MOD_ID, "textures/entity/octopus.png");

    public OctopusRenderer(EntityRendererProvider.Context context) {
        super(context, new OctopusModel(context.bakeLayer(ModModelLayers.OCTOPUS_LAYER)), 0.5F);
        this.shadowRadius = 0.4F;
    }

    @Override
    public CamouflageRenderState createRenderState() {
        return new CamouflageRenderState();
    }

    @Override
    public void extractRenderState(Octopus entity, CamouflageRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.camouflageAlpha = entity.getCamouflageAlpha();
    }

    @Override
    public Identifier getTextureLocation(CamouflageRenderState state) {
        return TEXTURE;
    }

    //@Nullable
    //@Override
    //protected RenderType getRenderType(CamouflageRenderState state, boolean bodyVisible, boolean translucent, boolean glowing) {
    //    // alpha < 1.0 の間は半透明描画（擬態解除後の戻り遷移も含む）
    //    if (state.camouflageAlpha < 0.99f) {
    //        return RenderType.entityTranslucentCull(getTextureLocation(state));
    //    }
    //    return super.getRenderType(state, bodyVisible, translucent, glowing);
    //}
}
