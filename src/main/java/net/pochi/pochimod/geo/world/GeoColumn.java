package net.pochi.pochimod.geo.world;

import net.pochi.pochimod.geo.GeoSample;
import net.pochi.pochimod.geo.river.TerrainColumn;

/**
 * Everything Minecraft needs to know about one block column.
 *
 * @param terrain     carved terrain, water and its kind (step 1-3 result)
 * @param sample      the underlying step-1 sample (plates, uplift, crust)
 * @param continents  multi-noise continentalness for biome selection (ocean < -0.19 < coast < -0.11 < inland)
 * @param erosion     multi-noise erosion (low = mountains, high = flat)
 * @param ridges      multi-noise weirdness; ~0 on rivers so vanilla picks river biomes there
 */
public record GeoColumn(TerrainColumn terrain, GeoSample sample, double continents, double erosion, double ridges) {
    public double terrainY() { return terrain.terrainY(); }
}
