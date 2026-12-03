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
        // calderas are a share of the volcanoes: about 6 / 15 / 25 % for rare / normal / common
        double calderas = 0.25 * config.landforms().getOrDefault(Stratovolcano.CALDERA, Frequency.NONE).chance;
        return List.of(new Stratovolcano(new GeoMap(seeded), config.stratovolcano(), f.chance, config.caldera(), calderas,
                config.river()::breach));
    }

    /** After rivers (stage C), shaped by the world's settings. Each is off unless the settings list it. */
    public static List<LandformModule> modules(GeoConfig config) {
        return List.of(new Wulingyuan(config.wulingyuan()), new TowerKarst(config.towerKarst()),
                new Tepui(config.tepui()), new Cappadocia(config.cappadocia()),
                new BasaltCoast(config.basaltCoast()), new Pamukkale(config.pamukkale()),
                new RainbowForest(config.rainbowForest()));
    }
}
