package net.pochi.pochimod.geo.mc.mixin;

import com.mojang.datafixers.util.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.biome.Biome;
import net.pochi.pochimod.geo.mc.GeoBiomeLocate;
import net.pochi.pochimod.geo.mc.GeoRandomStateAccess;
import net.pochi.pochimod.geo.world.GeoWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Predicate;

/** /locate biome also finds the biomes of landforms, which the biome source does not know (see GeoBiomeLocate). */
@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin {
    /**
     * When the predicate wants only landform biomes, vanilla's search could only scan the whole square for
     * nothing (seconds on the server thread): it is skipped.
     */
    @Inject(method = "findClosestBiome3d", at = @At("HEAD"), cancellable = true, require = 1)
    private void pochimod$onlyLandformBiomes(Predicate<Holder<Biome>> want, BlockPos from, int radius, int horizontalStep,
                                             int verticalStep, CallbackInfoReturnable<Pair<BlockPos, Holder<Biome>>> cir) {
        ServerLevel level = (ServerLevel) (Object) this;
        GeoWorld w = ((GeoRandomStateAccess) (Object) level.getChunkSource().randomState()).pochimod$geo();
        if (w == null || !GeoBiomeLocate.onlyLandforms(level.getChunkSource().getGenerator().getBiomeSource(), want)) return;
        cir.setReturnValue(GeoBiomeLocate.find(level, w, want, from, radius));
    }

    @Inject(method = "findClosestBiome3d", at = @At("RETURN"), cancellable = true, require = 1)
    private void pochimod$landformBiomes(Predicate<Holder<Biome>> want, BlockPos from, int radius, int horizontalStep,
                                         int verticalStep, CallbackInfoReturnable<Pair<BlockPos, Holder<Biome>>> cir) {
        ServerLevel level = (ServerLevel) (Object) this;
        GeoWorld w = ((GeoRandomStateAccess) (Object) level.getChunkSource().randomState()).pochimod$geo();
        if (w == null) return;
        Pair<BlockPos, Holder<Biome>> ours = GeoBiomeLocate.find(level, w, want, from, radius);
        if (ours == null) return;
        Pair<BlockPos, Holder<Biome>> vanilla = cir.getReturnValue();
        if (vanilla == null || horizontal(ours.getFirst(), from) < horizontal(vanilla.getFirst(), from)) cir.setReturnValue(ours);
    }

    private static double horizontal(BlockPos a, BlockPos b) {
        return Math.hypot(a.getX() - b.getX(), a.getZ() - b.getZ());
    }
}
