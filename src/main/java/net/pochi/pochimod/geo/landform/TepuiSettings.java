package net.pochi.pochimod.geo.landform;

/**
 * Size of tepuis (table mountains of the Guiana Highlands) in one world.
 *
 * @param riseMin   least height of the summit above the ground around it
 * @param riseMax   greatest height
 * @param radiusMin least mean radius of the summit plateau
 * @param radiusMax greatest mean radius
 * @param apron     width of the scree slope at the foot of the cliffs
 */
public record TepuiSettings(double riseMin, double riseMax, double radiusMin, double radiusMax, double apron) {
    public static TepuiSettings defaults() { return new TepuiSettings(130, 220, 250, 550, 90); }
}
