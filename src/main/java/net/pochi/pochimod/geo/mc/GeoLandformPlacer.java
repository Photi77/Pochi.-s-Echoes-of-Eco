package net.pochi.pochimod.geo.mc;
import net.minecraft.world.item.DyeColor;

import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeResolver;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.Heightmap;
import net.pochi.pochimod.block.ModBlocks;
import net.pochi.pochimod.geo.Noise;
import net.pochi.pochimod.geo.climate.SaltPattern;
import net.pochi.pochimod.geo.landform.Mesa;
import net.pochi.pochimod.geo.landform.RainbowForest;
import net.pochi.pochimod.geo.landform.Site;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.pochi.pochimod.geo.landform.LandformColumn;
import net.pochi.pochimod.geo.river.TerrainColumn;
import net.pochi.pochimod.geo.shape.Stratovolcano;
import net.pochi.pochimod.geo.world.GeoColumn;
import net.pochi.pochimod.geo.world.GeoWorld;

/**
 * Turns the smooth envelope of a landform into its exact shape, and gives its rock its colours.
 *
 *   trim  - right after the noise step, before water and surface rules: every block above the exact
 *           height becomes air. The noise step interpolates the envelope between columns 4 blocks apart,
 *           so columns next to a landform (water included) are trimmed too, down to the ground they
 *           would have had without it. The noise step took the rock for underground and may have put
 *           aquifer water or lava into it; that becomes stone, or it would pour down the walls. Air in the
 *           rock becomes stone too: on a slope the noise step falls short of a low envelope. The small
 *           pools a landform holds (travertine terraces) are filled here, from its exact height up to
 *           the water surface.
 *   paint - after the surface rules: base stone of the rock above the ground becomes bands of sandstone,
 *           so that the tops keep the grass and dirt the surface rules gave them. On a volcano, the stone
 *           under the surface becomes layers of lava and ash that follow the slope. Travertine terraces
 *           become white all over, their tops and pool floors included. Salt flats get a crust of salt
 *           with a honeycomb of slightly darker ridges. The Rainbow Forest becomes bare banded clay all over its
 *           site, with petrified logs lying on it. The mesas get level beds of red sandstone over banded
 *           shale, a cap of pale sandstone on the tops, and red sand on their skirts.
 */
public final class GeoLandformPlacer {
    public static final String WULINGYUAN = "wulingyuan";
    public static final String TOWER_KARST = "tower_karst";
    public static final String TEPUI = "tepui";
    public static final String CAPPADOCIA = "cappadocia";
    public static final String BASALT_COAST = "basalt_coast";
    public static final String PAMUKKALE = "pamukkale";
    public static final String SALT_FLAT = "salt_flat";
    public static final String RAINBOW_FOREST = "rainbow_forest";
    public static final String MESA = Mesa.ID;
    public static final String CANYON = net.pochi.pochimod.geo.shape.Canyon.ID;
    public static final String INSELBERG = net.pochi.pochimod.geo.landform.Inselberg.ID;
    private static final int CRUST = 3;                // blocks of salt under the surface of a salt flat

    private static final BlockState AIR = Blocks.AIR.defaultBlockState();
    private static final BlockState STONE = Blocks.STONE.defaultBlockState();
    private static final BlockState WATER = Blocks.WATER.defaultBlockState();
    private static final int SLACK = 9;                // the noise step interpolates 8 blocks vertically

    /** Beds of the quartz sandstone, light to dark. */
    private static final BlockState[] BEDS = {
            Blocks.SMOOTH_SANDSTONE.defaultBlockState(), Blocks.SANDSTONE.defaultBlockState(),
            Blocks.DYED_TERRACOTTA.pick(DyeColor.WHITE).defaultBlockState(), Blocks.TERRACOTTA.defaultBlockState(),
            Blocks.DYED_TERRACOTTA.pick(DyeColor.LIGHT_GRAY).defaultBlockState(), Blocks.SANDSTONE.defaultBlockState(),
            Blocks.DYED_TERRACOTTA.pick(DyeColor.BROWN).defaultBlockState()};

