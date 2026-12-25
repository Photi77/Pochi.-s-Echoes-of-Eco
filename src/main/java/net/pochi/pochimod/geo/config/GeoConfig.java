package net.pochi.pochimod.geo.config;

import net.pochi.pochimod.geo.GeoSettings;
import net.pochi.pochimod.geo.cave.CrystalCaveSettings;
import net.pochi.pochimod.geo.climate.ClimateSettings;
import net.pochi.pochimod.geo.landform.BasaltCoastSettings;
import net.pochi.pochimod.geo.landform.CappadociaSettings;
import net.pochi.pochimod.geo.landform.PamukkaleSettings;
import net.pochi.pochimod.geo.landform.MesaSettings;
import net.pochi.pochimod.geo.landform.InselbergSettings;
import net.pochi.pochimod.geo.shape.DolineSettings;
import net.pochi.pochimod.geo.shape.HorstGrabenSettings;
import net.pochi.pochimod.geo.shape.CanyonSettings;
import net.pochi.pochimod.geo.landform.RainbowForestSettings;
import net.pochi.pochimod.geo.landform.TepuiSettings;
import net.pochi.pochimod.geo.landform.TowerKarstSettings;
import net.pochi.pochimod.geo.landform.WulingyuanSettings;
import net.pochi.pochimod.geo.river.RiverSettings;
import net.pochi.pochimod.geo.shape.CalderaSettings;
import net.pochi.pochimod.geo.shape.FaultSettings;
import net.pochi.pochimod.geo.shape.CratonSettings;
import net.pochi.pochimod.geo.shape.YellowstoneSettings;
import net.pochi.pochimod.geo.shape.HotspotSettings;
import net.pochi.pochimod.geo.shape.PlateAgeSettings;
import net.pochi.pochimod.geo.shape.TrenchSettings;
import net.pochi.pochimod.geo.shape.Stratovolcano;
import net.pochi.pochimod.geo.shape.StratovolcanoSettings;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.function.Function;

/**
 * All terrain numbers of one world. Fixed when the world is created: a change later would leave steps
 * between old and new chunks.
 *
 * Numbers tied to JSON files (sea level, world height) or to the structure of the river grid are not
 * parameters; they always have their built-in value.
 *
 * @param geo       its seed is ignored
 * @param wulingyuan shape of that landform
 * @param stratovolcano size of those volcanoes
 * @param caldera   size of calderas, a share of the stratovolcanoes
 * @param towerKarst size of tower karst
 * @param tepui     size of tepuis (table mountains)
 * @param cappadocia size of the fairy chimney landscape
 * @param basaltCoast size of the Giant's Causeway coasts
 * @param pamukkale size of travertine terraces and their pools
 * @param climate   numbers of the climate field, and how dry a lake must be to become a salt flat
 * @param rainbowForest size of the Rainbow Forest (petrified wood on painted badlands)
 * @param crystalCave how many volcanoes have a crystal cave under them
 * @param hotspot   size of hotspot island chains
 * @param trench    depth of ocean trenches
 * @param fault     offset and valley of transform faults
 * @param plateAge  how the ocean floor deepens with age
 * @param craton    how flat old continental interiors are worn
 * @param yellowstone the hotspot under a continent
 * @param mesa      size of the mesa fields (Monument Valley)
 * @param inselberg size of the inselbergs (Uluru, Kata Tjuta)
 * @param doline    the dolines (sinkholes) of karst plateaus
 * @param horstGraben the fault blocks of continental rifts
 * @param canyon    canyons cut through raised dry plateaus (Grand Canyon)
 * @param landforms module id -> how often. A module that is not listed is off, so that landforms added
 *                  by a later version do not appear in the middle of an existing world.
 */
