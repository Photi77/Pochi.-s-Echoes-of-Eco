package net.pochi.pochimod.geo.mc;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.TagsUpdatedEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.pochi.pochimod.geo.world.GeoWorld;

/**
 * Call {@code GeoRegistration.register(modEventBus, MOD_ID)} from the PochiMod constructor.
 * The JSON files use the namespace "pochimod"; if the mod id differs, change both.
 */
public final class GeoRegistration {
    private GeoRegistration() {}

    public static void register(IEventBus modBus, String modId) {
        modBus.addListener((RegisterEvent event) ->
                event.register(Registries.DENSITY_FUNCTION_TYPE, helper -> {
                    helper.register(Identifier.fromNamespaceAndPath(modId, "geo_field"), GeoFieldFunction.CODEC);
                    helper.register(Identifier.fromNamespaceAndPath(modId, "geo_climate"), GeoClimateFunction.CODEC);
                }));
        NeoForge.EVENT_BUS.addListener((ServerAboutToStartEvent event) -> {
            GeoConfigStore.load(event.getServer());
            GeoBiomes.capture(event.getServer());
        });
        // server and client each have their own Biome objects, so both mark theirs (not only shouldUpdateStaticData)
        NeoForge.EVENT_BUS.addListener((TagsUpdatedEvent event) -> GeoBiomeChill.bind(event.getRegistries()));
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent event) -> {
            GeoWorld.clearAll();
            GeoConfigStore.unload();
        });
    }
}