    /** Beds of the tepui quartz sandstone: pink, orange and brown, with dark bands. */
    private static final BlockState[] TEPUI_BEDS = {
            Blocks.RED_SANDSTONE.defaultBlockState(), Blocks.TERRACOTTA.defaultBlockState(), Blocks.SMOOTH_RED_SANDSTONE.defaultBlockState(),
            Blocks.DYED_TERRACOTTA.pick(DyeColor.BROWN).defaultBlockState(), Blocks.RED_SANDSTONE.defaultBlockState(), Blocks.DYED_TERRACOTTA.pick(DyeColor.GRAY).defaultBlockState(),
            Blocks.DYED_TERRACOTTA.pick(DyeColor.ORANGE).defaultBlockState()};

    /** Beds of pale volcanic tuff. */
    private static final BlockState[] TUFF_BEDS = {
            Blocks.DYED_TERRACOTTA.pick(DyeColor.WHITE).defaultBlockState(), Blocks.SMOOTH_SANDSTONE.defaultBlockState(), Blocks.TERRACOTTA.defaultBlockState(),
            Blocks.CALCITE.defaultBlockState(), Blocks.DYED_TERRACOTTA.pick(DyeColor.WHITE).defaultBlockState(), Blocks.SMOOTH_SANDSTONE.defaultBlockState()};

    /** The harder rock that caps the fairy chimneys and the tuff sheet. */
    private static final BlockState[] CAP = {
            Blocks.ANDESITE.defaultBlockState(), Blocks.SMOOTH_BASALT.defaultBlockState(), Blocks.COBBLED_DEEPSLATE.defaultBlockState()};

    /** Basalt of the Giant's Causeway: upright columns with a few beds of other dark rock. */
    private static final BlockState[] BASALT_BEDS = {
            Blocks.BASALT.defaultBlockState(), Blocks.BASALT.defaultBlockState(), Blocks.SMOOTH_BASALT.defaultBlockState(),
            Blocks.BASALT.defaultBlockState(), Blocks.BLACKSTONE.defaultBlockState()};

    /** Beds of grey limestone with a few white ones. */
    private static final BlockState[] LIMESTONE = {
            Blocks.STONE.defaultBlockState(), Blocks.ANDESITE.defaultBlockState(), Blocks.STONE.defaultBlockState(),
            Blocks.DIORITE.defaultBlockState(), Blocks.STONE.defaultBlockState(), Blocks.CALCITE.defaultBlockState(),
            Blocks.ANDESITE.defaultBlockState()};

    /** Lava flows and ash beds of a stratovolcano. */
    private static final BlockState[] VOLCANIC = {
            Blocks.ANDESITE.defaultBlockState(), Blocks.TUFF.defaultBlockState(), Blocks.ANDESITE.defaultBlockState(),
            Blocks.SMOOTH_BASALT.defaultBlockState(), Blocks.STONE.defaultBlockState(), Blocks.TUFF.defaultBlockState()};

    private GeoLandformPlacer() {}

