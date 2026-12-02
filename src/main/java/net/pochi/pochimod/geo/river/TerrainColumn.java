package net.pochi.pochimod.geo.river;

/**
 * Final result for one (x, z) column after rivers and lakes have been carved.
 *
 * @param baseY     ground before carving (step 1 GeoMap)
 * @param terrainY  ground after carving
 * @param waterY    water surface Y, NaN if dry. River water is a sloped surface here;
 *                  in Minecraft it becomes floor(waterY) -> 1-block steps.
 * @param kind      what covers the column
 * @param width     river width (blocks) if kind == RIVER
 * @param gradient  river water-surface gradient if kind == RIVER
 * @param bank      about how far the next river or lake is (blocks), at most MAX_BANK; 0 in water.
 *                  The sea does not count.
 */
public record TerrainColumn(double baseY, double terrainY, double waterY, Kind kind,
                            double width, double gradient, double bank) {
    public static final double MAX_BANK = 64;

    public enum Kind { LAND, RIVER, LAKE, OCEAN }
}
