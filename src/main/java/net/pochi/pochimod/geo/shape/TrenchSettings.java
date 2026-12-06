package net.pochi.pochimod.geo.shape;

/**
 * Ocean trenches in one world (docs/landforms/plates.md).
 *
 * @param depth how much deeper than the ocean floor around it the bottom of a trench lies, at most
 * @param floor the trench never goes below this Y (the world ends at -64)
 */
public record TrenchSettings(double depth, double floor) {
    public static TrenchSettings defaults() { return new TrenchSettings(40, -56); }
}
