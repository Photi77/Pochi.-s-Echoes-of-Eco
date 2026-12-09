package net.pochi.pochimod.entity.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.pochi.pochimod.entity.custom.Sakaban;

public class SakabanRenderer extends AnimalGeoRenderer<Sakaban, GeckolibEntityRenderState> {
    public SakabanRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new SakabanModel(), 0.5F, 0.25F);
    }
}
