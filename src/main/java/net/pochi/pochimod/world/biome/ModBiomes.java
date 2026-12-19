package net.pochi.pochimod.world.biome;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.pochi.pochimod.PochiMod;

/**
 * The mod's biomes. All are written by hand in src/main/resources (data/pochimod/worldgen/biome), not by datagen,
 * and none is chosen by climate: the geo code sets them where its landforms are.
 */
public class ModBiomes {
    /**
     * Sandstone pillars (geo/landform/Wulingyuan). A copy of vanilla taiga, warmer.
     * GeoLandformPlacer sets it inside the sites.
     */
    public static final ResourceKey<Biome> WULINGYUAN = register("wulingyuan");

    /** Limestone towers (geo/landform/TowerKarst): warm and wet. */
    public static final ResourceKey<Biome> TOWER_KARST = register("tower_karst");

    /** Tepuis (geo/landform/Tepui): wet and mild. */
    public static final ResourceKey<Biome> TEPUI = register("tepui");

    /** Fairy chimneys (geo/landform/Cappadocia): dry. */
    public static final ResourceKey<Biome> CAPPADOCIA = register("cappadocia");

    /** The Giant's Causeway (geo/landform/BasaltCoast): cool and wet. */
    public static final ResourceKey<Biome> BASALT_COAST = register("basalt_coast");

    /** Travertine terraces (geo/landform/Pamukkale): mild. */
    public static final ResourceKey<Biome> PAMUKKALE = register("pamukkale");

    /** Salt flats: dry lakes (geo/river/RiverField, TerrainColumn.salt). Dry. */
    public static final ResourceKey<Biome> SALT_FLAT = register("salt_flat");

    /** The Rainbow Forest: petrified wood on painted badlands (geo/landform/RainbowForest). Dry. */
    public static final ResourceKey<Biome> RAINBOW_FOREST = register("rainbow_forest");

    /*
     * Landform biomes with plants of their own (landforms "landform_vegetation", docs/BUGS.md L-16), apart for the
     * raised rock (pillars, tops, towers) and the ground round it.
     */
    public static final ResourceKey<Biome> WULINGYUAN_PEAK = register("wulingyuan_peak");
    public static final ResourceKey<Biome> WULINGYUAN_VALLEY = register("wulingyuan_valley");
    public static final ResourceKey<Biome> TOWER_KARST_PEAK = register("tower_karst_peak");
    public static final ResourceKey<Biome> TOWER_KARST_FOOT = register("tower_karst_foot");
    public static final ResourceKey<Biome> TEPUI_TOP = register("tepui_top");
    public static final ResourceKey<Biome> TEPUI_FOOT = register("tepui_foot");
    public static final ResourceKey<Biome> CAPPADOCIA_ROCK = register("cappadocia_rock");
    public static final ResourceKey<Biome> CAPPADOCIA_VALLEY = register("cappadocia_valley");
    /** The same grass on and round the columns. */
    public static final ResourceKey<Biome> BASALT_COAST_GRASS = register("basalt_coast_grass");

    /** The limestone crystal caves under volcanoes (geo/cave/CrystalCave). No features. */
    public static final ResourceKey<Biome> CRYSTAL_CAVERN = register("crystal_cavern");

    public static ResourceKey<Biome> register(String name) {
        return ResourceKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath(PochiMod.MOD_ID, name));
    }
}
