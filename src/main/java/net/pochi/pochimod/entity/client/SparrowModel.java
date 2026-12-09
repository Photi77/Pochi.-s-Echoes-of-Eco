package net.pochi.pochimod.entity.client;

import net.minecraft.resources.Identifier;
import net.pochi.pochimod.PochiMod;
import net.pochi.pochimod.entity.custom.SparrowEntity;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;

public class SparrowModel extends GeoModel<SparrowEntity> {
    @Override
    public Identifier getModelResource(GeoRenderState state) {
        return Identifier.fromNamespaceAndPath(PochiMod.MOD_ID, "sparrow");
    }

    @Override
    public Identifier getTextureResource(GeoRenderState state) {
        return Identifier.fromNamespaceAndPath(PochiMod.MOD_ID, "textures/entity/sparrow_texture.png");
    }

    @Override
    public Identifier getAnimationResource(SparrowEntity animatable) {
        return Identifier.fromNamespaceAndPath(PochiMod.MOD_ID, "sparrow");
    }
}
