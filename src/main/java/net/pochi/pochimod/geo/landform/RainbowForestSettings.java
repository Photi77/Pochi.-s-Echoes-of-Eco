package net.pochi.pochimod.geo.landform;

/**
 * Size of the Rainbow Forest (petrified wood on painted badlands) in one world.
 *
 * @param radiusMin least radius of a site
 * @param radiusMax greatest radius
 * @param rise      greatest height of the badland hills above the ground
 * @param logs      mean distance between petrified logs
 * @param aridity   least dryness of the climate at the centre of a site
 */
public record RainbowForestSettings(double radiusMin, double radiusMax, double rise, double logs, double aridity) {
    public static RainbowForestSettings defaults() { return new RainbowForestSettings(300, 600, 22, 20, 0.75); }
}
