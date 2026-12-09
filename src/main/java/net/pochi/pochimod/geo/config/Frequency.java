package net.pochi.pochimod.geo.config;

/** How often a landform is tried, as chance per grid square of its module. */
public enum Frequency {
    NONE(0), RARE(0.25), NORMAL(0.6), COMMON(1);

    public final double chance;

    Frequency(double chance) { this.chance = chance; }
}
