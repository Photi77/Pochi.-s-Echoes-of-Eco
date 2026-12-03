package net.pochi.pochimod.geo.shape;

/**
 * Ocean floor by age in one world (docs/landforms/plate_age.md).
 *
 * @param ridge depth at a spreading ridge, as a share of the depth of old ocean floor
 */
public record PlateAgeSettings(double ridge) {
    public static PlateAgeSettings defaults() { return new PlateAgeSettings(0.45); }
}
