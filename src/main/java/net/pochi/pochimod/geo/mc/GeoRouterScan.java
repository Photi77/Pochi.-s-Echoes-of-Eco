package net.pochi.pochimod.geo.mc;

import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.NoiseRouter;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunction;
import net.minecraft.world.level.levelgen.densityfunction.DfRewriteRule;

import java.util.List;

/**
 * Whether noise settings use pochimod:geo_field (directly or through registered functions). A world gets a GeoWorld
 * only then, as in 1.21.11 where it was made on meeting a geo_field in the noise router.
 */
public final class GeoRouterScan {
    private GeoRouterScan() {}

    public static boolean usesGeo(NoiseGeneratorSettings settings) {
        NoiseRouter r = settings.noiseRouter();
        for (DensityFunction f : List.of(r.temperature(), r.vegetation(), r.continents(), r.erosion(), r.depth(),
                r.ridges(), r.chunkSurfaceLevel(), r.finalDensity())) {
            if (contains(f)) return true;
        }
        return false;
    }

    private static boolean contains(DensityFunction root) {
        boolean[] found = {false};
        DfRewriteRule visit = new DfRewriteRule() {
            @Override
            public DensityFunction rewrite(DensityFunction function) {
                if (found[0]) return function;
                DensityFunction f = DfRewriteRule.INLINE_REFERENCE.rewrite(function);
                if (f instanceof GeoFieldFunction.Marker) {
                    found[0] = true;
                    return function;
                }
                f.rewriteChildren(this);
                return function;
            }
        };
        visit.rewrite(root);
        return found[0];
    }
}
