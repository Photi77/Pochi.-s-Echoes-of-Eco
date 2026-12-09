package net.pochi.pochimod.geo.mc;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.biome.Biome;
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

    private static volatile List<Holder<Biome>> extra = List.of();
    private static volatile HolderLookup.RegistryLookup<Biome> registry;

    private GeoBiomes() {}

    /** On ServerAboutToStartEvent: before the levels are made, and so before the biome source lists its biomes. */
    public static void capture(MinecraftServer server) {
        var registry = server.registryAccess().lookupOrThrow(Registries.BIOME);
        List<Holder<Biome>> found = new ArrayList<>();
        for (ResourceKey<Biome> k : KEYS) registry.get(k).ifPresent(found::add);
        extra = List.copyOf(found);
        GeoBiomes.registry = registry;
    }

    public static List<Holder<Biome>> extra() { return extra; }

    /** The biome registry of the running server (set on ServerAboutToStartEvent). 26.3 no longer hands the chunk
     *  generator's terrain step a WorldGenRegion to look it up from. */
    public static HolderLookup.RegistryLookup<Biome> registry() { return registry; }
}
