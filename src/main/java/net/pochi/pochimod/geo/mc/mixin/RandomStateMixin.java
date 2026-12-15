package net.pochi.pochimod.geo.mc.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.core.HolderGetter;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunction;
import net.minecraft.world.level.levelgen.densityfunction.DensitySampler;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import net.pochi.pochimod.geo.mc.GeoConfigStore;
import net.pochi.pochimod.geo.mc.GeoRandomStateAccess;
import net.pochi.pochimod.geo.mc.GeoRouterScan;
import net.pochi.pochimod.geo.mc.RandomStateCompiling;
import net.pochi.pochimod.geo.world.GeoWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Gives a world's RandomState the GeoWorld of its seed and terrain settings, and lends it to pochimod:geo_field and
 * pochimod:geo_climate while they are compiled (RandomStateCompiling). Also lets the chunk generator, /geo and
 * /locate find the GeoWorld (GeoRandomStateAccess).
 *
 * 1.21.11 rewired the noise router in RandomState's constructor (NoiseRouter#mapAll). 26.3 compiles every function
 * lazily in getSampler, and the constructor no longer sees the NoiseGeneratorSettings (the world's height, which
 * GeoWorld needs); so the GeoWorld is made where RandomState.create still has them. The GeoWorld is the same as in
 * 1.21.11: GeoWorld.of(seed, current config, minY + height).
 *
 * 26.4: RandomState.create is now createForGenerator (from the chunk generator, whose settings are read here).
 */
@Mixin(RandomState.class)
public abstract class RandomStateMixin implements GeoRandomStateAccess {
    @Unique
    private volatile GeoWorld pochimod$geoWorld;

    @Inject(
            method = "createForGenerator(Lnet/minecraft/core/HolderGetter;JLnet/minecraft/world/level/chunk/ChunkGenerator;Lnet/minecraft/world/level/LevelHeightAccessor;)Lnet/minecraft/world/level/levelgen/RandomState;",
            at = @At("RETURN"),
            require = 1
    )
    private static void pochimod$attachGeoWorld(HolderGetter<NormalNoise> noises, long seed, ChunkGenerator generator,
                                                LevelHeightAccessor height, CallbackInfoReturnable<RandomState> cir) {
        if (!(generator instanceof NoiseBasedChunkGenerator noise)) return;
        NoiseGeneratorSettings settings = noise.generatorSettings().value();
        if (!GeoRouterScan.usesGeo(settings)) return;
        GeoWorld world = GeoWorld.of(seed, GeoConfigStore.current(), top(settings));
        ((RandomStateMixin) (Object) cir.getReturnValue()).pochimod$geoWorld = world;
    }

    @WrapMethod(method = "getSampler")
    private DensitySampler pochimod$compileWithGeoWorld(DensityFunction function, Operation<DensitySampler> original) {
        GeoWorld previous = RandomStateCompiling.enter(pochimod$geoWorld);
        try {
            return original.call(function);
        } finally {
            RandomStateCompiling.restore(previous);
        }
    }

    /** The top of the world these noise settings make: the size of the world (GeoWorld's scale). */
    @Unique
    private static int top(NoiseGeneratorSettings settings) {
        return settings.noiseSettings().minY() + settings.noiseSettings().height();
    }

    @Override
    public GeoWorld pochimod$geo() {
        return pochimod$geoWorld;
    }
}
