package net.pochi.pochimod.geo.mc.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.level.levelgen.ChunkTerrainBuilder;
import net.minecraft.world.level.levelgen.NoiseChunk;
import net.minecraft.world.level.levelgen.NoiseColumn;
import net.pochi.pochimod.geo.mc.GeoTerrainPass;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * 26.4: each noise column, right after the noise and before the surface rules and carvers read it, gets the
 * shape of the landforms and the water of GeoMap (GeoTerrainPass#column; nothing outside its pass).
 */
@Mixin(ChunkTerrainBuilder.class)
public abstract class ChunkTerrainBuilderMixin {

    @WrapOperation(
            method = "fillChunk",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/levelgen/NoiseChunk;prepareColumn(II)Lnet/minecraft/world/level/levelgen/NoiseColumn;"),
            require = 1
    )
    private NoiseColumn pochimod$shapeColumn(NoiseChunk noiseChunk, int x, int z, Operation<NoiseColumn> original) {
        NoiseColumn column = original.call(noiseChunk, x, z);
        GeoTerrainPass.column(column, noiseChunk.volume().blockX(x), noiseChunk.volume().blockZ(z));
        return column;
    }
}
