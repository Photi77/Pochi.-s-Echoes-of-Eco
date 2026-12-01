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
 */
public record TerrainColumn(double baseY, double terrainY, double waterY, Kind kind,
                            double width, double gradient) {
    public enum Kind { LAND, RIVER, LAKE, OCEAN }
}