    public static void trim(ChunkAccess chunk, GeoWorld world) {
        ChunkPos cp = chunk.getPos();
        int x0 = cp.getMinBlockX(), z0 = cp.getMinBlockZ();
        for (int lz = 0; lz < 16; lz++)
            for (int lx = 0; lx < 16; lx++) {
                int x = x0 + lx, z = z0 + lz;
                GeoColumn c = world.column(x, z);
                double envelope = 0, plain = 0, top = Double.NEGATIVE_INFINITY;
                int ax = Math.floorDiv(x, 4) * 4, az = Math.floorDiv(z, 4) * 4;
                double fx = (x - ax) / 4.0, fz = (z - az) / 4.0;
                for (int k = 0; k < 4; k++) {
                    GeoColumn q = world.column(ax + 4 * (k & 1), az + 4 * (k >> 1));
                    double w = ((k & 1) == 0 ? 1 - fx : fx) * ((k >> 1) == 0 ? 1 - fz : fz);
                    envelope += w * q.terrainY();
                    plain += w * q.terrain().terrainY();
                    top = Math.max(top, q.terrainY());
                }
                LandformColumn f = c.landform();
                if (c.terrain().salt()) { flat(chunk, lx, lz, c.terrain(), top); continue; }
                if (f == null && envelope <= plain + 0.01) continue;       // nothing of a landform reaches here

                TerrainColumn t = c.terrain();
                double keep = f != null && f.exact() > t.terrainY() ? f.exact() : Math.max(t.terrainY(), plain);
                if (t.kind() != TerrainColumn.Kind.LAND) keep = Math.max(keep, t.waterY());
                int from = (int) Math.floor(keep) + 1, to = (int) Math.ceil(top) + SLACK;
                // travertine terraces stand on steep slopes, where the noise step can fall a few blocks short
                // even of the plain ground beside them: fill from a little lower
                boolean travertine = f != null && PAMUKKALE.equals(f.module());
                if (f != null && f.exact() > t.terrainY() || travertine)
                    for (int y = (int) Math.floor(t.terrainY()) + (travertine ? -4 : 1); y < from; y++) {
                        BlockState s = get(chunk, lx, y, lz);
                        // the noise step can fall short of a low envelope, and may leave water or caves in the rock
                        if (s != null && (s.isAir() || !s.getFluidState().isEmpty())) set(chunk, lx, y, lz, STONE);
                    }
                for (int y = from; y <= to; y++) {
                    BlockState s = get(chunk, lx, y, lz);
                    if (s != null && !s.isAir()) set(chunk, lx, y, lz, AIR);
                }
                // a pool: its walls and the pools beside it are checked to be as high as the water (McSimTest 9)
                if (f != null && !Double.isNaN(f.water()))
                    for (int y = from; y <= (int) Math.floor(f.water()); y++) set(chunk, lx, y, lz, WATER);
            }
    }

    /**
     * Inside a site, dry columns get the landform's biome from a little below the ground upwards. Done
     * after the noise step and before the surface rules, which already look at it. A landform with a biome in
     * lower (landforms "landform_vegetation") gives that one to the columns that are not raised rock.
     */
    public static void biomes(ChunkAccess chunk, GeoWorld world, java.util.Map<String, Holder<Biome>> byModule,
                              java.util.Map<String, Holder<Biome>> lower) {
        ChunkPos cp = chunk.getPos();
        int qx0 = QuartPos.fromBlock(cp.getMinBlockX()), qz0 = QuartPos.fromBlock(cp.getMinBlockZ());
        int[] from = new int[16];
        @SuppressWarnings("unchecked")
        Holder<Biome>[] which = new Holder[16];
        boolean any = false;
        for (int i = 0; i < 16; i++) {
            int x = QuartPos.toBlock(qx0 + (i & 3)) + 2, z = QuartPos.toBlock(qz0 + (i >> 2)) + 2;
            GeoColumn c = world.column(x, z);
            String id = c.terrain().salt() ? SALT_FLAT
                    : c.terrain().kind() == TerrainColumn.Kind.LAND ? world.siteAt(x + 0.5, z + 0.5) : null;
            if (TOWER_KARST.equals(id) && world.karstWet() && !tower(c)) id = null;   // the plain: a wetland, vanilla's choice
            // canyon walls: badlands, whose surface rules lay the coloured bands of terracotta
            if (id == null && c.terrain().kind() == TerrainColumn.Kind.LAND && !c.terrain().salt() && world.canyonWall(x + 0.5, z + 0.5)) id = CANYON;
            which[i] = id == null ? null : lower.containsKey(id) && !raised(c, id) ? lower.get(id) : byModule.get(id);
            boolean inside = which[i] != null;
            from[i] = inside ? QuartPos.fromBlock((int) Math.floor(c.terrain().terrainY()) - 6) : Integer.MAX_VALUE;
            any |= inside;
        }
        if (!any) return;
        BiomeResolver keep = (qx, qy, qz) -> {
            int i = (qx - qx0) + 4 * (qz - qz0);
            return qy >= from[i] ? which[i] : storedBiome(chunk, qx, qy, qz);
        };
        chunk.fillBiomesFromNoise(keep);
    }

    /** A column of a karst tower (not the plain between them), for worlds where the plain is a wetland. */
    public static boolean tower(GeoColumn c) {
        return c.landform() != null && c.landform().exact() > c.terrain().terrainY() + TOWER_ABOVE;
    }

