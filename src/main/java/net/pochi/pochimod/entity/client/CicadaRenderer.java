package net.pochi.pochimod.entity.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;

import net.pochi.pochimod.entity.custom.Cicada;

public class CicadaRenderer extends AnimalGeoRenderer<Cicada, GeckolibEntityRenderState> {
    public CicadaRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new CicadaModel(), 0.4F, 0.15F);
    }
}
