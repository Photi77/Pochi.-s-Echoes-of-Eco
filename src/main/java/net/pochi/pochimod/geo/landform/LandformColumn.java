package net.pochi.pochimod.geo.landform;

/**
 * Ground of a column that a landform changes. Minecraft interpolates density between samples 4 blocks
 * apart, so a vertical wall needs two heights: the noise step builds up to the smooth envelope, and
 * everything above the exact height is removed block by block afterwards.
 *
 * @param envelope smooth height, never below exact
 * @param exact    the real ground height, never below the ground without the landform
 * @param module   id of the landform module
 * @param water    surface of a small pool that the landform holds here, or NaN
 */
public record LandformColumn(double envelope, double exact, String module, double water) {
    public LandformColumn(double envelope, double exact, String module) { this(envelope, exact, module, Double.NaN); }
}
