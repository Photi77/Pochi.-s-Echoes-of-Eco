package net.pochi.pochimod.geo.shape;

/**
 * The dolines (sinkholes) of karst plateaus in one world.
 *
 * @param spacing   one doline at most per square of this size (blocks); 70 gives up to about 170 per km2
 * @param radiusMin least radius of a solution doline
 * @param radiusMax greatest radius
 * @param depth     depth of a solution doline as a share of its diameter (about 0.21: 9 m deep, 42 m across)
 * @param collapse  share of collapse dolines: deep, with upright walls
 */
public record DolineSettings(double spacing, double radiusMin, double radiusMax, double depth, double collapse) {
    public static DolineSettings defaults() { return new DolineSettings(70, 8, 32, 0.21, 0.04); }
}
