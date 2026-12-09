package net.pochi.pochimod.entity.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;

import net.pochi.pochimod.entity.custom.Dragonfly;

public class DragonflyRenderer extends AnimalGeoRenderer<Dragonfly, GeckolibEntityRenderState> {
    public DragonflyRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new DragonflyModel(), 0.3F, 0.25F);
    }
}
