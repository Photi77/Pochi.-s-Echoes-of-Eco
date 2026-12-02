package net.pochi.pochimod.geo.climate;

/**
 * Numbers of the climate field (docs/landforms/climate.md).
 *
 * @param reach       moisture falls by 1/e over this distance from the sea, upwind (blocks)
 * @param shadow      ... and by 1/e for each this many blocks that the mountains upwind rise above a place
 * @param belt        how much drier the dry belts are than the wet ones (0 = no belts)
 * @param saltAridity lakes drier than this, where their water leaves, become salt flats
 */
public record ClimateSettings(double reach, double shadow, double belt, double saltAridity) {
    public static ClimateSettings defaults() { return new ClimateSettings(14000, 300, 0.75, 0.75); }
}
