package net.pochi.pochimod.geo.mc.mixin;

import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.pochi.pochimod.geo.mc.GeoBiomes;
import net.pochi.pochimod.geo.mc.GeoRandomStateAccess;
import net.pochi.pochimod.geo.mc.GeoSurfaceBiomes;
import net.pochi.pochimod.geo.world.GeoWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * New worlds (landforms "biomes_first"): the biomes of landforms, reefs and the retired zhangjia biome are
 * set as soon as the chunk has its biomes. The surface rules of a chunk also read the biomes of its
 * neighbours; set only before each chunk's own surface, those were still the vanilla ones at chunk borders.
 *
 * In 1.21.11 this was NoiseBasedChunkGenerator#doCreateBiomes; 26.3 keeps it (private) in ChunkGenerator only.
 */
@Mixin(ChunkGenerator.class)
public abstract class ChunkGeneratorMixin {

    @Inject(method = "doCreateBiomes", at = @At("RETURN"), require = 1)
    private void pochimod$biomesFirst(Blender blender, RandomState random, ChunkAccess chunk, CallbackInfo ci) {
        GeoWorld world = ((GeoRandomStateAccess) (Object) random).pochimod$geo();
        if (world == null || !world.biomesFirst()) return;
        var registry = GeoBiomes.registry();
        if (registry == null) return;
        GeoSurfaceBiomes.apply(registry, chunk, world);
    }
}
