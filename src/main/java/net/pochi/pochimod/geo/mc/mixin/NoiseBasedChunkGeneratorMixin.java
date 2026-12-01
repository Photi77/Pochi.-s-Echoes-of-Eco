package net.pochi.pochimod.geo.mc.mixin;

import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.pochi.pochimod.geo.mc.GeoRandomStateAccess;
import net.pochi.pochimod.geo.mc.GeoWaterPlacer;
import net.pochi.pochimod.geo.world.GeoWorld;

/**
 * Places water right before the surface rules of each chunk, and repairs beds and banks after the carvers.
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
        if (world != null) GeoWaterPlacer.place(chunk, world);
    }

    @Inject(
            method = "applyCarvers(Lnet/minecraft/server/level/WorldGenRegion;JLnet/minecraft/world/level/levelgen/RandomState;Lnet/minecraft/world/level/biome/BiomeManager;Lnet/minecraft/world/level/StructureManager;Lnet/minecraft/world/level/chunk/ChunkAccess;)V",
            at = @At("RETURN"),
            require = 1
    )
    private void pochimod$repairWater(WorldGenRegion region, long seed, RandomState random, BiomeManager biomes,
                                      StructureManager structures, ChunkAccess chunk, CallbackInfo ci) {
        GeoWorld world = ((GeoRandomStateAccess) (Object) random).pochimod$geo();
        if (world != null) GeoWaterPlacer.repair(chunk, world);
    }
}
