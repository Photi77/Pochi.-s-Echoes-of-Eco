package net.pochi.pochimod.geo.mc;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.biome.Biome;
import net.pochi.pochimod.geo.config.Frequency;
import net.pochi.pochimod.geo.config.GeoConfig;
import net.pochi.pochimod.world.biome.ModBiomes;

import java.util.ArrayList;
import java.util.List;

/**
 * The biomes that landforms put in place while a chunk is made (GeoLandformPlacer, GeoCavePlacer). The
 * climate never chooses them, so the biome source does not know them; but it must list them as possible,
 * or their features are never placed. MultiNoiseBiomeSourceMixin adds them to the overworld's list.
 * (Done by TerraBlender regions before; see docs/landforms/PLAN.md 11.)
 */
public final class GeoBiomes {
    private static final List<ResourceKey<Biome>> KEYS = List.of(ModBiomes.WULINGYUAN, ModBiomes.TOWER_KARST, ModBiomes.TEPUI,
            ModBiomes.CAPPADOCIA, ModBiomes.BASALT_COAST, ModBiomes.PAMUKKALE, ModBiomes.SALT_FLAT, ModBiomes.RAINBOW_FOREST,
            ModBiomes.CRYSTAL_CAVERN);
    /**
     * The biomes with plants of their own (landforms "landform_vegetation", L-16). Listed only in worlds that use
     * them: every feature a listed biome adds moves the index that seeds the features after it, which would
     * change the plants in the chunks still to be made in older worlds.
     */
    private static final List<ResourceKey<Biome>> VEGETATION_KEYS = List.of(ModBiomes.WULINGYUAN_PEAK, ModBiomes.WULINGYUAN_VALLEY,
            ModBiomes.TOWER_KARST_PEAK, ModBiomes.TOWER_KARST_FOOT, ModBiomes.TEPUI_TOP, ModBiomes.TEPUI_FOOT,
            ModBiomes.CAPPADOCIA_ROCK, ModBiomes.CAPPADOCIA_VALLEY, ModBiomes.BASALT_COAST_GRASS);

    private static volatile List<Holder<Biome>> extra = List.of();
    private static volatile HolderLookup.RegistryLookup<Biome> registry;

    private GeoBiomes() {}

    /** On ServerAboutToStartEvent, after GeoConfigStore.load: before the levels are made, and so before the biome source lists its biomes. */
    public static void capture(MinecraftServer server) {
        var registry = server.registryAccess().lookupOrThrow(Registries.BIOME);
        List<Holder<Biome>> found = new ArrayList<>();
        for (ResourceKey<Biome> k : KEYS) registry.get(k).ifPresent(found::add);
        if (GeoConfigStore.current().landforms().getOrDefault(GeoConfig.LANDFORM_VEGETATION, Frequency.NONE) != Frequency.NONE)
            for (ResourceKey<Biome> k : VEGETATION_KEYS) registry.get(k).ifPresent(found::add);
        extra = List.copyOf(found);
        GeoBiomes.registry = registry;
    }

    public static List<Holder<Biome>> extra() { return extra; }

    /** The biome registry of the running server (set on ServerAboutToStartEvent). 26.3 no longer hands the chunk
     *  generator's terrain step a WorldGenRegion to look it up from. */
    public static HolderLookup.RegistryLookup<Biome> registry() { return registry; }
}
