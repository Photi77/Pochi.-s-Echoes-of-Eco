package net.pochi.pochimod.entity.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.PolarBearRenderer;
import net.minecraft.client.renderer.entity.state.PolarBearRenderState;
import net.minecraft.resources.Identifier;
import net.pochi.pochimod.PochiMod;

public class AsianBearRenderer extends PolarBearRenderer {

    private static final float SCALE = 0.85F;
    private static final Identifier TEXTURE_LOCATION = Identifier.fromNamespaceAndPath(PochiMod.MOD_ID, "textures/entity/asian_bear.png");


    public AsianBearRenderer(EntityRendererProvider.Context p_174356_) {
        super(p_174356_);
        this.shadowRadius = 0.9F * SCALE;
    }

    /** シロクマのモデルを使うので、ツキノワグマの大きさに縮める。子供はバニラの子供用モデルのまま、同じ倍率で縮む */
    @Override
    protected void scale(PolarBearRenderState state, PoseStack poseStack) {
        poseStack.scale(SCALE, SCALE, SCALE);
    }

    @Override
    public Identifier getTextureLocation(PolarBearRenderState state) {
        return TEXTURE_LOCATION;
    }
}
