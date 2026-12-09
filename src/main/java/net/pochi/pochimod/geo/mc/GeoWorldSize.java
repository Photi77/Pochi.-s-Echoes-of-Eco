package net.pochi.pochimod.geo.mc;

import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.dimension.BuiltinDimensionTypes;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.WorldDimensions;

/**
 * The size of a world (docs/landforms/scale.md): standard (top Y640), large (Y1024) and extra large (Y2032, the
 * highest vanilla allows). The overworld of a larger one has its own dimension type and noise settings, which
 * differ only in height; GeoWorld scales the terrain to the top it finds (RandomStateMixin).
 */
public enum GeoWorldSize {
    STANDARD("標準", null),
    LARGE("大", "overworld_large"),
    HUGE("特大", "overworld_huge");

    public final String label;
    private final String path;

    GeoWorldSize(String label, String path) {
        this.label = label;
        this.path = path;
    }

    public ResourceKey<DimensionType> dimensionType() {
        return path == null ? BuiltinDimensionTypes.OVERWORLD
                : ResourceKey.create(Registries.DIMENSION_TYPE, Identifier.fromNamespaceAndPath("pochimod", path));
    }

    public ResourceKey<NoiseGeneratorSettings> noiseSettings() {
        return path == null ? NoiseGeneratorSettings.OVERWORLD
                : ResourceKey.create(Registries.NOISE_SETTINGS, Identifier.fromNamespaceAndPath("pochimod", path));
    }

    /** The size of an overworld of this dimension type. */
    public static GeoWorldSize of(Holder<DimensionType> type) {
        for (GeoWorldSize s : values()) if (s.path != null && type.is(s.dimensionType())) return s;
        return STANDARD;
    }

    /** The size of the overworld of these dimensions. */
    public static GeoWorldSize of(WorldDimensions dims) {
        LevelStem stem = dims.dimensions().get(LevelStem.OVERWORLD);
        return stem == null ? STANDARD : of(stem.type());
    }

    /** These dimensions with an overworld of this size: its dimension type and the noise settings of its generator. */
    public WorldDimensions apply(RegistryAccess.Frozen access, WorldDimensions dims) {
        if (of(dims) == this) return dims;
        Holder<DimensionType> type = access.lookupOrThrow(Registries.DIMENSION_TYPE).getOrThrow(dimensionType());
        Holder<NoiseGeneratorSettings> noise = access.lookupOrThrow(Registries.NOISE_SETTINGS).getOrThrow(noiseSettings());
        ChunkGenerator old = dims.overworld();
        ChunkGenerator generator = new NoiseBasedChunkGenerator(old.getBiomeSource(), noise);
        return new WorldDimensions(WorldDimensions.withOverworld(dims.dimensions(), type, generator));
    }
}
