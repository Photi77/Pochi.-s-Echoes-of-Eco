package net.pochi.pochimod.geo.shape;

/**
 * The hotspot under a continent in one world (docs/landforms/yellowstone.md).
 *
 * @param plateau     how much the swell round the plume raises the ground, at most
 * @param swell       radius of that swell
 * @param calderaLong half the long axis of the young caldera
 * @param calderaShort half its short axis
 * @param track       length of the plain the older calderas left behind
 * @param trackWidth  half the width of that plain
 */
public record YellowstoneSettings(double plateau, double swell, double calderaLong, double calderaShort,
                                  double track, double trackWidth) {
    public static YellowstoneSettings defaults() { return new YellowstoneSettings(45, 2200, 600, 360, 7000, 480); }
}
