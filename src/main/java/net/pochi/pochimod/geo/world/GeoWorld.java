package net.pochi.pochimod.geo.world;

import net.pochi.pochimod.geo.GeoMap;
import net.pochi.pochimod.geo.GeoSample;
import net.pochi.pochimod.geo.GeoSettings;
import net.pochi.pochimod.geo.HeightSource;
import net.pochi.pochimod.geo.Noise;
import net.pochi.pochimod.geo.cave.CrystalCave;
import net.pochi.pochimod.geo.climate.AlpineGround;
import net.pochi.pochimod.geo.climate.ClimateBiomes;
import net.pochi.pochimod.geo.climate.ClimateField;
import net.pochi.pochimod.geo.climate.VanillaShares;
import net.pochi.pochimod.geo.config.Frequency;
import net.pochi.pochimod.geo.config.GeoConfig;
import net.pochi.pochimod.geo.landform.LandformColumn;
import net.pochi.pochimod.geo.landform.TowerKarst;
import net.pochi.pochimod.geo.shape.Doline;
import net.pochi.pochimod.geo.landform.LandformLayer;
import net.pochi.pochimod.geo.landform.LandformModule;
import net.pochi.pochimod.geo.landform.Landforms;
import net.pochi.pochimod.geo.river.RiverField;
import net.pochi.pochimod.geo.river.RiverNetwork;
import net.pochi.pochimod.geo.river.TerrainColumn;
import net.pochi.pochimod.geo.shape.HorstGraben;
import net.pochi.pochimod.geo.shape.Canyon;
import net.pochi.pochimod.geo.shape.Ria;
import net.pochi.pochimod.geo.shape.Shield;
import net.pochi.pochimod.geo.shape.SeaCliff;
import net.pochi.pochimod.geo.shape.Basin;
import net.pochi.pochimod.geo.shape.Delta;
import net.pochi.pochimod.geo.shape.AlluvialFan;
import net.pochi.pochimod.geo.shape.SandBar;
import net.pochi.pochimod.geo.landform.Site;
import net.pochi.pochimod.geo.shape.Hotspot;
import net.pochi.pochimod.geo.shape.Yellowstone;
import net.pochi.pochimod.geo.shape.ShapeModule;
import net.pochi.pochimod.geo.shape.ShapedTerrain;
import net.pochi.pochimod.geo.shape.Stratovolcano;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * The terrain of one world seed, ready for chunk generation. No Minecraft classes are used here,
 * so it can be tested outside the game.
 *
 * Caching, from coarse to fine:
 *   - RiverNetwork: drainage tiles (4096 blocks), memoized area and water level.
 *   - regions: one RiverField per 512x512 block region (segments + lakes binned for fast lookup).
 *   - columns: a small per-thread cache, because the density function asks for the same column
 *     many times (every Y of a noise cell, the water pass, biome sampling).
 *
 * Thread safety: worldgen runs on many threads. Regions are created with computeIfAbsent; the
 * column cache is per thread; RiverNetwork serializes its own memoization.
 */
public final class GeoWorld {
    public static final int REGION = 512;
    private static final int MAX_REGIONS = 1024;
    private static final ConcurrentHashMap<Key, GeoWorld> WORLDS = new ConcurrentHashMap<>();

    private record Key(long seed, GeoConfig config, int top) {}

    /** The top of a standard world (Y640): the terrain is worked out at this size, and larger worlds are scaled. */
    public static final int STANDARD_TOP = 640;

    public static GeoWorld of(long seed, GeoConfig config) { return of(seed, config, STANDARD_TOP); }

    /**
     * The terrain of a world whose top is at Y `top` (docs/landforms/scale.md): above the standard one, the whole
     * terrain is scaled up, across as much as up, so that slopes stay as they are; with the landforms key
     * steep_scale (new worlds), across by less than up.
     */
    public static GeoWorld of(long seed, GeoConfig config, int top) {
        return WORLDS.computeIfAbsent(new Key(seed, config, top),
                k -> new GeoWorld(seed, config, Landforms.shapes(config, config.geo().withSeed(seed)), Landforms.modules(config), top));
    }

    /** Call when the server stops, so a new world with another seed does not keep old caches. */
    public static void clearAll() { WORLDS.clear(); }

    private final long seed;
    private final GeoSettings gs;                     // the terrain as it is worked out (a standard world)
    private final GeoSettings worldGs;                // ... and as the world has it: its ceiling
    private final double k;                           // scale across: 1 in a standard world
    private final double kv;                          // scale up (above the sea): 1 in a standard world
    private final double sea;
    private final HeightSource geo;
    private final RiverNetwork net;
    private final LandformLayer landforms;
    private final List<ShapeModule> shapes;
    private final long sVariant;
    private final ClimateField climate;               // null unless salt flats are on
    private final RiverField.SaltRule salt;
    private final CrystalCave caves;                  // null unless crystal caves are on
    private final boolean reefSea;
    private final boolean pitLava;
    private final boolean climateBiomes;
    private final ClimateBiomes biomes;              // null unless climateBiomes
    private final VanillaShares shares;              // null unless vanilla_biome_shares
    private final boolean noSiteStructures;
    private final boolean biomesFirst;
    private final boolean noSeaBarrier;
    private final boolean beachNearSea;
    private final boolean barePitRim;
    private final boolean noSpires;
    private final boolean wetlands;
    private final boolean karstWet;
    private final boolean landformVegetation;
    private final boolean karstPaddies;
    private final boolean swampPonds;
    private final boolean alpineGround, rockBeds;
    private final Doline dolines;       // null unless dolines are on
    private final SeaCliff seaCliffs;   // null unless sea cliffs are on
    private final Delta deltas;   // null unless deltas are on
    private final AlluvialFan fans;   // null unless alluvial fans are on
    private final SandBar sandBars;   // null unless spits and barrier islands are on
    private final ConcurrentHashMap<Long, Float> seaFar = new ConcurrentHashMap<>();   // routing cell -> distance to the sea
    private final ConcurrentHashMap<Long, RiverField> regions = new ConcurrentHashMap<>();
    private final ConcurrentLinkedQueue<Long> regionOrder = new ConcurrentLinkedQueue<>();
    private final ThreadLocal<ColumnCache> columns = ThreadLocal.withInitial(ColumnCache::new);
    private final ThreadLocal<ColumnCache> rawColumns = ThreadLocal.withInitial(ColumnCache::new);
    private final ThreadLocal<ClimateCache> climateCache = ThreadLocal.withInitial(ClimateCache::new);

    public GeoWorld(long seed, GeoConfig config, List<ShapeModule> shapes, List<LandformModule> modules) {
        this(seed, config, shapes, modules, STANDARD_TOP);
    }

