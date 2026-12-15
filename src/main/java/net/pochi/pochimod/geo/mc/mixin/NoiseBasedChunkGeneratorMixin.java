package net.pochi.pochimod.geo.mc.mixin;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseChunk;
import net.minecraft.world.level.levelgen.material.rule.MaterialRule;
import net.pochi.pochimod.geo.mc.GeoBiomes;
import net.pochi.pochimod.geo.mc.GeoSurfaceBiomes;
import java.util.Set;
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
import net.pochi.pochimod.geo.mc.GeoAlpinePlacer;
import net.pochi.pochimod.geo.mc.GeoPaddyPlacer;
import net.pochi.pochimod.geo.mc.GeoSwampPlacer;
import net.pochi.pochimod.geo.mc.GeoWaterPlacer;
import net.pochi.pochimod.geo.world.GeoWorld;
import net.pochi.pochimod.world.biome.ModBiomes;

/**
 * Right before the surface (material) rules of each chunk: cuts landforms to their exact shape, then places water.
 * After the surface rules: colours the rock of landforms. After the carvers: repairs beds and banks.
 *
 * 26.3 does noise, surface and carvers in one step (buildTerrain); the hooks are on its private buildSurface and
 * generateCarvers, which run in the same order as the old statuses. The biomes-first hook is in ChunkGeneratorMixin.
 */
@Mixin(NoiseBasedChunkGenerator.class)
public abstract class NoiseBasedChunkGeneratorMixin {

    @Inject(
            method = "buildSurface(Lnet/minecraft/world/level/chunk/ChunkAccess;Lnet/minecraft/world/level/levelgen/NoiseChunk;Lnet/minecraft/world/level/levelgen/RandomState;Lnet/minecraft/world/level/biome/BiomeManager;Ljava/util/Set;Lnet/minecraft/world/level/levelgen/material/rule/MaterialRule;)V",
            at = @At("HEAD"),
            require = 1
    )
    private void pochimod$placeRiverWater(ChunkAccess chunk, NoiseChunk noiseChunk, RandomState random, BiomeManager biomes,
                                          Set<Holder<Biome>> possibleBiomes, MaterialRule materialRule, CallbackInfo ci) {
        GeoWorld world = ((GeoRandomStateAccess) (Object) random).pochimod$geo();
        if (world == null) return;
        GeoLandformPlacer.trim(chunk, world);
        var registry = GeoBiomes.registry();
        if (registry == null) return;
        if (!world.biomesFirst()) GeoSurfaceBiomes.apply(registry, chunk, world);
        registry.get(ModBiomes.CRYSTAL_CAVERN).ifPresent(b -> GeoCavePlacer.biomes(chunk, world, b));   // needs the caves' blocks
        GeoWaterPlacer.place(chunk, world);
    }

    @Inject(
            method = "buildSurface(Lnet/minecraft/world/level/chunk/ChunkAccess;Lnet/minecraft/world/level/levelgen/NoiseChunk;Lnet/minecraft/world/level/levelgen/RandomState;Lnet/minecraft/world/level/biome/BiomeManager;Ljava/util/Set;Lnet/minecraft/world/level/levelgen/material/rule/MaterialRule;)V",
            at = @At("RETURN"),
            require = 1
    )
    private void pochimod$paintLandforms(ChunkAccess chunk, NoiseChunk noiseChunk, RandomState random, BiomeManager biomes,
                                         Set<Holder<Biome>> possibleBiomes, MaterialRule materialRule, CallbackInfo ci) {
        GeoWorld world = ((GeoRandomStateAccess) (Object) random).pochimod$geo();
        if (world == null) return;
        GeoLandformPlacer.paint(chunk, world);
        GeoAlpinePlacer.paint(chunk, world);       // snow and bare rock (landform columns are left alone)
        GeoPaddyPlacer.paddies(chunk, world);      // before the ponds, which keep away from its water and banks
        GeoSwampPlacer.ponds(chunk, world, random);
    }

    @Inject(
            method = "generateCarvers(Lnet/minecraft/world/level/chunk/ChunkAccess;Lnet/minecraft/world/level/levelgen/blending/Blender;Lnet/minecraft/world/level/levelgen/NoiseChunk;Lnet/minecraft/world/level/levelgen/RandomState;Lnet/minecraft/world/level/biome/BiomeManager;Lnet/minecraft/server/level/WorldGenRegion;Lnet/minecraft/world/level/levelgen/material/rule/MaterialRule;)V",
            at = @At("RETURN"),
            require = 1
    )
    private void pochimod$repairWater(ChunkAccess chunk, Blender blender, NoiseChunk noiseChunk, RandomState random,
                                      BiomeManager biomes, WorldGenRegion carverBiomeRegion, MaterialRule materialRule,
                                      CallbackInfo ci) {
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
