package net.pochi.pochimod.geo.landform;

import net.pochi.pochimod.geo.GeoMap;
import net.pochi.pochimod.geo.GeoSettings;
import net.pochi.pochimod.geo.config.Frequency;
import net.pochi.pochimod.geo.config.GeoConfig;
import net.pochi.pochimod.geo.shape.Fault;
import net.pochi.pochimod.geo.shape.Canyon;
import net.pochi.pochimod.geo.shape.Ria;
import net.pochi.pochimod.geo.shape.Fjord;
import net.pochi.pochimod.geo.shape.GlacialValleys;
import net.pochi.pochimod.geo.climate.GlacialField;
import net.pochi.pochimod.geo.shape.Shield;
import net.pochi.pochimod.geo.shape.FoldBelt;
import net.pochi.pochimod.geo.shape.MountainAge;
import net.pochi.pochimod.geo.shape.Basin;
import net.pochi.pochimod.geo.climate.ClimateField;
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
        // fold mountains (chosen on the creation screen) and intermontane basins, before the volcanoes that stand on the ranges
        if (config.landforms().getOrDefault(FoldBelt.ID, Frequency.NONE) != Frequency.NONE) out.add(new FoldBelt(new GeoMap(seeded)));
        // young ranges high and sharp, old ones low and round (docs/landforms/mountain_age.md)
        if (config.landforms().getOrDefault(MountainAge.ID, Frequency.NONE) != Frequency.NONE) out.add(new MountainAge(new GeoMap(seeded)));
        Frequency bs = config.landforms().getOrDefault(Basin.ID, Frequency.NONE);
        if (bs != Frequency.NONE) out.add(new Basin(new GeoMap(seeded), bs.chance));
        Frequency f = config.landforms().getOrDefault(Stratovolcano.ID, Frequency.NONE);
        Stratovolcano strato = null;
        if (f != Frequency.NONE) {
            // calderas are a share of the volcanoes: about 6 / 15 / 25 % for rare / normal / common
            double calderas = 0.25 * config.landforms().getOrDefault(Stratovolcano.CALDERA, Frequency.NONE).chance;
            strato = new Stratovolcano(new GeoMap(seeded), config.stratovolcano(), f.chance, config.caldera(), calderas,
                    config.river()::breach,
                    config.landforms().getOrDefault(Stratovolcano.RIM_PEAKS, Frequency.NONE) != Frequency.NONE);
            out.add(strato);
        }
        // old continental interiors worn flat, before what stands on them
        if (config.landforms().getOrDefault(Craton.ID, Frequency.NONE) != Frequency.NONE) out.add(new Craton(new GeoMap(seeded), config.craton()));
        // continental rifts broken into fault blocks, on the worn interiors (the craton reads the plain hills)
        if (config.landforms().getOrDefault(HorstGraben.ID, Frequency.NONE) != Frequency.NONE) out.add(new HorstGraben(new GeoMap(seeded), config.horstGraben(),
                config.landforms().getOrDefault(HorstGraben.LAKES, Frequency.NONE) != Frequency.NONE));
        // canyons through raised dry plateaus
        Frequency cn = config.landforms().getOrDefault(Canyon.ID, Frequency.NONE);
        Canyon canyon = cn == Frequency.NONE ? null
                : new Canyon(new GeoMap(seeded), config.canyon(), new ClimateField(new GeoMap(seeded), config.climate()), cn.chance);
        if (canyon != null) out.add(canyon);
        // ria coasts: drowned valleys cut into hilly coasts
        Frequency ri = config.landforms().getOrDefault(Ria.ID, Frequency.NONE);
        if (ri != Frequency.NONE) out.add(new Ria(new GeoMap(seeded), ri.chance));
        // fjords: troughs the ice age cut into cold mountainous coasts
        Frequency fj = config.landforms().getOrDefault(Fjord.ID, Frequency.NONE);
        Frequency gv = config.landforms().getOrDefault(GlacialValleys.ID, Frequency.NONE);
        GlacialField ice = fj == Frequency.NONE && gv == Frequency.NONE ? null : new GlacialField(new GeoMap(seeded));
        Fjord fjord = null;
        if (fj != Frequency.NONE) {   // not through a stratovolcano
            Stratovolcano st = strato;
            fjord = new Fjord(new GeoMap(seeded), ice, fj.chance,
                    (x, z) -> st != null && !st.cones(x - 1500, z - 1500, x + 1500, z + 1500).isEmpty());
            out.add(fjord);
        }
        // cirques, horns and U-shaped troughs on the high mountains the ice lay on: not on a volcano nor in a canyon
        GlacialValleys glacial = null;
        if (gv != Frequency.NONE) {
            Stratovolcano st = strato;
            Canyon cy = canyon;
            glacial = new GlacialValleys(new GeoMap(seeded), ice, gv.chance,
                    (x, z) -> (st != null && !st.cones(x - 1500, z - 1500, x + 1500, z + 1500).isEmpty())
                            || (cy != null && cy.near(x, z, 1000)));
            out.add(glacial);
        }
        // shield volcanoes on land
        Frequency sv = config.landforms().getOrDefault(Shield.ID, Frequency.NONE);
        if (sv != Frequency.NONE) {   // not on a canyon's plateau, nor beside a stratovolcano
            Canyon cy = canyon;
            Stratovolcano st = strato;
            Fjord fd = fjord;
            GlacialValleys gl = glacial;
            out.add(new Shield(new GeoMap(seeded), sv.chance, (x, z) -> (cy != null && cy.near(x, z, 2200))
                    || (st != null && !st.cones(x - 4500, z - 4500, x + 4500, z + 4500).isEmpty())
                    || (fd != null && fd.near(x, z, 2500)) || (gl != null && gl.near(x, z, 2500))));
        }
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