    public GeoWorld(long seed, GeoConfig config, List<ShapeModule> shapes, List<LandformModule> modules, int top) {
        this.seed = seed;
        this.gs = config.geo().withSeed(seed);
        this.sea = gs.seaLevel();
        this.kv = scaleFor(top, gs);
        this.k = acrossFor(kv, config.landforms().getOrDefault(GeoConfig.STEEP_SCALE, Frequency.NONE));
        this.worldGs = kv == 1 ? gs : gs.withMaxY(top - 1);
        GeoMap map = new GeoMap(gs);
        this.shapes = List.copyOf(shapes);
        this.geo = ShapedTerrain.of(map, shapes);
        this.net = new RiverNetwork(geo, config.river(),
                config.landforms().getOrDefault(GeoConfig.SOFT_VALLEY_RIMS, Frequency.NONE) != Frequency.NONE);
        this.sVariant = Noise.hash(seed, 70, 1);
        // the climate, only for worlds where something uses it (made before it existed: none)
        boolean climateUsed = false;
        for (String id : CLIMATE_USERS) climateUsed |= config.landforms().getOrDefault(id, Frequency.NONE) != Frequency.NONE;
        this.climate = climateUsed ? new ClimateField(map, config.climate()) : null;
        // salt flats: lakes in a dry climate. More often means a lower bar for "dry"
        Frequency f = config.landforms().getOrDefault(SALT_FLAT, Frequency.NONE);
        if (f == Frequency.NONE) this.salt = null;
        else {
            double bar = config.climate().saltAridity() + (f == Frequency.RARE ? 0.07 : f == Frequency.COMMON ? -0.07 : 0);
            this.salt = (x, z) -> climate.aridity(x, z) > bar;
        }
        this.landforms = new LandformLayer(geo, modules, config, climate);   // stage A shapes count: no pillars on a volcano
        this.reefSea = config.landforms().getOrDefault(GeoConfig.REEF_SEA, Frequency.NONE) != Frequency.NONE;
        this.pitLava = config.landforms().getOrDefault(GeoConfig.PIT_LAVA, Frequency.NONE) != Frequency.NONE;
        this.climateBiomes = config.landforms().getOrDefault(GeoConfig.CLIMATE_BIOMES, Frequency.NONE) != Frequency.NONE;
        // the quantiles of this world's own climate (new worlds), or those of seed 777
        this.biomes = !climateBiomes ? null
                : config.landforms().getOrDefault(GeoConfig.CLIMATE_OWN_QUANTILES, Frequency.NONE) != Frequency.NONE
                ? ClimateBiomes.of(climate, map, gs.seaLevel()) : ClimateBiomes.SEED_777;
        // the biome parameters spread as in vanilla (new worlds, docs/landforms/biome_shares.md)
        this.shares = climate != null && config.landforms().getOrDefault(GeoConfig.VANILLA_BIOME_SHARES, Frequency.NONE) != Frequency.NONE
                ? VanillaShares.of(seed, geo, climate, gs.seaLevel(), gs.landRelief()) : null;   // the shaped ground, as the columns have it
        this.noSiteStructures = config.landforms().getOrDefault(GeoConfig.NO_SITE_STRUCTURES, Frequency.NONE) != Frequency.NONE;
        this.biomesFirst = config.landforms().getOrDefault(GeoConfig.BIOMES_FIRST, Frequency.NONE) != Frequency.NONE;
        this.noSeaBarrier = config.landforms().getOrDefault(GeoConfig.NO_SEA_BARRIER, Frequency.NONE) != Frequency.NONE;
        this.beachNearSea = config.landforms().getOrDefault(GeoConfig.BEACH_NEAR_SEA, Frequency.NONE) != Frequency.NONE;
        this.barePitRim = config.landforms().getOrDefault(GeoConfig.BARE_PIT_RIM, Frequency.NONE) != Frequency.NONE;
        this.noSpires = config.landforms().getOrDefault(GeoConfig.NO_SPIRES, Frequency.NONE) != Frequency.NONE;
        this.wetlands = config.landforms().getOrDefault(GeoConfig.WETLANDS, Frequency.NONE) != Frequency.NONE;
        this.karstWet = config.landforms().getOrDefault(TowerKarst.WET, Frequency.NONE) != Frequency.NONE;
        this.landformVegetation = config.landforms().getOrDefault(GeoConfig.LANDFORM_VEGETATION, Frequency.NONE) != Frequency.NONE;
        this.karstPaddies = karstWet && config.landforms().getOrDefault(TowerKarst.PADDIES, Frequency.NONE) != Frequency.NONE;
        this.swampPonds = config.landforms().getOrDefault(GeoConfig.SWAMP_PONDS, Frequency.NONE) != Frequency.NONE;
        this.alpineGround = config.landforms().getOrDefault(GeoConfig.ALPINE_GROUND, Frequency.NONE) != Frequency.NONE;
        this.rockBeds = alpineGround && config.landforms().getOrDefault(GeoConfig.ROCK_BEDS, Frequency.NONE) != Frequency.NONE;
        Frequency sc = config.landforms().getOrDefault(SeaCliff.ID, Frequency.NONE);
        this.seaCliffs = sc == Frequency.NONE ? null : new SeaCliff(map, 0.5 * sc.chance);
        Frequency dl = config.landforms().getOrDefault(Delta.ID, Frequency.NONE);
        this.deltas = dl == Frequency.NONE ? null : new Delta(net, dl.chance);
        Frequency af = config.landforms().getOrDefault(AlluvialFan.ID, Frequency.NONE);
        this.fans = af == Frequency.NONE ? null : new AlluvialFan(net, af.chance);
        Frequency sb = config.landforms().getOrDefault(SandBar.ID, Frequency.NONE);
        this.sandBars = sb == Frequency.NONE ? null : new SandBar(geo, sb.chance);
        this.dolines = config.landforms().getOrDefault(Doline.ID, Frequency.NONE) == Frequency.NONE ? null
                : new Doline(map, config.doline());
        this.caves = config.landforms().getOrDefault(CRYSTAL_CAVE, Frequency.NONE) == Frequency.NONE ? null
                : new CrystalCave(config.crystalCave().chance());
    }

    public static final String CRYSTAL_CAVE = "crystal_cave";


    /** The crystal cave under the volcano whose foot contains (x, z), or null (also when caves are off). */
    public CrystalCave.Cave crystalCave(double x, double z) {
        // the cave is a body of blocks laid out at the standard size: not in a scaled world
        return caves == null || kv != 1 ? null : caves.cave(volcano(x, z));
    }

    /** Landforms and other parts that need the climate field. */
    private static final List<String> CLIMATE_USERS = List.of("salt_flat", "rainbow_forest", "mesa", "inselberg",
            GeoConfig.CLIMATE_BIOMES, TowerKarst.WET, GeoConfig.VANILLA_BIOME_SHARES);

    public static final String SALT_FLAT = "salt_flat";
    private static final String WULINGYUAN = "wulingyuan";
    private static final String TOWER_KARST = "tower_karst";

    /** The climate field, or null when nothing in this world uses it. */
    public ClimateField climate() { return climate; }

    public long seed() { return seed; }
    /** The settings as the world has them (its ceiling is the world's). */
    public GeoSettings settings() { return worldGs; }

    // ------------------------------------------------------------------ scale

    /**
     * How much a world with its top at Y `top` is scaled up: its highest ground (the standard ceiling) comes just
     * under its top. 1 for the standard world and smaller ones.
     */
    public static double scaleFor(int top, GeoSettings g) {
        return Math.max(1, (top - 1 - g.seaLevel()) / (double) (g.maxY() - g.seaLevel()));
    }

    /**
     * The scale across for a world scaled up by kv: kv itself, or with steep_scale kv to a power below 1, so that
     * slopes are kv / across times as steep as in the standard world.
     */
    public static double acrossFor(double kv, Frequency steep) {
        double p = steep == Frequency.RARE ? 0.8 : steep == Frequency.NORMAL ? 0.65 : steep == Frequency.COMMON ? 0.5 : 1;
        return Math.pow(kv, p);
    }

    /** The scale across: 1 in a standard world, more in a larger one. */
    public double scale() { return k; }

