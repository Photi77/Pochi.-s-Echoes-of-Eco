package net.pochi.pochimod.geo.mc.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import java.util.concurrent.CompletableFuture;
import net.minecraft.world.level.biome.NoiseBiomeResolver;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.pochi.pochimod.geo.mc.GeoBiomes;
import net.pochi.pochimod.geo.mc.GeoRandomStateAccess;
import net.pochi.pochimod.geo.mc.GeoSurfaceBiomes;
import net.pochi.pochimod.geo.world.GeoWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * New worlds (landforms "biomes_first"): the biomes of landforms, reefs and the retired zhangjia biome are
 * set as soon as the chunk has its biomes. The surface rules of a chunk also read the biomes of its
 * neighbours; set only before each chunk's own surface, those were still the vanilla ones at chunk borders.
 *
 * In 1.21.11 this was NoiseBasedChunkGenerator#doCreateBiomes, in 26.3 ChunkGenerator#doCreateBiomes. 26.4 splits
 * the biomes into the noise biomes and the stored (per block) biomes; this is after the latter, createBiomes.
 */
@Mixin(ChunkGenerator.class)
public abstract class ChunkGeneratorMixin {

    @ModifyReturnValue(method = "createBiomes", at = @At("RETURN"), require = 1)
    private CompletableFuture<ChunkAccess> pochimod$biomesFirst(CompletableFuture<ChunkAccess> done,
                                                                NoiseBiomeResolver noise, RandomState random, ChunkAccess chunk) {
        GeoWorld world = ((GeoRandomStateAccess) (Object) random).pochimod$geo();
        if (world == null || !world.biomesFirst()) return done;
        return done.thenApply(c -> {
            var registry = GeoBiomes.registry();
            if (registry != null) GeoSurfaceBiomes.apply(registry, c, world);
            return c;
        });
    }
}
