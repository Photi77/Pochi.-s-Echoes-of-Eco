package net.pochi.pochimod.geo.landform;

/**
 * Size of the Cappadocian tuff landscape in one world.
 *
 * @param riseMin   least thickness of the tuff sheet above the ground around it
 * @param riseMax   greatest thickness; the tallest chimneys reach about this high
 * @param radiusMin least radius of a site
 * @param radiusMax greatest radius
 * @param spacing   mean distance between fairy chimneys
 */
public record CappadociaSettings(double riseMin, double riseMax, double radiusMin, double radiusMax, double spacing) {
    public static CappadociaSettings defaults() { return new CappadociaSettings(25, 45, 350, 600, 22); }
}