    /** The scale up (heights above the sea): 1 in a standard world; as much as across unless steep_scale. */
    public double scaleUp() { return kv; }

    /** A distance across in the world, as the terrain is worked out (the standard size). */
    public double model(double v) { return v / k; }

    /** A height of the terrain as worked out, as it stands in the world: above the sea, kv times as high. */
    public double heightUp(double y) { return y > sea ? sea + (y - sea) * kv : y; }

    /** A height in the world, as the terrain is worked out. */
    public double heightDown(double y) { return y > sea ? sea + (y - sea) / kv : y; }
    public RiverNetwork network() { return net; }
    public LandformLayer landforms() { return landforms; }

    /**
     * What the coral reefs of hotspot islands make of (x, z) (Hotspot.REEF, LAGOON, MOTU or NONE), given the
     * height of the ground before rivers there. NONE when there are no reefs in this world.
     */
    public int reef(double x, double z, double ground) {
        for (ShapeModule m : shapes)
            if (m instanceof Hotspot h && h.reefs()) {
                int kind = h.atollKind(x / k, z / k, heightDown(ground));
                if (kind != Hotspot.NONE) return kind;
            }
        return Hotspot.NONE;
    }

    /** The hot spring or geyser of a continental hotspot whose rings reach (x, z), or null. */
    public Yellowstone.Spring spring(double x, double z) {
        for (ShapeModule m : shapes)
            if (m instanceof Yellowstone y) {
                Yellowstone.Spring s = y.springAt(x / k, z / k);
                if (s != null) return k == 1 ? s : new Yellowstone.Spring(s.x() * k, s.z() * k, s.radius() * k, s.geyser());
            }
        return null;
    }

    /** Whether this world has hotspots under continents at all. */
    public boolean hasSprings() {
        for (ShapeModule m : shapes) if (m instanceof Yellowstone) return true;
        return false;
    }

    /** Whether this world has coral reefs at all. */
    public boolean hasReefs() {
        for (ShapeModule m : shapes) if (m instanceof Hotspot h && h.reefs()) return true;
        return false;
    }

    /** Whether the sea round coral reefs is made a warm ocean (new worlds; older ones keep the climate's sea). */
    public boolean reefSea() { return reefSea && hasReefs(); }

    /** Whether the lakes in the pit craters of the youngest hotspot islands are lava (new worlds). */
    public boolean pitLava() { return pitLava; }

    /** Whether the biome temperature and humidity come from the climate field (ClimateBiomes; new worlds). */
    public boolean climateBiomes() { return climateBiomes; }

    /** Whether structures above ground are kept out of landform sites (new worlds). */
    public boolean noSiteStructures() { return noSiteStructures; }

    /** Whether landform biomes are set with the chunk's biomes, before any surface is built (new worlds). */
    public boolean biomesFirst() { return biomesFirst; }

    /** Whether the sea is kept clear of the aquifer's walls (new worlds). */
    public boolean noSeaBarrier() { return noSeaBarrier; }

    /** Whether tower karst stands in wetlands: only its towers get the tower karst biome (new worlds). */
    public boolean karstWet() { return karstWet; }

    /** Whether landforms get their own plants, apart for the raised rock and the ground round it (new worlds). */
    public boolean landformVegetation() { return landformVegetation; }

    /** Whether the wet plains between the towers have paddy fields (new worlds). */
    public boolean karstPaddies() { return karstPaddies; }

    /** Whether swamps and mangroves get their pools at any height (new worlds). */
    public boolean swampPonds() { return swampPonds; }

    /** Whether the ground round the pit's lava lake is bare basalt (new worlds; only with pitLava). */
    public boolean barePitRim() { return pitLava && barePitRim; }

    /** How the climate becomes the biome climate (null unless climateBiomes). */
    public ClimateBiomes climateBiomesTables() { return biomes; }

    /** Multi-noise temperature: the vanilla noise, or the climate field mixed in (ClimateBiomes). */
    public double biomeTemperature(int x, int z, double vanilla) {
        if (shares != null) {
            ClimateCache cache = climateCache.get();
            int i = ClimateCache.slot(x, z, 0);
            if (cache.hit(i, x, z, vanilla)) return cache.out[i];
            GeoColumn c = column(x, z);
            double w = climate.warmth(x / k, z / k);
            double t = c.terrain().kind() == TerrainColumn.Kind.OCEAN ? shares.seaTemperature(w, vanilla)
                    : shares.temperature(w, c.sample().crust(), mountainOf(c), vanilla);
            cache.put(i, x, z, vanilla, t);
            return t;
        }
        return climateBiomes ? biomes.temperature(climate, x / k, z / k, vanilla) : vanilla;
    }

    /** Multi-noise vegetation (humidity): the vanilla noise, or the climate field mixed in (ClimateBiomes). */
    public double biomeVegetation(int x, int z, double vanilla) {
        if (shares != null) {
            ClimateCache cache = climateCache.get();
            int i = ClimateCache.slot(x, z, 1);
            if (cache.hit(i, x, z, vanilla)) return cache.out[i];
            GeoColumn c = column(x, z);
            double h = c.terrain().kind() == TerrainColumn.Kind.OCEAN ? shares.seaVegetation(vanilla)
                    : shares.vegetation(climate.aridity(x / k, z / k), climate.warmth(x / k, z / k), c.sample().crust(), mountainOf(c), vanilla);
            cache.put(i, x, z, vanilla, h);
            return h;
        }
        return climateBiomes ? biomes.vegetation(climate, x / k, z / k, vanilla) : vanilla;
    }

    /** The biome parameters spread as in vanilla, or null (for /geo and the tools). */
    public VanillaShares vanillaShares() { return shares; }

    /**
     * How mountainous a column of the world is (VanillaShares.mountain), from the ground before rivers as worked out:
     * as VanillaShares measures it, so that its parts taken out of the crust and the climate are the right size.
     */
    public double mountainOf(GeoColumn c) {
        return VanillaShares.mountain(c.sample().uplift(), heightDown(c.sample().y()), gs.seaLevel(), gs.landRelief());
    }

    /** See Hotspot.inPit: whether (x, z) lies in the pit crater of a young hotspot island. */
    public boolean inPit(double x, double z, double margin) {
        for (ShapeModule m : shapes)
            if (m instanceof Hotspot h && h.inPit(x / k, z / k, margin / k)) return true;
        return false;
    }

    /** See Hotspot.reefDistance: how far (x, z) lies outside the nearest reef, or POSITIVE_INFINITY beyond upTo. */
    public double reefDistance(double x, double z, double upTo) {
        double best = Double.POSITIVE_INFINITY;
        for (ShapeModule m : shapes)
            if (m instanceof Hotspot h && h.reefs()) best = Math.min(best, h.reefDistance(x / k, z / k, upTo / k));
        return best * k;
    }

    /** The volcano whose foot contains (x, z), or null (also when volcanoes are off). */
    public Stratovolcano.Cone volcano(double x, double z) {
        for (ShapeModule m : shapes)
            if (m instanceof Stratovolcano v) {
                Stratovolcano.Cone c = v.coneAt(x / k, z / k);
                if (c != null) return up(c);
            }
        return null;
    }

    /** Standing volcanoes (calderas included) whose centre lies in the area. */
    public List<Stratovolcano.Cone> volcanoes(double minX, double minZ, double maxX, double maxZ) {
        List<Stratovolcano.Cone> found = new java.util.ArrayList<>();
        for (ShapeModule m : shapes)
            if (m instanceof Stratovolcano v)
                for (Stratovolcano.Cone c : v.cones(minX / k, minZ / k, maxX / k, maxZ / k)) found.add(up(c));
        return found;
    }

