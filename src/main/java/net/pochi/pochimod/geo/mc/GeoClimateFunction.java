package net.pochi.pochimod.geo.mc;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.pochi.pochimod.geo.world.GeoWorld;

/**
 * Density function type {@code pochimod:geo_climate}: the multi-noise temperature or vegetation of the noise router.
 *
 * JSON: {"type": "pochimod:geo_climate", "field": "temperature", "vanilla": <the vanilla shifted_noise>}
 *
 * In worlds with the landforms key climate_biomes (GeoConfig.CLIMATE_BIOMES, new worlds) the value is the vanilla
 * one mixed with the climate field (ClimateBiomes). In all other worlds RandomStateMixin replaces it by the vanilla
 * function itself, so their biomes are exactly as before.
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

    public static final MapCodec<Marker> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.STRING.xmap(Field::byId, f -> f.id).fieldOf("field").forGetter(Marker::field),
            DensityFunction.HOLDER_HELPER_CODEC.fieldOf("vanilla").forGetter(Marker::vanilla)
    ).apply(i, Marker::new));
    public static final KeyDispatchDataCodec<Marker> CODEC = KeyDispatchDataCodec.of(MAP_CODEC);

    /** As loaded from JSON, before a seed is known: the vanilla value. */
    public record Marker(Field field, DensityFunction vanilla) implements DensityFunction {
        @Override public double compute(FunctionContext ctx) { return vanilla.compute(ctx); }
        @Override public void fillArray(double[] out, ContextProvider ctx) { vanilla.fillArray(out, ctx); }
        @Override public DensityFunction mapAll(Visitor visitor) { return visitor.apply(new Marker(field, vanilla.mapAll(visitor))); }
        @Override public double minValue() { return vanilla.minValue(); }
        @Override public double maxValue() { return vanilla.maxValue(); }
        @Override public KeyDispatchDataCodec<? extends DensityFunction> codec() { return GeoClimateFunction.CODEC; }
    }

    /** Seeded instance for a world whose biomes follow the climate field. */
    public record Bound(GeoWorld world, Field field, DensityFunction vanilla) implements DensityFunction {
        @Override
        public double compute(FunctionContext ctx) {
            double v = vanilla.compute(ctx);
            int x = ctx.blockX(), z = ctx.blockZ();
            return field == Field.TEMPERATURE ? world.biomeTemperature(x, z, v) : world.biomeVegetation(x, z, v);
        }

        @Override public void fillArray(double[] out, ContextProvider ctx) { ctx.fillAllDirectly(out, this); }
        @Override public DensityFunction mapAll(Visitor visitor) { return visitor.apply(new Bound(world, field, vanilla.mapAll(visitor))); }
        // the mix stays within the vanilla range plus the dry term (ClimateBiomes)
        @Override public double minValue() { return Math.min(-1, vanilla.minValue()) - 1; }
        @Override public double maxValue() { return Math.max(1, vanilla.maxValue()) + 1; }
        @Override public KeyDispatchDataCodec<? extends DensityFunction> codec() { return GeoClimateFunction.CODEC; }
    }
}
