package net.pochi.pochimod.geo.mc.mixin;

import net.minecraft.core.HolderGetter;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.NoiseRouter;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import net.pochi.pochimod.geo.mc.GeoClimateFunction;
import net.pochi.pochimod.geo.mc.GeoConfigStore;
import net.pochi.pochimod.geo.mc.GeoFieldFunction;
import net.pochi.pochimod.geo.mc.GeoRandomStateAccess;
import net.pochi.pochimod.geo.world.GeoWorld;

/**
 * Attaches the world seed and terrain settings to pochimod:geo_field while RandomState wires the noise router
 * (same technique as ReTerraForged's MixinRandomState). Also remembers the GeoWorld so the
 * chunk generator can place river water.
 *
 * VERIFY on 1.21.11: RandomState's constructor is (NoiseGeneratorSettings, HolderGetter<NoiseParameters>, long)
 * and calls NoiseRouter#mapAll(DensityFunction.Visitor). If not, adjust the handler's trailing parameters.
 */
@Mixin(RandomState.class)
public abstract class RandomStateMixin implements GeoRandomStateAccess {
    @Unique
    private GeoWorld pochimod$geoWorld;

    @Redirect(
            method = "<init>",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/levelgen/NoiseRouter;mapAll(Lnet/minecraft/world/level/levelgen/DensityFunction$Visitor;)Lnet/minecraft/world/level/levelgen/NoiseRouter;"),
            require = 1
    )
    private NoiseRouter pochimod$attachSeed(NoiseRouter router, DensityFunction.Visitor visitor,
                                           NoiseGeneratorSettings settings,
                                           HolderGetter<NormalNoise.NoiseParameters> noises, long seed) {
        DensityFunction.Visitor wrapped = new DensityFunction.Visitor() {
            @Override
            public DensityFunction apply(DensityFunction function) {
                if (function instanceof GeoFieldFunction.Marker marker) {
                    GeoWorld world = GeoWorld.of(seed, GeoConfigStore.current(), top(settings));
                    RandomStateMixin.this.pochimod$geoWorld = world;
                    return new GeoFieldFunction.Bound(world, marker.field());
                }
                if (function instanceof GeoClimateFunction.Marker marker) {
                    // the vanilla part is already wired (Marker.mapAll); other worlds keep it alone
                    GeoWorld world = GeoWorld.of(seed, GeoConfigStore.current(), top(settings));
                    return world.climateBiomes() ? new GeoClimateFunction.Bound(world, marker.field(), marker.vanilla()) : marker.vanilla();
                }
                return visitor.apply(function);
            }

            @Override
            public DensityFunction.NoiseHolder visitNoise(DensityFunction.NoiseHolder noise) {
                return visitor.visitNoise(noise);
            }
        };
        return router.mapAll(wrapped);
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