    /** Whether this world has salt flats. */
    public boolean hasSaltFlats() { return salt != null; }

    /** Whether this world has hotspots under the oceans. */
    public boolean hasHotspots() {
        for (ShapeModule m : shapes) if (m instanceof Hotspot) return true;
        return false;
    }

    /** Hotspot islands and seamounts whose centre lies in the area. */
    public List<Hotspot.Island> hotspotIslands(double minX, double minZ, double maxX, double maxZ) {
        List<Hotspot.Island> found = new java.util.ArrayList<>();
        for (ShapeModule m : shapes)
            if (m instanceof Hotspot h)
                for (Hotspot.Island i : h.islands(minX / k, minZ / k, maxX / k, maxZ / k))
                    found.add(k == 1 && kv == 1 ? i : new Hotspot.Island(i.x() * k, i.z() * k, i.radius() * k, i.floor(), heightUp(i.top()), i.age(),
                            i.rifts(), i.seed(), i.reef(), i.ring() * k, i.shoreT()));
        return found;
    }

    /** The shapes before rivers (stage A), in the order they are applied. */
    public List<ShapeModule> shapes() { return shapes; }

    /** Canyon sites whose centre lies in the area: {x, z, half length along the canyon} each. */
    public List<double[]> canyons(double minX, double minZ, double maxX, double maxZ) {
        List<double[]> found = new java.util.ArrayList<>();
        for (ShapeModule m : shapes)
            if (m instanceof Canyon c)
                for (Canyon.Site s : c.sites(minX / k, minZ / k, maxX / k, maxZ / k)) found.add(new double[]{s.x() * k, s.z() * k, 1.4 * s.radius() * k});
        return found;
    }

    /** Shield volcanoes on land whose centre lies in the area: {x, z, radius} each. */
    public List<double[]> shields(double minX, double minZ, double maxX, double maxZ) {
        List<double[]> found = new java.util.ArrayList<>();
        for (ShapeModule m : shapes)
            if (m instanceof Shield sh)
                for (Shield.Volcano v : sh.volcanoes(minX / k, minZ / k, maxX / k, maxZ / k)) found.add(new double[]{v.x() * k, v.z() * k, v.radius() * k});
        return found;
    }

    /** Intermontane basins whose centre lies in the area: {x, z, half length} each. */
    public List<double[]> basins(double minX, double minZ, double maxX, double maxZ) {
        List<double[]> found = new java.util.ArrayList<>();
        for (ShapeModule m : shapes)
            if (m instanceof Basin b)
                for (Basin.Site s : b.sites(minX / k, minZ / k, maxX / k, maxZ / k)) found.add(new double[]{s.x() * k, s.z() * k, s.a() * k});
        return found;
    }

    /** Ria sites whose mouth lies in the area: {x, z, 0} each, the mouth. */
    public List<double[]> rias(double minX, double minZ, double maxX, double maxZ) {
        List<double[]> found = new java.util.ArrayList<>();
        for (ShapeModule m : shapes)
            if (m instanceof Ria r)
                for (Ria.Site s : r.sites(minX / k, minZ / k, maxX / k, maxZ / k)) found.add(new double[]{s.x() * k, s.z() * k, 0});
        return found;
    }

    /** Fjord sites whose mouth lies in the area: {x, z, 0} each, the mouth. */
    public List<double[]> fjords(double minX, double minZ, double maxX, double maxZ) {
        List<double[]> found = new java.util.ArrayList<>();
        for (ShapeModule m : shapes)
            if (m instanceof net.pochi.pochimod.geo.shape.Fjord f)
                for (net.pochi.pochimod.geo.shape.Fjord.Site s : f.sites(minX / k, minZ / k, maxX / k, maxZ / k)) found.add(new double[]{s.x() * k, s.z() * k, 0});
        return found;
    }

    /** River deltas whose apex (the river mouth) lies in the area: {x, z, radius} each. */
    public List<double[]> deltaMouths(double minX, double minZ, double maxX, double maxZ) {
        List<double[]> found = new java.util.ArrayList<>();
        if (deltas != null)
            for (Delta.Site s : deltas.sites(minX / k, minZ / k, maxX / k, maxZ / k)) found.add(new double[]{s.x(), s.z(), s.radius()});
        return upAll(found);
    }

    /** Alluvial fans whose apex lies in the area: {x, z, radius} each. */
    public List<double[]> fanApexes(double minX, double minZ, double maxX, double maxZ) {
        List<double[]> found = new java.util.ArrayList<>();
        if (fans != null)
            for (AlluvialFan.Site s : fans.sites(minX / k, minZ / k, maxX / k, maxZ / k)) found.add(new double[]{s.x(), s.z(), s.radius()});
        return upAll(found);
    }

    /** Spits and barrier islands whose start lies in the area: {x, z, r} each, the coast they start from and half the size of the bar. */
    public List<double[]> sandBarStarts(double minX, double minZ, double maxX, double maxZ) {
        List<double[]> found = new java.util.ArrayList<>();
        if (sandBars != null)
            for (SandBar.Site s : sandBars.sites(minX / k, minZ / k, maxX / k, maxZ / k))
                found.add(new double[]{s.x(), s.z(), Math.max(s.maxX() - s.minX(), s.maxZ() - s.minZ()) / 2});
        return upAll(found);
    }

    /** Glacial sites whose peak lies in the area: {x, z, 0} each, the peak (the horn). */
    public List<double[]> glacialValleys(double minX, double minZ, double maxX, double maxZ) {
        List<double[]> found = new java.util.ArrayList<>();
        for (ShapeModule m : shapes)
            if (m instanceof net.pochi.pochimod.geo.shape.GlacialValleys g)
                for (net.pochi.pochimod.geo.shape.GlacialValleys.Site s : g.sites(minX / k, minZ / k, maxX / k, maxZ / k)) found.add(new double[]{s.x() * k, s.z() * k, 0});
        return found;
    }

    /** Points on the axes of continental rifts in the area: see riftValleysModel. */
    public List<double[]> riftValleys(double minX, double minZ, double maxX, double maxZ) {
        return upAll(riftValleysModel(minX / k, minZ / k, maxX / k, maxZ / k));
    }

    /** Young calderas of hotspots under continents in the area: see yellowstonesModel. */
    public List<double[]> yellowstones(double minX, double minZ, double maxX, double maxZ) {
        return upAll(yellowstonesModel(minX / k, minZ / k, maxX / k, maxZ / k));
    }

    /** Salt flats in the area: see saltFlatsModel. */
    public List<double[]> saltFlats(double minX, double minZ, double maxX, double maxZ) {
        return upAll(saltFlatsModel(minX / k, minZ / k, maxX / k, maxZ / k));
    }

    /** {x, z, radius} each, from the size the terrain is worked out at to the world's. */
    private List<double[]> upAll(List<double[]> in) {
        if (k == 1) return in;
        List<double[]> out = new java.util.ArrayList<>(in.size());
        for (double[] a : in) out.add(new double[]{a[0] * k, a[1] * k, a[2] * k});
        return out;
    }

