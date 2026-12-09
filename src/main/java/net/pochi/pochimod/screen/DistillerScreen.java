package net.pochi.pochimod.screen;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.pochi.pochimod.PochiMod;

public class DistillerScreen extends AbstractContainerScreen<DistillerMenu> {

    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(PochiMod.MOD_ID, "textures/gui/distiller_gui.png");

    public DistillerScreen(DistillerMenu pMenu, Inventory pPlayerInventory, Component pTitle) {
        super(pMenu, pPlayerInventory, pTitle);
    }

    @Override
    protected void init() {
        super.init();
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor p_283065_, int p_97789_, int p_97790_, float p_97788_) {
        super.extractBackground(p_283065_, p_97789_, p_97790_, p_97788_);
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;

        p_283065_.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, 0f, 0f, imageWidth, imageHeight, 256, 256);

        if(menu.isCrafting()) {
            p_283065_.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x + 89, y + 34, 176f, 14f, menu.getScaledProgress(), 36, 256, 256);
        }
    }
}
