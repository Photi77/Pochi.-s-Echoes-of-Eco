package net.pochi.pochimod.geo.shape;

/**
 * Old stable continental interiors in one world (docs/landforms/craton.md).
 *
 * @param flatten share of the way the ground is worn to the even level in the middle of a continental plate (0..1)
 * @param level   that level, as a share of the most the rise inland and the hills add (0..1)
 */
public record CratonSettings(double flatten, double level) {
    public static CratonSettings defaults() { return new CratonSettings(0.7, 0.5); }
}
