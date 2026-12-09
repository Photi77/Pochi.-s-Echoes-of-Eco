package net.pochi.pochimod.geo.shape;

/**
 * Hotspot island chains in one world (docs/landforms/hotspot.md).
 *
 * @param heightMax how high the youngest island rises above the sea, at most
 * @param radiusMin least radius of an island at the sea floor
 * @param radiusMax greatest radius
 * @param spacing   distance between neighbouring islands of a chain
 * @param islands   islands and seamounts in a chain, at most
 * @param valleys   how deep the valleys of the oldest islands above the sea are, as a share of the island's height above the sea
 */
public record HotspotSettings(double heightMax, double radiusMin, double radiusMax, double spacing, double islands, double valleys) {
    public static HotspotSettings defaults() { return new HotspotSettings(170, 800, 1400, 1300, 7, 0.7); }
}
