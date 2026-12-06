package net.pochi.pochimod.geo.mc.client;

import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterPresetEditorsEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.pochi.pochimod.PochiMod;
import net.pochi.pochimod.geo.mc.GeoConfigStore;

/** Puts the terrain settings behind "Customize" of the default world type, and forgets an unused choice. */
@EventBusSubscriber(modid = PochiMod.MOD_ID, value = Dist.CLIENT)
public final class GeoClientEvents {
    private GeoClientEvents() {}

    @SubscribeEvent
    public static void presetEditors(RegisterPresetEditorsEvent event) {
        event.register(WorldPresets.NORMAL, (parent, context) -> new GeoSettingsScreen(parent));
    }

    /** Back on the world list or the title screen: the creation screen was left without making a world. */
    @SubscribeEvent
    public static void screenOpening(ScreenEvent.Opening event) {
        if (event.getNewScreen() instanceof SelectWorldScreen || event.getNewScreen() instanceof TitleScreen)
            GeoConfigStore.clearPending();
    }
}
