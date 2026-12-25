package net.pochi.pochimod.geo.mc;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.util.Interval;
import net.minecraft.world.level.levelgen.densityfunction.DensityBuffer;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunction;
import net.minecraft.world.level.levelgen.densityfunction.DensitySampler;
import net.minecraft.world.level.levelgen.densityfunction.DensityVolume;
import net.minecraft.world.level.levelgen.densityfunction.DfRewriteRule;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;
import net.pochi.pochimod.geo.world.GeoWorld;

/**
 * Density function type {@code pochimod:geo_field}: exposes one GeoWorld value per column.
 *
 * JSON: {"type": "pochimod:geo_field", "field": "terrain_y"}
 *   terrain_y   height the noise step builds to      -> sloped_cheese (landforms: their smooth envelope)
 *   surface_y   real surface, landforms included     -> depth (biomes on pillar tops and in gaps are surface biomes)
 *   ground_y    ground without landforms             -> chunk surface level (material rules), aquifer surface level
 *   Without a landform all three are the same.
 *   continents  biome continentalness
 *   erosion     biome erosion
 *   ridges      biome weirdness (0 on rivers)
 *
 * Density functions are seed-independent when loaded from JSON. Since 26.3 every function is compiled to a
 * {@link DensitySampler} by the RandomState of a world; RandomStateMixin knows that world's GeoWorld while it
 * compiles, and {@link Field} compiles to a sampler bound to it. All fields are 2D (they ignore Y); wrap them
 * in minecraft:cache in JSON.
 */
public final class GeoFieldFunction {
    private GeoFieldFunction() {}

    public enum Field {
        // up to the highest top a world can have (vanilla: 2032), for the larger worlds
        TERRAIN_Y("terrain_y", -64, 2032),
        SURFACE_Y("surface_y", -64, 2032),
        GROUND_Y("ground_y", -64, 2032),
        // vanilla_biome_shares spreads them as vanilla's noises are spread, a little past +-1 (VanillaShares tables)
        CONTINENTS("continents", -1.2, 1.4),
        EROSION("erosion", -1.5, 1.5),
        RIDGES("ridges", -1.6, 1.6);

        public final String id;
        final double min, max;

        Field(String id, double min, double max) { this.id = id; this.min = min; this.max = max; }

        public static Field byId(String id) {
            for (Field f : values()) if (f.id.equals(id)) return f;
            throw new IllegalArgumentException("unknown pochimod:geo_field field: " + id);
        }

        Interval range() { return Interval.of((float) min, (float) max); }
    }

    public static final MapCodec<Marker> CODEC =
            Codec.STRING.xmap(Field::byId, f -> f.id).fieldOf("field").xmap(Marker::new, Marker::field);

    /** X and Z, not Y. */
    static final int XZ = DensityFunction.AXIS_X | DensityFunction.AXIS_Z;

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

    /** The function as loaded from JSON. It finds the world's GeoWorld when it is compiled. */
    public record Marker(Field field) implements DensityFunction {
        private static boolean warned;

        @Override
        public DensitySampler compileSampler(DensityFunction.CompileContext context) {
            GeoWorld world = RandomStateCompiling.current();
            if (world == null) {
                if (!warned) {
                    warned = true;
                    System.err.println("[pochimod] geo_field compiled without a GeoWorld; returning 0. "
                            + "Is RandomStateMixin applied?");
                }
                return new Constant(0f);
            }
            return new Sampler(world, field);
        }

        @Override public DensityFunction rewriteChildren(DfRewriteRule rule) { return this; }
        @Override public Interval range() { return field.range(); }
        @Override public int domainAxes() { return XZ; }
        @Override public MapCodec<Marker> codec() { return GeoFieldFunction.CODEC; }
    }

    /** Compiled for one world: GeoWorld's value of the column; the same for every Y. */
    public record Sampler(GeoWorld world, Field field) implements DensitySampler {
        @Override
        public float sampleValue(SamplerContext context, int blockX, int blockY, int blockZ) {
            return (float) value(world, field, blockX, blockZ);
        }

        @Override
        public void sampleVolume(SamplerContext context, DensityBuffer out, DensityVolume volume) {
            // 26.4 orders the buffer X, then Z, then Y (26.3: Z, then X); so go by the volume's own index
            for (int z = 0; z < volume.sizeZ(); z++) {
                int blockZ = volume.blockZ(z);
                for (int x = 0; x < volume.sizeX(); x++) {
                    float v = (float) value(world, field, volume.blockX(x), blockZ);
                    int index = volume.indexUnchecked(x, 0, z);
                    for (int y = 0; y < volume.sizeY(); y++) out.set(index + y, v);
                }
            }
        }
    }

    private record Constant(float value) implements DensitySampler {
        @Override public float sampleValue(SamplerContext context, int blockX, int blockY, int blockZ) { return value; }

        @Override
        public void sampleVolume(SamplerContext context, DensityBuffer out, DensityVolume volume) {
            for (int i = 0; i < out.size(); i++) out.set(i, value);
        }
    }
}