    private static final double TOWER_ABOVE = 4;

    /**
     * Raised rock: pillars, chimneys, towers, a tepui's top (not its talus, which rises up to 40 above the ground
     * and is forest), for the landforms whose biome differs on the rock and round it.
     */
    public static boolean raised(GeoColumn c, String id) {
        return c.landform() != null && c.landform().exact() > c.terrain().terrainY() + (TEPUI.equals(id) ? TEPUI_TOP_ABOVE : TOWER_ABOVE);
    }

    private static final double TEPUI_TOP_ABOVE = 40;

    /**
     * The biome stored in the chunk, read as ChunkAccess.getNoiseBiome does but without the check of a proto
     * chunk that its biome step is over: with "biomes_first" the biomes are changed at the end of that step.
     */
    public static Holder<Biome> storedBiome(ChunkAccess chunk, int qx, int qy, int qz) {
        int min = QuartPos.fromBlock(chunk.getMinY());
        int y = net.minecraft.util.Mth.clamp(qy, min, min + QuartPos.fromBlock(chunk.getHeight()) - 1);
        return chunk.getSection(chunk.getSectionIndex(QuartPos.toBlock(y))).getNoiseBiome(qx & 3, y & 3, qz & 3);
    }

    /**
     * In worlds where the Wulingyuan has replaced it, the old zhangjia_biome that TerraBlender puts in place
     * of jungles becomes jungle again, before the features (its stone pillars and bridges) are placed.
     */
    public static void retire(ChunkAccess chunk, Holder<Biome> old, Holder<Biome> jungle) {
        boolean any = false;
        for (LevelChunkSection s : chunk.getSections()) {
            java.util.Set<Holder<Biome>> seen = new java.util.HashSet<>();
            s.getBiomes().getAll(seen::add);
            any |= seen.contains(old);
        }
        if (!any) return;
        BiomeResolver swap = (qx, qy, qz) -> {
            Holder<Biome> b = storedBiome(chunk, qx, qy, qz);
            return b.equals(old) ? jungle : b;
        };
        chunk.fillBiomesFromNoise(swap);
    }

    public static void paint(ChunkAccess chunk, GeoWorld world) {
        ChunkPos cp = chunk.getPos();
        int x0 = cp.getMinBlockX(), z0 = cp.getMinBlockZ();
        long seed = world.seed();
        for (int lz = 0; lz < 16; lz++)
            for (int lx = 0; lx < 16; lx++) {
                int x = x0 + lx, z = z0 + lz;
                GeoColumn c = world.column(x, z);
                Stratovolcano.Cone v = world.volcano(x + 0.5, z + 0.5);
                if (v != null) volcano(chunk, lx, lz, x, z, c, v);
                if (c.terrain().salt()) { salt(chunk, lx, lz, x, z, c, seed); continue; }
                LandformColumn f = c.landform();
                if (f != null && PAMUKKALE.equals(f.module())) { travertine(chunk, lx, lz, x, z, c, f, seed); continue; }
                if (f != null && RAINBOW_FOREST.equals(f.module())) { painted(chunk, lx, lz, x, z, c, f, world); continue; }
                if (f != null && MESA.equals(f.module())) { mesa(chunk, lx, lz, x, z, c, f, world); continue; }
                if (f != null && INSELBERG.equals(f.module())) { inselberg(chunk, lx, lz, x, z, c, f, seed); continue; }
                // the Giant's Causeway is bare rock: every column, low or high and even one flush with the ground,
                // is basalt to the top, with no grass, dirt, sand or gravel on it
                boolean bare = f != null && BASALT_COAST.equals(f.module());
                if (f == null || f.exact() <= c.terrain().terrainY() + (bare ? 0.5 : 1)) continue;
                int from = (int) Math.floor(c.terrain().terrainY()) - 2, to = (int) Math.floor(f.exact()) + (bare ? 1 : 0);
                for (int y = from; y <= to; y++) {
                    BlockState s = get(chunk, lx, y, lz);
                    if (s == null || !(s.is(BlockTags.BASE_STONE_OVERWORLD)
                            // SUBSTRATE_OVERWORLD: dirt, grass blocks, mud and moss (DIRT no longer has the grass block)
                            || bare && (s.is(BlockTags.SUBSTRATE_OVERWORLD) || s.is(BlockTags.SAND) || s.is(Blocks.GRAVEL)))) continue;
                    boolean cap = CAPPADOCIA.equals(f.module()) && to - from > 10 && y > to - 3;
                    set(chunk, lx, y, lz, cap ? CAP[(int) (Noise.hash01(seed + 64, x * 31L + z, y) * CAP.length)]
                            : bed(TOWER_KARST.equals(f.module()) ? LIMESTONE : TEPUI.equals(f.module()) ? TEPUI_BEDS
                            : CAPPADOCIA.equals(f.module()) ? TUFF_BEDS : BASALT_COAST.equals(f.module()) ? BASALT_BEDS : BEDS,
                            seed, x, y, z));
                }
            }
    }