    /** A volcano as it stands in the world. */
    private Stratovolcano.Cone up(Stratovolcano.Cone c) {
        if (k == 1 && kv == 1) return c;
        return new Stratovolcano.Cone(c.x() * k, c.z() * k, c.radius() * k, c.height() * kv, heightUp(c.level()), c.crater() * k,
                c.craterDepth() * kv, c.gullies(), c.gullyDepth() * kv, c.island(), c.seed(), c.px() * k, c.pz() * k,
                c.pRadius() * k, c.pHeight() * kv, c.caldera());
    }

    /** Id of the landform module whose site contains (x, z), or null. */
    public String siteAt(double x, double z) { return landforms.siteAt(x / k, z / k); }

    /**
     * The site of module id that contains (x, z), or null: as the terrain is worked out (the standard size; use
     * model() and heightUp() with it).
     */
    public Site siteOf(String id, double x, double z) { return landforms.siteOf(id, x / k, z / k); }

    /** Sites of module id whose centre lies in the area: {x, z, radius} each. */
    public List<double[]> sites(String id, double minX, double minZ, double maxX, double maxZ) {
        List<double[]> out = new java.util.ArrayList<>();
        for (Site s : landforms.sites(id, minX / k, minZ / k, maxX / k, maxZ / k)) out.add(new double[]{s.x() * k, s.z() * k, s.radius() * k});
        return out;
    }

    /** {aridity, warmth, wind x, wind z} of the climate field at (x, z), or null when there is none. */
    public double[] climateAt(double x, double z) {
        if (climate == null) return null;
        double[] w = climate.wind(x / k, z / k);
        return new double[]{climate.aridity(x / k, z / k), climate.warmth(x / k, z / k), w[0], w[1]};
    }

    /** The area draining to (x, z), in km2 as the world has it. */
    public double drainageKm2(double x, double z) {
        int cell = net.settings().cellSize();
        return net.area(net.cellX(x / k), net.cellZ(z / k)) * cell * cell / 1e6 * k * k;
    }

    /** Whether (x, z) lies on the walls or floor of a canyon (Canyon.inCanyon), for their biome. */
    public boolean canyonWall(double x, double z) {
        for (ShapeModule m : shapes) if (m instanceof Canyon c && c.inCanyon(x / k, z / k)) return true;
        return false;
    }

    /** Whether the continental rifts of this world are broken into horsts and grabens. */
    public boolean hasHorstGraben() {
        for (ShapeModule m : shapes) if (m instanceof HorstGraben) return true;
        return false;
    }

    /**
     * Points on the axes of continental rifts in the area (the middle of the rift valley): {x, z, 0} each, one
     * for every point of a 160 block grid near an axis. Reads the plate map only, about 40 000 points for a
     * square 32 000 blocks across.
     */
    private List<double[]> riftValleysModel(double minX, double minZ, double maxX, double maxZ) {
        if (!hasHorstGraben()) return List.of();
        double step = 160, sea = gs.seaLevel();
        List<double[]> found = new java.util.ArrayList<>();
        for (double z = Math.ceil(minZ / step) * step; z <= maxZ; z += step)
            for (double x = Math.ceil(minX / step) * step; x <= maxX; x += step) {
                GeoSample s = geo.sample(x, z);
                if (s.riftLand() < 0.4 || Math.abs(s.riftSide()) > step * 0.6 || s.y() < sea + 2) continue;
                found.add(new double[]{x - s.riftSide() * Math.cos(s.riftAngle()), z - s.riftSide() * Math.sin(s.riftAngle()), 0});
            }
        return found;
    }

    /** Young calderas of hotspots under continents whose plume lies in the area: {x, z, half length} each. */
    private List<double[]> yellowstonesModel(double minX, double minZ, double maxX, double maxZ) {
        List<double[]> found = new java.util.ArrayList<>();
        for (ShapeModule m : shapes)
            if (m instanceof Yellowstone y)
                for (Yellowstone.Plume p : y.plumes(minX, minZ, maxX, maxZ)) found.add(y.calderaCentre(p));
        return found;
    }

    /**
     * Salt flats whose middle lies in the area: {x, z, radius} each, the mean of the lake's cells in the area
     * and the radius of a disc of their size. The same rule as RiverField: a lake whose outlet is dry. Every
     * routing cell of the area is read, so the drainage of the whole area is built: keep the area small.
     */
    private List<double[]> saltFlatsModel(double minX, double minZ, double maxX, double maxZ) {
        if (salt == null) return List.of();
        int C = net.settings().cellSize();
        java.util.Map<Long, Boolean> dry = new java.util.HashMap<>();
        java.util.Map<Long, double[]> lakes = new java.util.HashMap<>();
        for (int gz = net.cellZ(minZ); gz <= net.cellZ(maxZ); gz++)
            for (int gx = net.cellX(minX); gx <= net.cellX(maxX); gx++) {
                if (net.isOcean(gx, gz) || Double.isNaN(net.lakeLevel(gx, gz))) continue;
                int[] o = net.lakeOutlet(gx, gz);
                long k = ((long) o[0] << 32) ^ (o[1] & 0xffffffffL);
                if (!dry.computeIfAbsent(k, key -> salt.dry((o[0] + 0.5) * C, (o[1] + 0.5) * C))) continue;
                double[] a = lakes.computeIfAbsent(k, key -> new double[3]);
                a[0] += (gx + 0.5) * C;
                a[1] += (gz + 0.5) * C;
                a[2]++;
            }
        List<double[]> found = new java.util.ArrayList<>();
        for (double[] a : lakes.values()) {
            double x = a[0] / a[2], z = a[1] / a[2];
            if (x >= minX && x < maxX && z >= minZ && z < maxZ) found.add(new double[]{x, z, C * Math.sqrt(a[2] / Math.PI)});
        }
        return found;
    }

    // ------------------------------------------------------------------ ground

    /** Whether the ground above the snow and tree lines and on cliffs is snow or rock (new worlds). */
    public boolean alpineGround() { return alpineGround; }

    /** Whether bare rock shows beds (AlpineGround.bed). */
    public boolean rockBeds() { return rockBeds; }

    /**
     * What the ground is at the surface of (x, z) (AlpineGround): SOIL unless alpine_ground is on and the column is dry
     * land without a landform. The slope is read over 4 blocks of the planned ground; the warmth is the climate field's
     * at the height of the ground, with a little noise so that the lines are not contours.
     */
    public AlpineGround.Ground ground(int x, int z) {
        if (!alpineGround) return AlpineGround.Ground.SOIL;
        GeoColumn c = column(x, z);
        TerrainColumn t = c.terrain();
        if (t.kind() != TerrainColumn.Kind.LAND || t.salt() || c.landform() != null) return AlpineGround.Ground.SOIL;
        double y = t.terrainY();
        double sx = Math.abs(column(x + 2, z).terrain().terrainY() - column(x - 2, z).terrain().terrainY());
        double sz = Math.abs(column(x, z + 2).terrain().terrainY() - column(x, z - 2).terrain().terrainY());
        double slope = Math.max(sx, sz) / 4;
        return AlpineGround.of(warmthAt(x, z, y), slope);
    }

    /** The climate field's warmth at height y over (x, z), with the fringe noise of the snow and tree lines. */
    public double warmthAt(int x, int z, double y) {
        double mx = x / k, mz = z / k;
        double fringe = FRINGE * Noise.fbm(seed ^ FRINGE_SALT, mx / 40.0, mz / 40.0, 3);
        return ClimateField.seaWarmth(seed, mx, mz) - Math.max(0, heightDown(y) - sea) / 300 + fringe;
    }

