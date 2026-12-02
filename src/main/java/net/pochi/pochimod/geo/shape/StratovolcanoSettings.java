package net.pochi.pochimod.geo.shape;

/**
 * Size of stratovolcanoes in one world. Islands of oceanic arcs are smaller (see Stratovolcano).
 *
 * @param heightMin  least height of the cone above the ground around it
 * @param heightMax  greatest height
 * @param radiusMin  least radius of the foot of the cone
 * @param radiusMax  greatest radius; at most Stratovolcano.MAX_RADIUS
 * @param craterMin  least diameter of the summit crater
 * @param craterMax  greatest diameter
 */
public record StratovolcanoSettings(double heightMin, double heightMax, double radiusMin, double radiusMax,
                                    double craterMin, double craterMax) {
    public static StratovolcanoSettings defaults() { return new StratovolcanoSettings(200, 350, 700, 1300, 50, 100); }
}
