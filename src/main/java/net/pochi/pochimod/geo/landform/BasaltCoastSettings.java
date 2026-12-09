package net.pochi.pochimod.geo.landform;

/**
 * Size of basalt coasts in one world.
 *
 * @param cliffMin  least height of the sea cliff above sea level
 * @param cliffMax  greatest height
 * @param radiusMin least radius of a site
 * @param radiusMax greatest radius
 * @param column    width of one basalt column, blocks
 */
public record BasaltCoastSettings(double cliffMin, double cliffMax, double radiusMin, double radiusMax, double column) {
    public static BasaltCoastSettings defaults() { return new BasaltCoastSettings(18, 40, 300, 500, 3); }
}