    private static final double FRINGE = 0.07;
    private static final long FRINGE_SALT = 0x414C50L;

    // ------------------------------------------------------------------ columns

    /** Column at block (x, z). Values are for the block centre. */
    public GeoColumn column(int x, int z) {
        ColumnCache c = columns.get();
        GeoColumn col = c.get(x, z);
        if (col == null) {
            col = k == 1 && kv == 1 ? compute(x, z) : up(computeAt((x + 0.5) / k, (z + 0.5) / k));
            c.put(x, z, col);
        }
        return col;
    }

    /**
     * A column of the terrain as worked out, as it stands in a scaled world: heights above the sea kv times as
     * high, widths and distances k times as wide, slopes kv / k times as steep. (No spires are taken down: they are k blocks wide here.)
     */
    private GeoColumn up(GeoColumn c) {
        TerrainColumn t = c.terrain();
        TerrainColumn ut = new TerrainColumn(heightUp(t.baseY()), heightUp(t.terrainY()), heightUp(t.waterY()), t.kind(),
                t.width() * k, t.gradient() * kv / k, t.bank() * k, t.salt());
        GeoSample s = c.sample();
        GeoSample us = new GeoSample(heightUp(s.y()), s.elevation(), s.crust(), s.plateId(), s.continental(), s.edgeDist() * k,
                s.uplift(), s.rift(), s.ridge(), s.arc(), s.vx(), s.vz(), s.trench(), s.fault(), s.faultSide() * k, s.faultAngle(),
                s.age(), s.hills(), s.lowland(), s.riftLand(), s.riftSide() * k, s.riftAngle(), s.riftSide2() * k, s.riftAngle2(), s.riftMix(),
                s.beltSide() * k, s.beltAngle(), s.beltSide2() * k, s.beltAngle2(), s.beltMix());
        LandformColumn f = c.landform();
        LandformColumn uf = f == null ? null : new LandformColumn(heightUp(f.envelope()), heightUp(f.exact()), f.module(), heightUp(f.water()));
        return new GeoColumn(ut, us, uf, c.continents(), c.erosion(), c.ridges());
    }

    /** Wulingyuan rock this much higher than all four columns beside it is a spire. */
    private static final double SPIRE = 13;

    private GeoColumn compute(int x, int z) {
        if (!noSpires) return computeRaw(x, z);
        GeoColumn c = raw(x, z);
        LandformColumn f = c.landform();
        if (f == null || !WULINGYUAN.equals(f.module()) || f.exact() - c.terrain().terrainY() < SPIRE) return c;
        // The module keeps a column only inside a 3x3 piece of rock, but works the pieces out from this
        // column's own ground, which differs a little from the ground beside it; at the edge of a gap that
        // can leave a column standing alone (L-05). The columns beside it are looked at as they really are.
        double beside = Math.max(Math.max(raw(x - 1, z).surfaceY(), raw(x + 1, z).surfaceY()),
                Math.max(raw(x, z - 1).surfaceY(), raw(x, z + 1).surfaceY()));
        if (f.exact() - beside < SPIRE) return c;
        double exact = Math.max(c.terrain().terrainY(), beside);
        return new GeoColumn(c.terrain(), c.sample(), new LandformColumn(f.envelope(), exact, f.module(), f.water()),
                c.continents(), c.erosion(), c.ridges());
    }

    /** Dry ground with the dolines dug in after the rivers (so they stay dry), fading out beside water. */
    private TerrainColumn dolines(TerrainColumn t, double x, double z) {
        double away = Noise.smoothstep(DOLINE_CLEAR, DOLINE_CLEAR + 10, t.bank());
        if (away <= 0) return t;
        double y = dolines.lower(t.terrainY(), x, z);
        if (y >= t.terrainY()) return t;
        for (ShapeModule m : shapes) if (m instanceof Shield sh && sh.covers(x, z)) return t;   // basalt: no dolines
        y = t.terrainY() - (t.terrainY() - y) * away;
        return new TerrainColumn(t.baseY(), y, t.waterY(), t.kind(), t.width(), t.gradient(), t.bank(), t.salt());
    }

    private static final double DOLINE_CLEAR = 4;

    /**
     * Sea cliffs and stacks (docs/landforms/sea_cliff.md): dry ground near the sea raised to the plateau, so that
     * the shore is a cliff; a stack standing in the shallow sea is dry ground.
     */
    private TerrainColumn seaCliffs(TerrainColumn t, double x, double z) {
        if (t.salt()) return t;
        if (t.kind() == TerrainColumn.Kind.OCEAN) {
            double top = seaCliffs.stack(x, z);
            if (Double.isNaN(top) || top <= gs.seaLevel() + 1) return t;
            return new TerrainColumn(t.baseY(), top, Double.NaN, TerrainColumn.Kind.LAND, 0, 0, TerrainColumn.MAX_BANK);
        }
        if (t.kind() != TerrainColumn.Kind.LAND || seaCliffs.province(x, z) <= 0) return t;
        double d = seaDistanceFar(x, z);
        if (d >= SeaCliff.REACH) return t;
        double y = seaCliffs.raise(t.terrainY(), x, z, d, t.bank());
        return y <= t.terrainY() ? t : new TerrainColumn(t.baseY(), y, t.waterY(), t.kind(), t.width(), t.gradient(), t.bank(), t.salt());
    }

    /**
     * River deltas (docs/landforms/sediment.md): sea in front of a large river's mouth made low land, crossed by
     * branches of water at the sea level.
     */
    private TerrainColumn deltas(TerrainColumn t, double x, double z) {
        if (t.kind() != TerrainColumn.Kind.OCEAN) return t;
        double[] d = deltas.at(x, z, t.terrainY());
        if (d == null) return t;
        double sea = gs.seaLevel();
        if (!Double.isNaN(d[1])) return new TerrainColumn(t.baseY(), Math.min(d[0], sea - 1), sea, TerrainColumn.Kind.RIVER, d[2], 0, 0);
        if (d[0] <= sea) return d[0] == t.terrainY() ? t : new TerrainColumn(t.baseY(), d[0], sea, TerrainColumn.Kind.OCEAN, 0, 0, 0);
        return new TerrainColumn(t.baseY(), d[0], Double.NaN, TerrainColumn.Kind.LAND, 0, 0, DELTA_BANK);
    }

    /**
     * Alluvial fans (docs/landforms/sediment.md): dry ground at the mouth of a steep valley raised to the cone, less
     * beside rivers and lakes so that they keep their channels.
     */
    private TerrainColumn fans(TerrainColumn t, double x, double z) {
        double y = fans.raise(x, z, t.terrainY());
        if (y <= t.terrainY()) return t;
        y = t.terrainY() + (y - t.terrainY()) * Noise.smoothstep(3, 14, t.bank());
        return new TerrainColumn(t.baseY(), y, t.waterY(), t.kind(), t.width(), t.gradient(), t.bank(), t.salt());
    }

    /** Spits and barrier islands (docs/landforms/sediment.md): sea on a bar made low sandy land. */
    private TerrainColumn sandBars(TerrainColumn t, double x, double z) {
        double g = sandBars.at(x, z, t.terrainY());
        if (Double.isNaN(g)) return t;
        if (g <= gs.seaLevel()) return new TerrainColumn(t.baseY(), g, gs.seaLevel(), TerrainColumn.Kind.OCEAN, 0, 0, 0);
        return new TerrainColumn(t.baseY(), g, Double.NaN, TerrainColumn.Kind.LAND, 0, 0, TerrainColumn.MAX_BANK);
    }

