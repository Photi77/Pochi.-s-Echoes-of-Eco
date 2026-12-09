package net.pochi.pochimod.entity.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.pochi.pochimod.entity.custom.SparrowEntity;

public class SparrowRenderer extends AnimalGeoRenderer<SparrowEntity, GeckolibEntityRenderState> {
    public SparrowRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new SparrowModel(), 0.6F, 0.25F);
    }
}