    /**
     * A salt flat is exactly level: the noise step may leave its edge a block short or let the shore spill
     * a block over it. Stone up to the flat, air above.
     */
    private static void flat(ChunkAccess chunk, int lx, int lz, TerrainColumn t, double top) {
        int y0 = (int) Math.floor(t.terrainY());
        for (int y = y0 - CRUST - 1; y <= y0; y++) {
            BlockState s = get(chunk, lx, y, lz);
            if (s != null && (s.isAir() || !s.getFluidState().isEmpty())) set(chunk, lx, y, lz, STONE);
        }
        for (int y = y0 + 1; y <= Math.max(y0 + 2, (int) Math.ceil(top)) + SLACK; y++) {
            BlockState s = get(chunk, lx, y, lz);
            if (s != null && !s.isAir()) set(chunk, lx, y, lz, AIR);
        }
    }

    /** Banded clay of the Painted Desert: red, purple, blue-grey and white, two blocks a band. */
    private static final BlockState[] CHINLE = {
            Blocks.DYED_TERRACOTTA.pick(DyeColor.RED).defaultBlockState(), Blocks.DYED_TERRACOTTA.pick(DyeColor.PURPLE).defaultBlockState(), Blocks.DYED_TERRACOTTA.pick(DyeColor.CYAN).defaultBlockState(),
            Blocks.DYED_TERRACOTTA.pick(DyeColor.WHITE).defaultBlockState(), Blocks.DYED_TERRACOTTA.pick(DyeColor.ORANGE).defaultBlockState(), Blocks.DYED_TERRACOTTA.pick(DyeColor.MAGENTA).defaultBlockState(),
            Blocks.DYED_TERRACOTTA.pick(DyeColor.LIGHT_GRAY).defaultBlockState(), Blocks.TERRACOTTA.defaultBlockState()};

    /**
     * The whole site, hills and low ground alike: bare clay in level bands from a little below the ground
     * up (grass and dirt included), and on top the petrified logs, lying along their axis.
     */
    private static void painted(ChunkAccess chunk, int lx, int lz, int x, int z, GeoColumn c, LandformColumn f, GeoWorld world) {
        painted(chunk, lx, lz, x, z, c, f, world, false);
    }

    /** With fill, after the carvers: only air is filled, so that a ravine cut through the hills is closed again. */
    private static void painted(ChunkAccess chunk, int lx, int lz, int x, int z, GeoColumn c, LandformColumn f, GeoWorld world, boolean fill) {
        int top = (int) Math.floor(Math.max(f.exact(), c.terrain().terrainY()));
        int from = (int) Math.floor(c.terrain().terrainY()) - 3;
        int logFrom = top + 1, axis = 0;
        Site site = world.siteOf(RAINBOW_FOREST, x + 0.5, z + 0.5);
        if (site != null && world.landforms().module(RAINBOW_FOREST) instanceof RainbowForest rf) {
            int[] log = rf.log(site, world.model(x + 0.5), world.model(z + 0.5));
            if (log[1] > 0 && top - log[1] >= c.terrain().terrainY() - 1) { logFrom = top - log[1] + 1; axis = log[0]; }
        }
        BlockState log = ModBlocks.PETRIFIED_LOG.get().defaultBlockState()
                .setValue(RotatedPillarBlock.AXIS, axis == 'x' ? Direction.Axis.X : Direction.Axis.Z);
        long seed = world.seed();
        for (int y = from; y <= top; y++) {
            BlockState s = get(chunk, lx, y, lz);
            if (s == null || (fill ? !s.isAir() : s.isAir() || !s.getFluidState().isEmpty())) continue;
            long band = Math.floorDiv(y, 2);
            set(chunk, lx, y, lz, y >= logFrom ? log : CHINLE[(int) (Noise.hash01(seed + 66, band, 0) * CHINLE.length)]);
        }
    }

