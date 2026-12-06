package net.pochi.pochimod.geo.landform;

/**
 * Size of the mesa fields (Monument Valley) in one world.
 *
 * @param radiusMin least radius of a site
 * @param radiusMax greatest radius
 * @param riseMin   least height of the flat tops above the mean ground of the site
 * @param riseMax   greatest height
 * @param aridity   least dryness of the climate at the centre of a site
 */
public record MesaSettings(double radiusMin, double radiusMax, double riseMin, double riseMax, double aridity) {
    public static MesaSettings defaults() { return new MesaSettings(600, 1000, 55, 95, 0.62); }
}
