package net.pochi.pochimod.geo.landform;

/**
 * Size of tower karst in one world.
 *
 * @param heightMin least height of a tower above the plain
 * @param heightMax greatest height (the middle of a site, where the towers stand on a shared base, adds to it)
 * @param radiusMin least radius of a site
 * @param radiusMax greatest radius
 * @param spacing   mean distance between towers
 */
public record TowerKarstSettings(double heightMin, double heightMax, double radiusMin, double radiusMax, double spacing) {
    public static TowerKarstSettings defaults() { return new TowerKarstSettings(30, 90, 400, 700, 80); }
}