    /** The cliff-forming sandstone of the walls (De Chelly): red, with a few darker and paler beds. */
    private static final BlockState[] MESA_WALL = {
            Blocks.RED_SANDSTONE.defaultBlockState(), Blocks.SMOOTH_RED_SANDSTONE.defaultBlockState(), Blocks.DYED_TERRACOTTA.pick(DyeColor.ORANGE).defaultBlockState(),
            Blocks.RED_SANDSTONE.defaultBlockState(), Blocks.TERRACOTTA.defaultBlockState(), Blocks.SMOOTH_RED_SANDSTONE.defaultBlockState(),
            Blocks.DYED_TERRACOTTA.pick(DyeColor.RED).defaultBlockState()};

    /** The soft shale under it (Organ Rock), which forms the skirts: red and brown bands with a few white ones. */
    private static final BlockState[] MESA_SHALE = {
            Blocks.DYED_TERRACOTTA.pick(DyeColor.RED).defaultBlockState(), Blocks.DYED_TERRACOTTA.pick(DyeColor.BROWN).defaultBlockState(), Blocks.TERRACOTTA.defaultBlockState(),
            Blocks.DYED_TERRACOTTA.pick(DyeColor.ORANGE).defaultBlockState(), Blocks.DYED_TERRACOTTA.pick(DyeColor.RED).defaultBlockState(), Blocks.DYED_TERRACOTTA.pick(DyeColor.WHITE).defaultBlockState(),
            Blocks.DYED_TERRACOTTA.pick(DyeColor.BROWN).defaultBlockState()};

    /**
     * The rock above the ground: shale below the top of the skirts, the wall sandstone above, and on the tall
     * remnants (mesas, buttes, spires) a cap of bare pale sandstone 3 blocks thick. The skirts and other low
     * rock get red sand on top. The cap and the sand replace whatever the surface rules of the badlands put
     * there (terracotta bands, grass); below them only stone is coloured.
     */
    private static void mesa(ChunkAccess chunk, int lx, int lz, int x, int z, GeoColumn c, LandformColumn f, GeoWorld world) {
        double ground = c.terrain().terrainY();
        if (f.exact() <= ground + 1) return;
        Site site = world.siteOf(MESA, x + 0.5, z + 0.5);
        if (site == null || !(world.landforms().module(MESA) instanceof Mesa m)) return;
        double rise = m.rise(site);                                     // the site is at the standard size
        double shaleTop = world.heightUp(site.level() + Mesa.SKIRT * rise);
        int from = (int) Math.floor(ground) - 2, to = (int) Math.floor(f.exact());
        boolean tall = f.exact() >= world.heightUp(site.level() + 0.7 * rise) - 0.5 && f.exact() - ground >= 0.5 * rise * world.scaleUp();
        long seed = world.seed();
        for (int y = from; y <= to; y++) {
            BlockState s = get(chunk, lx, y, lz);
            if (s == null || s.isAir() || !s.getFluidState().isEmpty()) continue;
            if (tall && y > to - 3) set(chunk, lx, y, lz, Blocks.SANDSTONE.defaultBlockState());
            else if (!tall && y == to) set(chunk, lx, y, lz, Blocks.RED_SAND.defaultBlockState());
            else if (s.is(BlockTags.BASE_STONE_OVERWORLD)) set(chunk, lx, y, lz, bed(y < shaleTop ? MESA_SHALE : MESA_WALL, seed + 7, x, y, z));
        }
    }

