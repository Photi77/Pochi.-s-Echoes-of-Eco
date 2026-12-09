package net.pochi.pochimod.geo.landform;

import net.pochi.pochimod.geo.GeoMap;
import net.pochi.pochimod.geo.GeoSettings;
import net.pochi.pochimod.geo.config.Frequency;
import net.pochi.pochimod.geo.config.GeoConfig;
import net.pochi.pochimod.geo.shape.Fault;
import net.pochi.pochimod.geo.shape.Craton;
import net.pochi.pochimod.geo.shape.Hotspot;
import net.pochi.pochimod.geo.shape.HorstGraben;
import net.pochi.pochimod.geo.shape.PlateAge;
import net.pochi.pochimod.geo.shape.Trench;
import net.pochi.pochimod.geo.shape.Yellowstone;
import net.pochi.pochimod.geo.shape.Stratovolcano;
import net.pochi.pochimod.geo.shape.ShapeModule;

import java.util.List;

/** Every landform that exists. */
public final class Landforms {
    private Landforms() {}

    /** Before rivers (stage A), those switched on in the world's settings. */
    public static List<ShapeModule> shapes(GeoConfig config, GeoSettings seeded) {
        List<ShapeModule> out = new java.util.ArrayList<>();
        // the fault first: it reads the plain ground again, and would wipe out what came before it
        if (config.landforms().getOrDefault(Fault.ID, Frequency.NONE) != Frequency.NONE) out.add(new Fault(new GeoMap(seeded), config.fault()));
        Frequency f = config.landforms().getOrDefault(Stratovolcano.ID, Frequency.NONE);
        if (f != Frequency.NONE) {
            // calderas are a share of the volcanoes: about 6 / 15 / 25 % for rare / normal / common
            double calderas = 0.25 * config.landforms().getOrDefault(Stratovolcano.CALDERA, Frequency.NONE).chance;
            out.add(new Stratovolcano(new GeoMap(seeded), config.stratovolcano(), f.chance, config.caldera(), calderas,
                    config.river()::breach,
                    config.landforms().getOrDefault(Stratovolcano.RIM_PEAKS, Frequency.NONE) != Frequency.NONE));
        }
        // old continental interiors worn flat, before what stands on them
        if (config.landforms().getOrDefault(Craton.ID, Frequency.NONE) != Frequency.NONE) out.add(new Craton(new GeoMap(seeded), config.craton()));
        // continental rifts broken into fault blocks, on the worn interiors (the craton reads the plain hills)
        if (config.landforms().getOrDefault(HorstGraben.ID, Frequency.NONE) != Frequency.NONE) out.add(new HorstGraben(new GeoMap(seeded), config.horstGraben(),
                config.landforms().getOrDefault(HorstGraben.LAKES, Frequency.NONE) != Frequency.NONE));
        // the hotspot under a continent, after the interiors are worn flat
        Frequency ys = config.landforms().getOrDefault(Yellowstone.ID, Frequency.NONE);
        if (ys != Frequency.NONE) out.add(new Yellowstone(new GeoMap(seeded), config.yellowstone(), ys.chance));
        // the age of the ocean floor before what stands on it or is cut into it
        if (config.landforms().getOrDefault(PlateAge.ID, Frequency.NONE) != Frequency.NONE) out.add(new PlateAge(new GeoMap(seeded), config.plateAge()));
        Frequency h = config.landforms().getOrDefault(Hotspot.ID, Frequency.NONE);
        if (h != Frequency.NONE) out.add(new Hotspot(new GeoMap(seeded), config.hotspot(), h.chance,
                config.landforms().getOrDefault(Hotspot.ATOLL, Frequency.NONE) != Frequency.NONE));
        if (config.landforms().getOrDefault(Trench.ID, Frequency.NONE) != Frequency.NONE) out.add(new Trench(new GeoMap(seeded), config.trench()));
        return List.copyOf(out);
    }

    /** After rivers (stage C), shaped by the world's settings. Each is off unless the settings list it. */
    public static List<LandformModule> modules(GeoConfig config) {
        return List.of(new Wulingyuan(config.wulingyuan()), new TowerKarst(config.towerKarst(),
                config.landforms().getOrDefault(TowerKarst.WET, Frequency.NONE) != Frequency.NONE),
                new Tepui(config.tepui()), new Cappadocia(config.cappadocia()),
                new BasaltCoast(config.basaltCoast()),
                new Pamukkale(config.pamukkale(), config.landforms().getOrDefault(Pamukkale.NO_FLOAT, Frequency.NONE) != Frequency.NONE),
                new RainbowForest(config.rainbowForest()), new Mesa(config.mesa()),
                new Inselberg(config.inselberg()));
    }
}
