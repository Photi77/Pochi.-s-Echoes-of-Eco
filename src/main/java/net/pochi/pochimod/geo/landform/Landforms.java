package net.pochi.pochimod.geo.landform;

import net.pochi.pochimod.geo.GeoMap;
import net.pochi.pochimod.geo.GeoSettings;
import net.pochi.pochimod.geo.config.Frequency;
import net.pochi.pochimod.geo.config.GeoConfig;
import net.pochi.pochimod.geo.shape.Stratovolcano;
import net.pochi.pochimod.geo.shape.ShapeModule;

import java.util.List;

/** Every landform that exists. */
public final class Landforms {
    private Landforms() {}

    /** Before rivers (stage A), those switched on in the world's settings. */
    public static List<ShapeModule> shapes(GeoConfig config, GeoSettings seeded) {
        Frequency f = config.landforms().getOrDefault(Stratovolcano.ID, Frequency.NONE);
        if (f == Frequency.NONE) return List.of();
        return List.of(new Stratovolcano(new GeoMap(seeded), config.stratovolcano(), f.chance));
    }

    /** After rivers (stage C), shaped by the world's settings. Each is off unless the settings list it. */
    public static List<LandformModule> modules(GeoConfig config) {
        return List.of(new Wulingyuan(config.wulingyuan()));
    }
}