    /** Uluru's arkose: orange-red sandstone with a few paler and darker beds. */
    private static final BlockState[] ARKOSE = {
            Blocks.RED_SANDSTONE.defaultBlockState(), Blocks.SMOOTH_RED_SANDSTONE.defaultBlockState(), Blocks.DYED_TERRACOTTA.pick(DyeColor.ORANGE).defaultBlockState(),
            Blocks.RED_SANDSTONE.defaultBlockState(), Blocks.CUT_RED_SANDSTONE.defaultBlockState(), Blocks.SMOOTH_RED_SANDSTONE.defaultBlockState(),
            Blocks.TERRACOTTA.defaultBlockState()};

    /**
     * An inselberg: bare rock from a little below the ground to its top, grass and soil included. The beds of
     * Uluru stand nearly upright, so they run as stripes across the plan instead of up the walls.
     */
    private static void inselberg(ChunkAccess chunk, int lx, int lz, int x, int z, GeoColumn c, LandformColumn f, long seed) {
        double ground = c.terrain().terrainY();
        if (f.exact() <= ground + 1) return;
        int from = (int) Math.floor(ground) - 2, to = (int) Math.floor(f.exact());
        int across = Math.floorDiv(3 * x + 2 * z, 4);
        for (int y = from; y <= to; y++) {
            BlockState s = get(chunk, lx, y, lz);
            if (s == null || s.isAir() || !s.getFluidState().isEmpty()) continue;
            set(chunk, lx, y, lz, bed(ARKOSE, seed + 11, x, across, z));
        }
    }

    /** The crust of a salt flat: salt a few blocks deep, and on top a honeycomb of calcite ridges. */
    private static void salt(ChunkAccess chunk, int lx, int lz, int x, int z, GeoColumn c, long seed) {
        BlockState salt = ModBlocks.SALT_BLOCK.get().defaultBlockState(), ridge = Blocks.CALCITE.defaultBlockState();
        int top = (int) Math.floor(c.terrain().terrainY());
        for (int y = top - CRUST; y <= top; y++) {
            BlockState s = get(chunk, lx, y, lz);
            if (s == null || s.isAir() || !s.getFluidState().isEmpty()) continue;
            set(chunk, lx, y, lz, y == top && SaltPattern.ridge(seed, x, z) ? ridge : salt);
        }
    }

    /**
     * After the carvers: they may cut into water (it is in overworld_carver_replaceables) even from a
     * neighbouring chunk. The floors and walls of the pools are of travertine, which the carvers leave
     * alone, so putting the water back is enough.
     */
    public static void refillPools(ChunkAccess chunk, GeoWorld world) {
        ChunkPos cp = chunk.getPos();
        int x0 = cp.getMinBlockX(), z0 = cp.getMinBlockZ();
        // salt flats and the Rainbow Forest: a cave from a neighbouring chunk may cut into them; close it again
        if (world.climate() != null) {
            BlockState salt = ModBlocks.SALT_BLOCK.get().defaultBlockState(), ridge = Blocks.CALCITE.defaultBlockState();
            for (int lz = 0; lz < 16; lz++)
                for (int lx = 0; lx < 16; lx++) {
                    int x = x0 + lx, z = z0 + lz;
                    GeoColumn gc = world.column(x, z);
                    TerrainColumn t = gc.terrain();
                    if (gc.landform() != null && RAINBOW_FOREST.equals(gc.landform().module())) {
                        painted(chunk, lx, lz, x, z, gc, gc.landform(), world, true);
                        continue;
                    }
                    if (!t.salt()) continue;
                    int top = (int) Math.floor(t.terrainY());
                    for (int y = top - CRUST; y <= top; y++) {
                        BlockState s = get(chunk, lx, y, lz);
                        if (s != null && s.isAir())
                            set(chunk, lx, y, lz, y == top && SaltPattern.ridge(world.seed(), x, z) ? ridge : salt);
                    }
                }
        }
        if (world.siteAt(x0 + 8.5, z0 + 8.5) == null && world.siteAt(x0 + 0.5, z0 + 0.5) == null
                && world.siteAt(x0 + 15.5, z0 + 15.5) == null && world.siteAt(x0 + 0.5, z0 + 15.5) == null
                && world.siteAt(x0 + 15.5, z0 + 0.5) == null) return;
        for (int lz = 0; lz < 16; lz++)
            for (int lx = 0; lx < 16; lx++) {
                LandformColumn f = world.column(x0 + lx, z0 + lz).landform();
                if (f == null || Double.isNaN(f.water())) continue;
                for (int y = (int) Math.floor(f.exact()) + 1; y <= (int) Math.floor(f.water()); y++) {
                    BlockState s = get(chunk, lx, y, lz);
                    if (s != null && s.isAir()) set(chunk, lx, y, lz, WATER);
                }
            }
    }

