package net.pochi.pochimod.item.client;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

import java.util.function.Supplier;

/** GeckoLib のモデルで描く防具。最初に描くときに、描画のオブジェクトを1つ作って使い回す */
public final class GeoArmorProvider implements GeoRenderProvider {
    private final Supplier<? extends GeoArmorRenderer<?, ?>> factory;
    private GeoArmorRenderer<?, ?> renderer;

    public GeoArmorProvider(Supplier<? extends GeoArmorRenderer<?, ?>> factory) {
        this.factory = factory;
    }

    @Override
    public GeoArmorRenderer<?, ?> getGeoArmorRenderer(ItemStack stack, EquipmentSlot slot) {
        if (this.renderer == null) {
            this.renderer = this.factory.get();
        }
        return this.renderer;
    }
}
