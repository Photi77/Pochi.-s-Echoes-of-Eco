package net.pochi.pochimod.geo.landform;

/**
 * Size of the inselbergs (Uluru, Kata Tjuta) in one world.
 *
 * @param lengthMin least length of a lone rock (its long axis)
 * @param lengthMax greatest length
 * @param heightMin least height above the plain
 * @param heightMax greatest height
 * @param aridity   least dryness of the climate at a site
 */
public record InselbergSettings(double lengthMin, double lengthMax, double heightMin, double heightMax, double aridity) {
    public static InselbergSettings defaults() { return new InselbergSettings(380, 700, 45, 90, 0.55); }
}