    /** The spits and barrier islands, or null when they are off (for the tools and /geo). */
    public SandBar sandBarSites() { return sandBars; }

    /** The alluvial fans, or null when they are off (for the tools and /geo). */
    public AlluvialFan fanSites() { return fans; }

    /** Delta land counts as this near water (no dolines nor cliffs on it; wet ground there turns to marsh). */
    private static final double DELTA_BANK = 6;

    /** The deltas, or null when they are off (for the tools and /geo). */
    public Delta deltaSites() { return deltas; }

    /**
     * Distance to the nearest ocean routing cell, up to a little past SeaCliff.REACH: worked out once for each
     * routing cell and interpolated between their centres, so that it changes smoothly.
     */
    private double seaDistanceFar(double x, double z) {
        int C = net.settings().cellSize();
        double gx = x / C - 0.5, gz = z / C - 0.5;
        int ix = (int) Math.floor(gx), iz = (int) Math.floor(gz);
        double fx = gx - ix, fz = gz - iz;
        double a = cellSea(ix, iz), b = cellSea(ix + 1, iz), c = cellSea(ix, iz + 1), e = cellSea(ix + 1, iz + 1);
        return (a * (1 - fx) + b * fx) * (1 - fz) + (c * (1 - fx) + e * fx) * fz;
    }

    private double cellSea(int gx, int gz) {
        long key = ((long) gx << 32) ^ (gz & 0xffffffffL);
        Float v = seaFar.get(key);
        if (v != null) return v;
        int C = net.settings().cellSize(), r = (int) Math.ceil(SeaCliff.REACH / C) + 1;
        double best = (r + 1) * C;
        for (int dz = -r; dz <= r; dz++)
            for (int dx = -r; dx <= r; dx++) {
                if (dx * dx + dz * dz > r * r || !net.isOcean(gx + dx, gz + dz)) continue;
                best = Math.min(best, Math.hypot(dx, dz) * C);
            }
        if (seaFar.size() > 1 << 18) seaFar.clear();
        seaFar.put(key, (float) best);
        return best;
    }

    /** The column as the landform module makes it, before spires are taken down (cached on its own). */
    private GeoColumn raw(int x, int z) {
        ColumnCache c = rawColumns.get();
        GeoColumn col = c.get(x, z);
        if (col == null) {
            col = computeRaw(x, z);
            c.put(x, z, col);
        }
        return col;
    }

    private GeoColumn computeRaw(int x, int z) { return computeAt(x + 0.5, z + 0.5); }

    /** The column at (cx, cz) of the terrain as worked out. */
    private GeoColumn computeAt(double cx, double cz) {
        GeoSample s = geo.sample(cx, cz);
        TerrainColumn t = region((int) Math.floor(cx), (int) Math.floor(cz)).column(cx, cz, s.y());
        if (fans != null && t.kind() == TerrainColumn.Kind.LAND && !t.salt()) t = fans(t, cx, cz);
        if (dolines != null && t.kind() == TerrainColumn.Kind.LAND && !t.salt()) t = dolines(t, cx, cz);
        if (seaCliffs != null) t = seaCliffs(t, cx, cz);
        if (deltas != null) t = deltas(t, cx, cz);
        if (sandBars != null && t.kind() == TerrainColumn.Kind.OCEAN) t = sandBars(t, cx, cz);
        double c = continents(t, s, cx, cz);
        return new GeoColumn(t, s, landforms.column(cx, cz, t), c, erosion(t, s, cx, cz, c), ridges(t, s, cx, cz));
    }

    private RiverField region(int x, int z) {
        int rx = Math.floorDiv(x, REGION), rz = Math.floorDiv(z, REGION);
        long key = ((long) rx << 32) ^ (rz & 0xFFFFFFFFL);
        RiverField f = regions.get(key);
        if (f != null) return f;
        f = regions.computeIfAbsent(key, k -> {
            regionOrder.add(k);
            return new RiverField(net, (double) rx * REGION, (double) rz * REGION,
                    (double) rx * REGION + REGION, (double) rz * REGION + REGION, salt);
        });
        while (regions.size() > MAX_REGIONS) {
            Long old = regionOrder.poll();
            if (old == null) break;
            regions.remove(old);
        }
        return f;
    }

    // ------------------------------------------------------------------ biome parameters

    /** Ocean depth -> deep/ocean continentalness; land -> coast..far inland by crust. */
    private double continents(TerrainColumn t, GeoSample s, double cx, double cz) {
        // vanilla's mushroom fields want continentalness below -1.05, which the sea floor never reaches: some
        // hotspot islands, far out at sea, are mushroom islands instead (vanilla_biome_shares)
        if (shares != null && !s.continental() && mushroomIsland(t, cx, cz)) return MUSHROOM_C;
        if (t.kind() == TerrainColumn.Kind.OCEAN) {
            double depth = clamp((gs.seaLevel() - t.terrainY()) / gs.oceanDepth(), 0, 1);
            return -0.2 - 0.85 * Math.sqrt(depth);                 // -0.2 (shallow) .. -1.05 (deep)
        }
        double inland = -0.16 + 1.16 * Noise.smoothstep(0, 0.6, s.crust());   // -0.16 (beach band) .. 1.0
        // only low ground is coast (below -0.11): no beaches up a steep shore, crossing about 10 blocks up
        double high = -0.16 + 0.1 * Noise.smoothstep(6, 14, t.terrainY() - gs.seaLevel());
        double c = Math.max(inland, high);
        // and only near the sea: low ground behind a coastal ridge is no beach (new worlds)
        if (beachNearSea && c < -0.11) c = Math.max(c, -0.16 + 0.1 * Noise.smoothstep(SHORE_NEAR, SHORE_FAR, seaDistance(cx, cz)));
        // the land of a delta is a plain or a marsh, not a beach (only its edge along the sea is)
        if (deltas != null && c < -0.10 && deltas.onLand(cx, cz)) c = -0.10;
        // inland: vanilla's spread, by the crust (the coast stays as the shore makes it)
        if (shares != null && c >= COAST_END)
            c = shares.continents(s.crust(), VanillaShares.mountain(s.uplift(), s.y(), gs.seaLevel(), gs.landRelief()));
        return c;
    }

    /** Continentalness of a mushroom island: inside vanilla's mushroom fields (-1.2 .. -1.05). */
    private static final double MUSHROOM_C = -1.12;
    /** Water round a mushroom island shallower than this (blocks) is still the mushroom fields, as in vanilla. */
    private static final double MUSHROOM_SHALLOW = 16;

    /**
     * Whether (x, z) is on a mushroom island or in the shallow water round it: the second island of each hotspot
     * chain, if it stands above the sea (a little older and lower than the young one at the plume). They cover about
     * vanilla's share, half a percent of the sea (docs/landforms/biome_shares.md).
     */
    private boolean mushroomIsland(TerrainColumn t, double x, double z) {
        if (t.kind() == TerrainColumn.Kind.OCEAN && gs.seaLevel() - t.terrainY() > MUSHROOM_SHALLOW) return false;
        for (ShapeModule m : shapes) {
            if (!(m instanceof Hotspot h)) continue;
            Hotspot.Island best = null;
            double bestT = 1;                                  // the island whose foot this lies deepest in
            for (Hotspot.Island i : h.islandsNear(x, z)) {
                double d = Math.hypot(x - i.x(), z - i.z()) / i.radius();
                if (d < bestT) { bestT = d; best = i; }
            }
            if (best != null) return best.age() == 1 && best.shoreT() > 0;
        }
        return false;
    }

