package net.pochi.pochimod.geo.cave;

/**
 * Crystal caves in one world.
 *
 * @param chance share of the stratovolcanoes with a crystal cave under them
 */
public record CrystalCaveSettings(double chance) {
    public static CrystalCaveSettings defaults() { return new CrystalCaveSettings(0.5); }
}