public record GeoConfig(GeoSettings geo, RiverSettings river, WulingyuanSettings wulingyuan,
                        StratovolcanoSettings stratovolcano, CalderaSettings caldera,
                        TowerKarstSettings towerKarst, TepuiSettings tepui,
                        CappadociaSettings cappadocia, BasaltCoastSettings basaltCoast,
                        PamukkaleSettings pamukkale, ClimateSettings climate,
                        RainbowForestSettings rainbowForest, CrystalCaveSettings crystalCave,
                        HotspotSettings hotspot, TrenchSettings trench, FaultSettings fault,
                        PlateAgeSettings plateAge, CratonSettings craton, YellowstoneSettings yellowstone,
                        MesaSettings mesa, InselbergSettings inselberg, DolineSettings doline,
                        HorstGrabenSettings horstGraben, CanyonSettings canyon,
                        SortedMap<String, Frequency> landforms) {

    public GeoConfig {
        geo = geo.withSeed(0);
        landforms = Collections.unmodifiableSortedMap(new TreeMap<>(landforms));
    }

    /** The same with one landforms key set (NONE removes it). */
    public GeoConfig withLandform(String id, Frequency f) {
        TreeMap<String, Frequency> l = new TreeMap<>(landforms);
        if (f == Frequency.NONE) l.remove(id);
        else l.put(id, f);
        return new GeoConfig(geo, river, wulingyuan, stratovolcano, caldera, towerKarst, tepui, cappadocia, basaltCoast,
                pamukkale, climate, rainbowForest, crystalCave, hotspot, trench, fault, plateAge, craton, yellowstone,
                mesa, inselberg, doline, horstGraben, canyon, l);
    }

    /**
     * One adjustable number with its allowed range. Names with a dot belong to a landform: a world
     * whose file lacks them was made before they existed, and takes the default.
     */
    public record Param(String name, double min, double max, Function<GeoConfig, Double> get) {
        public boolean required() { return name.indexOf('.') < 0; }
    }

    private static Param geo(String name, double min, double max, Function<GeoSettings, Number> get) {
        return new Param(name, min, max, c -> get.apply(c.geo).doubleValue());
    }

    private static Param river(String name, double min, double max, Function<RiverSettings, Number> get) {
        return new Param(name, min, max, c -> get.apply(c.river).doubleValue());
    }

    private static Param wulingyuan(String name, double min, double max, Function<WulingyuanSettings, Number> get) {
        return new Param("wulingyuan." + name, min, max, c -> get.apply(c.wulingyuan).doubleValue());
    }

    private static Param volcano(String name, double min, double max, Function<StratovolcanoSettings, Number> get) {
        return new Param("stratovolcano." + name, min, max, c -> get.apply(c.stratovolcano).doubleValue());
    }

    private static Param caldera(String name, double min, double max, Function<CalderaSettings, Number> get) {
        return new Param("caldera." + name, min, max, c -> get.apply(c.caldera).doubleValue());
    }

    private static Param karst(String name, double min, double max, Function<TowerKarstSettings, Number> get) {
        return new Param("tower_karst." + name, min, max, c -> get.apply(c.towerKarst).doubleValue());
    }

    private static Param tepui(String name, double min, double max, Function<TepuiSettings, Number> get) {
        return new Param("tepui." + name, min, max, c -> get.apply(c.tepui).doubleValue());
    }

    private static Param cappadocia(String name, double min, double max, Function<CappadociaSettings, Number> get) {
        return new Param("cappadocia." + name, min, max, c -> get.apply(c.cappadocia).doubleValue());
    }

    private static Param basalt(String name, double min, double max, Function<BasaltCoastSettings, Number> get) {
        return new Param("basalt_coast." + name, min, max, c -> get.apply(c.basaltCoast).doubleValue());
    }

    private static Param climate(String name, double min, double max, Function<ClimateSettings, Number> get) {
        return new Param("climate." + name, min, max, c -> get.apply(c.climate).doubleValue());
    }

    private static Param rainbow(String name, double min, double max, Function<RainbowForestSettings, Number> get) {
        return new Param("rainbow_forest." + name, min, max, c -> get.apply(c.rainbowForest).doubleValue());
    }

    private static Param cave(String name, double min, double max, Function<CrystalCaveSettings, Number> get) {
        return new Param("crystal_cave." + name, min, max, c -> get.apply(c.crystalCave).doubleValue());
    }

    private static Param hotspot(String name, double min, double max, Function<HotspotSettings, Number> get) {
        return new Param("hotspot." + name, min, max, c -> get.apply(c.hotspot).doubleValue());
    }

    private static Param trench(String name, double min, double max, Function<TrenchSettings, Number> get) {
        return new Param("trench." + name, min, max, c -> get.apply(c.trench).doubleValue());
    }

    private static Param fault(String name, double min, double max, Function<FaultSettings, Number> get) {
        return new Param("fault." + name, min, max, c -> get.apply(c.fault).doubleValue());
    }

    private static Param plateAge(String name, double min, double max, Function<PlateAgeSettings, Number> get) {
        return new Param("plate_age." + name, min, max, c -> get.apply(c.plateAge).doubleValue());
    }

    private static Param craton(String name, double min, double max, Function<CratonSettings, Number> get) {
        return new Param("craton." + name, min, max, c -> get.apply(c.craton).doubleValue());
    }

    private static Param yellowstone(String name, double min, double max, Function<YellowstoneSettings, Number> get) {
        return new Param("yellowstone." + name, min, max, c -> get.apply(c.yellowstone).doubleValue());
    }

    private static Param mesa(String name, double min, double max, Function<MesaSettings, Number> get) {
        return new Param("mesa." + name, min, max, c -> get.apply(c.mesa).doubleValue());
    }

    private static Param inselberg(String name, double min, double max, Function<InselbergSettings, Number> get) {
        return new Param("inselberg." + name, min, max, c -> get.apply(c.inselberg).doubleValue());
    }

    private static Param doline(String name, double min, double max, Function<DolineSettings, Number> get) {
        return new Param("doline." + name, min, max, c -> get.apply(c.doline).doubleValue());
    }

    private static Param horstGraben(String name, double min, double max, Function<HorstGrabenSettings, Number> get) {
        return new Param("horst_graben." + name, min, max, c -> get.apply(c.horstGraben).doubleValue());
    }

    private static Param canyon(String name, double min, double max, Function<CanyonSettings, Number> get) {
        return new Param("canyon." + name, min, max, c -> get.apply(c.canyon).doubleValue());
    }

    private static Param pamukkale(String name, double min, double max, Function<PamukkaleSettings, Number> get) {
        return new Param("pamukkale." + name, min, max, c -> get.apply(c.pamukkale).doubleValue());
    }

    public static final List<Param> PARAMS = List.of(
            geo("oceanFloorY", -40, 30, GeoSettings::oceanFloorY),
            geo("plateSize", 3000, 9600, GeoSettings::plateSize),
            geo("continentalFraction", 0.1, 0.8, GeoSettings::continentalFraction),
            geo("shelfWidth", 200, 1500, GeoSettings::shelfWidth),
            geo("coastNoise", 0, 1.5, GeoSettings::coastNoise),
            geo("warpStrength", 0, 2000, GeoSettings::warpStrength),
            geo("beltWidth", 200, 1500, GeoSettings::beltWidth),
            geo("ridgeScale", 100, 1000, GeoSettings::ridgeScale),
            geo("mountainHeight", 0, 1, GeoSettings::mountainHeight),
            geo("lowlandRise", 0, 0.2, GeoSettings::lowlandRise),
            geo("hillAmount", 0, 0.15, GeoSettings::hillAmount),
            river("marginCells", 120, 400, RiverSettings::marginCells),
            river("riverStartKm2", 0.05, 2, RiverSettings::riverStartKm2),
            river("springHeight", 0, 200, RiverSettings::springHeight),
            river("lowlandStartKm2", 0.5, 20, RiverSettings::lowlandStartKm2),
            river("minWidth", 2, 8, RiverSettings::minWidth),
            river("maxWidth", 10, 64, RiverSettings::maxWidth),
            river("widthExponent", 0.3, 1, RiverSettings::widthExponent),
            river("widthGrowth", 0.2, 3, RiverSettings::widthGrowth),
            river("gradientUp", 0.02, 0.125, RiverSettings::gradientUp),
            river("gradientDown", 0.0005, 0.01, RiverSettings::gradientDown),
            river("widthDepthRatio", 6, 20, RiverSettings::widthDepthRatio),
            river("valleyReach", 128, 256, RiverSettings::valleyReach),
            river("valleyStartKm2", 0.005, 0.05, RiverSettings::valleyStartKm2),
            river("gradientMax", 0.125, 0.5, RiverSettings::gradientMax),
            river("hillslope", 0.4, 1.2, RiverSettings::hillslope),
            river("valleyIncision", 5, 80, RiverSettings::valleyIncision),
            river("breach", 0, 40, RiverSettings::breach),
            river("breachRise", 0, 0.6, RiverSettings::breachRise),
            river("meander", 0, 1.2, RiverSettings::meander),
            wulingyuan("riseMin", 40, 220, WulingyuanSettings::riseMin),
            wulingyuan("riseMax", 40, 220, WulingyuanSettings::riseMax),
            wulingyuan("radiusMin", 200, 600, WulingyuanSettings::radiusMin),
            wulingyuan("radiusMax", 200, 600, WulingyuanSettings::radiusMax),
            wulingyuan("jointSpacing", 16, 80, WulingyuanSettings::jointSpacing),
            volcano("heightMin", 80, 450, StratovolcanoSettings::heightMin),
            volcano("heightMax", 80, 450, StratovolcanoSettings::heightMax),
            volcano("radiusMin", 300, 1300, StratovolcanoSettings::radiusMin),
            volcano("radiusMax", 300, 1300, StratovolcanoSettings::radiusMax),
            volcano("craterMin", 20, 200, StratovolcanoSettings::craterMin),
            volcano("craterMax", 20, 200, StratovolcanoSettings::craterMax),
            caldera("diameterMin", 200, 1300, CalderaSettings::diameterMin),
            caldera("diameterMax", 200, 1300, CalderaSettings::diameterMax),
            caldera("depthMin", 30, 250, CalderaSettings::depthMin),
            caldera("depthMax", 30, 250, CalderaSettings::depthMax),
            karst("heightMin", 15, 150, TowerKarstSettings::heightMin),
            karst("heightMax", 15, 150, TowerKarstSettings::heightMax),
            karst("radiusMin", 200, 800, TowerKarstSettings::radiusMin),
            karst("radiusMax", 200, 800, TowerKarstSettings::radiusMax),
            karst("spacing", 40, 160, TowerKarstSettings::spacing),
            tepui("riseMin", 60, 300, TepuiSettings::riseMin),
            tepui("riseMax", 60, 300, TepuiSettings::riseMax),
            tepui("radiusMin", 150, 550, TepuiSettings::radiusMin),
            tepui("radiusMax", 150, 550, TepuiSettings::radiusMax),
            tepui("apron", 30, 150, TepuiSettings::apron),
            cappadocia("riseMin", 10, 80, CappadociaSettings::riseMin),
            cappadocia("riseMax", 10, 80, CappadociaSettings::riseMax),
            cappadocia("radiusMin", 200, 800, CappadociaSettings::radiusMin),
            cappadocia("radiusMax", 200, 800, CappadociaSettings::radiusMax),
            cappadocia("spacing", 12, 60, CappadociaSettings::spacing),
            basalt("cliffMin", 6, 80, BasaltCoastSettings::cliffMin),
            basalt("cliffMax", 6, 80, BasaltCoastSettings::cliffMax),
            basalt("radiusMin", 150, 800, BasaltCoastSettings::radiusMin),
            basalt("radiusMax", 150, 800, BasaltCoastSettings::radiusMax),
            basalt("column", 2, 8, BasaltCoastSettings::column),
            pamukkale("lengthMin", 120, 600, PamukkaleSettings::lengthMin),
            pamukkale("lengthMax", 120, 600, PamukkaleSettings::lengthMax),
            pamukkale("widthMax", 40, 200, PamukkaleSettings::widthMax),
            pamukkale("step", 2, 8, PamukkaleSettings::step),
            pamukkale("laneMin", 5, 30, PamukkaleSettings::laneMin),
            pamukkale("laneMax", 5, 30, PamukkaleSettings::laneMax),
            pamukkale("poolMin", 3, 20, PamukkaleSettings::poolMin),
            pamukkale("poolMax", 3, 20, PamukkaleSettings::poolMax),
            climate("reach", 4000, 40000, ClimateSettings::reach),
            climate("shadow", 100, 1000, ClimateSettings::shadow),
            climate("belt", 0, 1.2, ClimateSettings::belt),
            climate("saltAridity", 0.5, 0.95, ClimateSettings::saltAridity),
            rainbow("radiusMin", 150, 800, RainbowForestSettings::radiusMin),
            rainbow("radiusMax", 150, 800, RainbowForestSettings::radiusMax),
            rainbow("rise", 6, 60, RainbowForestSettings::rise),
            rainbow("logs", 8, 60, RainbowForestSettings::logs),
            rainbow("aridity", 0.3, 0.95, RainbowForestSettings::aridity),
            cave("chance", 0.05, 1, CrystalCaveSettings::chance),
            hotspot("heightMax", 40, 300, HotspotSettings::heightMax),
            hotspot("radiusMin", 200, 2000, HotspotSettings::radiusMin),
            hotspot("radiusMax", 200, 2000, HotspotSettings::radiusMax),
            hotspot("spacing", 500, 2500, HotspotSettings::spacing),
            hotspot("islands", 1, 12, HotspotSettings::islands),
            hotspot("valleys", 0, 1, HotspotSettings::valleys),
            trench("depth", 5, 60, TrenchSettings::depth),
            trench("floor", -60, 0, TrenchSettings::floor),
            fault("offset", 0, 400, FaultSettings::offset),
            fault("depth", 0, 40, FaultSettings::depth),
            fault("width", 4, 60, FaultSettings::width),
            plateAge("ridge", 0.2, 1, PlateAgeSettings::ridge),
            craton("flatten", 0, 1, CratonSettings::flatten),
            craton("level", 0, 1, CratonSettings::level),
            craton("wobble", 0, 1, CratonSettings::wobble),
            yellowstone("plateau", 0, 120, YellowstoneSettings::plateau),
            yellowstone("swell", 500, 6000, YellowstoneSettings::swell),
            yellowstone("calderaLong", 150, 1500, YellowstoneSettings::calderaLong),
            yellowstone("calderaShort", 100, 1200, YellowstoneSettings::calderaShort),
            yellowstone("track", 0, 15000, YellowstoneSettings::track),
            yellowstone("trackWidth", 100, 1500, YellowstoneSettings::trackWidth),
            mesa("radiusMin", 300, 1500, MesaSettings::radiusMin),
            mesa("radiusMax", 300, 1500, MesaSettings::radiusMax),
            mesa("riseMin", 20, 160, MesaSettings::riseMin),
            mesa("riseMax", 20, 160, MesaSettings::riseMax),
            mesa("aridity", 0.3, 0.95, MesaSettings::aridity),
            inselberg("lengthMin", 150, 1000, InselbergSettings::lengthMin),
            inselberg("lengthMax", 150, 1000, InselbergSettings::lengthMax),
            inselberg("heightMin", 20, 140, InselbergSettings::heightMin),
            inselberg("heightMax", 20, 140, InselbergSettings::heightMax),
            inselberg("aridity", 0.3, 0.95, InselbergSettings::aridity),
            doline("spacing", 40, 400, DolineSettings::spacing),
            doline("radiusMin", 4, 60, DolineSettings::radiusMin),
            doline("radiusMax", 4, 60, DolineSettings::radiusMax),
            doline("depth", 0.05, 0.5, DolineSettings::depth),
            doline("collapse", 0, 0.3, DolineSettings::collapse),
            horstGraben("width", 80, 400, HorstGrabenSettings::width),
            horstGraben("height", 0, 120, HorstGrabenSettings::height),
            horstGraben("depth", 0, 60, HorstGrabenSettings::depth),
            horstGraben("uplift", 0, 80, HorstGrabenSettings::uplift),
            canyon("radius", 1200, 5000, CanyonSettings::radius),
            canyon("height", 40, 250, CanyonSettings::height),
            canyon("width", 200, 1200, CanyonSettings::width),
            canyon("aridity", 0.3, 0.95, CanyonSettings::aridity));

    /** See landforms: the sea round coral reefs is a warm ocean, with a lukewarm one round it. */
    public static final String REEF_SEA = "reef_sea";
    /** See landforms: the lake in the pit crater of the youngest hotspot island is lava (Kilauea). */
    public static final String PIT_LAVA = "pit_lava";
    /** See landforms: the biomes follow the climate field (ClimateBiomes) instead of the vanilla temperature and humidity. */
    public static final String CLIMATE_BIOMES = "climate_biomes";
    /** See landforms: no structures above ground (villages, outposts, temples) start inside a landform site. */
    public static final String NO_SITE_STRUCTURES = "no_site_structures";
    /**
     * Landform biomes are set when the chunk's biomes are made, not right before its surface: the surface rules
     * blend in the biomes of the neighbouring chunks, which were still the vanilla ones at chunk borders
     * (grass in lines across the badlands of a mesa, docs/BUGS.md L-17). New worlds.
     */
    public static final String BIOMES_FIRST = "biomes_first";
    /**
     * In the sea, nothing solid between the floor and the surface: the vanilla aquifer walled off shallow
     * shelves (floor less than 8 below the sea), where it picks a water level of its own (docs/BUGS.md L-18).
     */
    public static final String NO_SEA_BARRIER = "no_sea_barrier";
    /** Low ground is coast (beach biomes) only near the sea, not behind a coastal ridge (docs/BUGS.md L-19). */
    public static final String BEACH_NEAR_SEA = "beach_near_sea";
    /** Bare basalt round the pit's lava lake, so no plant grows where the lava can set it on fire (docs/BUGS.md L-10). */
    public static final String BARE_PIT_RIM = "bare_pit_rim";
    /** No single column of Wulingyuan rock stands high above all four beside it (docs/BUGS.md L-05). */
    public static final String NO_SPIRES = "no_spires";
    /**
     * River valleys fade into the surrounding ground at the edge of their reach, instead of ending there in a round
     * cliff up to 100 high (docs/BUGS.md L-01, docs/landforms/fixes_2026-12.md). New worlds.
     */
    public static final String SOFT_VALLEY_RIMS = "soft_valley_rims";
    /**
     * Landform biomes with plants of their own, one for the raised rock (pillars, tops, towers) and one for the
     * ground round it, instead of the copies of the taiga (docs/BUGS.md L-16, docs/landforms/fixes_2026-12.md). New worlds.
     */
    public static final String LANDFORM_VEGETATION = "landform_vegetation";
    /**
     * In a world larger than the standard one, the terrain is made wider by less than it is made higher (the
     * vertical scale to a power below 1), so that its mountains are steeper and fit in what a player sees
     * (docs/landforms/scale.md). How much less: rare a little, common the most. New worlds.
     */
    public static final String STEEP_SCALE = "steep_scale";
    /**
     * Snow above the snow line, bare rock on steep ground above the tree line and on cliffs, from the warmth of the
     * climate field at the height of the ground (geo/climate/AlpineGround, docs/landforms/alpine.md). New worlds.
     */
    public static final String ALPINE_GROUND = "alpine_ground";
    /** Bands of stone, andesite, tuff and deepslate on the bare rock of alpine_ground (AlpineGround.bed, docs/landforms/strata.md). New worlds. */
    public static final String ROCK_BEDS = "rock_beds";
    /** Low wet ground by rivers and lakes gets the flattest erosion band, where vanilla puts swamps and mangroves. */
    public static final String WETLANDS = "wetlands";
    /**
     * With climate_biomes: the climate is mapped onto the vanilla spread by the quantiles of the world's own climate,
     * not those of seed 777 (a dry seed got deserts and badlands on a third of its land). New worlds.
     */
    public static final String CLIMATE_OWN_QUANTILES = "climate_own_quantiles";
    /** Swamps and mangroves get their pools at any height, not only at Y62 as vanilla's surface rules put them. */
    public static final String SWAMP_PONDS = "swamp_ponds";
    /**
     * The biomes in the same shares as in vanilla: every multi-noise value is our own quantity put onto vanilla's spread
     * (geo/climate/VanillaShares, docs/landforms/biome_shares.md). Rivers, the coast and the sea still follow the terrain. New worlds.
     */
    public static final String VANILLA_BIOME_SHARES = "vanilla_biome_shares";

    /**
     * New worlds. The mesa (Monument Valley) is not among them since 2026-12-07: the vanilla badlands were found
     * to be enough. It can still be chosen on the creation screen, and worlds made with it keep it.
     */
    public static GeoConfig defaults() {
        return new GeoConfig(GeoSettings.defaults(0), RiverSettings.defaults(), WulingyuanSettings.defaults(),
                StratovolcanoSettings.defaults(), CalderaSettings.defaults(), TowerKarstSettings.defaults(),
                TepuiSettings.defaults(), CappadociaSettings.defaults(), BasaltCoastSettings.defaults(),
                PamukkaleSettings.defaults(), ClimateSettings.defaults(), RainbowForestSettings.defaults(),
                CrystalCaveSettings.defaults(), HotspotSettings.defaults(), TrenchSettings.defaults(), FaultSettings.defaults(),
                PlateAgeSettings.defaults(), CratonSettings.defaults(), YellowstoneSettings.defaults(), MesaSettings.defaults(),
                InselbergSettings.defaults(), DolineSettings.defaults(), HorstGrabenSettings.defaults(), CanyonSettings.defaults(),
                new TreeMap<>(Map.ofEntries(Map.entry("wulingyuan", Frequency.NORMAL), Map.entry("stratovolcano", Frequency.NORMAL),
                        Map.entry("caldera", Frequency.NORMAL), Map.entry("tower_karst", Frequency.NORMAL), Map.entry("tepui", Frequency.NORMAL),
                        Map.entry("cappadocia", Frequency.NORMAL), Map.entry("basalt_coast", Frequency.NORMAL), Map.entry("pamukkale", Frequency.NORMAL),
                        Map.entry("salt_flat", Frequency.NORMAL), Map.entry("rainbow_forest", Frequency.NORMAL),
                        Map.entry("crystal_cave", Frequency.NORMAL),
                        Map.entry("hotspot", Frequency.NORMAL), Map.entry("trench", Frequency.NORMAL),
                        Map.entry("fault", Frequency.NORMAL), Map.entry("plate_age", Frequency.NORMAL),
                        Map.entry("craton", Frequency.NORMAL), Map.entry("atoll", Frequency.NORMAL),
                        Map.entry("yellowstone", Frequency.NORMAL), Map.entry(REEF_SEA, Frequency.NORMAL),
                        Map.entry(PIT_LAVA, Frequency.NORMAL), Map.entry(CLIMATE_BIOMES, Frequency.NORMAL),
                        Map.entry(NO_SITE_STRUCTURES, Frequency.NORMAL),
                        Map.entry(BIOMES_FIRST, Frequency.NORMAL),
                        Map.entry(NO_SEA_BARRIER, Frequency.NORMAL), Map.entry(BEACH_NEAR_SEA, Frequency.NORMAL),
                        Map.entry(BARE_PIT_RIM, Frequency.NORMAL), Map.entry(NO_SPIRES, Frequency.NORMAL), Map.entry(SOFT_VALLEY_RIMS, Frequency.NORMAL),
                        Map.entry(LANDFORM_VEGETATION, Frequency.NORMAL),
                        Map.entry(STEEP_SCALE, Frequency.NORMAL),
                        Map.entry(ALPINE_GROUND, Frequency.NORMAL),
                        Map.entry(ROCK_BEDS, Frequency.NORMAL),
                        Map.entry(net.pochi.pochimod.geo.shape.MountainAge.ID, Frequency.NORMAL),
                        Map.entry(Stratovolcano.RIM_PEAKS, Frequency.NORMAL),
                        Map.entry(net.pochi.pochimod.geo.landform.Pamukkale.NO_FLOAT, Frequency.NORMAL),
                        Map.entry(WETLANDS, Frequency.NORMAL), Map.entry("inselberg", Frequency.NORMAL),
                        Map.entry(net.pochi.pochimod.geo.landform.TowerKarst.WET, Frequency.NORMAL),
                        Map.entry(SWAMP_PONDS, Frequency.NORMAL), Map.entry("doline", Frequency.NORMAL),
                        Map.entry("horst_graben", Frequency.NORMAL),
                        Map.entry(CLIMATE_OWN_QUANTILES, Frequency.NORMAL), Map.entry(VANILLA_BIOME_SHARES, Frequency.NORMAL),
                        Map.entry(net.pochi.pochimod.geo.shape.HorstGraben.LAKES, Frequency.NORMAL),
                        Map.entry("canyon", Frequency.NORMAL), Map.entry("ria", Frequency.NORMAL),
                        Map.entry("shield_volcano", Frequency.NORMAL), Map.entry("sea_cliff", Frequency.NORMAL),
                        Map.entry("intermontane_basin", Frequency.NORMAL), Map.entry("fjord", Frequency.NORMAL),
                        Map.entry("glacial_valleys", Frequency.NORMAL), Map.entry("delta", Frequency.NORMAL),
                        Map.entry("alluvial_fan", Frequency.NORMAL), Map.entry("sand_bar", Frequency.NORMAL))));
    }

    /** Worlds made before settings were stored per world: exactly the terrain of that time. Do not change. */
    public static GeoConfig legacy() {
        return new GeoConfig(
                new GeoSettings(0, 65, 63, 639, -10, 6400, 0.42, 650, 0.75, 1100, 700, 380, 0.92, 0.07, 0.035),
                new RiverSettings(32, 128, 160, 0.15, 70, 3.0, 3, 64, 0.6, 1.0,
                        1.0 / 20, 1.0 / 500, 10, 256, 0.02, 1.0 / 4, 0.7, 40, 10, 0.25, 1.0, false),
                WulingyuanSettings.defaults(), StratovolcanoSettings.defaults(), CalderaSettings.defaults(),
                TowerKarstSettings.defaults(), TepuiSettings.defaults(), CappadociaSettings.defaults(),
                BasaltCoastSettings.defaults(), PamukkaleSettings.defaults(), ClimateSettings.defaults(),
                RainbowForestSettings.defaults(), CrystalCaveSettings.defaults(), HotspotSettings.defaults(),
                TrenchSettings.defaults(), FaultSettings.defaults(), PlateAgeSettings.defaults(),
                CratonSettings.defaults(), YellowstoneSettings.defaults(), MesaSettings.defaults(),
                InselbergSettings.defaults(), DolineSettings.defaults(), HorstGrabenSettings.defaults(), CanyonSettings.defaults(), new TreeMap<>());
    }

    public Map<String, Double> values() {
        Map<String, Double> m = new TreeMap<>();
        for (Param p : PARAMS) m.put(p.name, p.get.apply(this));
        return m;
    }

    /** Values that are not given take their default, except marginCells, which follows plateSize. */
    public static GeoConfig of(Map<String, Double> given, Map<String, Frequency> landforms) {
        Map<String, Double> v = defaults().values();
        v.putAll(given);
        if (!given.containsKey("marginCells"))
            v.put("marginCells", (double) RiverSettings.marginCells(v.get("plateSize")));
        GeoSettings d = GeoSettings.defaults(0);
        RiverSettings r = RiverSettings.defaults();
        return new GeoConfig(
                new GeoSettings(0, d.seaLevel(), d.landBase(), d.maxY(), v.get("oceanFloorY").intValue(),
                        v.get("plateSize"), v.get("continentalFraction"), v.get("shelfWidth"), v.get("coastNoise"),
                        v.get("warpStrength"), v.get("beltWidth"), v.get("ridgeScale"), v.get("mountainHeight"),
                        v.get("lowlandRise"), v.get("hillAmount")),
                new RiverSettings(r.cellSize(), r.tileCells(), v.get("marginCells").intValue(),
                        v.get("riverStartKm2"), v.get("springHeight"), v.get("lowlandStartKm2"), v.get("minWidth"),
                        v.get("maxWidth"), v.get("widthExponent"), v.get("widthGrowth"), v.get("gradientUp"),
                        v.get("gradientDown"), v.get("widthDepthRatio"), v.get("valleyReach"), v.get("valleyStartKm2"),
                        v.get("gradientMax"), v.get("hillslope"), v.get("valleyIncision"), v.get("breach"),
                        v.get("breachRise"), v.get("meander"), r.cutLoops()),
                new WulingyuanSettings(v.get("wulingyuan.riseMin"), v.get("wulingyuan.riseMax"),
                        v.get("wulingyuan.radiusMin"), v.get("wulingyuan.radiusMax"), v.get("wulingyuan.jointSpacing")),
                new StratovolcanoSettings(v.get("stratovolcano.heightMin"), v.get("stratovolcano.heightMax"),
                        v.get("stratovolcano.radiusMin"), v.get("stratovolcano.radiusMax"),
                        v.get("stratovolcano.craterMin"), v.get("stratovolcano.craterMax")),
                new CalderaSettings(v.get("caldera.diameterMin"), v.get("caldera.diameterMax"),
                        v.get("caldera.depthMin"), v.get("caldera.depthMax")),
                new TowerKarstSettings(v.get("tower_karst.heightMin"), v.get("tower_karst.heightMax"),
                        v.get("tower_karst.radiusMin"), v.get("tower_karst.radiusMax"), v.get("tower_karst.spacing")),
                new TepuiSettings(v.get("tepui.riseMin"), v.get("tepui.riseMax"), v.get("tepui.radiusMin"),
                        v.get("tepui.radiusMax"), v.get("tepui.apron")),
                new CappadociaSettings(v.get("cappadocia.riseMin"), v.get("cappadocia.riseMax"), v.get("cappadocia.radiusMin"),
                        v.get("cappadocia.radiusMax"), v.get("cappadocia.spacing")),
                new BasaltCoastSettings(v.get("basalt_coast.cliffMin"), v.get("basalt_coast.cliffMax"),
                        v.get("basalt_coast.radiusMin"), v.get("basalt_coast.radiusMax"), v.get("basalt_coast.column")),
                new PamukkaleSettings(v.get("pamukkale.lengthMin"), v.get("pamukkale.lengthMax"), v.get("pamukkale.widthMax"),
                        v.get("pamukkale.step"), v.get("pamukkale.laneMin"), v.get("pamukkale.laneMax"),
                        v.get("pamukkale.poolMin"), v.get("pamukkale.poolMax")),
                new ClimateSettings(v.get("climate.reach"), v.get("climate.shadow"), v.get("climate.belt"),
                        v.get("climate.saltAridity")),
                new RainbowForestSettings(v.get("rainbow_forest.radiusMin"), v.get("rainbow_forest.radiusMax"),
                        v.get("rainbow_forest.rise"), v.get("rainbow_forest.logs"), v.get("rainbow_forest.aridity")),
                new CrystalCaveSettings(v.get("crystal_cave.chance")),
                new HotspotSettings(v.get("hotspot.heightMax"), v.get("hotspot.radiusMin"), v.get("hotspot.radiusMax"),
                        v.get("hotspot.spacing"), v.get("hotspot.islands"), v.get("hotspot.valleys")),
                new TrenchSettings(v.get("trench.depth"), v.get("trench.floor")),
                new FaultSettings(v.get("fault.offset"), v.get("fault.depth"), v.get("fault.width")),
                new PlateAgeSettings(v.get("plate_age.ridge")),
                new CratonSettings(v.get("craton.flatten"), v.get("craton.level"), v.get("craton.wobble")),
                new YellowstoneSettings(v.get("yellowstone.plateau"), v.get("yellowstone.swell"), v.get("yellowstone.calderaLong"),
                        v.get("yellowstone.calderaShort"), v.get("yellowstone.track"), v.get("yellowstone.trackWidth")),
                new MesaSettings(v.get("mesa.radiusMin"), v.get("mesa.radiusMax"), v.get("mesa.riseMin"),
                        v.get("mesa.riseMax"), v.get("mesa.aridity")),
                new InselbergSettings(v.get("inselberg.lengthMin"), v.get("inselberg.lengthMax"), v.get("inselberg.heightMin"),
                        v.get("inselberg.heightMax"), v.get("inselberg.aridity")),
                new DolineSettings(v.get("doline.spacing"), v.get("doline.radiusMin"), v.get("doline.radiusMax"),
                        v.get("doline.depth"), v.get("doline.collapse")),
                new HorstGrabenSettings(v.get("horst_graben.width"), v.get("horst_graben.height"), v.get("horst_graben.depth"),
                        v.get("horst_graben.uplift")),
                new CanyonSettings(v.get("canyon.radius"), v.get("canyon.height"), v.get("canyon.width"), v.get("canyon.aridity")),
                new TreeMap<>(landforms));
    }

    /** What is wrong with a set of values; empty if it is usable. */
    public static List<String> problems(Map<String, Double> given) {
        List<String> bad = new ArrayList<>();
        for (String name : given.keySet())
            if (PARAMS.stream().noneMatch(p -> p.name.equals(name))) bad.add("unknown parameter: " + name);
        for (Param p : PARAMS) {
            Double v = given.get(p.name);
            if (v != null && !(v >= p.min && v <= p.max))      // also catches NaN
                bad.add(p.name + " = " + v + " is outside " + p.min + " .. " + p.max);
        }
        for (String name : List.of("oceanFloorY", "marginCells"))
            if (given.containsKey(name) && given.get(name) != Math.rint(given.get(name)))
                bad.add(name + " must be a whole number");
        if (!bad.isEmpty()) return bad;
        GeoConfig c = of(given, Map.of());
        int margin = RiverSettings.marginCells(c.geo.plateSize());
        if (c.river.marginCells() < margin) bad.add("marginCells must be at least " + margin + " for this plateSize");
        if (c.river.riverStartKm2() > c.river.lowlandStartKm2())
            bad.add("riverStartKm2 must not exceed lowlandStartKm2");
        if (c.wulingyuan.riseMin() > c.wulingyuan.riseMax()) bad.add("wulingyuan.riseMin must not exceed riseMax");
        if (c.wulingyuan.radiusMin() > c.wulingyuan.radiusMax()) bad.add("wulingyuan.radiusMin must not exceed radiusMax");
        if (c.stratovolcano.heightMin() > c.stratovolcano.heightMax()) bad.add("stratovolcano.heightMin must not exceed heightMax");
        if (c.stratovolcano.radiusMin() > c.stratovolcano.radiusMax()) bad.add("stratovolcano.radiusMin must not exceed radiusMax");
        if (c.stratovolcano.craterMin() > c.stratovolcano.craterMax()) bad.add("stratovolcano.craterMin must not exceed craterMax");
        if (c.caldera.diameterMin() > c.caldera.diameterMax()) bad.add("caldera.diameterMin must not exceed diameterMax");
        if (c.caldera.depthMin() > c.caldera.depthMax()) bad.add("caldera.depthMin must not exceed depthMax");
        if (c.towerKarst.heightMin() > c.towerKarst.heightMax()) bad.add("tower_karst.heightMin must not exceed heightMax");
        if (c.towerKarst.radiusMin() > c.towerKarst.radiusMax()) bad.add("tower_karst.radiusMin must not exceed radiusMax");
        if (c.tepui.riseMin() > c.tepui.riseMax()) bad.add("tepui.riseMin must not exceed riseMax");
        if (c.tepui.radiusMin() > c.tepui.radiusMax()) bad.add("tepui.radiusMin must not exceed radiusMax");
        if (c.cappadocia.riseMin() > c.cappadocia.riseMax()) bad.add("cappadocia.riseMin must not exceed riseMax");
        if (c.cappadocia.radiusMin() > c.cappadocia.radiusMax()) bad.add("cappadocia.radiusMin must not exceed radiusMax");
        if (c.basaltCoast.cliffMin() > c.basaltCoast.cliffMax()) bad.add("basalt_coast.cliffMin must not exceed cliffMax");
        if (c.basaltCoast.radiusMin() > c.basaltCoast.radiusMax()) bad.add("basalt_coast.radiusMin must not exceed radiusMax");
        if (c.pamukkale.lengthMin() > c.pamukkale.lengthMax()) bad.add("pamukkale.lengthMin must not exceed lengthMax");
        if (c.pamukkale.laneMin() > c.pamukkale.laneMax()) bad.add("pamukkale.laneMin must not exceed laneMax");
        if (c.pamukkale.poolMin() > c.pamukkale.poolMax()) bad.add("pamukkale.poolMin must not exceed poolMax");
        if (c.rainbowForest.radiusMin() > c.rainbowForest.radiusMax()) bad.add("rainbow_forest.radiusMin must not exceed radiusMax");
        if (c.mesa.radiusMin() > c.mesa.radiusMax()) bad.add("mesa.radiusMin must not exceed radiusMax");
        if (c.mesa.riseMin() > c.mesa.riseMax()) bad.add("mesa.riseMin must not exceed riseMax");
        if (c.inselberg.lengthMin() > c.inselberg.lengthMax()) bad.add("inselberg.lengthMin must not exceed lengthMax");
        if (c.inselberg.heightMin() > c.inselberg.heightMax()) bad.add("inselberg.heightMin must not exceed heightMax");
        if (c.doline.radiusMin() > c.doline.radiusMax()) bad.add("doline.radiusMin must not exceed radiusMax");
        if (c.hotspot.radiusMin() > c.hotspot.radiusMax()) bad.add("hotspot.radiusMin must not exceed radiusMax");
        return bad;
    }
}
