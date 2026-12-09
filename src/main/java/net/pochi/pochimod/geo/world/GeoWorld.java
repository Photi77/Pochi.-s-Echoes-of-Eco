package net.pochi.pochimod.geo.world;

import net.pochi.pochimod.geo.GeoMap;
import net.pochi.pochimod.geo.GeoSample;
import net.pochi.pochimod.geo.GeoSettings;
import net.pochi.pochimod.geo.HeightSource;
import net.pochi.pochimod.geo.Noise;
import net.pochi.pochimod.geo.cave.CrystalCave;
import net.pochi.pochimod.geo.climate.ClimateBiomes;
import net.pochi.pochimod.geo.climate.ClimateField;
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

    private record Key(long seed, GeoConfig config) {}

    public static GeoWorld of(long seed, GeoConfig config) {
        return WORLDS.computeIfAbsent(new Key(seed, config),
                k -> new GeoWorld(seed, config, Landforms.shapes(config, config.geo().withSeed(seed)), Landforms.modules(config)));
    }

    /** Call when the server stops, so a new world with another seed does not keep old caches. */
    public static void clearAll() { WORLDS.clear(); }

    private final long seed;
    private final GeoSettings gs;
    private final HeightSource geo;
    private final RiverNetwork net;
    private final LandformLayer landforms;
    private final List<ShapeModule> shapes;
    private final long sVariant;
    private final ClimateField climate;               // null unless salt flats are on
    private final RiverField.SaltRule salt;
    private final CrystalCave caves;                  // null unless crystal caves are on
    private final boolean noZhangjia;
    private final boolean reefSea;
    private final boolean pitLava;
    private final boolean climateBiomes;
    private final ClimateBiomes biomes;              // null unless climateBiomes
    private final boolean noSiteStructures;
    private final boolean biomesFirst;
    private final boolean noSeaBarrier;
    private final boolean beachNearSea;
    private final boolean barePitRim;
    private final boolean noSpires;
    private final boolean wetlands;
    private final boolean karstWet;
    private final boolean karstPaddies;
    private final boolean swampPonds;
    private final Doline dolines;       // null unless dolines are on
    private final ConcurrentHashMap<Long, RiverField> regions = new ConcurrentHashMap<>();
    private final ConcurrentLinkedQueue<Long> regionOrder = new ConcurrentLinkedQueue<>();
    private final ThreadLocal<ColumnCache> columns = ThreadLocal.withInitial(ColumnCache::new);
    private final ThreadLocal<ColumnCache> rawColumns = ThreadLocal.withInitial(ColumnCache::new);

    public GeoWorld(long seed, GeoConfig config, List<ShapeModule> shapes, List<LandformModule> modules) {
        this.seed = seed;
        this.gs = config.geo().withSeed(seed);
        GeoMap map = new GeoMap(gs);
        this.shapes = List.copyOf(shapes);
        this.geo = ShapedTerrain.of(map, shapes);
        this.net = new RiverNetwork(geo, config.river());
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
        this.noZhangjia = config.landforms().getOrDefault(GeoConfig.NO_ZHANGJIA, Frequency.NONE) != Frequency.NONE;
        this.reefSea = config.landforms().getOrDefault(GeoConfig.REEF_SEA, Frequency.NONE) != Frequency.NONE;
        this.pitLava = config.landforms().getOrDefault(GeoConfig.PIT_LAVA, Frequency.NONE) != Frequency.NONE;
        this.climateBiomes = config.landforms().getOrDefault(GeoConfig.CLIMATE_BIOMES, Frequency.NONE) != Frequency.NONE;
        // the quantiles of this world's own climate (new worlds), or those of seed 777
        this.biomes = !climateBiomes ? null
                : config.landforms().getOrDefault(GeoConfig.CLIMATE_OWN_QUANTILES, Frequency.NONE) != Frequency.NONE
                ? ClimateBiomes.of(climate, map, gs.seaLevel()) : ClimateBiomes.SEED_777;
        this.noSiteStructures = config.landforms().getOrDefault(GeoConfig.NO_SITE_STRUCTURES, Frequency.NONE) != Frequency.NONE;
        this.biomesFirst = config.landforms().getOrDefault(GeoConfig.BIOMES_FIRST, Frequency.NONE) != Frequency.NONE;
        this.noSeaBarrier = config.landforms().getOrDefault(GeoConfig.NO_SEA_BARRIER, Frequency.NONE) != Frequency.NONE;
        this.beachNearSea = config.landforms().getOrDefault(GeoConfig.BEACH_NEAR_SEA, Frequency.NONE) != Frequency.NONE;
        this.barePitRim = config.landforms().getOrDefault(GeoConfig.BARE_PIT_RIM, Frequency.NONE) != Frequency.NONE;
        this.noSpires = config.landforms().getOrDefault(GeoConfig.NO_SPIRES, Frequency.NONE) != Frequency.NONE;
        this.wetlands = config.landforms().getOrDefault(GeoConfig.WETLANDS, Frequency.NONE) != Frequency.NONE;
        this.karstWet = config.landforms().getOrDefault(TowerKarst.WET, Frequency.NONE) != Frequency.NONE;
        this.karstPaddies = karstWet && config.landforms().getOrDefault(TowerKarst.PADDIES, Frequency.NONE) != Frequency.NONE;
        this.swampPonds = config.landforms().getOrDefault(GeoConfig.SWAMP_PONDS, Frequency.NONE) != Frequency.NONE;
        this.dolines = config.landforms().getOrDefault(Doline.ID, Frequency.NONE) == Frequency.NONE ? null
                : new Doline(map, config.doline());
        this.caves = config.landforms().getOrDefault(CRYSTAL_CAVE, Frequency.NONE) == Frequency.NONE ? null
                : new CrystalCave(config.crystalCave().chance());
    }

    public static final String CRYSTAL_CAVE = "crystal_cave";

    /** Whether jungles stay jungles here instead of becoming the old zhangjia_biome (new worlds). */
    public boolean noZhangjia() { return noZhangjia; }

    /** The crystal cave under the volcano whose foot contains (x, z), or null (also when caves are off). */
    public CrystalCave.Cave crystalCave(double x, double z) {
        return caves == null ? null : caves.cave(volcano(x, z));
    }

    /** Landforms and other parts that need the climate field. */
    private static final List<String> CLIMATE_USERS = List.of("salt_flat", "rainbow_forest", "mesa", "inselberg",
            GeoConfig.CLIMATE_BIOMES, TowerKarst.WET);

    public static final String SALT_FLAT = "salt_flat";
    private static final String WULINGYUAN = "wulingyuan";
    private static final String TOWER_KARST = "tower_karst";

    /** The climate field, or null when nothing in this world uses it. */
    public ClimateField climate() { return climate; }

    public long seed() { return seed; }
    public GeoSettings settings() { return gs; }
    public RiverNetwork network() { return net; }
    public LandformLayer landforms() { return landforms; }

    /**
     * What the coral reefs of hotspot islands make of (x, z) (Hotspot.REEF, LAGOON, MOTU or NONE), given the
     * height of the ground before rivers there. NONE when there are no reefs in this world.
     */
    public int reef(double x, double z, double ground) {
        for (ShapeModule m : shapes)
            if (m instanceof Hotspot h && h.reefs()) {
                int k = h.atollKind(x, z, ground);
                if (k != Hotspot.NONE) return k;
            }
        return Hotspot.NONE;
    }

    /** The hot spring or geyser of a continental hotspot whose rings reach (x, z), or null. */
    public Yellowstone.Spring spring(double x, double z) {
        for (ShapeModule m : shapes)
            if (m instanceof Yellowstone y) {
                Yellowstone.Spring s = y.springAt(x, z);
                if (s != null) return s;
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
        return climateBiomes ? biomes.temperature(climate, x, z, vanilla) : vanilla;
    }

    /** Multi-noise vegetation (humidity): the vanilla noise, or the climate field mixed in (ClimateBiomes). */
    public double biomeVegetation(int x, int z, double vanilla) {
        return climateBiomes ? biomes.vegetation(climate, x, z, vanilla) : vanilla;
    }

    /** See Hotspot.inPit: whether (x, z) lies in the pit crater of a young hotspot island. */
    public boolean inPit(double x, double z, double margin) {
        for (ShapeModule m : shapes)
            if (m instanceof Hotspot h && h.inPit(x, z, margin)) return true;
        return false;
    }

    /** See Hotspot.reefDistance: how far (x, z) lies outside the nearest reef, or POSITIVE_INFINITY beyond upTo. */
    public double reefDistance(double x, double z, double upTo) {
        double best = Double.POSITIVE_INFINITY;
        for (ShapeModule m : shapes)
            if (m instanceof Hotspot h && h.reefs()) best = Math.min(best, h.reefDistance(x, z, upTo));
        return best;
    }

    /** The volcano whose foot contains (x, z), or null (also when volcanoes are off). */
    public Stratovolcano.Cone volcano(double x, double z) {
        for (ShapeModule m : shapes)
            if (m instanceof Stratovolcano v) {
                Stratovolcano.Cone c = v.coneAt(x, z);
                if (c != null) return c;
            }
        return null;
    }

    /** Standing volcanoes (calderas included) whose centre lies in the area. */
    public List<Stratovolcano.Cone> volcanoes(double minX, double minZ, double maxX, double maxZ) {
        List<Stratovolcano.Cone> found = new java.util.ArrayList<>();
        for (ShapeModule m : shapes) if (m instanceof Stratovolcano v) found.addAll(v.cones(minX, minZ, maxX, maxZ));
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
        for (ShapeModule m : shapes) if (m instanceof Hotspot h) found.addAll(h.islands(minX, minZ, maxX, maxZ));
        return found;
    }

    /** The shapes before rivers (stage A), in the order they are applied. */
    public List<ShapeModule> shapes() { return shapes; }

    /** Canyon sites whose centre lies in the area: {x, z, half length along the canyon} each. */
    public List<double[]> canyons(double minX, double minZ, double maxX, double maxZ) {
        List<double[]> found = new java.util.ArrayList<>();
        for (ShapeModule m : shapes)
            if (m instanceof Canyon c)
                for (Canyon.Site s : c.sites(minX, minZ, maxX, maxZ)) found.add(new double[]{s.x(), s.z(), 1.4 * s.radius()});
        return found;
    }

    /** Shield volcanoes on land whose centre lies in the area: {x, z, radius} each. */
    public List<double[]> shields(double minX, double minZ, double maxX, double maxZ) {
        List<double[]> found = new java.util.ArrayList<>();
        for (ShapeModule m : shapes)
            if (m instanceof Shield sh)
                for (Shield.Volcano v : sh.volcanoes(minX, minZ, maxX, maxZ)) found.add(new double[]{v.x(), v.z(), v.radius()});
        return found;
    }

    /** Ria sites whose mouth lies in the area: {x, z, 0} each, the mouth. */
    public List<double[]> rias(double minX, double minZ, double maxX, double maxZ) {
        List<double[]> found = new java.util.ArrayList<>();
        for (ShapeModule m : shapes)
            if (m instanceof Ria r)
                for (Ria.Site s : r.sites(minX, minZ, maxX, maxZ)) found.add(new double[]{s.x(), s.z(), 0});
        return found;
    }

    /** Whether (x, z) lies on the walls or floor of a canyon (Canyon.inCanyon), for their biome. */
    public boolean canyonWall(double x, double z) {
        for (ShapeModule m : shapes) if (m instanceof Canyon c && c.inCanyon(x, z)) return true;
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
    public List<double[]> riftValleys(double minX, double minZ, double maxX, double maxZ) {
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
    public List<double[]> yellowstones(double minX, double minZ, double maxX, double maxZ) {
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
    public List<double[]> saltFlats(double minX, double minZ, double maxX, double maxZ) {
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

    // ------------------------------------------------------------------ columns

    /** Column at block (x, z). Values are for the block centre. */
    public GeoColumn column(int x, int z) {
        ColumnCache c = columns.get();
        GeoColumn col = c.get(x, z);
        if (col == null) {
            col = compute(x, z);
            c.put(x, z, col);
        }
        return col;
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

    private GeoColumn computeRaw(int x, int z) {
        double cx = x + 0.5, cz = z + 0.5;
        GeoSample s = geo.sample(cx, cz);
        TerrainColumn t = region(x, z).column(cx, cz, s.y());
        if (dolines != null && t.kind() == TerrainColumn.Kind.LAND && !t.salt()) t = dolines(t, cx, cz);
        return new GeoColumn(t, s, landforms.column(cx, cz, t), continents(t, s, cx, cz), erosion(t, s, cx, cz), ridges(t, s, cx, cz));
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
        return c;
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

    /** Mountains (tectonic uplift or high ground) -> low erosion; plains -> high erosion. */
    private double erosion(TerrainColumn t, GeoSample s, double x, double z) {
        double h = clamp((t.terrainY() - gs.seaLevel()) / gs.landRelief(), 0, 1);
        double e = clamp(0.55 - 1.5 * Math.max(s.uplift(), h * 1.6), -1, 0.9);
        // the land above never reaches vanilla's flattest band (erosion > 0.55), the only one with swamps and
        // mangroves: low, wet ground by rivers and lakes is put into it, in patches (new worlds, docs/landforms/climate.md)
        if (wetlands && wetland(t, x, z)) e = Math.max(e, WET_EROSION);
        // the plain of a tower karst is a wetland too (Guilin, Ninh Binh); the towers keep their own biome
        if (karstWet && t.kind() == TerrainColumn.Kind.LAND && TOWER_KARST.equals(landforms.siteAt(x, z))) e = Math.max(e, WET_EROSION);
        return e;
    }

    private static final double WET_EROSION = 0.7;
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
        return low * moist * (0.45 + 0.55 * near) > 0.3 && patch > WET_PATCH - 0.25 * near;
    }

    private static final double WET_ABOVE = 18, WET_NEAR = 64, WET_PATCH = -0.1;

    /** |weirdness| grows with height (peaks near 2/3); 0 in river channels -> river biomes. */
    private double ridges(TerrainColumn t, GeoSample s, double x, double z) {
        if (t.kind() == TerrainColumn.Kind.RIVER) return 0;
        double h = clamp((t.terrainY() - gs.seaLevel()) / gs.landRelief(), 0, 1);
        double mag = 0.12 + 0.55 * clamp(h * 1.6 + s.uplift() * 0.3, 0, 1);
        double sign = Noise.fbm(sVariant, x / 1500.0, z / 1500.0, 2) >= 0 ? 1 : -1;
        return sign * mag;
    }

    private static double clamp(double v, double lo, double hi) { return Math.max(lo, Math.min(hi, v)); }

    // ------------------------------------------------------------------ cache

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
