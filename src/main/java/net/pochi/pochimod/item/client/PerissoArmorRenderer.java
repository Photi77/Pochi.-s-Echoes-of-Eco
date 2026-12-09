package net.pochi.pochimod.item.client;

import net.pochi.pochimod.item.custom.armor.PerissoArmor;
import com.geckolib.renderer.GeoArmorRenderer;

public class PerissoArmorRenderer extends GeoArmorRenderer<PerissoArmor, GeoHumanoidRenderState> {

    public PerissoArmorRenderer() {
        super(new PerissoArmorModel());
    }
}
