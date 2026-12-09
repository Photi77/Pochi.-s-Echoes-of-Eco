package net.pochi.pochimod.entity.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.pochi.pochimod.entity.custom.Snake;

public class SnakeRenderer extends AnimalGeoRenderer<Snake, GeckolibEntityRenderState> {
    public SnakeRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new SnakeModel(), 0.75F, 0.4F);
    }
}
