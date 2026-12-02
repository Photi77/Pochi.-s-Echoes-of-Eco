package net.pochi.pochimod.geo.shape;

/**
 * Calderas: volcanoes whose summit collapsed into a wide basin. A share of the stratovolcanoes.
 *
 * @param diameterMin least diameter of the rim (also at most the cone's radius)
 * @param diameterMax greatest diameter
 * @param depthMin    least depth from the rim to the floor
 * @param depthMax    greatest depth
 */
public record CalderaSettings(double diameterMin, double diameterMax, double depthMin, double depthMax) {
    public static CalderaSettings defaults() { return new CalderaSettings(600, 1300, 70, 130); }
}
