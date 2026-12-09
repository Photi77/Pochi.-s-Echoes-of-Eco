package net.pochi.pochimod.geo.mc;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.pochi.pochimod.geo.world.GeoWorld;

/**
 * Density function type {@code pochimod:geo_field}: exposes one GeoWorld value per column.
 *
 * JSON: {"type": "pochimod:geo_field", "field": "terrain_y"}
 *   terrain_y   height the noise step builds to      -> sloped_cheese (landforms: their smooth envelope)
 *   surface_y   real surface, landforms included     -> depth (biomes on pillar tops and in gaps are surface biomes)
 *   ground_y    ground without landforms             -> preliminary surface level (surface rules, aquifers)
 *   Without a landform all three are the same.
 *   continents  biome continentalness
 *   erosion     biome erosion
 *   ridges      biome weirdness (0 on rivers)
 *
 * Density functions are seed-independent when loaded from JSON. The world seed is attached when
 * RandomState wires the noise router (see RandomStateMixin): every {@link Marker} is replaced by a
 * {@link Bound} that holds the GeoWorld of that seed. All fields are 2D (they ignore Y); wrap them
 * in minecraft:cache_2d or minecraft:flat_cache in JSON.
 */
public final class GeoFieldFunction {
    private GeoFieldFunction() {}

    public enum Field {
        // up to the highest top a world can have (vanilla: 2032), for the larger worlds
        TERRAIN_Y("terrain_y", -64, 2032),
        SURFACE_Y("surface_y", -64, 2032),
        GROUND_Y("ground_y", -64, 2032),
        CONTINENTS("continents", -1.2, 1.0),
        EROSION("erosion", -1.0, 1.0),
        RIDGES("ridges", -1.0, 1.0);

        public final String id;
        final double min, max;

        Field(String id, double min, double max) { this.id = id; this.min = min; this.max = max; }

        public static Field byId(String id) {
            for (Field f : values()) if (f.id.equals(id)) return f;
            throw new IllegalArgumentException("unknown pochimod:geo_field field: " + id);
        }
    }

    public static final MapCodec<Marker> MAP_CODEC =
            Codec.STRING.xmap(Field::byId, f -> f.id).fieldOf("field").xmap(Marker::new, Marker::field);
    public static final KeyDispatchDataCodec<Marker> CODEC = KeyDispatchDataCodec.of(MAP_CODEC);

    static double value(GeoWorld w, Field f, int x, int z) {
        var c = w.column(x, z);
        return switch (f) {
            case TERRAIN_Y -> c.terrainY();
            case SURFACE_Y -> c.surfaceY();
            case GROUND_Y -> c.terrain().terrainY();
            case CONTINENTS -> c.continents();
            case EROSION -> c.erosion();
            case RIDGES -> c.ridges();
        };
    }

    /** As loaded from JSON, before a seed is known. Should never be sampled in a real world. */
    public record Marker(Field field) implements DensityFunction.SimpleFunction {
        private static boolean warned;

        @Override
        public double compute(DensityFunction.FunctionContext ctx) {
            if (!warned) {
                warned = true;
                System.err.println("[pochimod] geo_field sampled before a seed was attached; returning 0. "
                        + "Is RandomStateMixin applied?");
            }
            return 0;
        }

        @Override public double minValue() { return field.min; }
        @Override public double maxValue() { return field.max; }
        @Override public KeyDispatchDataCodec<? extends DensityFunction> codec() { return GeoFieldFunction.CODEC; }
    }

    /** Seeded instance created while RandomState wires the router. */
    public record Bound(GeoWorld world, Field field) implements DensityFunction.SimpleFunction {
        @Override
        public double compute(DensityFunction.FunctionContext ctx) {
            return value(world, field, ctx.blockX(), ctx.blockZ());
        }

        @Override public double minValue() { return field.min; }
        @Override public double maxValue() { return field.max; }
        @Override public KeyDispatchDataCodec<? extends DensityFunction> codec() { return GeoFieldFunction.CODEC; }
    }
}
