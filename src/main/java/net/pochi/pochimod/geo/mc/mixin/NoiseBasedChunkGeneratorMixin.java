package net.pochi.pochimod.geo.mc.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.level.chunk.CarvingMask;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.ChunkTerrainBuilder;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseChunk;
import net.minecraft.world.level.levelgen.RandomState;
import net.pochi.pochimod.geo.mc.GeoRandomStateAccess;
import net.pochi.pochimod.geo.mc.GeoTerrainPass;
import net.pochi.pochimod.geo.world.GeoWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Round the filling of each chunk: see GeoTerrainPass for what is done before, on each noise column
 * (ChunkTerrainBuilderMixin) and after.
 *
 * 26.4 fills a chunk in one go, column by column: noise, surface (material) rules and carvers
 * (ChunkTerrainBuilder#fillChunk, called from the private buildTerrain). 26.3 still had its private buildSurface
 * and generateCarvers, where the hooks were. The biomes-first hook is in ChunkGeneratorMixin.
 */
@Mixin(NoiseBasedChunkGenerator.class)
public abstract class NoiseBasedChunkGeneratorMixin {

    @WrapOperation(
            method = "buildTerrain(Lnet/minecraft/world/level/chunk/ChunkAccess;Lnet/minecraft/world/level/levelgen/blending/Blender;Lnet/minecraft/world/level/levelgen/RandomState;Lnet/minecraft/world/level/StructureManager;Lnet/minecraft/server/level/WorldGenRegion;Ljava/util/Set;Lnet/minecraft/world/level/levelgen/NoiseSettings;)Lnet/minecraft/world/level/chunk/ChunkAccess;",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/levelgen/ChunkTerrainBuilder;fillChunk(Lnet/minecraft/world/level/chunk/ChunkAccess;Lnet/minecraft/world/level/levelgen/NoiseChunk;Lnet/minecraft/world/level/chunk/CarvingMask;)V"),
            require = 1
    )
    private void pochimod$geoTerrain(ChunkTerrainBuilder builder, ChunkAccess chunk, NoiseChunk noiseChunk, CarvingMask carving,
                                     Operation<Void> original, @Local(argsOnly = true) RandomState random) {
        GeoWorld world = ((GeoRandomStateAccess) (Object) random).pochimod$geo();
        if (world == null) {
            original.call(builder, chunk, noiseChunk, carving);
            return;
        }
        GeoTerrainPass.begin(chunk, world);
        try {
            original.call(builder, chunk, noiseChunk, carving);
        } finally {
            GeoTerrainPass.end();
        }
        GeoTerrainPass.after(chunk, world, random, noiseChunk, carving);
    }
}