    /**
     * Everything solid of the terrace, from a little below the ground to its top, becomes travertine: the
     * grass and dirt of the surface rules too, and the floors of the pools. Only where the terrace stands
     * above the ground: around it, the landform keeps the ground as it is. Only the mod's own travertine
     * block: calcite would be cut by the carvers that run afterwards.
     */
    private static void travertine(ChunkAccess chunk, int lx, int lz, int x, int z, GeoColumn c, LandformColumn f, long seed) {
        if (f.exact() <= c.terrain().terrainY()) return;
        BlockState white = ModBlocks.PAMMUKALE_BLOCK.get().defaultBlockState();
        int from = (int) Math.floor(c.terrain().terrainY()) - 2, to = (int) Math.floor(f.exact());
        for (int y = from; y <= to; y++) {
            BlockState s = get(chunk, lx, y, lz);
            if (s == null || s.isAir() || !s.getFluidState().isEmpty()) continue;
            set(chunk, lx, y, lz, white);
        }
    }

    /** Stone down to a depth that grows towards the summit; beds parallel to the surface, 2 to 5 blocks thick. */
    private static void volcano(ChunkAccess chunk, int lx, int lz, int x, int z, GeoColumn c, Stratovolcano.Cone v) {
        double u = Math.hypot(x + 0.5 - v.x(), z + 0.5 - v.z()) / v.radius();
        if (u > 0.92) return;
        int top = (int) Math.floor(c.terrain().terrainY()), depth = (int) (8 + 40 * (1 - u));
        double wobble = 3 * Noise.fbm(v.seed() + 7, x / 40.0, z / 40.0, 2);
        for (int y = top - depth; y <= top; y++) {
            BlockState s = get(chunk, lx, y, lz);
            if (s == null || !s.is(BlockTags.BASE_STONE_OVERWORLD)) continue;
            long bed = Math.floorDiv((long) Math.floor(top - y + wobble), 3);
            set(chunk, lx, y, lz, VOLCANIC[(int) (Noise.hash01(v.seed() + 8, bed, 0) * VOLCANIC.length)]);
        }
    }

    /** Beds about 3 blocks thick, the same everywhere at one height, with a few blocks of the next bed mixed in. */
    private static BlockState bed(BlockState[] beds, long seed, int x, int y, int z) {
        long b = Math.floorDiv(y, 3);
        if (Noise.hash01(seed + 61, y, 0) < 0.25) b++;
        if (Noise.hash01(seed + 62, x * 31L + z, y) < 0.08) b++;
        return beds[(int) (Noise.hash01(seed + 63, b, 1) * beds.length)];
    }

    private static BlockState get(ChunkAccess chunk, int lx, int y, int lz) {
        LevelChunkSection s = section(chunk, y);
        return s == null ? null : s.getBlockState(lx, y & 15, lz);
    }

    private static void set(ChunkAccess chunk, int lx, int y, int lz, BlockState state) {
        LevelChunkSection s = section(chunk, y);
        if (s == null) return;
        s.setBlockState(lx, y & 15, lz, state, false);
        chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.WORLD_SURFACE_WG).update(lx, y, lz, state);
        chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.OCEAN_FLOOR_WG).update(lx, y, lz, state);
    }

    private static LevelChunkSection section(ChunkAccess chunk, int y) {
        int i = chunk.getSectionIndex(y);
        return i < 0 || i >= chunk.getSectionsCount() ? null : chunk.getSection(i);
    }
}
