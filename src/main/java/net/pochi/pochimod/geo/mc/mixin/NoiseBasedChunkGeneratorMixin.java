package net.pochi.pochimod.geo.mc.mixin;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.pochi.pochimod.geo.mc.GeoCavePlacer;
import net.pochi.pochimod.geo.mc.GeoLandformPlacer;
import net.pochi.pochimod.geo.mc.GeoPitPlacer;
import net.pochi.pochimod.geo.mc.GeoRandomStateAccess;
import net.pochi.pochimod.geo.mc.GeoReefPlacer;
import net.pochi.pochimod.geo.mc.GeoSpringPlacer;
import net.pochi.pochimod.geo.mc.GeoPaddyPlacer;
import net.pochi.pochimod.geo.mc.GeoSwampPlacer;
import net.pochi.pochimod.geo.mc.GeoWaterPlacer;
import net.pochi.pochimod.geo.world.GeoWorld;
import net.pochi.pochimod.world.biome.ModBiomes;

/**
 * Right before the surface rules of each chunk: cuts landforms to their exact shape, then places water.
 * After the surface rules: colours the rock of landforms. After the carvers: repairs beds and banks.
 *
 * VERIFY on 1.21.11: the 4-argument public buildSurface(WorldGenRegion, StructureManager, RandomState, ChunkAccess)
 * still exists (there is also a 7-argument overload; the descriptor below picks the 4-argument one).
 */
@Mixin(NoiseBasedChunkGenerator.class)
public abstract class NoiseBasedChunkGeneratorMixin {

    @Inject(
            method = "buildSurface(Lnet/minecraft/server/level/WorldGenRegion;Lnet/minecraft/world/level/StructureManager;Lnet/minecraft/world/level/levelgen/RandomState;Lnet/minecraft/world/level/chunk/ChunkAccess;)V",
            at = @At("HEAD"),
            require = 1
    )
    private void pochimod$placeRiverWater(WorldGenRegion region, StructureManager structures, RandomState random,
                                          ChunkAccess chunk, CallbackInfo ci) {
        GeoWorld world = ((GeoRandomStateAccess) (Object) random).pochimod$geo();
        if (world == null) return;
        GeoLandformPlacer.trim(chunk, world);
        var registry = region.registryAccess().lookupOrThrow(Registries.BIOME);
        if (!world.biomesFirst()) surfaceBiomes(registry, chunk, world);
        registry.get(ModBiomes.CRYSTAL_CAVERN).ifPresent(b -> GeoCavePlacer.biomes(chunk, world, b));   // needs the caves' blocks
        GeoWaterPlacer.place(chunk, world);
    }

    /**
     * New worlds (landforms "biomes_first"): the biomes of landforms, reefs and the retired zhangjia biome are
     * set as soon as the chunk has its biomes. The surface rules of a chunk also read the biomes of its
     * neighbours; set only before each chunk's own surface, those were still the vanilla ones at chunk borders.
     */
    @Inject(method = "doCreateBiomes", at = @At("RETURN"), require = 1)
    private void pochimod$biomesFirst(Blender blender, RandomState random, StructureManager structures, ChunkAccess chunk,
                                      CallbackInfo ci) {
        GeoWorld world = ((GeoRandomStateAccess) (Object) random).pochimod$geo();
        if (world == null || !world.biomesFirst()) return;
        surfaceBiomes(structures.registryAccess().lookupOrThrow(Registries.BIOME), chunk, world);
    }

    /** The biomes that follow the terrain at the surface: landforms, reef seas, the retired zhangjia biome. */
    private static void surfaceBiomes(HolderLookup.RegistryLookup<Biome> registry, ChunkAccess chunk, GeoWorld world) {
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
        if (!byModule.isEmpty()) GeoLandformPlacer.biomes(chunk, world, byModule);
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

    @Inject(
            method = "buildSurface(Lnet/minecraft/server/level/WorldGenRegion;Lnet/minecraft/world/level/StructureManager;Lnet/minecraft/world/level/levelgen/RandomState;Lnet/minecraft/world/level/chunk/ChunkAccess;)V",
            at = @At("RETURN"),
            require = 1
    )
    private void pochimod$paintLandforms(WorldGenRegion region, StructureManager structures, RandomState random,
                                         ChunkAccess chunk, CallbackInfo ci) {
        GeoWorld world = ((GeoRandomStateAccess) (Object) random).pochimod$geo();
        if (world == null) return;
        GeoLandformPlacer.paint(chunk, world);
        GeoPaddyPlacer.paddies(chunk, world);      // before the ponds, which keep away from its water and banks
        GeoSwampPlacer.ponds(chunk, world, random);
    }

    @Inject(
            method = "applyCarvers(Lnet/minecraft/server/level/WorldGenRegion;JLnet/minecraft/world/level/levelgen/RandomState;Lnet/minecraft/world/level/biome/BiomeManager;Lnet/minecraft/world/level/StructureManager;Lnet/minecraft/world/level/chunk/ChunkAccess;)V",
            at = @At("RETURN"),
            require = 1
    )
    private void pochimod$repairWater(WorldGenRegion region, long seed, RandomState random, BiomeManager biomes,
                                      StructureManager structures, ChunkAccess chunk, CallbackInfo ci) {
        GeoWorld world = ((GeoRandomStateAccess) (Object) random).pochimod$geo();
        if (world == null) return;
        GeoWaterPlacer.repair(chunk, world);
        GeoLandformPlacer.refillPools(chunk, world);
        GeoCavePlacer.carve(chunk, world);
        GeoReefPlacer.paint(chunk, world);          // after the carvers, which cut the sea floor too
        GeoSpringPlacer.paint(chunk, world);
        GeoPitPlacer.paint(chunk, world);
    }
}
