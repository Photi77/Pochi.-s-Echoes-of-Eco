package net.pochi.pochimod.entity.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.pochi.pochimod.PochiMod;
import net.pochi.pochimod.entity.custom.Wobbegong;
import net.pochi.pochimod.entity.layer.ModModelLayers;

public class WobbegongRenderer extends MobRenderer<Wobbegong, CamouflageRenderState, WobbegongModel> {

    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(PochiMod.MOD_ID, "textures/entity/wobbegong.png");

    public WobbegongRenderer(EntityRendererProvider.Context context) {
        super(context, new WobbegongModel(context.bakeLayer(ModModelLayers.WOBBEGONG_LAYER)), 0.5F);
        this.shadowRadius = 0.4F;
    }

    @Override
    public CamouflageRenderState createRenderState() {
        return new CamouflageRenderState();
    }

    @Override
    public void extractRenderState(Wobbegong entity, CamouflageRenderState state, float partialTick) {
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
