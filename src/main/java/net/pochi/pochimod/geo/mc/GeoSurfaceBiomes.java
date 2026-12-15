package net.pochi.pochimod.geo.mc;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.pochi.pochimod.geo.world.GeoWorld;
import net.pochi.pochimod.world.biome.ModBiomes;

/** Used by NoiseBasedChunkGeneratorMixin (before the surface) and ChunkGeneratorMixin (biomes first). */
public final class GeoSurfaceBiomes {
    private GeoSurfaceBiomes() {}

    private static void put(HolderLookup.RegistryLookup<Biome> registry, java.util.Map<String, Holder<Biome>> upper,
                            java.util.Map<String, Holder<Biome>> lower, String id,
                            net.minecraft.resources.ResourceKey<Biome> up, net.minecraft.resources.ResourceKey<Biome> down) {
        var u = registry.get(up);
        var d = registry.get(down);
        if (u.isEmpty() || d.isEmpty()) return;
        upper.put(id, u.get());
        lower.put(id, d.get());
    }

    /** The biomes that follow the terrain at the surface: landforms, reef seas, the retired zhangjia biome. */
    public static void apply(HolderLookup.RegistryLookup<Biome> registry, ChunkAccess chunk, GeoWorld world) {
        java.util.Map<String, Holder<Biome>> byModule = new java.util.HashMap<>();
        registry.get(ModBiomes.WULINGYUAN).ifPresent(b -> byModule.put(GeoLandformPlacer.WULINGYUAN, b));
        registry.get(ModBiomes.TOWER_KARST).ifPresent(b -> byModule.put(GeoLandformPlacer.TOWER_KARST, b));
        registry.get(ModBiomes.TEPUI).ifPresent(b -> byModule.put(GeoLandformPlacer.TEPUI, b));
        registry.get(ModBiomes.CAPPADOCIA).ifPresent(b -> byModule.put(GeoLandformPlacer.CAPPADOCIA, b));
        registry.get(ModBiomes.BASALT_COAST).ifPresent(b -> byModule.put(GeoLandformPlacer.BASALT_COAST, b));
        registry.get(ModBiomes.PAMUKKALE).ifPresent(b -> byModule.put(GeoLandformPlacer.PAMUKKALE, b));
        registry.get(ModBiomes.SALT_FLAT).ifPresent(b -> byModule.put(GeoLandformPlacer.SALT_FLAT, b));
        registry.get(ModBiomes.RAINBOW_FOREST).ifPresent(b -> byModule.put(GeoLandformPlacer.RAINBOW_FOREST, b));
        registry.get(Biomes.BADLANDS).ifPresent(b -> byModule.put(GeoLandformPlacer.MESA, b));
        registry.get(Biomes.BADLANDS).ifPresent(b -> byModule.put(GeoLandformPlacer.CANYON, b));
        java.util.Map<String, Holder<Biome>> lower = new java.util.HashMap<>();
        if (world.landformVegetation()) {
            // plants of their own, apart for the raised rock and the ground round it (L-16)
            put(registry, byModule, lower, GeoLandformPlacer.WULINGYUAN, ModBiomes.WULINGYUAN_PEAK, ModBiomes.WULINGYUAN_VALLEY);
            put(registry, byModule, lower, GeoLandformPlacer.TOWER_KARST, ModBiomes.TOWER_KARST_PEAK, ModBiomes.TOWER_KARST_FOOT);
            put(registry, byModule, lower, GeoLandformPlacer.TEPUI, ModBiomes.TEPUI_TOP, ModBiomes.TEPUI_FOOT);
            put(registry, byModule, lower, GeoLandformPlacer.CAPPADOCIA, ModBiomes.CAPPADOCIA_ROCK, ModBiomes.CAPPADOCIA_VALLEY);
            put(registry, byModule, lower, GeoLandformPlacer.BASALT_COAST, ModBiomes.BASALT_COAST_GRASS, ModBiomes.BASALT_COAST_GRASS);
        }
        if (!byModule.isEmpty()) GeoLandformPlacer.biomes(chunk, world, byModule, lower);
        if (world.reefSea()) {
            var warm = registry.get(Biomes.WARM_OCEAN);
            var luke = registry.get(Biomes.LUKEWARM_OCEAN);
            var deep = registry.get(Biomes.DEEP_LUKEWARM_OCEAN);
            if (warm.isPresent() && luke.isPresent() && deep.isPresent())
                GeoReefPlacer.biomes(chunk, world, warm.get(), luke.get(), deep.get());
        }
        if (world.noZhangjia()) {
            var old = registry.get(ModBiomes.ZHANGJAI_BIOME);
            var jungle = registry.get(Biomes.JUNGLE);
            if (old.isPresent() && jungle.isPresent()) GeoLandformPlacer.retire(chunk, old.get(), jungle.get());
        }
    }
}