    /** Low land this near the sea (blocks) is coast; from SHORE_FAR on it is inland. */
    private static final double SHORE_NEAR = 64, SHORE_FAR = 128;

    /** Distance to the centre of the nearest ocean routing cell, up to a little past SHORE_FAR. */
    private double seaDistance(double x, double z) {
        int C = net.settings().cellSize();
        int gx = net.cellX(x), gz = net.cellZ(z), r = (int) Math.ceil(SHORE_FAR / C) + 1;
        double best = SHORE_FAR + C;
        for (int dz = -r; dz <= r; dz++)
            for (int dx = -r; dx <= r; dx++) {
                if (!net.isOcean(gx + dx, gz + dz)) continue;
                double d = Math.hypot((gx + dx + 0.5) * C - x, (gz + dz + 0.5) * C - z);
                if (d < best) best = d;
            }
        return best;
    }

    /** Below this continentalness the land is coast (vanilla's coast band ends here). */
    private static final double COAST_END = -0.11;

    /** Mountains (tectonic uplift or high ground) -> low erosion; plains -> high erosion. */
    private double erosion(TerrainColumn t, GeoSample s, double x, double z, double continents) {
        double e;
        if (shares != null) {
            if (t.kind() == TerrainColumn.Kind.LAND && continents < COAST_END) return VanillaShares.coastErosion(shoreRise(x, z));
            // the ground before rivers, as for the crust and the climate: so the erosion stays apart from them
            e = shares.erosion(VanillaShares.mountain(s.uplift(), s.y(), gs.seaLevel(), gs.landRelief()), x, z);
        } else {
            double h = clamp((t.terrainY() - gs.seaLevel()) / gs.landRelief(), 0, 1);
            e = clamp(0.55 - 1.5 * Math.max(s.uplift(), h * 1.6), -1, 0.9);
        }
        // the land above never reaches vanilla's flattest band (erosion > 0.55), the only one with swamps and
        // mangroves: low, wet ground by rivers and lakes is put into it, in patches (new worlds, docs/landforms/climate.md)
        if (wetlands && wetland(t, x, z)) e = Math.max(e, WET_EROSION);
        // the plain of a tower karst is a wetland too (Guilin, Ninh Binh); the towers keep their own biome
        if (karstWet && t.kind() == TerrainColumn.Kind.LAND && TOWER_KARST.equals(landforms.siteAt(x, z))) e = Math.max(e, WET_EROSION);
        return e;
    }

    private static final double WET_EROSION = 0.7;

    /** How high the ground rises within SHORE_RISE_REACH behind a coast column (blocks above the sea, before rivers). */
    private double shoreRise(double x, double z) {
        double d = SHORE_RISE_REACH, top = Math.max(Math.max(geo.sample(x + d, z).y(), geo.sample(x - d, z).y()),
                Math.max(geo.sample(x, z + d).y(), geo.sample(x, z - d).y()));
        return Math.max(0, top - gs.seaLevel());
    }

    private static final double SHORE_RISE_REACH = 24;

    /** shoreRise at block (x, z) of the world (for /geo and the tools). */
    public double shoreRiseAt(int x, int z) { return shoreRise((x + 0.5) / k, (z + 0.5) / k); }
    private static final long WET_SALT = 0x57455453L;

    /** Low, wet ground, in patches; more of it near rivers and lakes. */
    private boolean wetland(TerrainColumn t, double x, double z) {
        if (t.kind() != TerrainColumn.Kind.LAND) return false;
        double above = t.terrainY() - gs.seaLevel();
        if (above > WET_ABOVE) return false;
        double low = 1 - Noise.smoothstep(WET_ABOVE * 0.4, WET_ABOVE, above);
        double near = 1 - Noise.smoothstep(WET_NEAR * 0.5, WET_NEAR, t.bank());
        double moist = climate == null ? 0.6 : 1 - Noise.smoothstep(0.35, 0.65, climate.aridity(x, z));
        double patch = Noise.fbm(seed ^ WET_SALT, x / 600.0, z / 600.0, 3);
        return low * moist * (0.45 + 0.55 * near) > 0.3 && patch > (shares != null ? WET_PATCH_SHARES : WET_PATCH) - 0.25 * near;
    }

    private static final double WET_ABOVE = 18, WET_NEAR = 64, WET_PATCH = -0.1;
    /** With vanilla_biome_shares: fewer patches, so that wetlands are vanilla's share of E6 (3.5 % of the land inland). */
    private static final double WET_PATCH_SHARES = 0.05;

    /** |weirdness| grows with height (peaks near 2/3); 0 in river channels -> river biomes. */
    private double ridges(TerrainColumn t, GeoSample s, double x, double z) {
        if (t.kind() == TerrainColumn.Kind.RIVER) return 0;
        double h = clamp((t.terrainY() - gs.seaLevel()) / gs.landRelief(), 0, 1);
        double mag = 0.12 + 0.55 * clamp(h * 1.6 + s.uplift() * 0.3, 0, 1);
        double sign = Noise.fbm(sVariant, x / 1500.0, z / 1500.0, 2) >= 0 ? 1 : -1;
        if (shares != null) return shares.ridges(sign, x, z);
        return sign * mag;
    }

    private static double clamp(double v, double lo, double hi) { return Math.max(lo, Math.min(hi, v)); }

    // ------------------------------------------------------------------ cache

    /**
     * The biome temperature and humidity of the last columns (vanilla_biome_shares): the biomes are sampled at every
     * height of a column with the same value, and working it out takes a few microseconds.
     */
    private static final class ClimateCache {
        private static final int SIZE = 1 << 10;
        private final int[] xs = new int[SIZE], zs = new int[SIZE];
        private final double[] in = new double[SIZE], out = new double[SIZE];
        private final boolean[] used = new boolean[SIZE];

        static int slot(int x, int z, int field) {
            int h = x * 0x9E3779B1 ^ z * 0x85EBCA77;
            return (((h ^ (h >>> 15)) & (SIZE / 2 - 1)) << 1) | field;
        }

        boolean hit(int i, int x, int z, double vanilla) {
            return used[i] && xs[i] == x && zs[i] == z && in[i] == vanilla;
        }

        void put(int i, int x, int z, double vanilla, double value) {
            used[i] = true; xs[i] = x; zs[i] = z; in[i] = vanilla; out[i] = value;
        }
    }

    /** Direct-mapped per-thread cache: cheap, no allocation on hits, old entries simply overwritten. */
    private static final class ColumnCache {
        private static final int SIZE = 1 << 13;
        private final long[] keys = new long[SIZE];
        private final GeoColumn[] values = new GeoColumn[SIZE];

        private static long key(int x, int z) { return ((long) x << 32) ^ (z & 0xFFFFFFFFL); }

        private static int slot(int x, int z) {
            int h = x * 0x9E3779B1 ^ z * 0x85EBCA77;
            return (h ^ (h >>> 15)) & (SIZE - 1);
        }

        GeoColumn get(int x, int z) {
            int i = slot(x, z);
            GeoColumn v = values[i];
            return v != null && keys[i] == key(x, z) ? v : null;
        }

        void put(int x, int z, GeoColumn v) {
            int i = slot(x, z);
            keys[i] = key(x, z);
            values[i] = v;
        }
    }
}
