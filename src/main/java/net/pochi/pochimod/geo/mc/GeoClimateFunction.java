package net.pochi.pochimod.geo.mc;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Interval;
import net.minecraft.world.level.levelgen.densityfunction.DensityBuffer;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunction;
import net.minecraft.world.level.levelgen.densityfunction.DensitySampler;
import net.minecraft.world.level.levelgen.densityfunction.DensityVolume;
import net.minecraft.world.level.levelgen.densityfunction.DfRewriteRule;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;
import net.pochi.pochimod.geo.world.GeoWorld;

/**
 * Density function type {@code pochimod:geo_climate}: the multi-noise temperature or vegetation of the noise router.
 *
 * JSON: {"type": "pochimod:geo_climate", "field": "temperature", "vanilla": <the vanilla temperature function>}
 *
 * In worlds with the landforms key climate_biomes (GeoConfig.CLIMATE_BIOMES, new worlds) the value is the vanilla
 * one mixed with the climate field (ClimateBiomes). In all other worlds it compiles to the vanilla function itself,
 * so their biomes are exactly as vanilla makes them.
 */
public final class GeoClimateFunction {
    private GeoClimateFunction() {}

    public enum Field {
        TEMPERATURE("temperature"), VEGETATION("vegetation");

        public final String id;

        Field(String id) { this.id = id; }

        public static Field byId(String id) {
            for (Field f : values()) if (f.id.equals(id)) return f;
            throw new IllegalArgumentException("unknown pochimod:geo_climate field: " + id);
        }
    }

    public static final MapCodec<Marker> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.STRING.xmap(Field::byId, f -> f.id).fieldOf("field").forGetter(Marker::field),
            DensityFunction.CODEC.fieldOf("vanilla").forGetter(Marker::vanilla)
    ).apply(i, Marker::new));

    /** The function as loaded from JSON. */
    public record Marker(Field field, DensityFunction vanilla) implements DensityFunction {
        @Override
        public DensitySampler compileSampler(DensityFunction.CompileContext context) {
            DensitySampler v = vanilla.compileSampler(context);
            GeoWorld world = RandomStateCompiling.current();
            return world != null && world.climateBiomes() ? new Sampler(world, field, v) : v;
        }

        @Override
        public DensityFunction rewriteChildren(DfRewriteRule rule) {
            DensityFunction v = rule.rewrite(vanilla);
            return v == vanilla ? this : new Marker(field, v);
        }

        // the mix stays within the vanilla range plus the dry term (ClimateBiomes)
        @Override
        public Interval range() {
            Interval r = vanilla.range();
            return Interval.of(Math.min(-1f, r.min()) - 1f, Math.max(1f, r.max()) + 1f);
        }

        @Override public int domainAxes() { return vanilla.domainAxes() | GeoFieldFunction.XZ; }
        @Override public MapCodec<Marker> codec() { return GeoClimateFunction.CODEC; }
    }

    /** Compiled for a world whose biomes follow the climate field. */
    public record Sampler(GeoWorld world, Field field, DensitySampler vanilla) implements DensitySampler {
        private float mix(int x, int z, float v) {
            return (float) (field == Field.TEMPERATURE ? world.biomeTemperature(x, z, v) : world.biomeVegetation(x, z, v));
        }

        @Override
        public float sampleValue(SamplerContext context, int blockX, int blockY, int blockZ) {
            return mix(blockX, blockZ, vanilla.sampleValue(context, blockX, blockY, blockZ));
        }

        @Override
        public void sampleVolume(SamplerContext context, DensityBuffer out, DensityVolume volume) {
            vanilla.sampleVolume(context, out, volume);
            // 26.4 orders the buffer X, then Z, then Y (26.3: Z, then X); so go by the volume's own index
            for (int z = 0; z < volume.sizeZ(); z++) {
                int blockZ = volume.blockZ(z);
                for (int x = 0; x < volume.sizeX(); x++) {
                    int blockX = volume.blockX(x);
                    int index = volume.indexUnchecked(x, 0, z);
                    // the vanilla noise is flat (2D), so a column mostly repeats one value: mix it once
                    float last = Float.NaN, mixed = 0;
                    for (int y = 0; y < volume.sizeY(); y++) {
                        float v = out.get(index + y);
                        if (v != last) { last = v; mixed = mix(blockX, blockZ, v); }
                        out.set(index + y, mixed);
                    }
                }
            }
        }
    }
}
