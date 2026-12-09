package net.pochi.pochimod.geo.shape;

/**
 * The fault blocks of continental rifts in one world (docs/landforms/horst_graben.md).
 *
 * @param width  width of one fault block across the rift (blocks)
 * @param height how far the horsts (rift shoulders) stand above the plain ground, at most
 * @param depth  how far the rift valley (graben) sinks below it, at most
 * @param uplift how far the whole rift is domed up first (as the East African rift on the Kenya dome)
 */
public record HorstGrabenSettings(double width, double height, double depth, double uplift) {
    public static HorstGrabenSettings defaults() { return new HorstGrabenSettings(190, 60, 25, 35); }
}
