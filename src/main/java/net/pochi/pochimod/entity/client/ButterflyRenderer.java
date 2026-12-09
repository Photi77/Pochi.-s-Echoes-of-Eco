package net.pochi.pochimod.entity.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.pochi.pochimod.entity.custom.Butterfly;

public class ButterflyRenderer extends AnimalGeoRenderer<Butterfly, GeckolibEntityRenderState> {
    public ButterflyRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new ButterflyModel(), 0.5F, 0.2F);
    }
}
